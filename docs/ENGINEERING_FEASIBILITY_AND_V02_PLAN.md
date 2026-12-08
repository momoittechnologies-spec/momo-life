# Engineering Feasibility Report & Proposed V0.2 Implementation Plan

**Project:** MOMO Life (*One Life. Live It Better.*) — MOMO IT TECHNOLOGIES  
**Baseline:** Product Baseline V1.1 / Engineering POC v0.1  
**Date:** 9 December 2026  
**Status:** Initialisation complete; awaiting founder approval before committing/pushing `chore/import-poc-v0.1` or starting V0.2 implementation.

---

## 1. Repository Audit Report

### 1.1 Repository & Git State (Pre-Import Inspection)
- **Remote:** `origin` -> `https://github.com/momoittechnologies-spec/momo-life.git`
- **Default branch:** `main` at commit `c50ab0898e8ed0b9a956f1b2523980d9ded73254` (`docs: initialize .gitignore`, 8 commits total from 8 December 2026, authored by `Mohan Damerla | MOMO IT TECHNOLOGIES <momoit.technologies@gmail.com>`).
- **Development branch:** `chore/import-poc-v0.1` was already created locally pointing to `c50ab0898e8ed0b9a956f1b2523980d9ded73254` and checked out with a clean working tree.
- **Git identity audit finding:** Global Git config on this workstation (`C:/Users/Mohan/.gitconfig`) is set to `MANA Tours & Travels <manatoursandtravels@gmail.com>`, which differs from the MOMO IT TECHNOLOGIES author identity in `main`. Before creating commits in `momo-life`, configure repository-local `user.name` and `user.email`.
- **Branch protection & workflow:** Direct pushes to `main` are restricted by project policy; all work remains on `chore/import-poc-v0.1` pending founder review.

### 1.2 Prototype Import & Hygiene Audit (`experiments/poc-v0.1/`)
- **Source inspected (unmodified):** `D:\antigravity projects\MOMO Life\MOMO_Life_Engineering_POC_v0.1`
- **Imported files (15):** `.gitignore`, `README.md`, `app/core.py`, `app/index.html`, `app/schema.sql`, `app/server.py`, `app/style.css`, `app/ui.js`, `assets/logo.png`, `docs/ANTIGRAVITY_HANDOFF.md`, `docs/architecture-and-api.md`, `docs/browser-results.txt`, `docs/test-results.txt`, `tests/browser_smoke.py`, `tests/test_api.py`.
- **Excluded runtime/generated artifacts:** `demo.sqlite3`, `app/__pycache__/`, `tests/__pycache__/`, and `*.pyc`.
- **Data & secret hygiene check:**
  - Verified zero hardcoded API keys, credentials, or real personal/family records in source files.
  - Verified `assets/logo.png` (1,176,924 bytes) contains standard PNG chunks (`IHDR`, `caBX`, `IDAT`, `IEND`) and only synthetic C2PA image provenance metadata (no personal EXIF/location data).
  - Demo profiles (`demo-a`, `demo-b`) and tokens (`demo-a-token`, `demo-b-token`) are explicitly documented synthetic selectors.

### 1.3 `ResourceWarning` Investigation & Fix
- **Root cause:** In `experiments/poc-v0.1/tests/test_api.py`, `API.req()` opened 2xx responses inside `with urllib.request.urlopen(...) as f:`, which closed cleanly, **but** handled `urllib.error.HTTPError` via `except urllib.error.HTTPError as e: return e.code, json.load(e)` without closing `e`. In Python 3.14, `HTTPError` holds an unclosed file/socket wrapper (surfacing `ResourceWarning: Implicitly cleaning up <HTTPError ...>` in `test_01`, `test_05`, `test_06`, `test_09`, and `test_17`).
- **Fix applied:** Wrapped `e` in `with e:` inside `API.req()` in `experiments/poc-v0.1/tests/test_api.py`. Application runtime behavior in `app/` was unchanged.
- **Verification (Python 3.14.3, Node v20.20.0):**
  - `py -3 -W error -m unittest discover -s tests -v`: **20/20 tests passed in 2.080s** with zero warnings (even with warnings escalated to errors).
  - `node --check app/ui.js`: **exit code 0** (valid JavaScript syntax).
  - `tests/browser_smoke.py`: **Not run** (`ModuleNotFoundError: No module named 'playwright'`; matches prior environment limitation recorded in `experiments/poc-v0.1/docs/browser-results.txt`).

---

## 2. Technical Assessment of POC v0.1

### What is genuinely validated
1. **Human-in-the-loop state separation:** `drafts` and `records` are distinct tables; captures never enter confirmed memory without explicit `POST /api/drafts/{id}/confirm`.
2. **Idempotent confirmation & optimistic concurrency:** `records.draft_id` has a `UNIQUE` constraint and `confirm()` runs inside `BEGIN IMMEDIATE`, returning the existing record on replay; `PATCH /api/records/{id}` enforces integer `version` checks (409 on stale writes).
3. **Timezone & currency discipline:** `due_at` rejects naive datetimes and stores UTC ISO 8601 strings; monetary amounts use integer `amount_paise` (`0..10^12`), preventing floating-point rounding drift.
4. **Defensive HTTP baseline (loopback):** Host/Origin checks deny cross-origin requests (403), strict body length (`<= 20000`) and content-type (`application/json`) validation, CSP headers, and parameterized SQL queries.

### What is NOT implemented / simulated only
- **Intelligence Core:** `parse()` is a deterministic keyword/regex matcher (16 keywords across English/Telugu, `₹`/`Rs`/`INR` regex, ISO 8601 regex). It cannot parse natural-language Telugu/English dates ("tomorrow", "next Friday", "రేపు"), handle transliterated Tanglish/Tenglish, or provide grounded LLM reasoning.
- **Authentication & encryption:** `TOKENS` are public hardcoded selectors; `demo.sqlite3` is plaintext SQLite.
- **Deletion & export:** `delete` writes `status = 'deleted'` (tombstone) and logs an audit row, without permanent erasure, retention purge, or user data export.
- **Offline sync, recurrence, reminders, Family chat:** None implemented.

---

## 3. Known Issues & Risk Register

| ID | Category | Severity | Likelihood | Issue / Risk | Mitigation / Gate |
|---|---|---|---|---|---|
| R-01 | Security | Critical | High (if misused) | POC uses public static Bearer tokens and plaintext SQLite (`demo.sqlite3`). | Keep POC strictly local/synthetic. Implement real auth (passkeys/OTP + short-lived tokens) and SQLCipher/Android Keystore before any pilot user data. |
| R-02 | Privacy / Compliance | High | Medium | Tombstone-only deletion does not satisfy user erasure expectations or India DPDP Act data-principal rights. | Build verifiable export + hard purge + backup-expiration policy before Phase 2/3. |
| R-03 | Reliability (India Android) | High | High | Indian OEM Android skins (Xiaomi HyperOS/MIUI, Realme/OPPO ColorOS, Vivo Funtouch, Samsung OneUI) aggressively kill background services and delay reminders in Doze mode. | Run real-device spike in V0.2 testing `WorkManager` + `AlarmManager` (`setExactAndAllowWhileIdle` vs inexact fallback), reboot recovery, and OEM battery guidance. |
| R-04 | AI / Localization | High | High | Telugu script, code-mixed Telugu-English ("Tenglish"), voice accents, and relative dates ("రేపు సాయంత్రం") are error-prone in general LLMs and regex parsers. | Build a 100-case synthetic benchmark (50 TE + 50 EN) in V0.2; never auto-confirm inferred dates; flag ambiguity explicitly. |
| R-05 | Privacy vs. AI Architecture | High | Medium | E2EE family chat conflicts with server-side AI analysis (`ML-06` vs `ML-07`). | Choose explicit architecture in an ADR: either E2EE chat with opt-in on-device/user-submitted snippet analysis, or household-scoped TLS + encrypted-at-rest chat with per-participant consent. |
| R-06 | Offline Sync | High | Medium | Multi-device edits, offline deletions, and household membership revocation create split-brain and stale-cache exposure risks. | Design op-ID idempotent outbox, monotonic server revisions, and immediate local wipe on membership revocation. |
| R-07 | QA / Tooling | Medium | High | `browser_smoke.py` cannot execute without Playwright + Chromium in restricted environments. | Document manual/CI headless verification step and run UI smoke check in an authorized CI or local dev environment. |
| R-08 | Legal / Brand | Medium | Medium | "MOMO Life" trademark clearance and India legal/DPDP review are still pending. | Gate any public store listing or pilot outside founder/family on trademark & legal sign-off. |
| R-09 | Git Governance | Low | High | Local Git global author (`MANA Tours & Travels`) mismatches MOMO IT TECHNOLOGIES; branch protection on `main` not yet enabled. | Set repo-local `git config user.name` / `user.email` and configure GitHub branch protection on `main`. |

---

## 4. Recommended Technology Stack (With Justification)

No stack is locked until the V0.2 ADRs are approved, but based on **India primary market realities**, **Telugu + English UX**, **offline-first privacy**, **reliable local reminders**, and the **5-module V1.1 ecosystem**, the recommended candidate stack is:

| Layer | Recommendation | Justification | Alternative considered |
|---|---|---|---|
| **Mobile Client (Personal & Family)** | **Kotlin Native Android (Jetpack Compose)** | In India, Android dominates household device share across budget and mid-tier phones. Native Kotlin gives direct, predictable access to `Room` + **SQLCipher**, **Android Keystore**, `WorkManager` / `AlarmManager`, Android **Share Sheet**, speech/IME integration for Telugu/English, smaller APK footprint, and clean future integration with `MOMO Life Devices`. | React Native / Flutter: faster iOS parity, but bridges complicate SQLCipher/AlarmManager/OEM battery edge cases and add runtime overhead on 3-4 GB RAM devices. (KMP can share domain/sync logic later if iOS is added.) |
| **Local Persistence** | **SQLite via Room + SQLCipher (Android Keystore-backed keys)** | Preserves exact relational semantics already proven in POC v0.1 (`schema.sql`), guarantees offline durability, and adds hardware-backed encryption at rest. | Plaintext SQLite / Hive / Realm: plaintext violates security baseline; proprietary engines add lock-in. |
| **Backend API & Sync Core** | **TypeScript (Node/Fastify or Hono) OR Python (FastAPI)** behind TLS | POC v0.1 already proves domain semantics in Python; FastAPI (or TypeScript/Zod) provides strict schema validation, async I/O, low operational cost, and clean boundary separation for `Intelligence Core`. Recommend **Python (FastAPI)** if maximizing reuse of AI/NLP evaluation tooling and POC oracle, or **TypeScript** if unifying with a web/admin console. | Go / Rust: higher initial engineering friction for small R&D team; premature before product-market validation. |
| **Primary Cloud Database** | **PostgreSQL** (with Row-Level / tenant-scoped authorization tests) | Strong ACID transactions, relational foreign keys for household/consent/outbox models, JSONB only where appropriate, and zero vendor lock-in. | NoSQL document stores: weaker transactional integrity for idempotent sync, consent grants, and version conflicts. |
| **Free Family Messaging Transport** | **WebSockets / SSE + PostgreSQL-backed durable message log + object storage (signed short-lived URLs for media)** | Keeps operating cost low enough to sustain **free private family chat** (`ML-06`) for India households while preserving strict household-only media access and opt-in `Intelligence Core` hooks. | Per-MAU third-party chat SaaS (Sendbird/Stream): per-user pricing threatens free family chat economics at scale. |
| **Intelligence Core (AI Layer)** | **Provider-agnostic adapter** (local/mock deterministic oracle first; pluggable cloud/small on-device models later) | Enforces strict JSON schema validation, field minimization, prompt-injection isolation, token/cost telemetry, and zero paid-API lock-in before budget approval. | Hardcoding a single proprietary LLM SDK: creates vendor/cost/privacy lock-in and breaks offline/budget controls. |

---

## 5. Engineering Feasibility Analysis

1. **Offline-First Personal MVP (`Personal`):** **High feasibility.** POC v0.1 already validates the core schema and state machine. Moving to Android `Room` + `SQLCipher` + a deterministic client outbox (`op_id`, `base_version`, `client_ts`) is straightforward and handles intermittent Indian mobile connectivity cleanly.
2. **Reliable Reminders on Budget Indian Android Phones (`Personal` / `Devices`):** **Medium feasibility (requires real-device testing).** Standard `WorkManager` is reliable for deferred tasks, while time-sensitive reminders require careful `AlarmManager` handling and Android 13+/14+ `POST_NOTIFICATIONS` / `SCHEDULE_EXACT_ALARM` compliance plus clear, non-intrusive OEM battery optimization guidance. Must be measured on physical devices, not emulators.
3. **Telugu & English Capture + Intelligence Core (`Intelligence Core`):** **Medium feasibility.** Deterministic rules fail on natural phrasing and code-mixed Telugu-English. A hybrid pipeline—on-device fast heuristics/formatting + consent-gated structured LLM extraction with **never auto-confirming ambiguous dates**—is feasible, provided we benchmark against a 100-case synthetic TE/EN dataset and measure per-request token cost.
4. **Free Private Family Messaging + Consent-Based AI (`Family` + `Intelligence Core`):** **Medium-high feasibility if scope stays disciplined.** Excluding Trusted Circles, cross-family networking, and public feeds dramatically simplifies tenancy and abuse surface area—every family space is an isolated private household. The key architectural decision is resolving the E2EE vs. server-side AI tradeoff via explicit ADR before Phase 3.

---

## 6. Proposed V0.2 Engineering Roadmap & Implementation Plan

V0.2 remains an **internal engineering spike** using **synthetic data only**. No production deployment, public release, or paid AI integration occurs without explicit founder approval.

### Workstream A — Governance, ADRs & Stack Lock (Week 1)
- Configure repo-local Git identity and GitHub branch protection on `main`.
- Write ADRs covering: (1) Android stack (`Kotlin/Compose` vs cross-platform), (2) Local encryption (`SQLCipher` + Keystore), (3) Identity/recovery model, and (4) Consent-based chat/AI architecture.
- Keep `experiments/poc-v0.1/` frozen as the behavioral test oracle.

### Workstream B — Android Personal P0 & Device Compatibility Spike (Weeks 2–3)
- Scaffold a separate Android spike module (`experiments/android-spike-v0.2/`):
  - Screens: **Capture**, **Review & Confirm**, **Today / Due**, **Memory Search**, **Record Lifecycle**.
  - Minimal permissions only; add isolated **Android Share Sheet** and **Telugu/English Speech-to-Text** capture spikes.
  - Implement encrypted local `Room` + `SQLCipher` storage matching `schema.sql` invariants.
- **Physical device reminder matrix:** Test notifications across Android 11–15 and at least 2–3 common Indian OEM profiles under Doze, reboot, process death, timezone change, and permission denial. Record measured latency/failure rates (no simulated claims).

### Workstream C — Offline Operation-ID Sync Spike (Weeks 3–4)
- Extend the Python reference server (in a `v0.2` spike folder or test harness) with an idempotent sync endpoint (`POST /api/sync/ops`) using client `op_id`, `base_version`, tombstones, and conflict responses.
- Automated tests covering: duplicate replay, out-of-order delivery, concurrent edits (`409`), and revoked session rejection.

### Workstream D — Intelligence Core Provider Interface & TE/EN Eval Harness (Weeks 4–5)
- Build an isolated AI adapter test harness (mock/deterministic provider active by default; **no live paid API calls without founder budget approval**):
  - Strict JSON schema validation (`kind`, `title`, `due_at`, `amount_paise`, `source_snippet`, `ambiguity_flags`, `confidence`).
  - Prompt-injection test suite (untrusted text attempting to force `confirm`, cross-owner access, or tool execution).
  - Token/latency/cost accounting hooks.
  - Benchmark suite: **50 Telugu + 50 English** synthetic everyday scenarios (insurance renewals, recharges, hand-loans, family occasions, ambiguous relative dates) reporting genuine measured precision/recall and refusal rates.

### V0.2 Exit Gate (Approval Required Before Phase 2 Controlled MVP)
1. All POC v0.1 tests + V0.2 sync, encryption, and AI harness tests pass cleanly.
2. Real-device Android reminder reliability report completed with honest OEM failure/mitigation notes.
3. Measured 50 TE + 50 EN accuracy and projected per-household inference cost report delivered.
4. Threat model updated and reviewed; zero real PII or secrets in repository.
5. Founder sign-off on stack ADR and Phase 2 MVP scope.

---

## 7. V0.2 Pre-Implementation Visual Approval Gate & Supporting Documents

Per founder direction, full native Android implementation waits until the visual identity and 20-screen UX prototype are approved:
- [Brand Identity V2.0 Audit](BRAND_AUDIT_V2.0.md)
- [MOMO Life Design System V2.0](DESIGN_SYSTEM_V2.0.md)
- [Android Environment Readiness & Device Test Protocol](ANDROID_ENV_READINESS.md)
- [Architecture Decision Records (ADR-001 to ADR-005)](adr/README.md)
- Interactive 20-screen Visual Prototype: `design/prototype-v0.2/`

---

## 8. V0.2 Security & Privacy Assessment Summary

1. **Zero secrets & zero live PII:** All V0.2 prototypes and test suites use synthetic personas/records (`demo-a`, `demo-b`, synthetic TE/EN test cases). `local.properties`, `.gradle/`, and signing keystores are excluded via `.gitignore`.
2. **Encryption at rest:** Local Android persistence moves from POC plaintext SQLite to `Room` + `SQLCipher` + Android Keystore (`ADR-002`), with unencrypted Android Auto-Backup disabled.
3. **Human-confirmed Intelligence Core:** No AI model writes directly to confirmed records; all proposals remain drafts until explicit user confirmation, and telemetry omits raw personal/financial/chat text (`ADR-004`).
4. **Space isolation & exclusions:** Personal spaces never leak into Family spaces (`ML-06`/`ML-07` remain P1-gated); Trusted Circles, cross-family networking, public feeds, and followers are permanently excluded.

