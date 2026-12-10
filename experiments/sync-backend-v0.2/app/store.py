"""Synthetic-only SQLite reference store for MOMO Life V0.2 operation-ID sync.

Mirrors the PostgreSQL schema invariants in ``schema_postgres.sql`` using Python's
built-in ``sqlite3`` module so core sync semantics can run deterministically with
zero external database dependencies.
"""

from __future__ import annotations

from contextlib import contextmanager
from datetime import datetime, timezone
import hashlib
import json
from pathlib import Path
import sqlite3
from typing import Any

KINDS = frozenset({"memory", "task", "renewal", "loan"})
OPERATIONS = frozenset({"create", "update", "complete", "reschedule", "delete"})
MAX_PAISE = 10**12

SQLITE_SCHEMA = """
PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS owners (
    id TEXT PRIMARY KEY,
    display_name TEXT NOT NULL,
    created_at TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS sessions (
    id TEXT PRIMARY KEY,
    owner_id TEXT NOT NULL REFERENCES owners(id) ON DELETE CASCADE,
    token_hash TEXT NOT NULL UNIQUE,
    device_id TEXT NOT NULL DEFAULT 'synthetic-device',
    created_at TEXT NOT NULL,
    revoked_at TEXT
);

CREATE INDEX IF NOT EXISTS idx_sessions_owner_active
    ON sessions (owner_id, revoked_at);

CREATE TABLE IF NOT EXISTS records (
    id TEXT PRIMARY KEY,
    owner_id TEXT NOT NULL REFERENCES owners(id) ON DELETE CASCADE,
    draft_id TEXT UNIQUE,
    kind TEXT NOT NULL CHECK (kind IN ('memory', 'task', 'renewal', 'loan')),
    title TEXT NOT NULL,
    due_at TEXT,
    amount_paise INTEGER CHECK (amount_paise IS NULL OR (amount_paise >= 0 AND amount_paise <= 1000000000000)),
    status TEXT NOT NULL CHECK (status IN ('active', 'completed', 'cancelled', 'deleted')),
    version INTEGER NOT NULL DEFAULT 1 CHECK (version >= 1),
    created_at TEXT NOT NULL,
    updated_at TEXT NOT NULL,
    CHECK (kind != 'memory' OR due_at IS NULL),
    CHECK (kind != 'loan' OR amount_paise IS NOT NULL)
);

CREATE INDEX IF NOT EXISTS idx_records_owner_status_due
    ON records (owner_id, status, due_at);

CREATE TABLE IF NOT EXISTS sync_operations (
    op_id TEXT PRIMARY KEY,
    owner_id TEXT NOT NULL REFERENCES owners(id) ON DELETE CASCADE,
    record_id TEXT NOT NULL,
    operation TEXT NOT NULL CHECK (operation IN ('create', 'update', 'complete', 'reschedule', 'delete')),
    base_version INTEGER NOT NULL DEFAULT 0 CHECK (base_version >= 0),
    applied_version INTEGER,
    status TEXT NOT NULL CHECK (status IN ('applied', 'conflict')),
    response_json TEXT NOT NULL,
    client_ts TEXT,
    processed_at TEXT NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_sync_ops_owner_record
    ON sync_operations (owner_id, record_id, processed_at);

CREATE TABLE IF NOT EXISTS audit_events (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    owner_id TEXT NOT NULL REFERENCES owners(id) ON DELETE CASCADE,
    record_id TEXT,
    op_id TEXT,
    action TEXT NOT NULL,
    detail_redacted TEXT NOT NULL DEFAULT '',
    redacted_at TEXT,
    created_at TEXT NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_audit_events_owner_created
    ON audit_events (owner_id, created_at DESC);
"""

DEMO_SESSIONS = (
    ("sess-demo-a", "demo-a", "demo-a-token", "synthetic-pixel-a"),
    ("sess-demo-b", "demo-b", "demo-b-token", "synthetic-pixel-b"),
)


class StoreProblem(Exception):
    """Domain or HTTP-mapped error raised by SyncStore."""

    def __init__(self, status: int, message: str, *, payload: dict[str, Any] | None = None) -> None:
        super().__init__(message)
        self.status = status
        self.message = message
        self.payload = payload or {"detail": message}


def utc_now_iso() -> str:
    """Return current UTC timestamp in ISO-8601 seconds format."""
    return datetime.now(timezone.utc).isoformat(timespec="seconds")


def hash_token(raw_token: str) -> str:
    """Hash a bearer token with SHA-256 before persistence or lookup."""
    return hashlib.sha256(raw_token.encode("utf-8")).hexdigest()


def normalize_text(value: Any, field_name: str, max_len: int = 160) -> str:
    """Validate and strip non-empty text within max_len."""
    if not isinstance(value, str) or not value.strip() or len(value.strip()) > max_len:
        raise StoreProblem(400, f"{field_name} must be non-empty text (max {max_len} chars)")
    return value.strip()


def normalize_utc_iso(value: Any, field_name: str = "due_at") -> str | None:
    """Validate an optional timezone-aware ISO-8601 datetime and normalize to UTC."""
    if value is None:
        return None
    if not isinstance(value, str) or not value.strip():
        raise StoreProblem(400, f"{field_name} must be ISO 8601 with timezone or null")
    try:
        parsed = datetime.fromisoformat(value.strip().replace("Z", "+00:00"))
        if parsed.tzinfo is None or parsed.utcoffset() is None:
            raise ValueError("Naive datetime is forbidden")
        return parsed.astimezone(timezone.utc).isoformat(timespec="seconds")
    except (ValueError, OverflowError) as exc:
        raise StoreProblem(400, f"{field_name} must be ISO 8601 with timezone or null") from exc


def validate_record_values(
    kind: Any,
    title: Any,
    due_at: Any,
    amount_paise: Any,
) -> tuple[str, str, str | None, int | None]:
    """Enforce POC v0.1 / ADR-003 record invariants."""
    if not isinstance(kind, str) or kind not in KINDS:
        raise StoreProblem(400, "Unknown kind; expected memory, task, renewal, or loan")
    clean_title = normalize_text(title, "title", 160)
    clean_due = normalize_utc_iso(due_at, "due_at")
    if amount_paise is not None:
        if type(amount_paise) is not int or not (0 <= amount_paise <= MAX_PAISE):
            raise StoreProblem(400, "Invalid amount_paise; expected integer in [0, 10^12]")
    if kind == "loan" and amount_paise is None:
        raise StoreProblem(400, "Loan requires amount_paise; enter 0 explicitly if intended")
    if kind == "memory" and clean_due is not None:
        raise StoreProblem(400, "Memory cannot have a due_at date; choose task instead")
    if kind in ("task", "renewal") and clean_due is None:
        raise StoreProblem(400, "Task and renewal require a timezone-aware due_at date")
    return kind, clean_title, clean_due, amount_paise


def _row_to_record(row: sqlite3.Row) -> dict[str, Any]:
    return {
        "id": row["id"],
        "owner_id": row["owner_id"],
        "draft_id": row["draft_id"],
        "kind": row["kind"],
        "title": row["title"],
        "due_at": row["due_at"],
        "amount_paise": row["amount_paise"],
        "status": row["status"],
        "version": row["version"],
        "created_at": row["created_at"],
        "updated_at": row["updated_at"],
    }


class SyncStore:
    """Thread-safe SQLite-backed store implementing V0.2 idempotent op-ID sync."""

    def __init__(self, db_path: str | Path) -> None:
        self.db_path = str(db_path)
        with self.connect() as conn:
            conn.executescript(SQLITE_SCHEMA)
            stamp = utc_now_iso()
            conn.execute(
                "INSERT OR IGNORE INTO owners (id, display_name, created_at) VALUES (?, ?, ?)",
                ("demo-a", "Demo A", stamp),
            )
            conn.execute(
                "INSERT OR IGNORE INTO owners (id, display_name, created_at) VALUES (?, ?, ?)",
                ("demo-b", "Demo B", stamp),
            )
            for session_id, owner_id, raw_token, device_id in DEMO_SESSIONS:
                conn.execute(
                    """
                    INSERT OR IGNORE INTO sessions (id, owner_id, token_hash, device_id, created_at, revoked_at)
                    VALUES (?, ?, ?, ?, ?, NULL)
                    """,
                    (session_id, owner_id, hash_token(raw_token), device_id, stamp),
                )

    @contextmanager
    def connect(self):
        conn = sqlite3.connect(self.db_path, timeout=5.0, check_same_thread=False)
        conn.row_factory = sqlite3.Row
        conn.execute("PRAGMA foreign_keys = ON")
        try:
            with conn:
                yield conn
        finally:
            conn.close()

    def authenticate_token(self, raw_token: str) -> dict[str, Any]:
        """Resolve an active bearer token to its owner and session metadata."""
        if not raw_token or not raw_token.strip():
            raise StoreProblem(401, "Bearer token required")
        token_digest = hash_token(raw_token.strip())
        with self.connect() as conn:
            row = conn.execute(
                "SELECT id, owner_id, device_id, created_at, revoked_at FROM sessions WHERE token_hash = ?",
                (token_digest,),
            ).fetchone()
        if row is None:
            raise StoreProblem(401, "Invalid session token")
        if row["revoked_at"] is not None:
            raise StoreProblem(
                401,
                "Session has been revoked",
                payload={"detail": "Session has been revoked", "error_code": "session_revoked"},
            )
        return {
            "session_id": row["id"],
            "owner_id": row["owner_id"],
            "device_id": row["device_id"],
            "created_at": row["created_at"],
        }

    def create_session(self, owner_id: str, session_id: str, raw_token: str, device_id: str = "synthetic-device") -> dict[str, Any]:
        """Register a synthetic session token for an existing owner."""
        clean_id = normalize_text(session_id, "session_id", 100)
        clean_device = normalize_text(device_id, "device_id", 100)
        stamp = utc_now_iso()
        with self.connect() as conn:
            owner_row = conn.execute("SELECT id FROM owners WHERE id = ?", (owner_id,)).fetchone()
            if owner_row is None:
                raise StoreProblem(404, "Owner not found")
            conn.execute(
                """
                INSERT INTO sessions (id, owner_id, token_hash, device_id, created_at, revoked_at)
                VALUES (?, ?, ?, ?, ?, NULL)
                """,
                (clean_id, owner_id, hash_token(raw_token), clean_device, stamp),
            )
        return {"session_id": clean_id, "owner_id": owner_id, "device_id": clean_device, "created_at": stamp}

    def list_sessions(self, owner_id: str) -> list[dict[str, Any]]:
        """List sessions owned by owner_id without exposing token hashes."""
        with self.connect() as conn:
            rows = conn.execute(
                "SELECT id, owner_id, device_id, created_at, revoked_at FROM sessions WHERE owner_id = ? ORDER BY created_at DESC",
                (owner_id,),
            ).fetchall()
        return [dict(row) for row in rows]

    def revoke_session(self, owner_id: str, session_id: str) -> dict[str, Any]:
        """Revoke a session belonging to owner_id."""
        clean_sid = normalize_text(session_id, "session_id", 100)
        stamp = utc_now_iso()
        with self.connect() as conn:
            conn.execute("BEGIN IMMEDIATE")
            row = conn.execute(
                "SELECT id, owner_id, revoked_at FROM sessions WHERE id = ? AND owner_id = ?",
                (clean_sid, owner_id),
            ).fetchone()
            if row is None:
                raise StoreProblem(404, "Session not found")
            revoked_at = row["revoked_at"] or stamp
            if row["revoked_at"] is None:
                conn.execute(
                    "UPDATE sessions SET revoked_at = ? WHERE id = ? AND owner_id = ?",
                    (revoked_at, clean_sid, owner_id),
                )
                self._append_audit(conn, owner_id, None, None, "session_revoked", f"session:{clean_sid}")
        return {"status": "revoked", "session_id": clean_sid, "revoked_at": revoked_at}

    def _append_audit(
        self,
        conn: sqlite3.Connection,
        owner_id: str,
        record_id: str | None,
        op_id: str | None,
        action: str,
        detail_redacted: str = "",
    ) -> None:
        conn.execute(
            """
            INSERT INTO audit_events (owner_id, record_id, op_id, action, detail_redacted, redacted_at, created_at)
            VALUES (?, ?, ?, ?, ?, NULL, ?)
            """,
            (owner_id, record_id, op_id, action, detail_redacted, utc_now_iso()),
        )

    def _record_sync_result(
        self,
        conn: sqlite3.Connection,
        *,
        op_id: str,
        owner_id: str,
        record_id: str,
        operation: str,
        base_version: int,
        applied_version: int | None,
        status: str,
        response: dict[str, Any],
        client_ts: str | None,
    ) -> None:
        conn.execute(
            """
            INSERT INTO sync_operations (
                op_id, owner_id, record_id, operation, base_version,
                applied_version, status, response_json, client_ts, processed_at
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """,
            (
                op_id,
                owner_id,
                record_id,
                operation,
                base_version,
                applied_version,
                status,
                json.dumps(response, ensure_ascii=False),
                client_ts,
                utc_now_iso(),
            ),
        )

    def apply_sync_op(self, owner_id: str, op_data: dict[str, Any]) -> tuple[int, dict[str, Any]]:
        """Apply a single idempotent sync operation atomically.

        Returns ``(http_status, result_dict)`` where ``http_status`` is ``200``
        for applied/replayed-applied ops and ``409`` for version/out-of-order conflicts.
        """
        op_id = normalize_text(op_data.get("op_id"), "op_id", 128)
        record_id = normalize_text(op_data.get("record_id"), "record_id", 128)
        operation = op_data.get("operation")
        if not isinstance(operation, str) or operation not in OPERATIONS:
            raise StoreProblem(400, f"Unsupported operation; expected one of {sorted(OPERATIONS)}")

        base_version = op_data.get("base_version", 0)
        if type(base_version) is not int or base_version < 0:
            raise StoreProblem(400, "base_version must be a non-negative integer")

        client_ts = normalize_utc_iso(op_data.get("client_ts"), "client_ts")

        with self.connect() as conn:
            conn.execute("BEGIN IMMEDIATE")

            existing_op = conn.execute(
                "SELECT * FROM sync_operations WHERE op_id = ?",
                (op_id,),
            ).fetchone()
            if existing_op is not None:
                if existing_op["owner_id"] != owner_id:
                    raise StoreProblem(403, "Operation ID belongs to another owner")
                stored = json.loads(existing_op["response_json"])
                stored["replayed"] = True
                http_status = 409 if existing_op["status"] == "conflict" else 200
                return http_status, stored

            existing_rec = conn.execute(
                "SELECT * FROM records WHERE id = ?",
                (record_id,),
            ).fetchone()

            if existing_rec is not None and existing_rec["owner_id"] != owner_id:
                raise StoreProblem(404, "Record not found")

            if operation == "create":
                if base_version != 0:
                    conflict = {
                        "op_id": op_id,
                        "record_id": record_id,
                        "operation": operation,
                        "status": "conflict",
                        "http_status": 409,
                        "replayed": False,
                        "reason": "invalid_create_base_version",
                        "detail": "create requires base_version=0",
                        "server_version": existing_rec["version"] if existing_rec else 0,
                    }
                    self._record_sync_result(
                        conn,
                        op_id=op_id,
                        owner_id=owner_id,
                        record_id=record_id,
                        operation=operation,
                        base_version=base_version,
                        applied_version=None,
                        status="conflict",
                        response=conflict,
                        client_ts=client_ts,
                    )
                    return 409, conflict

                if existing_rec is not None:
                    conflict = {
                        "op_id": op_id,
                        "record_id": record_id,
                        "operation": operation,
                        "status": "conflict",
                        "http_status": 409,
                        "replayed": False,
                        "reason": "record_already_exists",
                        "detail": "Record already exists",
                        "server_version": existing_rec["version"],
                    }
                    self._record_sync_result(
                        conn,
                        op_id=op_id,
                        owner_id=owner_id,
                        record_id=record_id,
                        operation=operation,
                        base_version=base_version,
                        applied_version=None,
                        status="conflict",
                        response=conflict,
                        client_ts=client_ts,
                    )
                    return 409, conflict

                kind, title, due_at, amount_paise = validate_record_values(
                    op_data.get("kind"),
                    op_data.get("title"),
                    op_data.get("due_at"),
                    op_data.get("amount_paise"),
                )
                draft_id = op_data.get("draft_id")
                if draft_id is not None:
                    draft_id = normalize_text(draft_id, "draft_id", 128)

                stamp = utc_now_iso()
                conn.execute(
                    """
                    INSERT INTO records (
                        id, owner_id, draft_id, kind, title, due_at, amount_paise,
                        status, version, created_at, updated_at
                    )
                    VALUES (?, ?, ?, ?, ?, ?, ?, 'active', 1, ?, ?)
                    """,
                    (record_id, owner_id, draft_id, kind, title, due_at, amount_paise, stamp, stamp),
                )
                created_row = conn.execute(
                    "SELECT * FROM records WHERE id = ? AND owner_id = ?",
                    (record_id, owner_id),
                ).fetchone()
                rec_dict = _row_to_record(created_row)
                result = {
                    "op_id": op_id,
                    "record_id": record_id,
                    "operation": operation,
                    "status": "applied",
                    "http_status": 200,
                    "replayed": False,
                    "server_version": 1,
                    "record": rec_dict,
                }
                self._append_audit(conn, owner_id, record_id, op_id, "sync_create", f"kind={kind},v=1")
                self._record_sync_result(
                    conn,
                    op_id=op_id,
                    owner_id=owner_id,
                    record_id=record_id,
                    operation=operation,
                    base_version=base_version,
                    applied_version=1,
                    status="applied",
                    response=result,
                    client_ts=client_ts,
                )
                return 200, result

            # Non-create operations: update, complete, reschedule, delete
            if existing_rec is None:
                conflict = {
                    "op_id": op_id,
                    "record_id": record_id,
                    "operation": operation,
                    "status": "conflict",
                    "http_status": 409,
                    "replayed": False,
                    "reason": "missing_target_or_out_of_order",
                    "detail": "Target record does not exist yet (out-of-order operation)",
                    "server_version": 0,
                }
                self._record_sync_result(
                    conn,
                    op_id=op_id,
                    owner_id=owner_id,
                    record_id=record_id,
                    operation=operation,
                    base_version=base_version,
                    applied_version=None,
                    status="conflict",
                    response=conflict,
                    client_ts=client_ts,
                )
                return 409, conflict

            if base_version != existing_rec["version"]:
                conflict = {
                    "op_id": op_id,
                    "record_id": record_id,
                    "operation": operation,
                    "status": "conflict",
                    "http_status": 409,
                    "replayed": False,
                    "reason": "version_mismatch",
                    "detail": f"Version conflict: server={existing_rec['version']}, base_version={base_version}",
                    "server_version": existing_rec["version"],
                }
                self._record_sync_result(
                    conn,
                    op_id=op_id,
                    owner_id=owner_id,
                    record_id=record_id,
                    operation=operation,
                    base_version=base_version,
                    applied_version=None,
                    status="conflict",
                    response=conflict,
                    client_ts=client_ts,
                )
                return 409, conflict

            if existing_rec["status"] == "deleted":
                conflict = {
                    "op_id": op_id,
                    "record_id": record_id,
                    "operation": operation,
                    "status": "conflict",
                    "http_status": 409,
                    "replayed": False,
                    "reason": "record_deleted",
                    "detail": "Record is already tombstoned",
                    "server_version": existing_rec["version"],
                }
                self._record_sync_result(
                    conn,
                    op_id=op_id,
                    owner_id=owner_id,
                    record_id=record_id,
                    operation=operation,
                    base_version=base_version,
                    applied_version=None,
                    status="conflict",
                    response=conflict,
                    client_ts=client_ts,
                )
                return 409, conflict

            if operation in ("complete", "reschedule") and (
                existing_rec["status"] != "active" or existing_rec["kind"] == "memory"
            ):
                conflict = {
                    "op_id": op_id,
                    "record_id": record_id,
                    "operation": operation,
                    "status": "conflict",
                    "http_status": 409,
                    "replayed": False,
                    "reason": "invalid_record_state",
                    "detail": "Action not valid for current record status or kind",
                    "server_version": existing_rec["version"],
                }
                self._record_sync_result(
                    conn,
                    op_id=op_id,
                    owner_id=owner_id,
                    record_id=record_id,
                    operation=operation,
                    base_version=base_version,
                    applied_version=None,
                    status="conflict",
                    response=conflict,
                    client_ts=client_ts,
                )
                return 409, conflict

            next_title = existing_rec["title"]
            next_due = existing_rec["due_at"]
            next_amount = existing_rec["amount_paise"]
            next_status = existing_rec["status"]

            if operation == "update":
                candidate_title = op_data["title"] if "title" in op_data else existing_rec["title"]
                candidate_due = op_data["due_at"] if "due_at" in op_data else existing_rec["due_at"]
                candidate_amount = op_data["amount_paise"] if "amount_paise" in op_data else existing_rec["amount_paise"]
                _, next_title, next_due, next_amount = validate_record_values(
                    existing_rec["kind"], candidate_title, candidate_due, candidate_amount
                )
            elif operation == "reschedule":
                if "due_at" not in op_data or op_data.get("due_at") is None:
                    raise StoreProblem(400, "reschedule requires a non-null timezone-aware due_at")
                _, next_title, next_due, next_amount = validate_record_values(
                    existing_rec["kind"], existing_rec["title"], op_data.get("due_at"), existing_rec["amount_paise"]
                )
            elif operation == "complete":
                next_status = "completed"
            elif operation == "delete":
                next_status = "deleted"

            next_version = existing_rec["version"] + 1
            stamp = utc_now_iso()
            conn.execute(
                """
                UPDATE records
                SET title = ?, due_at = ?, amount_paise = ?, status = ?, version = ?, updated_at = ?
                WHERE id = ? AND owner_id = ?
                """,
                (next_title, next_due, next_amount, next_status, next_version, stamp, record_id, owner_id),
            )
            updated_row = conn.execute(
                "SELECT * FROM records WHERE id = ? AND owner_id = ?",
                (record_id, owner_id),
            ).fetchone()
            rec_dict = _row_to_record(updated_row)
            result = {
                "op_id": op_id,
                "record_id": record_id,
                "operation": operation,
                "status": "applied",
                "http_status": 200,
                "replayed": False,
                "server_version": next_version,
                "record": rec_dict,
            }
            self._append_audit(conn, owner_id, record_id, op_id, f"sync_{operation}", f"v={next_version}")
            self._record_sync_result(
                conn,
                op_id=op_id,
                owner_id=owner_id,
                record_id=record_id,
                operation=operation,
                base_version=base_version,
                applied_version=next_version,
                status="applied",
                response=result,
                client_ts=client_ts,
            )
            return 200, result

    def apply_sync_batch(self, owner_id: str, ops: list[dict[str, Any]]) -> dict[str, Any]:
        """Process an ordered batch of operations and summarize outcomes."""
        if not ops:
            raise StoreProblem(400, "ops batch must contain at least one operation")
        if len(ops) > 100:
            raise StoreProblem(400, "ops batch size cannot exceed 100 operations")

        results: list[dict[str, Any]] = []
        applied_count = 0
        replayed_count = 0
        conflict_count = 0

        for op_data in ops:
            _, res = self.apply_sync_op(owner_id, op_data)
            results.append(res)
            if res["replayed"]:
                replayed_count += 1
            if res["status"] == "applied":
                applied_count += 1
            elif res["status"] == "conflict":
                conflict_count += 1

        return {
            "results": results,
            "applied_count": applied_count,
            "replayed_count": replayed_count,
            "conflict_count": conflict_count,
        }

    def list_records(self, owner_id: str, *, query: str = "", include_deleted: bool = False) -> list[dict[str, Any]]:
        """List records belonging to owner_id."""
        with self.connect() as conn:
            if include_deleted:
                rows = conn.execute(
                    "SELECT * FROM records WHERE owner_id = ? ORDER BY created_at DESC, id",
                    (owner_id,),
                ).fetchall()
            else:
                rows = conn.execute(
                    "SELECT * FROM records WHERE owner_id = ? AND status != 'deleted' ORDER BY created_at DESC, id",
                    (owner_id,),
                ).fetchall()
        q_fold = query.strip().casefold()
        records = [_row_to_record(r) for r in rows]
        if q_fold:
            records = [r for r in records if q_fold in r["title"].casefold()]
        return records

    def export_records(self, owner_id: str) -> dict[str, Any]:
        """Export portable JSON bundle for owner_id (records + audit trail)."""
        with self.connect() as conn:
            rec_rows = conn.execute(
                "SELECT * FROM records WHERE owner_id = ? AND status != 'deleted' ORDER BY created_at ASC, id",
                (owner_id,),
            ).fetchall()
            audit_rows = conn.execute(
                """
                SELECT id, owner_id, record_id, op_id, action, detail_redacted, redacted_at, created_at
                FROM audit_events
                WHERE owner_id = ?
                ORDER BY id ASC
                """,
                (owner_id,),
            ).fetchall()
        records = [_row_to_record(r) for r in rec_rows]
        audits = [dict(a) for a in audit_rows]
        return {
            "schema_version": "momo-life-export-v0.2",
            "exported_at": utc_now_iso(),
            "owner_id": owner_id,
            "record_count": len(records),
            "records": records,
            "audit_events": audits,
        }

    def purge_record(self, owner_id: str, record_id: str) -> dict[str, Any]:
        """Hard-delete a record beyond tombstone and redact its audit/sync history."""
        clean_id = normalize_text(record_id, "record_id", 128)
        stamp = utc_now_iso()
        with self.connect() as conn:
            conn.execute("BEGIN IMMEDIATE")
            row = conn.execute(
                "SELECT id, owner_id FROM records WHERE id = ? AND owner_id = ?",
                (clean_id, owner_id),
            ).fetchone()
            if row is None:
                raise StoreProblem(404, "Record not found")

            conn.execute("DELETE FROM records WHERE id = ? AND owner_id = ?", (clean_id, owner_id))
            deleted_ops = conn.execute(
                "DELETE FROM sync_operations WHERE owner_id = ? AND record_id = ?",
                (owner_id, clean_id),
            ).rowcount
            redacted_audits = conn.execute(
                """
                UPDATE audit_events
                SET record_id = '[REDACTED]',
                    op_id = NULL,
                    detail_redacted = 'purged:redacted',
                    redacted_at = ?
                WHERE owner_id = ? AND record_id = ?
                """,
                (stamp, owner_id, clean_id),
            ).rowcount
            conn.execute(
                """
                INSERT INTO audit_events (owner_id, record_id, op_id, action, detail_redacted, redacted_at, created_at)
                VALUES (?, '[REDACTED]', NULL, 'purge', 'purged:redacted', ?, ?)
                """,
                (owner_id, stamp, stamp),
            )
        return {
            "status": "purged",
            "record_id": clean_id,
            "purged_sync_ops": deleted_ops,
            "redacted_audit_events": redacted_audits,
            "audit_redacted": True,
            "purged_at": stamp,
        }
