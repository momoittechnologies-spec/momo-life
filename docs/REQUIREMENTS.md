# Functional requirements and scope (V1.1 baseline)

Status: V1.1 product baseline aligned on 9 December 2026; priorities below are engineering and product requirements, not a commitment to commercial release dates.

## Ecosystem modules (V1.1)

| Module | Scope summary |
|---|---|
| **MOMO Life Personal** | Private diary, structured memory, reminders, recurring obligations, offline-first personal organization |
| **MOMO Life Family** | Free private family messaging, family-only media, shared household lists/tasks, explicit household membership |
| **MOMO Life Business** | Future gated commercial/partner discovery and verified service referrals (no custody or unlicensed intermediation) |
| **MOMO Life Devices** | Device-compatible OS scheduling/share/voice hooks now; dedicated companion hardware only after separate feasibility & investment gates |
| **MOMO Life Intelligence Core** | Permission-aware, user-confirmed AI drafting/suggestions and strictly consent-based chat analysis (Telugu & English first) |

## Functional requirements

| ID | Module | Capability | Phase | POC v0.1 status | Acceptance signal |
|---|---|---|---|---|---|
| ML-01 | Personal | Private diary, notes, reminders and recurring obligations (occasions, money lent, recharges, insurance) | MVP (P0) | Partial text/SQLite subset (`memory`, `task`, `renewal`, `loan`; no recurrence) | Create, edit, complete, snooze/reschedule, delete; recurrence and timezone tests; encrypted local privacy controls |
| ML-02 | Personal / Intelligence Core | Missed reminder replanning | MVP (P0) | Not implemented (`GET /api/due` list only) | Suggest a new slot respecting quiet hours without silently changing commitments |
| ML-03 | Family | Shared family grocery/task lists, timestamps, membership | MVP / P1 | Not implemented | Explicit membership, scoped access, conflict handling and revocation tests |
| ML-04 | Personal / Family | Offline-first basic lists and reminders | MVP (P0) | Local single-node SQLite only (no sync) | Durable encrypted local changes; operation-ID sync, retries, conflict policy, no duplicate operations |
| ML-05 | Intelligence Core | AI assistant for user-confirmed suggestions from authorized notes/tasks | MVP (P0) | Deterministic keyword draft stub only (`parse()`) | Explain source/context, ambiguity flags, approval before persistence, no cross-user retrieval |
| ML-06 | Family | Free private family chat and family-only photo sharing | Pilot extension (P1) | Not implemented | Free core family messaging; membership and consent enforced; separate media permissions; moderation/reporting controls |
| ML-07 | Family / Intelligence Core | Consent-based opt-in chat analysis for useful task suggestions and feature discovery | Pilot extension (P1) | Not implemented | Explicit per-participant consent; suggestions only; product changes go through review and release |
| ML-08 | Personal / Devices | Trip planning, itineraries, hobbies-to-skill pathway, device-aware assistance | Later (P2) | Not implemented | User confirms travel plans; optional device metadata; no background surveillance |
| ML-09 | Business | Shopping/deal alerts and transparent partner recommendations | Later (P2) | Not implemented | Opt-in monitoring, transparent sponsorship, verify prices; no automatic purchases |
| ML-10 | Personal / Family | Health records archive, prescription extraction/explanation, nearby services, blood donation suggestions | Later, gated (P2) | Not implemented | Separate consent and retention; clinician verification; no diagnosis, dosing decisions or unsafe advice |
| ML-11 | Personal / Devices | Screen-time coaching and suspicious-link screenshot analysis | Later, gated (P2) | Not implemented | Consent-based device access; explain uncertainty; no automatic execution of links |
| ML-12 | Personal / Family | Family dreams, contribution tracking, emergency cash planning, bank holiday reminders | Later, gated (P2) | Not implemented | Ledger for planning only; no custody, transfer or lending; verified sources |
| ML-13 | Devices / Security | Lost-device response, AI morphing protection and recovery assistance | Later, gated (P2) | Not implemented | Account/session revocation; platform-supported recovery; no promise to locate or prevent all abuse |
| ML-15 | Devices | Companion hardware/product line | Future research (P3) | Not implemented | Validate user need, feasibility, lifecycle and security before manufacturing |

## Permanently excluded scope (V1.1)

The following capabilities are **permanently excluded** from MOMO Life and must not be designed, prototyped, or scheduled into any phase:

- **ML-14 (Deprecated / Removed): Family-to-family collaboration / cross-family networking** — permanently excluded.
- **Trusted Circles** — permanently excluded.
- **Public social feeds, public user/family profiles, followers, and community networking** — permanently excluded.

## Foundational & cross-cutting requirements

- **Privacy & tenancy isolation:** Personal-only items never automatically become family-visible. Visibility changes require explicit user action. Server-side and local authorization checks must enforce tenant/owner boundaries on every request, including offline sync.
- **User control:** Provide explicit draft review before saving, data export, permanent deletion workflows (beyond tombstones), accessible settings, notification controls, retention choices, audit events, and secure account recovery.
- **Offline functionality & device compatibility:** Design for India's heterogeneous Android ecosystem (low/mid-tier devices, intermittent connectivity, OEM background restrictions, timezone/Doze behavior). Replanning must account for quiet hours and local time.
- **Localization:** Support **Telugu** and **English** as initial pilot languages across UI, capture/parsing, speech/share spikes, and AI evaluation harnesses.
- **Security & confidentiality:** Do not expose hidden items through notifications, summaries, logs, or shared search. No real personal/family data or hardcoded secrets in source control.

## Open decisions

Final MVP scope freeze, minimum supported Android/OS versions, identity/recovery methods, approved AI providers and budgets, hosting, encrypted local storage design, family role model, age policy, chat encryption vs. consented server/on-device AI architecture, performance SLIs, and India legal/DPDP jurisdiction review remain to be finalized through V0.2 spikes and ADRs.
