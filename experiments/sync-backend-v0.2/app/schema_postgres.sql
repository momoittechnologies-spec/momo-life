-- MOMO Life V0.2 Candidate PostgreSQL Schema (Workstream C / ADR-003)
-- Synthetic V0.2 spike schema: owners, sessions, records, sync_operations, audit_events.

CREATE TABLE IF NOT EXISTS owners (
    id TEXT PRIMARY KEY,
    display_name TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS sessions (
    id TEXT PRIMARY KEY,
    owner_id TEXT NOT NULL REFERENCES owners(id) ON DELETE CASCADE,
    token_hash TEXT NOT NULL UNIQUE,
    device_id TEXT NOT NULL DEFAULT 'synthetic-device',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    revoked_at TIMESTAMPTZ
);

CREATE INDEX IF NOT EXISTS idx_sessions_owner_active
    ON sessions (owner_id, revoked_at);

CREATE TABLE IF NOT EXISTS records (
    id TEXT PRIMARY KEY,
    owner_id TEXT NOT NULL REFERENCES owners(id) ON DELETE CASCADE,
    draft_id TEXT UNIQUE,
    kind TEXT NOT NULL CHECK (kind IN ('memory', 'task', 'renewal', 'loan')),
    title TEXT NOT NULL CHECK (char_length(trim(title)) BETWEEN 1 AND 160),
    due_at TIMESTAMPTZ,
    amount_paise BIGINT CHECK (amount_paise IS NULL OR (amount_paise >= 0 AND amount_paise <= 1000000000000)),
    status TEXT NOT NULL CHECK (status IN ('active', 'completed', 'cancelled', 'deleted')),
    version INTEGER NOT NULL DEFAULT 1 CHECK (version >= 1),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CHECK (kind != 'memory' OR due_at IS NULL),
    CHECK (kind != 'loan' OR amount_paise IS NOT NULL)
);

CREATE INDEX IF NOT EXISTS idx_records_owner_status_due
    ON records (owner_id, status, due_at);

-- Idempotent operation-ID outbox log.
-- op_id is the primary idempotency key; owner_id is always verified on replay.
CREATE TABLE IF NOT EXISTS sync_operations (
    op_id TEXT PRIMARY KEY,
    owner_id TEXT NOT NULL REFERENCES owners(id) ON DELETE CASCADE,
    record_id TEXT NOT NULL,
    operation TEXT NOT NULL CHECK (operation IN ('create', 'update', 'complete', 'reschedule', 'delete')),
    base_version INTEGER NOT NULL DEFAULT 0 CHECK (base_version >= 0),
    applied_version INTEGER,
    status TEXT NOT NULL CHECK (status IN ('applied', 'conflict')),
    response_json JSONB NOT NULL,
    client_ts TIMESTAMPTZ,
    processed_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_sync_ops_owner_record
    ON sync_operations (owner_id, record_id, processed_at);

-- Privacy-safe audit trail. record_id is nullable/redactable without FK cascade
-- so hard purge can erase records and redact audit entries cleanly.
CREATE TABLE IF NOT EXISTS audit_events (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    owner_id TEXT NOT NULL REFERENCES owners(id) ON DELETE CASCADE,
    record_id TEXT,
    op_id TEXT,
    action TEXT NOT NULL,
    detail_redacted TEXT NOT NULL DEFAULT '',
    redacted_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_audit_events_owner_created
    ON audit_events (owner_id, created_at DESC);

INSERT INTO owners (id, display_name)
VALUES ('demo-a', 'Demo A'), ('demo-b', 'Demo B')
ON CONFLICT (id) DO NOTHING;
