# MOMO Life — Sync Backend V0.2 (Synthetic Operation-ID Sync Spike)

**Status:** V0.2 Engineering Spike (Workstream C / [ADR-003](../../docs/adr/ADR-003-backend-and-offline-sync.md))  
**Data Policy:** Synthetic-only (`demo-a`, `demo-b`). Do not run with real personal, family, medical, or financial records.

---

## Implemented Scope

- **`app/schema_postgres.sql`**: Target PostgreSQL DDL defining `owners`, `sessions` (with `revoked_at`), `records` (POC v0.1 invariants preserved), `sync_operations` (`op_id` PRIMARY KEY idempotency key), and `audit_events` (redactable for hard purge).
- **`app/store.py`**: Thread-safe SQLite reference store mirroring the PostgreSQL schema invariants cleanly with zero external database dependencies.
- **`app/main.py`**: FastAPI application exposing:
  - `GET /health`
  - `POST /api/sync/ops` (single or batch `create`, `update`, `complete`, `reschedule`, `delete` with `op_id` idempotent replay, out-of-order & stale `base_version` `409 Conflict` detection, and strict tenant isolation)
  - `GET /api/records`
  - `GET /api/records/export` (portable JSON export)
  - `DELETE /api/records/{record_id}/purge` (hard deletion beyond tombstone + audit redaction)
  - `GET /api/sessions` & `POST /api/sessions/revoke` (synthetic bearer session listing and revocation)

---

## Local Verification (Windows PowerShell)

Create an isolated virtual environment (git-ignored under `.venv/`) and run the test suite with warnings escalated to errors:

```powershell
cd experiments\sync-backend-v0.2
python -m venv .venv
.\.venv\Scripts\python.exe -m pip install -r requirements.txt
.\.venv\Scripts\python.exe -W error -m unittest discover -s tests -v
```

### Run Local Dev Server (Synthetic Demo Only)

```powershell
.\.venv\Scripts\uvicorn.exe app.main:app --host 127.0.0.1 --port 8766
```
