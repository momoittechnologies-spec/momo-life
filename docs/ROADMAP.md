# Roadmap and quality gates (V1.1 baseline)

No commercial launch dates, external owners, or production budgets have been approved; sequencing below is proposed.
**Status as of 9 December 2026:** Engineering POC v0.1 (`experiments/poc-v0.1/`) imported and verified (20/20 Python backend API tests passing with zero warnings; synthetic-only deterministic P0 subset). Full mobile/Android app, real authentication, encryption, notifications, offline sync, and AI models remain unimplemented.

| Phase | Deliverables | Exit gate |
|---|---|---|
| 0 Discovery & Baseline | Founder/family interviews, V1.1 baseline alignment, POC v0.1 import & audit, threat model, initial ADRs, trademark review | Confirm priority problems, consent model, V1.1 scope boundaries, and technical feasibility |
| 1a Engineering POC v0.1 (Completed — local spike) | Deterministic capture -> draft -> human confirmation -> SQLite lifecycle (`memory`, `task`, `renewal`, `loan`), English/Telugu keyword stub, owner isolation checks | 20/20 backend API integration tests pass cleanly without warnings (`experiments/poc-v0.1/`) |
| 1b Engineering Spike V0.2 (Proposed next) | Stack ADR, minimal Android UI spike (Personal P0), real device reminder/Doze/OEM reliability matrix, encrypted SQLite/auth spike, offline op-ID sync spike, gated AI test harness (50 EN + 50 TE synthetic cases) | Real-device notification report, sync replay tests, security/encryption spike review, measured AI harness accuracy & cost report, founder approval |
| 2 Controlled MVP (Personal P0) | Auth & recovery, encrypted persistence, reliable notifications, offline sync, audit, permanent deletion/export, opt-in Intelligence Core proposals; internal founder/family use | No critical/high security defects; restore and recovery tested; measurable usefulness in Telugu & English |
| 3 Consented Pilot (Personal + Family P1) | Small India household cohort; free private family chat, shared lists, family-only media, strictly consent-based AI chat analysis | Demonstrated repeat use and trust, independent security review, India privacy/DPDP check, support runbook |
| 4 SaaS & Business Readiness | Pricing validation, legal/privacy sign-off, subscription operations, support, transparent Business partner due diligence | Explicit management GO, no unresolved high-risk issues |
| 5 Ecosystem Expansion (P2) | Evaluate gated Personal/Family/Business features: health archive, goals, trip planning, verified partner services (no cross-family/social networking) | Feature-specific privacy, safety, and regulatory gates |
| 6 MOMO Life Devices Discovery (P3) | Research companion hardware use cases, device compatibility, and unit economics | Validated user need, lifecycle security, and separate investment approval |

*Note: Trusted Circles, family-to-family / cross-family networking, public social feeds, followers, and community networking are permanently excluded from all phases.*

## QA matrix
- **Unit:** recurrence, timezone/IST-UTC conversion, INR paise validation, state transitions, and permissions.
- **Integration:** identity, household membership, idempotent operation-ID sync, retries, and optimistic conflict handling.
- **End-to-end:** private vs. family-shared items, draft review/confirmation, reminder completion, revocation, export/permanent deletion, browser UI smoke tests.
- **Device & OS compatibility (India Android focus):** WorkManager/AlarmManager delivery across Doze, reboot, process death, timezone change, permission denial, and OEM battery savers.
- **Security:** cross-tenant access, prompt/SQL injection, secret scanning, encrypted local storage, session theft, account recovery.
- **Accessibility & Localization:** screen reader, contrast, Telugu and English script rendering, voice/share input evaluation.
- **Reliability:** offline transitions, interrupted sync/notifications, backup restore drills.
- **AI (Intelligence Core):** grounded suggestions with source snippets, refusal of unsafe/unauthorized actions, consent boundaries, and 50 EN + 50 TE accuracy/cost benchmarks.

## Success measures
Track weekly active households, reminder completion rate, missed obligations, coordination time saved, opt-in AI adoption, sync/notification delivery reliability, support burden, and privacy incidents. Set numerical targets after baseline collection. Use consenting cohorts only and avoid collecting unnecessary raw content. Stop or redesign on meaningful privacy harms or poor retention.
