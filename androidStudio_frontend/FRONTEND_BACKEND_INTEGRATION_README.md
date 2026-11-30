# Let's Talk — Expo MVP Status and Backend Integration

**Project:** Let's Talk (Android co-parenting and legal-information app)  
**Purpose of this document:** Handoff for teammates connecting the existing Android frontend to the Express backend and Supabase database.  
**Status:** Frontend demo flow is largely working; real backend integration is **not yet verified end-to-end**.  
**Context:** November 2026 MVP preparation.

## 1. Current MVP scope

The expo MVP is intended to demonstrate the main app screens and workflows, with a working frontend-only demo mode and a second mode for basic real-server functionality.

- **Frontend Debug (`FRONTEND_DEBUG`):** Uses `DemoBackend` and seeded, in-memory example contacts, organizations, user conversations, and Legal Help histories. User messages receive a mock reply; Legal Help answers are simulated. Data changes persist only for that app session.
- **Full Function (`FULL_FUNCTION`):** Uses `RealBackend` and makes HTTP requests to the Express server. It is expected to display the data returned by the server, including empty datasets. It is **not** expected to start empty unconditionally.
- Sign-up/sign-in are demo pass-through screens; PIN is a frontend prototype, not real account security.
- Contacts and saved organizations are currently intended to be **read-only** in the expo MVP. Adding, modifying, and removing them is deferred.
- User chats, Legal Help, conversation histories, recent activity, and basic appearance settings are the focus. Message translation is out of scope.
- Minor UI and error-handling polish may remain unfinished unless it blocks the expo demonstration.

## 2. Relevant files / responsibilities

| File or location | Responsibility |
| --- | --- |
| `api/BackendApi.kt` | Shared Kotlin data models, JSON parsing, the `BackendInterface`, real HTTP calls, and backend-mode selection. **Use the latest file in the frontend branch.** |
| `api/DemoBackend.kt` | Frontend-only seeded demo data and mock chat responses. No database connection. |
| `MainActivity.kt`, `ui/LetsTalkApp.kt` | App startup, mode selection, data loading, navigation, and refresh callbacks. |
| `ui/UserChatScreen.kt`, `ui/LegalHelpChatScreen.kt` | Send/receive interactions and conversation display. |
| `server.js` | Express HTTP routes and PostgreSQL connections. |
| `database/user_data_queries.sql` | SQL supplied by the database teammate for the GET and POST routes. |
| `database/USER_DATA_README.md` | Database teammate's schema, seed, roles, and usage instructions. |

**Important:** Some earlier copies of `BackendApi.kt` used an older interface. The latest provided frontend archive defines `askLegalQuestion(question: String, chatId: String?): LegalChatResult`, where `LegalChatResult` contains `chatId` and `answer`. Do not implement against an older copy without checking the actual branch.

## 3. Current integration status

| Component | Known status | Next action |
| --- | --- | --- |
| `GET /api/answers/:slug` | Present in the supplied `server.js`; reads `answers` and source tables. | Verify restored answer seed data and slug compatibility. |
| `GET /api/user-data` | **Not present** in the supplied `server.js`. The database teammate reports the SQL query tested successfully in Supabase. | Register the Express route and run the query. |
| `POST /api/chats/:id/messages` | **Not present** in the supplied `server.js`. The database teammate reports SQL/data support prepared. | Register the Express route, validate input, and return the saved message. |
| Demo SQL tables and records | Reported created in Supabase; not independently rechecked here. | Verify PR/branch and Supabase environment. |
| Legal Help real conversation persistence | Not supported by the existing three-route contract. | Discuss separate endpoint/persistence design after MVP unless explicitly required for expo. |
| Full end-to-end Android ↔ Express ↔ Supabase test | Not confirmed. | Test after server routes and DB credentials are configured. |

The database teammate referenced two PRs/branches: **`database/user-data-demo`** (new tables, seed, roles, queries) and **`database/restore-seed`** (restore six expo legal answers). Verify both are available/merged in the branch used for the demo. Only seeing the restored `seed.sql` does **not** prove the user-data SQL files were merged.

## 4. API contract expected by Android

### A. `GET /api/user-data`

Android expects **HTTP 200** with four top-level sections, each wrapped in `{ "status": ..., "data": [...] }`:

```json
{
  "contacts": {
    "status": "success",
    "data": [{ "id": "user-2", "name": "Jamie Doe" }]
  },
  "savedOrganizations": {
    "status": "success",
    "data": [{
      "id": "org-1",
      "name": "Family Resource Center",
      "type": "Family support and legal resources",
      "address": "123 Example Street, Bakersfield, CA 93301",
      "phone": "555-0100",
      "hours": "Monday-Friday, 9:00 AM-5:00 PM",
      "website": "https://example.org",
      "services": ["Family support", "Legal resources"]
    }]
  },
  "userChats": {
    "status": "success",
    "data": [{
      "id": "chat-1",
      "title": "Co-parent conversation",
      "messages": [{
        "id": "msg-1",
        "senderId": "user-1",
        "text": "Can we change the pickup time?",
        "createdAt": "2026-11-22T10:00:00Z"
      }]
    }]
  },
  "legalHelpChats": {
    "status": "empty",
    "data": []
  }
}
```

This is an **illustrative shape**, not the exact seeded database output.

- Supported section statuses in Android parsing: `success`, `empty`, `unavailable`, `error`.
- For `success` and `empty`, each section **must include an array** named `data` (`[]` is valid). The SQL author says its query already uses these wrappers.
- `unavailable`/`error` are recognized by Android's parser, but their server-side response behavior is not yet agreed; the database teammate leaves those to Express.
- Organization fields `type`, `address`, `phone`, `hours`, `website`, and `services` are expected by the current parser. Avoid removing fields without coordinating a frontend change.
- Each chat must have an `id`, `title`, and `messages` array; each message needs `id`, `senderId`, `text`, `createdAt`.
- Timestamps use UTC ISO 8601 strings.
- Until real authentication is implemented, the database teammate instructs Express to query using demo user ID **`user-1`**.

### B. `POST /api/chats/:id/messages`

Android sends:

```http
POST /api/chats/chat-1/messages
Content-Type: application/json
```

```json
{ "text": "Can we change the pickup time?" }
```

Android currently requires **HTTP 201** and a **single saved message object** as the response:

```json
{
  "id": "msg-new",
  "senderId": "user-1",
  "text": "Can we change the pickup time?",
  "createdAt": "2026-11-22T10:10:00Z"
}
```

Backend teammate's requirements:

- Validate `text` length **1–2000 characters** before querying; return **400** on invalid input.
- Execute Q2 from `database/user_data_queries.sql` with `$1` = chat ID, `$2` = current demo user ID (`user-1`), `$3` = message text.
- Return **404** if the query returns zero rows (chat missing or does not belong to the user).
- Return **201** with `result.rows[0].body` when successful.
- SQL constraint failure `23514` is a last-resort safeguard, **not** a substitute for request validation.
- This route saves **only the user's message**. It does not generate an automatic co-parent reply; automatic replies are only part of `DemoBackend`.

### C. `GET /api/answers/:slug`

This route already exists in the supplied `server.js` and returns an answer with snake_case API fields such as `short_answer`, `last_verified`, `reviewed_by`, and a `sources` array. The Android code parses this particular endpoint separately from the user-data JSON.

**Integration mismatch to resolve:** In the most recent frontend archive, `getTopicSlug()` maps exact user inputs (`school`, `visitation`, `holiday`, `relocation`, `communication`, `pickup`) directly to those **short slugs**. Earlier seed data/Android code used longer slugs such as `school-decision-legal-custody`, `visitation-support-unpaid`, and `holiday-schedule-change`. Check which values are actually in `answers.slug`; either align the seed records or update the frontend mapping. Do not assume that restoring the old `seed.sql` resolves this mismatch.

Unrecognized free-text questions currently return a **local fallback answer** from `RealBackend`; they are not sent to a question-processing API. In the latest frontend implementation, `RealBackend.askLegalQuestion()` also does **not** create a new legal-chat record or save questions/answers to the backend. Full real legal-chat persistence requires an API design beyond these three routes.

## 5. Express server work needed

The supplied `server.js` has an existing PostgreSQL `Pool` using `process.env.DATABASE_URL`, a working-shape `GET /api/answers/:slug`, test routes, and a catch-all 404. It does **not** yet register the new user-data or chat-message routes.

1. Obtain/merge `database/user-data-demo` and read `database/USER_DATA_README.md` plus `database/user_data_queries.sql`.
2. Confirm Supabase contains the expected schema, demo seed data, and roles. Follow the database teammate's prescribed order when applying SQL: `user_data_schema.sql` → `user_data_seed.sql` → `user_data_roles.sql`. **Warning:** Re-running the schema file deletes/recreates the five demo tables and policies; do not run casually on data you need to preserve.
3. Configure database credentials **privately**. The database teammate says `app_chat_writer` needs its password assigned and securely shared. Never commit secrets or real family data. Verify which role/connection performs each query (`app_readonly` for GET, `app_chat_writer` for POST) rather than assuming the single existing `Pool` has permissions for both.
4. Implement `GET /api/user-data` using Q1 with parameter `user-1`; return HTTP 200 and `result.rows[0].body`.
5. Implement `POST /api/chats/:id/messages` using Q2, with the specified request validation, 201/400/404 outcomes, and the saved-message JSON object.
6. Register both routes **before the final catch-all 404**. Make sure `express.json()` is registered before the POST route. The current server already has `express.json()` in its later section; route placement matters.
7. Maintain sanitized error responses (e.g., 500 for database failure); do not expose SQL, credentials, or internal database errors to Android users.
8. Confirm `database/restore-seed` is merged and that the six expected answer records exist; reconcile long vs short slugs.
9. Test both routes over HTTP **before** Android integration.

The database teammate reports each SQL query returns one row with a `body` column. The intended Express happy-path return pattern is:

```js
return res.status(200).json(result.rows[0].body); // GET
// or:
return res.status(201).json(result.rows[0].body); // POST
```

These are **illustrative response statements**, not complete route implementations. The actual route must run the correct SQL with parameters, validate inputs, handle zero-row results, and catch errors.

## 6. How to test end-to-end

Suggested checks:

- [ ] Start Express with the correct Supabase database connection and verify `GET /api/test` responds.
- [ ] `GET /api/user-data` returns HTTP 200 with all four wrapped sections and parseable JSON.
- [ ] An empty section returns `{"status":"empty","data":[]}` rather than a bare array or missing field.
- [ ] `POST /api/chats/<existing-id>/messages` returns HTTP 201 and a single message with all four expected fields.
- [ ] The posted message appears in the next `GET /api/user-data` response.
- [ ] Invalid/blank/oversized message text returns HTTP 400; an unknown or unauthorized chat returns 404.
- [ ] `GET /api/answers/<actual-database-slug>` succeeds and includes the expected sources and answer fields.
- [ ] Start Android in **Full Function**, load data, enter an existing user chat, send a message, and confirm it survives a reload from the server.
- [ ] Try an empty-data scenario and a stopped-server scenario to confirm Android shows reasonable empty/error states.
- [ ] Test Legal Help with a recognized slug, while acknowledging that **real Legal Help chat history is not yet saved**.

**Emulator networking:** The Android HTTP URLs currently use `http://10.0.2.2:3000`, the standard Android emulator alias for a server running on the developer computer. If the app is run on a physical phone or the server runs on another machine, this address must change. Ensure the Android build/network configuration permits the development HTTP connection; use HTTPS and proper security for real deployment.

## 7. Known MVP limits / deferred work

- No production sign-in, account security, or per-user database access controls; `user-1` is a temporary expo identity.
- No adding, editing, or deleting contacts/organizations in the MVP.
- No user-chat translation.
- Demo mode data is stored in memory; it does not persist across app restarts.
- Real user-chat POST saves a user message only, not an automated response.
- Real Legal Help currently retrieves predefined answers and does not support server-managed conversation persistence or unrestricted free-text legal questions.
- Settings beyond basic color selection may be placeholders; persistent theme preferences are not required for expo.
- Minor timestamp formatting, navigation cleanup, and robustness issues may be postponed if they don't block the demonstration.

## 8. Ownership / next coordination point

**Database teammate:** Confirm `database/user-data-demo` and `database/restore-seed` availability, deployed SQL objects, role permissions, seeded IDs, and legal-answer slugs.

**Express/backend teammate:** Implement/verify the two missing HTTP routes, configure secure database connections, and test request/response/status contracts.

**Android/frontend teammate:** Retest Full Function mode after the routes are live, verify that the JSON is parsed correctly, and resolve only concrete mismatches that appear. The core parsing contract should not need redesign if Q1/Q2 match the format described above.

**Before changing APIs:** Coordinate changes against the *current* `api/BackendApi.kt`; the data and Legal Help interfaces changed during MVP preparation. Keep the three existing route names stable for expo unless the team agrees on a coordinated change.
