# Security, Privacy, and Responsible AI Threat Model (V0.2 Baseline)

> **Status:** Living V0.2 engineering threat model aligned with Product Baseline V1.1 (December 2026). This is a technical engineering baseline — not formal legal certification. Independent India legal/DPDP review and penetration testing remain mandatory gates before pilot launch.

---

## 1. Foundational Non-Negotiables

- **Synthetic Data Only Until Pilot:** Zero real personal, medical, or financial records in source control, tests, logs, or screenshots.
- **Confirmed by You (`ML-05`):** AI drafts, shared Android intents, and voice transcripts never persist into confirmed memory without explicit user confirmation.
- **No Secret Leakage:** All API keys, runtime databases (`*.sqlite*`, `*.db`), keystores, and `android/local.properties` remain untracked and scanned on every PR by GitHub Actions CI.
- **Excluded Networking:** Trusted Circles, cross-family graphs, public feeds, followers, and discoverable profiles are permanently banned across architecture and code.

---

## 2. V0.2 Surface Threat Matrix & Mitigations

| Attack / Risk Vector | Component / Path | V0.2 Control Status | Engineering Mitigation & Verification |
|---|---|---|---|
| **Local Device Physical Access / Unencrypted Dump** | Android SQLite storage (`momo_vault.db`) | **Implemented (Dev/Eval)** | Encrypted via `SQLCipher 4.6.1` + `Room 2.7.1`, passphrase wrapped by Android Keystore AES/GCM (`VaultKeyManager.kt`), `android:allowBackup="false"`, restrictive `data_extraction_rules.xml`, and `momo_vault.db` non-plaintext header verification on `Pixel_6`. |
| **Sensitive Text Leakage in Logcat / Telemetry** | Logging & AI Telemetry | **Implemented** | `PrivacyLogger.kt` enforces an explicit safe-key allowlist (`opId`, `operation`, `recordId`, `outcome`, `tier`) and drops raw titles, amounts, notes, and user text. |
| **Lock-Screen Notification Shoulder-Surfing** | Local reminder notifications (`ReminderScheduler.kt`) | **Implemented** | Notification payload uses generic privacy-safe copy (`"You have a scheduled MOMO Life reminder"`) — never renders financial amounts or private record titles on lock screens. |
| **Malicious / Oversized `ACTION_SEND` Share Sheet Payloads** | `MainActivity` (`ACTION_SEND`) & `CaptureConfirmScreen` | **Implemented** | `MomoViewModel.sanitizeExternalText()` strips control characters, normalizes whitespace, truncates at `2,000` chars, routes into `reparseDraft()` only (never auto-saves), and runs prompt-injection checks (`MomoLifeV02Test`). |
| **Prompt Injection & Unsafe Automation** | `DeterministicMockIntelligenceProvider` (`IntelligenceCore.kt`) | **Implemented (Deterministic)** | Explicit refusal of bypass-confirmation commands, bulk wipe requests, cross-owner data access, and medical dosing advice; surfaced via `aiSafetyNotice` banner and blocked from confirmation (`100%` refusal across benchmark adversarial cases). |
| **Offline Replay, Split-Brain & Race Conditions** | `SyncOutboxEntity` / `OfflineSyncEngine.kt` & `experiments/sync-backend-v0.2` | **Implemented (Spike)** | Client generates unique `opId` per mutation (`SyncOutboxDao`, Room `MIGRATION_1_2`). Server `sync_operations` enforces `op_id PRIMARY KEY` idempotency and optimistic `base_version` checks (`409 Conflict`). Tested across Android JUnit & FastAPI `11/11` suite. |
| **Cross-Owner / Revoked Session Access** | `experiments/sync-backend-v0.2` (`store.py`, `main.py`) | **Implemented (Spike)** | Object-level `owner_id` filtering on every query/mutation, SHA-256 token lookup, `POST /api/sessions/revoke` checking `revoked_at`, plus CORS/cross-origin blocks (`test_02`, `test_07`, `test_08`). |
| **Right to Portability & Erasure (India DPDP Alignment)** | `MemoryScreen` / `LifeRepository` / Sync Backend | **Implemented (Local Preview + Hard Purge)** | Portable JSON export (`exportPortableJson()`, `GET /api/records/export`) + `purgeRecordPermanently()` / `DELETE /api/records/{id}/purge` removing record, draft receipt, outbox payloads, and redacting audit details (`MomoLifeV02Test`). |
| **Wrong-Target Reminder Mutation** | `TodayScreen` / `MomoAiScreen` | **Implemented** | `replanTargetId` tracked explicitly in `SavedStateHandle`; sheets and AI cards display target title/date before confirmation; dismissing changes zero records (`TodayReplanUiTest`, `PersonalMvpUiTest`). |
| **Voice Transcript Spoofing / Permission Creep** | Speech capture hook (`RecognizerIntent`) | **Implemented (Intent-based)** | Delegates to system `RecognizerIntent.ACTION_RECOGNIZE_SPEECH` without requesting invasive `RECORD_AUDIO` runtime permissions; graceful fallback notice when offline speech provider is unavailable. |
| **Static Hardcoded POC Tokens & Plaintext POC SQLite** | `experiments/poc-v0.1/` | **Known Legacy Limitation** | Frozen loopback-only POC reference (`demo-a-token`, `demo.sqlite3`). Strictly prohibited in production; never expose `poc-v0.1` to external networks. |

---

## 3. Mandatory Release Gates (Before Phase 2 Pilot Users)

1. Replace static/synthetic tokens in `sync-backend-v0.2` with real authentication (passkeys/OTP, short-lived signed tokens, secure account recovery).
2. Wire Android `SyncTransport` over mutual/pinned TLS to a live PostgreSQL-backed deployment with Row-Level Security verification.
3. Resolve Family P1 chat architecture (`ADR` for E2EE messaging vs consent-scoped Intelligence Core extraction).
4. Complete physical smartphone matrix across India OEM Android builds (Doze alarms, HyperOS/ColorOS/OneUI battery savers, reboot recovery, physical TalkBack).
5. Independent security review + India DPDP legal/compliance sign-off and trademark clearance.

Report vulnerabilities privately to authorized **MOMO IT TECHNOLOGIES** leadership (`momoit.technologies@gmail.com`). Never post sensitive findings or real records in public issues.
