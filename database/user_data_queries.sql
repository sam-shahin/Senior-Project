-- =====================================================================
-- user_data_queries.sql  (Let's Talk)
-- The two queries the Express backend runs with pg. Each returns ONE
-- row with ONE json column, already in the shape from the
-- Communication deck, so the route can just do:
--     res.json(result.rows[0].body)
-- Timestamps come out as ISO 8601 UTC, e.g. "2026-11-22T10:00:00Z".
-- =====================================================================


-- ---------------------------------------------------------------------
-- Q1. GET /api/user-data
--   $1 = user id (hard-coded 'user-1' until auth exists)
-- Returns the slide 21 shape that BackendApi.kt parses: every section
-- is { "status": "success" | "empty", "data": [...] }. "data" is
-- always a list ([] when empty, never null). "unavailable" / "error"
-- are server-side decisions, not produced here.
-- ---------------------------------------------------------------------
WITH chat_json AS (
  SELECT c.kind,
         c.created_at,
         json_build_object(
           'id',       c.id,
           'title',    c.title,
           'messages', COALESCE((
              SELECT json_agg(json_build_object(
                       'id',        m.id,
                       'senderId',  m.sender_id,
                       'text',      m.body,
                       'createdAt', to_char(m.created_at AT TIME ZONE 'UTC',
                                            'YYYY-MM-DD"T"HH24:MI:SS"Z"'))
                     ORDER BY m.created_at, m.id)
              FROM messages m
              WHERE m.chat_id = c.id), '[]'::json)
         ) AS obj
  FROM chats c
  WHERE c.owner_user_id = $1
),
sections AS (
  SELECT
    COALESCE((SELECT json_agg(json_build_object('id', id, 'name', name) ORDER BY id)
              FROM contacts WHERE owner_user_id = $1), '[]'::json) AS contacts,
    COALESCE((SELECT json_agg(json_build_object('id', id, 'name', name,
                                                'phone', phone, 'website', website) ORDER BY id)
              FROM saved_organizations WHERE owner_user_id = $1), '[]'::json) AS orgs,
    COALESCE((SELECT json_agg(obj ORDER BY created_at)
              FROM chat_json WHERE kind = 'user'), '[]'::json) AS user_chats,
    COALESCE((SELECT json_agg(obj ORDER BY created_at)
              FROM chat_json WHERE kind = 'legal_help'), '[]'::json) AS legal_chats
)
SELECT json_build_object(
  'contacts', json_build_object(
     'status', CASE WHEN json_array_length(contacts) > 0 THEN 'success' ELSE 'empty' END,
     'data', contacts),
  'savedOrganizations', json_build_object(
     'status', CASE WHEN json_array_length(orgs) > 0 THEN 'success' ELSE 'empty' END,
     'data', orgs),
  'userChats', json_build_object(
     'status', CASE WHEN json_array_length(user_chats) > 0 THEN 'success' ELSE 'empty' END,
     'data', user_chats),
  'legalHelpChats', json_build_object(
     'status', CASE WHEN json_array_length(legal_chats) > 0 THEN 'success' ELSE 'empty' END,
     'data', legal_chats)
) AS body
FROM sections;


-- ---------------------------------------------------------------------
-- Q2. POST /api/chats/:id/messages
--   $1 = chat id from the URL, $2 = sender (user) id, $3 = text
-- Inserts only if the chat exists AND belongs to that user.
--   1 row  -> 201 (BackendApi.kt requires 201), return rows[0].body   (shape from slide 19)
--   0 rows -> 404 { "error": "Chat not found" }
-- Empty or >2000-char text is rejected by the table CHECK (pg error
-- 23514) -> the server should validate first and return 400.
-- ---------------------------------------------------------------------
INSERT INTO messages (chat_id, sender_id, body)
SELECT c.id, $2, $3
FROM chats c
WHERE c.id = $1 AND c.owner_user_id = $2
RETURNING json_build_object(
  'id',        id,
  'chatId',    chat_id,
  'senderId',  sender_id,
  'text',      body,
  'createdAt', to_char(created_at AT TIME ZONE 'UTC', 'YYYY-MM-DD"T"HH24:MI:SS"Z"')
) AS body;
