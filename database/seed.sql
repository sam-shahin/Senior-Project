-- seed.sql — DEMO DATA ONLY. Nothing here is advisor-reviewed or legal advice.
-- Every answer: last_verified = NULL, reviewed_by = 'DEMO DATA - not reviewed'.
-- Every source: title starts with 'DEMO - ', URL is the generic legislature home page.
-- Statute numbers are placeholders for the demo and MUST be checked by an advisor before real use.
--
-- Wrapped in one transaction: if any insert fails (e.g. a duplicate slug on a
-- second run), nothing is inserted.

BEGIN;

-- 1. Visitation and unpaid support (original demo answer)
WITH new_answer AS (
  INSERT INTO answers (slug, topic, question, short_answer, explanation, last_verified, reviewed_by)
  VALUES (
    'visitation-support-unpaid',
    'visitation',
    'Do I have to let my children see their father if he isn''t paying child support?',
    'Follow the custody order even if support is unpaid.',
    'Visitation and child support are handled separately. Support is enforced through the court.',
    NULL,
    'DEMO DATA - not reviewed'
  )
  RETURNING id
),
new_sources AS (
  INSERT INTO sources (title, url)
  VALUES
    ('DEMO - California Family Code § 3020', 'https://leginfo.legislature.ca.gov/'),
    ('DEMO - California Family Code § 3556', 'https://leginfo.legislature.ca.gov/')
  RETURNING id
)
INSERT INTO answer_sources (answer_id, source_id)
SELECT new_answer.id, new_sources.id
FROM new_answer CROSS JOIN new_sources;

-- 2. Holiday schedule change
WITH new_answer AS (
  INSERT INTO answers (slug, topic, question, short_answer, explanation, last_verified, reviewed_by)
  VALUES (
    'holiday-schedule-change',
    'holidays',
    'Can we switch who has the kids for a holiday if we both agree?',
    'Your custody order controls. Put any agreed change in writing.',
    'Parents can often agree to small changes, but the court order is what can be enforced. A written agreement helps avoid confusion. For a lasting change, ask the court''s self-help center how to update the order.',
    NULL,
    'DEMO DATA - not reviewed'
  )
  RETURNING id
),
new_sources AS (
  INSERT INTO sources (title, url)
  VALUES
    ('DEMO - California Family Code § 3022', 'https://leginfo.legislature.ca.gov/')
  RETURNING id
)
INSERT INTO answer_sources (answer_id, source_id)
SELECT new_answer.id, new_sources.id
FROM new_answer CROSS JOIN new_sources;

-- 3. Relocation / move-away
WITH new_answer AS (
  INSERT INTO answers (slug, topic, question, short_answer, explanation, last_verified, reviewed_by)
  VALUES (
    'relocation-move-away',
    'relocation',
    'Can I move to another city with my children?',
    'A move can affect custody. Check your order before planning one.',
    'Some custody orders require notice to the other parent before a child''s residence changes. A move may lead the court to review custody. Ask the court''s self-help center what applies to your order.',
    NULL,
    'DEMO DATA - not reviewed'
  )
  RETURNING id
),
new_sources AS (
  INSERT INTO sources (title, url)
  VALUES
    ('DEMO - California Family Code § 7501', 'https://leginfo.legislature.ca.gov/'),
    ('DEMO - California Family Code § 3024', 'https://leginfo.legislature.ca.gov/')
  RETURNING id
)
INSERT INTO answer_sources (answer_id, source_id)
SELECT new_answer.id, new_sources.id
FROM new_answer CROSS JOIN new_sources;

-- 4. School decisions
WITH new_answer AS (
  INSERT INTO answers (slug, topic, question, short_answer, explanation, last_verified, reviewed_by)
  VALUES (
    'school-decision-legal-custody',
    'education',
    'Who decides which school our child goes to?',
    'It depends on who has legal custody in your order.',
    'Legal custody covers decisions about a child''s education and health. With joint legal custody, parents usually share these decisions. Check which type of legal custody your order gives.',
    NULL,
    'DEMO DATA - not reviewed'
  )
  RETURNING id
),
new_sources AS (
  INSERT INTO sources (title, url)
  VALUES
    ('DEMO - California Family Code § 3003', 'https://leginfo.legislature.ca.gov/'),
    ('DEMO - California Family Code § 3006', 'https://leginfo.legislature.ca.gov/')
  RETURNING id
)
INSERT INTO answer_sources (answer_id, source_id)
SELECT new_answer.id, new_sources.id
FROM new_answer CROSS JOIN new_sources;

-- 5. Co-parent communication
WITH new_answer AS (
  INSERT INTO answers (slug, topic, question, short_answer, explanation, last_verified, reviewed_by)
  VALUES (
    'coparent-communication-rules',
    'communication',
    'Does my order say how we have to communicate with each other?',
    'Some orders set communication rules. Follow yours if it does.',
    'An order may say how and when parents should contact each other. Keeping messages calm and focused on the children helps either way. If your order is unclear, ask the court''s self-help center.',
    NULL,
    'DEMO DATA - not reviewed'
  )
  RETURNING id
),
new_sources AS (
  INSERT INTO sources (title, url)
  VALUES
    ('DEMO - California Family Code § 3020', 'https://leginfo.legislature.ca.gov/')
  RETURNING id
)
INSERT INTO answer_sources (answer_id, source_id)
SELECT new_answer.id, new_sources.id
FROM new_answer CROSS JOIN new_sources;

-- 6. Late or missed pickup
WITH new_answer AS (
  INSERT INTO answers (slug, topic, question, short_answer, explanation, last_verified, reviewed_by)
  VALUES (
    'exchange-pickup-late',
    'exchanges',
    'What should I do if the other parent is late for a pickup?',
    'Follow your order and keep a calm, factual record.',
    'Don''t change the schedule on your own. Note the date and time, and keep messages short and respectful. If it keeps happening, ask the court''s self-help center about your options.',
    NULL,
    'DEMO DATA - not reviewed'
  )
  RETURNING id
),
new_sources AS (
  INSERT INTO sources (title, url)
  VALUES
    ('DEMO - California Family Code § 3100', 'https://leginfo.legislature.ca.gov/')
  RETURNING id
)
INSERT INTO answer_sources (answer_id, source_id)
SELECT new_answer.id, new_sources.id
FROM new_answer CROSS JOIN new_sources;

COMMIT;