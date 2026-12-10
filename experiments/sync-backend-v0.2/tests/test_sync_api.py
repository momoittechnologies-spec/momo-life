"""Automated tests for MOMO Life V0.2 operation-ID sync backend."""

from __future__ import annotations

from pathlib import Path
import sqlite3
import sys
import tempfile
import unittest

from fastapi.testclient import TestClient

APP_ROOT = Path(__file__).resolve().parents[1]
if str(APP_ROOT) not in sys.path:
    sys.path.insert(0, str(APP_ROOT))

from app.main import create_app  # noqa: E402
from app.store import SyncStore  # noqa: E402


AUTH_A = {"Authorization": "Bearer demo-a-token"}
AUTH_B = {"Authorization": "Bearer demo-b-token"}


class SyncApiTestCase(unittest.TestCase):
    def setUp(self) -> None:
        self.tmp = tempfile.TemporaryDirectory()
        self.db_path = Path(self.tmp.name) / "sync_test.sqlite3"
        self.app = create_app(self.db_path)
        self.client_ctx = TestClient(self.app)
        self.client = self.client_ctx.__enter__()

    def tearDown(self) -> None:
        self.client_ctx.__exit__(None, None, None)
        self.tmp.cleanup()

    def _create_task(
        self,
        op_id: str = "op-create-1",
        record_id: str = "rec-1",
        title: str = "Pay electricity bill",
        due_at: str = "2027-01-15T18:30:00+05:30",
        headers: dict[str, str] | None = None,
    ):
        return self.client.post(
            "/api/sync/ops",
            headers=headers or AUTH_A,
            json={
                "op_id": op_id,
                "record_id": record_id,
                "operation": "create",
                "base_version": 0,
                "kind": "task",
                "title": title,
                "due_at": due_at,
                "client_ts": "2027-01-10T10:00:00+05:30",
            },
        )

    def test_01_health_and_security_headers(self) -> None:
        resp = self.client.get("/health")
        self.assertEqual(resp.status_code, 200)
        body = resp.json()
        self.assertEqual(body["status"], "ok")
        self.assertEqual(body["mode"], "synthetic-only")
        self.assertEqual(resp.headers.get("cache-control"), "no-store")
        self.assertEqual(resp.headers.get("x-content-type-options"), "nosniff")
        self.assertEqual(resp.headers.get("x-frame-options"), "DENY")

    def test_02_requires_bearer_token_and_blocks_cross_origin(self) -> None:
        self.assertEqual(self.client.get("/api/records").status_code, 401)
        self.assertEqual(self.client.get("/api/records/export").status_code, 401)
        self.assertEqual(
            self.client.post(
                "/api/sync/ops",
                json={"op_id": "op-noauth", "record_id": "r1", "operation": "create"},
            ).status_code,
            401,
        )
        cross = self.client.get(
            "/api/records",
            headers={**AUTH_A, "Origin": "https://untrusted.example"},
        )
        self.assertEqual(cross.status_code, 403)

    def test_03_create_and_validation_invariants(self) -> None:
        # Naive timestamp rejected
        bad_due = self._create_task(op_id="op-bad-due", record_id="rec-bad-due", due_at="2027-01-15T18:30:00")
        self.assertEqual(bad_due.status_code, 400)

        # Memory with due_at rejected
        bad_mem = self.client.post(
            "/api/sync/ops",
            headers=AUTH_A,
            json={
                "op_id": "op-bad-mem",
                "record_id": "rec-bad-mem",
                "operation": "create",
                "base_version": 0,
                "kind": "memory",
                "title": "Visited family",
                "due_at": "2027-01-15T10:00:00Z",
            },
        )
        self.assertEqual(bad_mem.status_code, 400)

        # Loan without amount_paise rejected
        bad_loan = self.client.post(
            "/api/sync/ops",
            headers=AUTH_A,
            json={
                "op_id": "op-bad-loan",
                "record_id": "rec-bad-loan",
                "operation": "create",
                "base_version": 0,
                "kind": "loan",
                "title": "Hand loan",
            },
        )
        self.assertEqual(bad_loan.status_code, 400)

        # Extra field injection (owner_id) rejected by Pydantic extra="forbid"
        injected = self.client.post(
            "/api/sync/ops",
            headers=AUTH_A,
            json={
                "op_id": "op-inject",
                "record_id": "rec-inject",
                "operation": "create",
                "base_version": 0,
                "kind": "memory",
                "title": "Injected",
                "owner_id": "demo-b",
            },
        )
        self.assertEqual(injected.status_code, 422)

        # Valid Telugu loan creation
        ok = self.client.post(
            "/api/sync/ops",
            headers=AUTH_A,
            json={
                "op_id": "op-telugu-loan",
                "record_id": "rec-loan-1",
                "operation": "create",
                "base_version": 0,
                "kind": "loan",
                "title": "స్నేహితుడికి ₹2,500 అప్పు ఇచ్చాను",
                "amount_paise": 250000,
            },
        )
        self.assertEqual(ok.status_code, 200)
        self.assertEqual(ok.json()["record"]["amount_paise"], 250000)

    def test_04_idempotent_op_id_replay(self) -> None:
        first = self._create_task(op_id="op-idem-1", record_id="rec-idem-1")
        self.assertEqual(first.status_code, 200)
        self.assertFalse(first.json()["replayed"])
        self.assertEqual(first.json()["server_version"], 1)

        # Exact duplicate create op_id replays without error or duplicate row
        replay_create = self._create_task(op_id="op-idem-1", record_id="rec-idem-1")
        self.assertEqual(replay_create.status_code, 200)
        self.assertTrue(replay_create.json()["replayed"])
        self.assertEqual(replay_create.json()["server_version"], 1)

        # Apply update (v1 -> v2) and replay same update op_id
        upd_payload = {
            "op_id": "op-idem-upd-1",
            "record_id": "rec-idem-1",
            "operation": "update",
            "base_version": 1,
            "title": "Pay electricity bill (updated)",
        }
        upd1 = self.client.post("/api/sync/ops", headers=AUTH_A, json=upd_payload)
        self.assertEqual(upd1.status_code, 200)
        self.assertFalse(upd1.json()["replayed"])
        self.assertEqual(upd1.json()["server_version"], 2)

        upd_replay = self.client.post("/api/sync/ops", headers=AUTH_A, json=upd_payload)
        self.assertEqual(upd_replay.status_code, 200)
        self.assertTrue(upd_replay.json()["replayed"])
        self.assertEqual(upd_replay.json()["server_version"], 2)

        listed = self.client.get("/api/records", headers=AUTH_A).json()
        self.assertEqual(listed["count"], 1)
        self.assertEqual(listed["records"][0]["version"], 2)

    def test_05_out_of_order_and_409_version_conflicts(self) -> None:
        # Out-of-order update before create exists
        ooo = self.client.post(
            "/api/sync/ops",
            headers=AUTH_A,
            json={
                "op_id": "op-ooo-1",
                "record_id": "rec-missing-1",
                "operation": "complete",
                "base_version": 1,
            },
        )
        self.assertEqual(ooo.status_code, 409)
        self.assertEqual(ooo.json()["reason"], "missing_target_or_out_of_order")
        self.assertEqual(ooo.json()["server_version"], 0)

        # Create v1, reschedule -> v2, then stale v1 update -> 409
        self.assertEqual(self._create_task(op_id="op-c1", record_id="rec-v1").status_code, 200)
        resched = self.client.post(
            "/api/sync/ops",
            headers=AUTH_A,
            json={
                "op_id": "op-r1",
                "record_id": "rec-v1",
                "operation": "reschedule",
                "base_version": 1,
                "due_at": "2027-02-01T09:00:00+05:30",
            },
        )
        self.assertEqual(resched.status_code, 200)
        self.assertEqual(resched.json()["server_version"], 2)
        self.assertEqual(resched.json()["record"]["due_at"], "2027-02-01T03:30:00+00:00")

        stale = self.client.post(
            "/api/sync/ops",
            headers=AUTH_A,
            json={
                "op_id": "op-stale-1",
                "record_id": "rec-v1",
                "operation": "complete",
                "base_version": 1,
            },
        )
        self.assertEqual(stale.status_code, 409)
        self.assertEqual(stale.json()["reason"], "version_mismatch")
        self.assertEqual(stale.json()["server_version"], 2)

        # Complete at v2 -> v3, then attempt reschedule at v3 -> 409 invalid state
        done = self.client.post(
            "/api/sync/ops",
            headers=AUTH_A,
            json={
                "op_id": "op-done-1",
                "record_id": "rec-v1",
                "operation": "complete",
                "base_version": 2,
            },
        )
        self.assertEqual(done.status_code, 200)
        self.assertEqual(done.json()["record"]["status"], "completed")
        self.assertEqual(done.json()["server_version"], 3)

        bad_resched = self.client.post(
            "/api/sync/ops",
            headers=AUTH_A,
            json={
                "op_id": "op-resched-after-done",
                "record_id": "rec-v1",
                "operation": "reschedule",
                "base_version": 3,
                "due_at": "2027-03-01T09:00:00Z",
            },
        )
        self.assertEqual(bad_resched.status_code, 409)
        self.assertEqual(bad_resched.json()["reason"], "invalid_record_state")

    def test_06_batch_sync_and_mixed_conflict_reporting(self) -> None:
        batch = self.client.post(
            "/api/sync/ops",
            headers=AUTH_A,
            json={
                "ops": [
                    {
                        "op_id": "op-b-1",
                        "record_id": "rec-batch-1",
                        "operation": "create",
                        "base_version": 0,
                        "kind": "renewal",
                        "title": "Health insurance renewal",
                        "due_at": "2027-05-01T10:00:00+05:30",
                        "amount_paise": 1250000,
                    },
                    {
                        "op_id": "op-b-2",
                        "record_id": "rec-batch-1",
                        "operation": "update",
                        "base_version": 1,
                        "title": "Family health insurance renewal",
                    },
                    {
                        "op_id": "op-b-3",
                        "record_id": "rec-batch-1",
                        "operation": "complete",
                        "base_version": 1,  # stale; record is now v2
                    },
                ]
            },
        )
        self.assertEqual(batch.status_code, 200)
        body = batch.json()
        self.assertEqual(body["applied_count"], 2)
        self.assertEqual(body["conflict_count"], 1)
        self.assertEqual(body["replayed_count"], 0)
        self.assertEqual(body["results"][0]["server_version"], 1)
        self.assertEqual(body["results"][1]["server_version"], 2)
        self.assertEqual(body["results"][2]["status"], "conflict")
        self.assertEqual(body["results"][2]["http_status"], 409)

    def test_07_owner_tenant_isolation(self) -> None:
        self.assertEqual(self._create_task(op_id="op-iso-a", record_id="rec-iso-a", headers=AUTH_A).status_code, 200)

        # Owner B cannot see Owner A's record in list or export
        self.assertEqual(self.client.get("/api/records", headers=AUTH_B).json()["records"], [])
        self.assertEqual(self.client.get("/api/records/export", headers=AUTH_B).json()["records"], [])

        # Owner B cannot mutate Owner A's record
        mutate = self.client.post(
            "/api/sync/ops",
            headers=AUTH_B,
            json={
                "op_id": "op-iso-b-mut",
                "record_id": "rec-iso-a",
                "operation": "delete",
                "base_version": 1,
            },
        )
        self.assertEqual(mutate.status_code, 404)

        # Owner B cannot replay Owner A's op_id
        op_replay_b = self.client.post(
            "/api/sync/ops",
            headers=AUTH_B,
            json={
                "op_id": "op-iso-a",
                "record_id": "rec-iso-b",
                "operation": "create",
                "base_version": 0,
                "kind": "memory",
                "title": "hijack",
            },
        )
        self.assertEqual(op_replay_b.status_code, 403)

        # Owner B cannot purge Owner A's record
        self.assertEqual(self.client.delete("/api/records/rec-iso-a/purge", headers=AUTH_B).status_code, 404)

    def test_08_session_revocation(self) -> None:
        # Register an additional session for demo-a so we can test targeted revocation too
        store: SyncStore = self.app.state.store
        store.create_session("demo-a", "sess-demo-a-2", "demo-a-second-token", "synthetic-tablet-a")

        # Both tokens work initially
        self.assertEqual(self.client.get("/api/records", headers=AUTH_A).status_code, 200)
        self.assertEqual(
            self.client.get("/api/records", headers={"Authorization": "Bearer demo-a-second-token"}).status_code,
            200,
        )

        # Revoke current demo-a-token session
        rev = self.client.post("/api/sessions/revoke", headers=AUTH_A)
        self.assertEqual(rev.status_code, 200)
        self.assertEqual(rev.json()["status"], "revoked")

        # Revoked token is rejected on all protected routes
        rejected = self.client.get("/api/records", headers=AUTH_A)
        self.assertEqual(rejected.status_code, 401)
        self.assertEqual(rejected.json().get("error_code"), "session_revoked")

        rejected_sync = self.client.post(
            "/api/sync/ops",
            headers=AUTH_A,
            json={
                "op_id": "op-after-revoke",
                "record_id": "rec-rev",
                "operation": "create",
                "base_version": 0,
                "kind": "memory",
                "title": "Should fail",
            },
        )
        self.assertEqual(rejected_sync.status_code, 401)

        # Secondary unrevoked session for demo-a and demo-b still work
        self.assertEqual(
            self.client.get("/api/records", headers={"Authorization": "Bearer demo-a-second-token"}).status_code,
            200,
        )
        self.assertEqual(self.client.get("/api/records", headers=AUTH_B).status_code, 200)

    def test_09_portable_json_export_tombstone_and_hard_purge(self) -> None:
        self.assertEqual(
            self._create_task(
                op_id="op-exp-1",
                record_id="rec-keep",
                title="Keep record (రూ.500)",
            ).status_code,
            200,
        )
        self.assertEqual(
            self._create_task(
                op_id="op-exp-2",
                record_id="rec-purge-target",
                title="Sensitive test note to erase",
            ).status_code,
            200,
        )
        # Tombstone rec-purge-target first via sync delete
        tomb = self.client.post(
            "/api/sync/ops",
            headers=AUTH_A,
            json={
                "op_id": "op-del-2",
                "record_id": "rec-purge-target",
                "operation": "delete",
                "base_version": 1,
            },
        )
        self.assertEqual(tomb.status_code, 200)
        self.assertEqual(tomb.json()["record"]["status"], "deleted")

        # Export excludes tombstoned records, includes active record
        exp_before = self.client.get("/api/records/export", headers=AUTH_A)
        self.assertEqual(exp_before.status_code, 200)
        exp_json = exp_before.json()
        self.assertEqual(exp_json["schema_version"], "momo-life-export-v0.2")
        self.assertEqual(exp_json["owner_id"], "demo-a")
        self.assertEqual(exp_json["record_count"], 1)
        self.assertEqual(exp_json["records"][0]["id"], "rec-keep")

        # Hard purge removes record, sync_operations, and redacts audit_events
        purged = self.client.delete("/api/records/rec-purge-target/purge", headers=AUTH_A)
        self.assertEqual(purged.status_code, 200)
        self.assertEqual(purged.json()["status"], "purged")
        self.assertTrue(purged.json()["audit_redacted"])
        self.assertGreaterEqual(purged.json()["redacted_audit_events"], 2)

        # Subsequent purge returns 404 (completely gone)
        self.assertEqual(self.client.delete("/api/records/rec-purge-target/purge", headers=AUTH_A).status_code, 404)

        # Export audit_events no longer contain rec-purge-target anywhere
        exp_after = self.client.get("/api/records/export", headers=AUTH_A).json()
        self.assertEqual(exp_after["record_count"], 1)
        audit_record_ids = {ev["record_id"] for ev in exp_after["audit_events"]}
        self.assertNotIn("rec-purge-target", audit_record_ids)
        self.assertIn("[REDACTED]", audit_record_ids)

        # Inspect underlying SQLite DB directly to confirm zero residue
        conn = sqlite3.connect(self.db_path)
        try:
            rec_count = conn.execute(
                "SELECT COUNT(*) FROM records WHERE id = ?", ("rec-purge-target",)
            ).fetchone()[0]
            op_count = conn.execute(
                "SELECT COUNT(*) FROM sync_operations WHERE record_id = ?", ("rec-purge-target",)
            ).fetchone()[0]
            audit_leak = conn.execute(
                "SELECT COUNT(*) FROM audit_events WHERE record_id = ?", ("rec-purge-target",)
            ).fetchone()[0]
            self.assertEqual(rec_count, 0)
            self.assertEqual(op_count, 0)
            self.assertEqual(audit_leak, 0)
        finally:
            conn.close()

    def test_10_postgres_ddl_contract(self) -> None:
        ddl_path = APP_ROOT / "app" / "schema_postgres.sql"
        ddl = ddl_path.read_text(encoding="utf-8")
        for required_table in ("owners", "sessions", "records", "sync_operations", "audit_events"):
            self.assertIn(f"CREATE TABLE IF NOT EXISTS {required_table}", ddl)
        self.assertIn("op_id TEXT PRIMARY KEY", ddl)
        self.assertIn("revoked_at TIMESTAMPTZ", ddl)

    def test_11_search_out_of_order_batch_and_persistence(self) -> None:
        # Out-of-order batch: update before create -> first conflicts, second succeeds
        batch = self.client.post(
            "/api/sync/ops",
            headers=AUTH_A,
            json={
                "ops": [
                    {
                        "op_id": "op-ooo-batch-upd",
                        "record_id": "rec-ooo-batch",
                        "operation": "update",
                        "base_version": 1,
                        "title": "Should fail before create",
                    },
                    {
                        "op_id": "op-ooo-batch-cre",
                        "record_id": "rec-ooo-batch",
                        "operation": "create",
                        "base_version": 0,
                        "kind": "memory",
                        "title": "Amma birthday gift idea",
                    },
                ]
            },
        )
        self.assertEqual(batch.status_code, 200)
        res = batch.json()
        self.assertEqual(res["conflict_count"], 1)
        self.assertEqual(res["applied_count"], 1)
        self.assertEqual(res["results"][0]["reason"], "missing_target_or_out_of_order")
        self.assertEqual(res["results"][1]["server_version"], 1)

        # Duplicate create with new op_id and base_version != 0 conflict checks
        dup_create = self._create_task(op_id="op-dup-rec", record_id="rec-ooo-batch")
        self.assertEqual(dup_create.status_code, 409)
        self.assertEqual(dup_create.json()["reason"], "record_already_exists")

        bad_base = self.client.post(
            "/api/sync/ops",
            headers=AUTH_A,
            json={
                "op_id": "op-bad-create-base",
                "record_id": "rec-new-2",
                "operation": "create",
                "base_version": 1,
                "kind": "memory",
                "title": "Invalid base version on create",
            },
        )
        self.assertEqual(bad_base.status_code, 409)
        self.assertEqual(bad_base.json()["reason"], "invalid_create_base_version")

        # Case-insensitive query filtering
        found = self.client.get("/api/records?q=BIRTHDAY", headers=AUTH_A).json()
        self.assertEqual(found["count"], 1)
        self.assertEqual(self.client.get("/api/records?q=nonexistent", headers=AUTH_A).json()["count"], 0)

        # Persistence across SyncStore re-instantiation
        reopened = SyncStore(self.db_path)
        persisted = reopened.list_records("demo-a")
        self.assertEqual(len(persisted), 1)
        self.assertEqual(persisted[0]["id"], "rec-ooo-batch")


if __name__ == "__main__":
    unittest.main(verbosity=2)
