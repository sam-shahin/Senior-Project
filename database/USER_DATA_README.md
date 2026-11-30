# User data for the expo (demo only)

Backs two MVP routes from the Communication deck (slides 17–21) and
`androidStudio_frontend/.../api/BackendApi.kt`.
`GET /api/answers/:slug` uses the existing answers tables (see note on `seed.sql` below).

| Route | Query | DB role |
|---|---|---|
| `GET /api/user-data` | Q1 in `user_data_queries.sql`, `$1` = user id | `app_readonly` |
| `POST /api/chats/:id/messages` | Q2 in `user_data_queries.sql`, `$1` = chat id, `$2` = user id, `$3` = text | `app_chat_writer` (new) |

**Run order (Supabase SQL editor):** `user_data_schema.sql` → `user_data_seed.sql` → `user_data_roles.sql`.
All three are safe to re-run. Re-running the schema file wipes these five tables and their policies, so re-run seed and roles after it.

## For the backend
- Each query returns one row with one `body` column, already in the shape `BackendApi.kt` parses: `res.json(result.rows[0].body)`.
- Q1 already includes the slide 21 wrapper: each section is `{ "status": "success" | "empty", "data": [...] }`. `data` is always a list, never null. `unavailable` / `error` are up to the server.
- Q2: return **201** on success (`sendUserMessage` throws on anything else). 0 rows means the chat doesn't exist or isn't that user's → 404.
- Validate text (1–2000 chars) before querying → 400. If it slips through, Postgres raises error `23514`.
- Until auth exists, pass `'user-1'` as the user id.
- Register the new routes **before** the catch-all 404 handler in `server.js`, and make sure `express.json()` runs before the POST route.
- Timestamps are UTC ISO 8601: `2026-11-22T10:00:00Z`.
- Assistant replies in legal-help chats use `senderId: "assistant"`.

## Not done / limits
- Demo data only: fake names, 555-01xx phones, example.org sites. No real family data, ever.
- No real per-user security yet. Policies allow any row because there's one fake user. Real accounts need their own auth + RLS design.
- `app_chat_writer` is created without a password. Set one in the SQL editor (`ALTER ROLE app_chat_writer WITH PASSWORD '...'`) and hand the connection string over privately. Never commit it.
- Nothing generates assistant replies. POST only saves the user's message.
- Seed data has no null phone/website on purpose: `BackendApi.kt` reads them with `optString`, which turns JSON `null` into the text `"null"` on Android. Fix on the Android side: `if (it.isNull("phone")) null else it.getString("phone")`.
