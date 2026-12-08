# Functional requirements and scope

Status: proposed baseline; priorities below are implementation recommendations, not a commitment to release dates.

| ID | Capability | Phase | Acceptance signal |
|---|---|---|---|
| ML-01 | Private diary, notes, reminders and recurring obligations (occasions, money lent, recharges, insurance) | MVP | Create, edit, complete, snooze, delete; recurrence and timezone tests; local privacy controls |
| ML-02 | Missed reminder replanning | MVP | Suggest a new slot without silently changing commitments |
| ML-03 | Shared family grocery/task lists, timestamps, membership | MVP | Explicit membership, scoped access, conflict handling and revocation tests |
| ML-04 | Offline-first basic lists and reminders | MVP | Durable local changes; reconnect sync, retries, no duplicate operations |
| ML-05 | AI assistant for user-confirmed suggestions from authorized notes/tasks | MVP | Explain source/context, approval before persistence, no cross-user retrieval |
| ML-06 | Free private family chat and family-only photo sharing | Pilot extension | Membership and consent enforced; separate private media permissions; moderation/reporting controls |
| ML-07 | Opt-in chat analysis for useful task suggestions and feature discovery | Pilot extension | Explicit participant consent; suggestions only; product feature changes go through review and release |
| ML-08 | Trip planning, itineraries, hobbies-to-skill pathway, device-aware assistance | Later | User confirms travel plans; optional device metadata; no background surveillance |
| ML-09 | Shopping/deal alerts and partner recommendations | Later | Opt-in monitoring, transparent sponsorship, verify prices; no automatic purchases |
| ML-10 | Health records archive, prescription extraction/explanation, nearby services, blood donation suggestions | Later, gated | Separate consent and retention; clinician verification; no diagnosis, dosing decisions or unsafe advice |
| ML-11 | Screen-time coaching and suspicious-link screenshot analysis | Later, gated | Consent-based device access; explain uncertainty; no automatic execution of links |
| ML-12 | Family dreams, contribution tracking, emergency cash planning, bank holiday reminders | Later, gated | Ledger for planning only; no custody, transfer or lending; verified sources |
| ML-13 | Lost-device response, AI morphing protection and recovery assistance | Later, gated | Account/session revocation; platform-supported recovery; no promise to locate or prevent all abuse |
| ML-14 | Family-to-family collaboration | Future | Separate trust boundaries, invitations, granular revocation and abuse controls |
| ML-15 | Companion hardware/product line | Future research | Validate user need, feasibility, lifecycle and security before manufacturing |

## Cross-cutting requirements
Personal-only items never automatically become family-visible. Visibility changes require explicit action. Provide export and deletion workflows, accessible settings, notification controls, retention choices, audit events and secure recovery. Replanning must account for quiet hours and local time. Do not expose hidden items through notifications, summaries or shared search. Data and AI actions must respect permissions on every request, including offline sync.

## Open decisions
Final MVP size, minimum supported OS, identity/recovery methods, AI providers, hosting, storage, encryption design, family role model, age policy, chat encryption/AI tradeoff, performance targets and launch jurisdiction review remain to be decided.
