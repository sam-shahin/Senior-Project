require('dotenv').config();


//debug
// console.log("DATABASE_URL configured:", Boolean(process.env.DATABASE_URL));


const express = require('express');
const { Pool } = require('pg');

const app = express();
app.disable('x-powered-by');
const pool = new Pool({ connectionString: process.env.DATABASE_URL });

const SLUG_RE = /^[a-z0-9]+(?:-[a-z0-9]+)*$/;

const SQL = `
  SELECT a.slug, a.topic, a.question, a.short_answer, a.explanation,
         a.last_verified, a.reviewed_by,
         COALESCE(
           json_agg(json_build_object('title', s.title, 'url', s.url) ORDER BY s.id)
             FILTER (WHERE s.id IS NOT NULL),
           '[]'::json
         ) AS sources
  FROM answers a
  LEFT JOIN answer_sources x ON x.answer_id = a.id
  LEFT JOIN sources s ON s.id = x.source_id
  WHERE a.slug = $1
  GROUP BY a.id
`;

// Translate frontend keywords into database answer identifiers (backend 'parsing')
const LEGAL_SLUG_MAP = {
  visitation: 'visitation-support-unpaid',
  holiday: 'holiday-schedule-change',
  relocation: 'relocation-move-away',
  school: 'school-decision-legal-custody',
  communication: 'coparent-communication-rules',
  pickup: 'exchange-pickup-late'
};

app.get('/api/answers/:slug', async (req, res) => {
  const slug = LEGAL_SLUG_MAP[req.params.slug] || req.params.slug;
  if (slug.length > 100 || !SLUG_RE.test(slug)) {
    return res.status(400).json({ error: 'Invalid answer identifier' });
  }
  try {
    const result = await pool.query(SQL, [slug]);
    if (result.rows.length === 0) {
      return res.status(404).json({ error: 'Answer not found' });
    }
    return res.status(200).json(result.rows[0]);
  } catch (err) {
    console.error('Query failed:', err.code);
    return res.status(500).json({ error: 'Server error' });
  }
});

// ---------------------------------------------------------------------
// User data + chat messages (routes the Android app calls)
// GET uses DATABASE_URL (app_readonly). POST needs a role that can insert
// into messages (app_chat_writer) -> CHAT_WRITER_DATABASE_URL in .env.
// ---------------------------------------------------------------------
const writerPool = new Pool({
  connectionString: process.env.CHAT_WRITER_DATABASE_URL || process.env.DATABASE_URL,
});
const DEMO_USER_ID = 'user-1'; // until real auth exists

// Q1 from database/user_data_queries.sql, except savedOrganizations now
// includes every field BackendApi.kt's parseOrganization() requires
// (type, address, hours, services). Without them Android throws a
// JSONException and shows "Unable to load data."
const USER_DATA_SQL = `
WITH chat_json AS (
  SELECT c.kind, c.created_at,
         json_build_object(
           'id', c.id, 'title', c.title,
           'messages', COALESCE((
              SELECT json_agg(json_build_object(
                       'id', m.id::text, 'senderId', m.sender_id, 'text', m.body,
                       'createdAt', to_char(m.created_at AT TIME ZONE 'UTC',
                                            'YYYY-MM-DD"T"HH24:MI:SS"Z"'))
                     ORDER BY m.created_at, m.id)
              FROM messages m WHERE m.chat_id = c.id), '[]'::json)
         ) AS obj
  FROM chats c WHERE c.owner_user_id = $1
),
sections AS (
  SELECT
    COALESCE((SELECT json_agg(json_build_object('id', id, 'name', name) ORDER BY id)
              FROM contacts WHERE owner_user_id = $1), '[]'::json) AS contacts,
    COALESCE((SELECT json_agg(json_build_object(
                'id', id, 'name', name,
                'type', '', 'address', '', 'hours', '',
                'phone', COALESCE(phone, ''), 'website', COALESCE(website, ''),
                'services', '[]'::json) ORDER BY id)
              FROM saved_organizations WHERE owner_user_id = $1), '[]'::json) AS orgs,
    COALESCE((SELECT json_agg(obj ORDER BY created_at)
              FROM chat_json WHERE kind = 'user'), '[]'::json) AS user_chats,
    COALESCE((SELECT json_agg(obj ORDER BY created_at)
              FROM chat_json WHERE kind = 'legal_help'), '[]'::json) AS legal_chats
)
SELECT json_build_object(
  'contacts', json_build_object('status',
     CASE WHEN json_array_length(contacts) > 0 THEN 'success' ELSE 'empty' END, 'data', contacts),
  'savedOrganizations', json_build_object('status',
     CASE WHEN json_array_length(orgs) > 0 THEN 'success' ELSE 'empty' END, 'data', orgs),
  'userChats', json_build_object('status',
     CASE WHEN json_array_length(user_chats) > 0 THEN 'success' ELSE 'empty' END, 'data', user_chats),
  'legalHelpChats', json_build_object('status',
     CASE WHEN json_array_length(legal_chats) > 0 THEN 'success' ELSE 'empty' END, 'data', legal_chats)
) AS body
FROM sections`;

// Q2 from database/user_data_queries.sql
const POST_MESSAGE_SQL = `
INSERT INTO messages (chat_id, sender_id, body)
SELECT c.id, $2, $3 FROM chats c
WHERE c.id = $1 AND c.owner_user_id = $2
RETURNING json_build_object(
  'id', id::text, 'chatId', chat_id, 'senderId', sender_id, 'text', body,
  'createdAt', to_char(created_at AT TIME ZONE 'UTC', 'YYYY-MM-DD"T"HH24:MI:SS"Z"')
) AS body`;

app.use((req, res, next) => {
  console.log('Incoming:', req.method, req.url);
  next();
});
app.use(express.json());

app.get('/api/user-data', async (req, res) => {
  try {
    const result = await pool.query(USER_DATA_SQL, [DEMO_USER_ID]);
    return res.status(200).json(result.rows[0].body);
  } catch (err) {
    console.error('user-data query failed:', err.code, err.message);
    return res.status(500).json({ error: 'Server error' });
  }
});

app.post('/api/chats/:id/messages', async (req, res) => {
  const text = req.body && req.body.text;

  if (
      typeof text !== 'string' ||
      text.trim().length === 0 ||
      text.length > 2000
  ) {
    return res.status(400).json({
      error: 'Message text must be 1-2000 characters'
    });
  }

  let client;

  try {
    client = await writerPool.connect();
    await client.query('BEGIN');

    // Save the user's message
    const result = await client.query(
        POST_MESSAGE_SQL,
        [req.params.id, DEMO_USER_ID, text]
    );

    if (result.rows.length === 0) {
      await client.query('ROLLBACK');
      return res.status(404).json({
        error: 'Chat not found'
      });
    }

    // Generate a mock reply for user-to-user chats only
    const mockReply = "Your message was received. I'll get back to you soon.";

    await client.query(`
      INSERT INTO messages (chat_id, sender_id, body)
      SELECT id, 'user-2', $2
      FROM chats
      WHERE id = $1
        AND owner_user_id = $3
        AND kind = 'user'
    `, [req.params.id, mockReply, DEMO_USER_ID]);

    await client.query('COMMIT');

    // Return the original user's saved message
    return res.status(201).json(result.rows[0].body);

  } catch (err) {
    if (client) {
      await client.query('ROLLBACK').catch(() => {});
    }

    console.error('post message failed:', err.code, err.message);

    return res.status(500).json({
      error: 'Server error'
    });

  } finally {
    if (client) client.release();
  }
});

//frontend to backend connection testing (Brian)
// app.get('/api/test', (req, res) => {
//   res.status(200).json({ message: 'Connection successful' });
// });

//debug testing
app.get('/api/test', (req, res) => {
  console.log("GET /api/test received");
  res.status(200).json({ message: 'Connection successful' });
});

const PORT = process.env.PORT || 3000;
// app.listen(PORT, '0.0.0.0', () => console.log(`Listening on port ${PORT}`));

//debug testing
const server = app.listen(PORT, '0.0.0.0', () =>
    console.log(`Listening on port ${PORT}`)
);
server.on('clientError', (error) => {
  console.log("HTTP client error:", error.code, error.message);
});

//frontend to backend connection testing (Brian)

app.post('/api/test-answer', (req, res) => {
  const question = req.body.question;

  if (typeof question !== 'string') {
    return res.status(400).json({ error: 'Question required' });
  }

  let response;

  switch (question) {
    case "Mock general":
      response = {
        type: "general",
        message: "This is a basic example of legal information."
      };
      break;

    case "Mock custody":
      response = {
        type: "follow_up",
        message: "Do you currently have a custody order?"
      };
      break;

    case "Mock more info":
      response = {
        type: "legal",
        message: "Here is a more detailed example of legal information.",
        sourceUrl: "https://courts.ca.gov/forms-rules/rules-court"
      };
      break;

    case "Mock suggestion":
      response = {
        type: "suggestion",
        message: "I would like to discuss our parenting schedule calmly."
      };
      break;

    default:
      response = {
        type: "general",
        message: "That's a good question. This is a mock response."
      };
  }

  return res.status(200).json(response);
});

// NOT part of frontend to backend connection testing
app.use((req, res) => res.status(404).json({ error: 'Not found' }));

//frontend to backend connection testing (Brian)
// app.listen(PORT, '127.0.0.1', () =>
//     console.log(`Listening on port ${PORT}`)
// );