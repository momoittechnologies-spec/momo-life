# MOMO Life

**One Life. Live It Better.**

Private AI-powered personal and family life companion initiative by **MOMO IT TECHNOLOGIES**.
Current baseline: **Product Baseline V1.1 / Engineering POC v0.1** (9 December 2026). Product name remains provisional; trademark clearance is pending.

MOMO Life aims to help individuals and families in India (initially **Telugu** and **English**) remember, organize, communicate, and act on everyday commitments through a privacy-first, offline-capable companion.

## Ecosystem architecture (V1.1)

The V1.1 product baseline defines five aligned modules:

1. **MOMO Life Personal** — private diary, structured memory, reminders, recurring obligations, and life organization.
2. **MOMO Life Family** — free private family messaging, explicit household spaces, and shared household tasks/lists.
3. **MOMO Life Business** — gated future capabilities for household-relevant commercial/partner workflows (no custody or unlicensed intermediation).
4. **MOMO Life Devices** — future companion hardware/device integrations (post-validation research only).
5. **MOMO Life Intelligence Core** — permission-aware, human-confirmed AI assistance and consent-based conversation analysis.

**Permanently excluded scope:** Trusted Circles, cross-family networking, public social feeds, followers, and community networking are permanently excluded from MOMO Life.

## Current status

- **Phase:** Engineering proof of concept (`experiments/poc-v0.1/`), imported for baseline verification and V0.2 spike planning.
- **Not production-ready:** No commercial launch, production deployment, approved final stack, or compliance certification exists yet.

## Imported engineering prototype (`experiments/poc-v0.1/`)

The directory [experiments/poc-v0.1/](experiments/poc-v0.1/README.md) contains an imported local, synthetic-only Python 3 + SQLite + HTML/CSS/JS reference prototype demonstrating:

- `POST /api/capture` -> deterministic keyword parsing into a `pending` draft (not saved as a record until confirmed).
- `POST /api/drafts/{id}/confirm` and `/reject` -> human-in-the-loop confirmation with explicit ISO 8601 timezone validation and transactional idempotency.
- `GET /api/records`, `GET /api/due`, `GET /api/records/{id}`, `PATCH /api/records/{id}` -> owner-filtered queries (`demo-a` / `demo-b`), optimistic locking (`version`), and lifecycle actions (`edit`, `complete`, `cancel`, `reschedule`, `delete` tombstone).
- Support for basic English and Telugu vocabulary, INR paise amounts, and UTC storage with IST UI display.

### Run and test the prototype locally (Windows PowerShell)

```powershell
cd experiments/poc-v0.1
py -3 -m unittest discover -s tests -v
py -3 -W error -m unittest discover -s tests -v
node --check app/ui.js
py -3 app/server.py
```

Then open `http://127.0.0.1:8765/` locally (loopback-only; do not expose publicly or over a LAN). Runtime SQLite files (`demo.sqlite3`) and `__pycache__/` are excluded via `.gitignore`.

### Explicit prototype limitations

- **Deterministic parser only, not AI:** Uses simple English/Telugu keyword and regex matching; does not run an LLM or speech model, and never auto-confirms records.
- **Public demo selectors, not real authentication:** `Bearer demo-a-token` and `Bearer demo-b-token` are hardcoded fictional profile selectors to test logical owner isolation; anyone on the local machine can switch profiles.
- **Unencrypted local storage and tombstone deletion:** `demo.sqlite3` is unencrypted; `delete` sets a `deleted` tombstone status rather than performing cryptographic/physical erasure or export.
- **No push/OS notifications:** `GET /api/due` only lists active records whose confirmed `due_at` is at or before current server UTC time; no Android `AlarmManager`/`WorkManager` or background delivery exists yet.
- **No offline sync or family features:** Single-machine local SQLite only; no operation-ID sync, conflict resolution across devices, family messaging, shared lists, or consent grants.
- **Browser smoke check unverified in restricted environments:** `experiments/poc-v0.1/tests/browser_smoke.py` requires Playwright and Chromium installed separately (`playwright` is not included in the zero-dependency standard-library backend).

## Documentation

- [Product vision](docs/PRODUCT_VISION.md)
- [Requirements (V1.1)](docs/REQUIREMENTS.md)
- [Architecture (candidate design)](docs/ARCHITECTURE.md)
- [Security and privacy](docs/SECURITY.md)
- [Roadmap and QA (V1.1)](docs/ROADMAP.md)
- [Business model and partnerships](docs/BUSINESS_MODEL.md)
- [Brand Identity V2.0 Audit](docs/brand/BRAND_IDENTITY_V2.md)
- [MOMO Life Design System V1](docs/design-system/MOMO_LIFE_DESIGN_SYSTEM_V1.md)
- [20-Screen Specifications (V0.2)](docs/design-system/SCREEN_SPECIFICATIONS_V0.2.md)
- [Accessibility & Multilingual Spec](docs/design-system/ACCESSIBILITY_SPEC.md)
- [Architecture Decision Records](docs/adr/README.md)
- [Android Environment Readiness](docs/engineering/ANDROID_ENV_READINESS.md)
- [Engineering Feasibility Report & V0.2 Plan](docs/engineering/V0.2_FEASIBILITY_AND_PLAN.md)
- [QA Test Results & Risk Register](docs/qa/QA_TEST_RESULTS_AND_RISK_REGISTER.md)
- [POC v0.1 architecture & API contract](experiments/poc-v0.1/docs/architecture-and-api.md)

## Working principles

Human control, consent, minimal data, private by default, useful offline behavior, privacy/security by design, and evidence before expansion. Never commit live family records, credentials, runtime databases, or production exports. Use synthetic fixtures only. Review all changes through pull requests on feature/chore branches; do not push directly to `main`.

Proprietary project; no open-source license granted.
