-- =====================================================================
-- user_data_roles.sql  (Let's Talk)
-- Who the Express server can read / write as, for the new tables.
-- Run AFTER user_data_schema.sql, in the Supabase SQL editor.
-- Re-run it any time you re-run user_data_schema.sql (dropping the
-- tables also drops their policies). Safe to re-run.
--
-- app_readonly stays read-only (verify-role.js expects writes to fail),
-- so it only gets SELECT here. The POST route needs INSERT on messages,
-- which goes to a separate role, app_chat_writer.
--
-- GROUP DECISION NEEDED before running PART B: a second role means the
-- backend owner needs a second connection string. If the group keeps
-- POST mocked for the expo, delete PART B before running.
-- =====================================================================

-- PART A: read access for the existing server role -------------------
GRANT SELECT ON app_users, contacts, saved_organizations, chats, messages
  TO app_readonly;

DROP POLICY IF EXISTS readonly_select ON app_users;
DROP POLICY IF EXISTS readonly_select ON contacts;
DROP POLICY IF EXISTS readonly_select ON saved_organizations;
DROP POLICY IF EXISTS readonly_select ON chats;
DROP POLICY IF EXISTS readonly_select ON messages;
CREATE POLICY readonly_select ON app_users           FOR SELECT TO app_readonly USING (true);
CREATE POLICY readonly_select ON contacts            FOR SELECT TO app_readonly USING (true);
CREATE POLICY readonly_select ON saved_organizations FOR SELECT TO app_readonly USING (true);
CREATE POLICY readonly_select ON chats               FOR SELECT TO app_readonly USING (true);
CREATE POLICY readonly_select ON messages            FOR SELECT TO app_readonly USING (true);

-- PART B: write role for POST /api/chats/:id/messages ----------------
-- The role is created WITHOUT a password. Set one afterwards, in the
-- SQL editor only, and never commit it:
--     ALTER ROLE app_chat_writer WITH PASSWORD '<generated password>';
DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'app_chat_writer') THEN
    CREATE ROLE app_chat_writer LOGIN;
  END IF;
END $$;

GRANT USAGE ON SCHEMA public TO app_chat_writer;
GRANT SELECT ON chats, messages TO app_chat_writer;   -- ownership check + RETURNING
GRANT INSERT ON messages TO app_chat_writer;          -- INSERT only: no UPDATE / DELETE
GRANT USAGE ON SEQUENCE message_id_seq TO app_chat_writer;

DROP POLICY IF EXISTS writer_select ON chats;
DROP POLICY IF EXISTS writer_select ON messages;
DROP POLICY IF EXISTS writer_insert ON messages;
CREATE POLICY writer_select ON chats    FOR SELECT TO app_chat_writer USING (true);
CREATE POLICY writer_select ON messages FOR SELECT TO app_chat_writer USING (true);
CREATE POLICY writer_insert ON messages FOR INSERT TO app_chat_writer WITH CHECK (true);

-- NOTE: "USING (true)" = any row, because the demo has one fake user.
-- Real per-user rules (only your own chats) come with the auth design.
