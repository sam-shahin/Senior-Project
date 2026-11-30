-- =====================================================================
-- user_data_schema.sql  (Let's Talk, expo demo / MVP)
-- Tables behind:
--   GET  /api/user-data             -> contacts, savedOrganizations,
--                                      userChats, legalHelpChats
--   POST /api/chats/:id/messages    -> insert one message, return it
--
-- DEMO ONLY: no real people, no real family data. This is NOT the
-- final secure design for user accounts and co-parent messages
-- (that still needs its own auth + per-user RLS design).
--
-- IDs are text ("contact-1", "chat-1", "msg-3") to match the JSON
-- format in Brian's Communication deck (slides 18-19).
-- Run AFTER schema.sql. Safe to re-run (drops only these tables).
-- =====================================================================

DROP TABLE IF EXISTS messages CASCADE;
DROP TABLE IF EXISTS chats CASCADE;
DROP TABLE IF EXISTS saved_organizations CASCADE;
DROP TABLE IF EXISTS contacts CASCADE;
DROP TABLE IF EXISTS app_users CASCADE;
DROP SEQUENCE IF EXISTS message_id_seq;

-- Demo users. Until auth exists, the backend acts as "user-1".
CREATE TABLE app_users (
  id            text PRIMARY KEY,
  display_name  text NOT NULL
);

-- People the user can chat with (e.g. the co-parent).
CREATE TABLE contacts (
  id             text PRIMARY KEY,
  owner_user_id  text NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
  name           text NOT NULL
);

-- Organizations the user saved. phone / website may be NULL.
CREATE TABLE saved_organizations (
  id             text PRIMARY KEY,
  owner_user_id  text NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
  name           text NOT NULL,
  phone          text,
  website        text
);

-- One table for both chat lists; "kind" decides which list it lands in.
--   'user'       -> userChats       (co-parent conversations)
--   'legal_help' -> legalHelpChats  (legal Q&A conversations)
CREATE TABLE chats (
  id             text PRIMARY KEY,
  owner_user_id  text NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
  kind           text NOT NULL CHECK (kind IN ('user', 'legal_help')),
  title          text NOT NULL,
  created_at     timestamptz NOT NULL DEFAULT now()
);

-- New message ids continue as msg-<n>. Seed rows use msg-1..msg-99,
-- so the sequence starts at 100 to avoid collisions.
CREATE SEQUENCE message_id_seq START 100;

-- sender_id is plain text (no foreign key) so an assistant reply can use
-- senderId "assistant" in legal-help chats without being a real user.
CREATE TABLE messages (
  id          text PRIMARY KEY DEFAULT ('msg-' || nextval('message_id_seq')),
  chat_id     text NOT NULL REFERENCES chats(id) ON DELETE CASCADE,
  sender_id   text NOT NULL,
  body        text NOT NULL CHECK (length(body) BETWEEN 1 AND 2000),
  created_at  timestamptz NOT NULL DEFAULT now()
);

CREATE INDEX messages_chat_created_idx ON messages (chat_id, created_at);
CREATE INDEX chats_owner_idx           ON chats (owner_user_id, kind);

-- RLS on, no policies here = anon / authenticated (Supabase API) get
-- nothing. Server-role access is granted in user_data_roles.sql.
ALTER TABLE app_users           ENABLE ROW LEVEL SECURITY;
ALTER TABLE contacts            ENABLE ROW LEVEL SECURITY;
ALTER TABLE saved_organizations ENABLE ROW LEVEL SECURITY;
ALTER TABLE chats               ENABLE ROW LEVEL SECURITY;
ALTER TABLE messages            ENABLE ROW LEVEL SECURITY;
