"""FastAPI application for MOMO Life V0.2 offline operation-ID sync spike."""

from __future__ import annotations

import os
from pathlib import Path
from typing import Any, Literal

from fastapi import Depends, FastAPI, Header, Query, Request
from fastapi.responses import JSONResponse
from pydantic import BaseModel, ConfigDict, Field, StrictInt, StrictStr

try:
    from .store import StoreProblem, SyncStore
except ImportError:  # pragma: no cover - direct script execution fallback
    from store import StoreProblem, SyncStore


ALLOWED_LOCAL_ORIGINS = frozenset(
    {
        "http://localhost",
        "http://127.0.0.1",
        "http://testserver",
    }
)


class SyncOpRequest(BaseModel):
    """Single idempotent operation payload from client outbox."""

    model_config = ConfigDict(extra="forbid")

    op_id: StrictStr = Field(min_length=1, max_length=128)
    record_id: StrictStr = Field(min_length=1, max_length=128)
    operation: Literal["create", "update", "complete", "reschedule", "delete"]
    base_version: StrictInt = Field(default=0, ge=0)
    kind: Literal["memory", "task", "renewal", "loan"] | None = None
    title: StrictStr | None = None
    due_at: StrictStr | None = None
    amount_paise: StrictInt | None = None
    draft_id: StrictStr | None = None
    client_ts: StrictStr | None = None


class SyncBatchRequest(BaseModel):
    """Batch wrapper for multiple ordered client outbox operations."""

    model_config = ConfigDict(extra="forbid")

    ops: list[SyncOpRequest] = Field(min_length=1, max_length=100)


class RevokeSessionRequest(BaseModel):
    """Optional session_id to revoke; defaults to caller's active session."""

    model_config = ConfigDict(extra="forbid")

    session_id: StrictStr | None = Field(default=None, min_length=1, max_length=100)


def _is_trusted_origin(origin: str) -> bool:
    for prefix in ALLOWED_LOCAL_ORIGINS:
        if origin == prefix or origin.startswith(f"{prefix}:"):
            return True
    return False


def create_app(db_path: str | Path | None = None) -> FastAPI:
    """Create a configured FastAPI app bound to ``db_path`` (or in-memory SQLite)."""
    resolved_db = db_path if db_path is not None else os.environ.get("MOMO_SYNC_DB", ":memory:")
    store = SyncStore(resolved_db)

    app = FastAPI(
        title="MOMO Life Sync Backend V0.2 (Synthetic Spike)",
        version="0.2.0",
        docs_url=None,
        redoc_url=None,
    )
    app.state.store = store

    @app.middleware("http")
    async def security_headers_and_origin(request: Request, call_next):
        origin = request.headers.get("origin")
        if origin is not None and not _is_trusted_origin(origin):
            return JSONResponse(
                status_code=403,
                content={"detail": "Cross-origin request denied"},
                headers={"Cache-Control": "no-store", "X-Content-Type-Options": "nosniff"},
            )
        response = await call_next(request)
        response.headers["Cache-Control"] = "no-store"
        response.headers["X-Content-Type-Options"] = "nosniff"
        response.headers["Referrer-Policy"] = "no-referrer"
        response.headers["X-Frame-Options"] = "DENY"
        return response

    @app.exception_handler(StoreProblem)
    async def handle_store_problem(_request: Request, exc: StoreProblem) -> JSONResponse:
        return JSONResponse(status_code=exc.status, content=exc.payload)

    def get_store(request: Request) -> SyncStore:
        return request.app.state.store

    def require_session(
        authorization: str | None = Header(default=None),
        active_store: SyncStore = Depends(get_store),
    ) -> dict[str, Any]:
        if not authorization or not authorization.startswith("Bearer "):
            raise StoreProblem(401, "Bearer demo token required")
        token = authorization.removeprefix("Bearer ").strip()
        return active_store.authenticate_token(token)

    @app.get("/health")
    def health() -> dict[str, str]:
        return {"status": "ok", "mode": "synthetic-only", "service": "sync-backend-v0.2"}

    @app.get("/api/sessions")
    def list_sessions(
        session: dict[str, Any] = Depends(require_session),
        active_store: SyncStore = Depends(get_store),
    ) -> dict[str, Any]:
        sessions = active_store.list_sessions(session["owner_id"])
        return {"owner_id": session["owner_id"], "sessions": sessions}

    @app.post("/api/sessions/revoke")
    def revoke_session(
        body: RevokeSessionRequest | None = None,
        session: dict[str, Any] = Depends(require_session),
        active_store: SyncStore = Depends(get_store),
    ) -> dict[str, Any]:
        target_session_id = body.session_id if body and body.session_id else session["session_id"]
        return active_store.revoke_session(session["owner_id"], target_session_id)

    @app.post("/api/sync/ops")
    def sync_ops(
        payload: SyncBatchRequest | SyncOpRequest,
        session: dict[str, Any] = Depends(require_session),
        active_store: SyncStore = Depends(get_store),
    ) -> JSONResponse:
        owner_id = session["owner_id"]
        if isinstance(payload, SyncBatchRequest):
            ops_dicts = [op.model_dump(exclude_unset=True) for op in payload.ops]
            batch_result = active_store.apply_sync_batch(owner_id, ops_dicts)
            return JSONResponse(status_code=200, content=batch_result)

        status_code, op_result = active_store.apply_sync_op(owner_id, payload.model_dump(exclude_unset=True))
        return JSONResponse(status_code=status_code, content=op_result)

    @app.get("/api/records")
    def list_records(
        q: str = Query(default=""),
        include_deleted: bool = Query(default=False),
        session: dict[str, Any] = Depends(require_session),
        active_store: SyncStore = Depends(get_store),
    ) -> dict[str, Any]:
        records = active_store.list_records(
            session["owner_id"],
            query=q,
            include_deleted=include_deleted,
        )
        return {
            "owner_id": session["owner_id"],
            "count": len(records),
            "records": records,
        }

    @app.get("/api/records/export")
    def export_records(
        session: dict[str, Any] = Depends(require_session),
        active_store: SyncStore = Depends(get_store),
    ) -> dict[str, Any]:
        return active_store.export_records(session["owner_id"])

    @app.delete("/api/records/{record_id}/purge")
    def purge_record(
        record_id: str,
        session: dict[str, Any] = Depends(require_session),
        active_store: SyncStore = Depends(get_store),
    ) -> dict[str, Any]:
        return active_store.purge_record(session["owner_id"], record_id)

    return app


app = create_app()
