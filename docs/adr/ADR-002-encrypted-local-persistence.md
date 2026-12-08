# ADR-002: Encrypted Local Persistence (Room + SQLCipher + Android Keystore)

**Status:** Proposed (V0.2 Engineering Feasibility)  
**Date:** 9 December 2026

## Context
POC v0.1 uses plaintext SQLite (`demo.sqlite3`) and tombstone-only deletion (`status = 'deleted'`), which is unsafe for real personal/family memories, financial loans, and future health/household data.

## Decision
Use **Android Room** backed by **SQLCipher (`net.zetetic:sqlcipher-android`)** with a per-install data encryption key wrapped by **Android Keystore**, disabling Android Auto-Backup (`android:allowBackup="false"` / explicit backup exclusion rules) for unencrypted exports.

## Reasoning
1. Preserves the exact relational schema invariants proven in POC v0.1 (`drafts`, `records`, `audit`, `op_outbox`).
2. Protects local offline data at rest against casual device extraction or rooted filesystem reads.
3. Supports hard deletion (`DELETE` + `PRAGMA secure_delete = ON` + `VACUUM` policy) alongside sync tombstones and user-initiated encrypted export.

## Alternatives Considered
- **Plaintext Room/SQLite:** Unacceptable for personal diary/loan/family privacy.
- **Jetpack Security `EncryptedFile` only:** Lacks relational queries, indexing, and transactional `BEGIN IMMEDIATE` guarantees.
- **Realm / ObjectBox:** Proprietary/vendor lock-in and heavier binary footprint.

## Limitations & Licensing
- **Limitations:** Adds ~2–4 MB native `.so` libraries per ABI (mitigated with ABI splits / App Bundle) and slight DB open latency on budget devices (must be benchmarked in V0.2). Keystore loss on factory reset requires authenticated server sync or explicit user recovery key.
- **Licensing:** `sqlcipher-android` uses **BSD-style open-source license** (requires preserving copyright/license notice in app attribution; no viral GPL copyleft).
- **Operating Cost:** \$0 licensing cost.
