# Engineering architecture & API contract v0.1

## Purpose
De-risk the P0 capture, review, structured memory and task lifecycle before real AI integration. PRD mapping: P0-02 (text subset), P0-03 (basic search/edit/soft delete), P0-04 (state changes and due query), P0-05 (minimal record view), P0-06 (logical owner filter only). P0-01 real accounts, P0-07 impact instrumentation and all P1+ features are not delivered.

## Runtime
Browser UI (plain HTML/CSS/JS) → loopback HTTP JSON service → Python domain logic → SQLite. All processing stays on local machine. No third-party AI provider, network research, cloud database, device integrations or external credentials. Deterministic keyword parser recognizes a small English/Telugu vocabulary, INR amounts and explicit offset-aware ISO date/time; it can misinterpret context and never confirms autonomously. A draft retains source text separately from confirmed fields. Currency is integer paise. UTC timestamp storage avoids local offset comparison errors; production needs user timezone and recurrence semantics.

## Data model
| Table | Role |
|---|---|
| users | Two seeded fictional owners |
| drafts | Source, proposed fields, pending/rejected/confirmed status, record link |
| records | Confirmed type/title/due/amount, ownership, lifecycle/version |
| audit | Owner-scoped action metadata (no API access in this demo) |

Source-of-truth schema: `app/schema.sql`. Confirmation is transactional, a unique draft link prevents repeat confirmation creating duplicate records, and optimistic versions prevent stale writes. Tombstones are retained; no actual erasure, sync or encryption is implemented. A production outbox and conflict resolution are a separate spike.

## HTTP endpoints
All API endpoints except health require `Authorization: Bearer demo-a-token` or `demo-b-token` (public demo selectors, NOT authentication suitable for real use). JSON body required where indicated. Server binds to 127.0.0.1 only. Host and Origin checked, no CORS. Error JSON: `{ "error": "message" }`.

| Method / path | Body / behaviour | Success |
|---|---|---|
| GET /api/health | demo status | 200 |
| POST /api/capture | `{ "source": "sample text" }`, max 4000 chars | 201 draft |
| POST /api/drafts/{id}/confirm | kind, title, due_at, amount_paise | 200 record |
| POST /api/drafts/{id}/reject | no body | 200 rejected |
| GET /api/records?q=rice | optional title search | 200 array |
| GET /api/due | active records with due time <= now | 200 array |
| GET /api/records/{id} | owner-scoped lookup | 200 record |
| PATCH /api/records/{id} | version, action; action-specific fields | 200 record/tombstone |

Types: kind = memory/task/renewal/loan. Title max 160 characters. due_at = null or ISO 8601 with explicit timezone offset; required for task/renewal, prohibited for memory. Loan requires integer nonnegative amount_paise, but due date optional. Other kinds permit optional amount. Owner derived from demo token, not caller body. PATCH actions: edit (title, due_at, amount_paise optional), complete, cancel, reschedule (due_at required), delete. Complete/cancel/reschedule require active non-memory record. DELETE is logical hiding through PATCH, not permanent removal. Errors: 400 invalid fields, 401 token missing/invalid, 403 invalid origin/host, 404 absent/deleted/other owner's resource, 409 stale version or invalid transition, 413 body size, 415 content type, 500 unexpected demo failure. Confirmation retry returns previously saved record even if supplied fields differ; production must define idempotency key and payload-conflict semantics.

## Example payload
```json
{"kind":"renewal","title":"Bike insurance renewal","due_at":"2027-01-10T10:00:00+05:30","amount_paise":null}
```

## Required before real users
Threat model; verified auth and secure recovery; per-object authorisation; key management/encrypted storage; deletion/export/retention; rate limits, abuse controls and monitoring; device notification/Doze/reboot tests; explicit share and voice capture; AI schema validation, language accuracy, uncertainty and costs; robust offline sync; consent; independent review. Family P1 requires separately designed private tenancy and reviewed chat protocol; no cross-family social features. Customer discovery and trademark/legal clearance remain pending. No public deployment without approval.
