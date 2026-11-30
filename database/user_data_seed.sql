-- =====================================================================
-- user_data_seed.sql  (Let's Talk, expo demo)
-- FAKE DEMO DATA ONLY. Names, phone numbers (555-01xx) and websites
-- (example.org) are placeholders. Nothing here is real family data or
-- reviewed legal content.
-- Run AFTER user_data_schema.sql. Safe to re-run.
-- =====================================================================

TRUNCATE messages, chats, saved_organizations, contacts, app_users;
SELECT setval('message_id_seq', 100, false);

INSERT INTO app_users (id, display_name) VALUES
  ('user-1', 'Demo Parent A'),
  ('user-2', 'Jamie Doe');          -- the co-parent in the demo

INSERT INTO contacts (id, owner_user_id, name) VALUES
  ('contact-1', 'user-1', 'Jamie Doe');

INSERT INTO saved_organizations (id, owner_user_id, name, phone, website) VALUES
  ('org-1', 'user-1', 'DEMO - Family Resource Center',     '555-0100', 'https://example.org'),
  ('org-2', 'user-1', 'DEMO - County Self-Help Center',    '555-0101', 'https://example.org'),
  ('org-3', 'user-1', 'DEMO - Co-Parenting Class Provider', '555-0102', 'https://example.org');

INSERT INTO chats (id, owner_user_id, kind, title, created_at) VALUES
  ('chat-1',  'user-1', 'user',       'Co-parent conversation', '2026-11-22T09:55:00Z'),
  ('legal-1', 'user-1', 'legal_help', 'Visitation question',    '2026-11-22T10:04:00Z'),
  ('legal-2', 'user-1', 'legal_help', 'Custody order question', '2026-11-23T18:00:00Z');

INSERT INTO messages (id, chat_id, sender_id, body, created_at) VALUES
  -- co-parent chat
  ('msg-1', 'chat-1',  'user-1',    'Can we change the pickup time?',                                  '2026-11-22T10:00:00Z'),
  ('msg-4', 'chat-1',  'user-2',    'Sure, would 5:30 on Friday work?',                                '2026-11-22T10:02:00Z'),
  ('msg-5', 'chat-1',  'user-1',    '5:30 works. Thanks.',                                             '2026-11-22T10:03:00Z'),
  -- legal-help chat 1 (matches answer slug visitation-support-unpaid)
  ('msg-2', 'legal-1', 'user-1',    'What happens if support is unpaid?',                              '2026-11-22T10:05:00Z'),
  ('msg-6', 'legal-1', 'assistant', 'DEMO: Visitation and child support are handled separately. Follow the custody order and contact the court about unpaid support. This is general information, not legal advice.', '2026-11-22T10:05:05Z'),
  -- legal-help chat 2 (user message only)
  ('msg-7', 'legal-2', 'user-1',    'Do I need a custody order before changing the schedule?',         '2026-11-23T18:00:00Z');
