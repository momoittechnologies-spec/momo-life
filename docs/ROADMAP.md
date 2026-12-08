# Roadmap and quality gates

No dates, owners or budget have been approved; sequencing below is proposed. Status as of 8 December 2026: planning baseline, no application implemented.

| Phase | Deliverables | Exit gate |
|---|---|---|
| 0 Discovery | Founder/family interviews, baseline metrics, scoped MVP, brand/trademark review, threat model, ADRs | Confirm priority problems, consent model and feasibility |
| 1 Prototype | Private notes/reminders, recurring tasks, shared lists, offline sync spike, simple AI proposals | Usability and permission-boundary tests pass |
| 2 Controlled MVP | Auth, persistence, notifications, sync, audit, deletion/export, opt-in AI; internal use | No critical security defects; restore and recovery tested; measurable usefulness |
| 3 Consented pilot | Small household cohort, feedback, reliability measurements; evaluate chat/media as separate gated extension | Demonstrated repeat use and trust, independent security review, support process |
| 4 SaaS readiness | Pricing validation, legal/privacy review, subscription operations, support, partner due diligence | Explicit management GO, no unresolved high-risk issues |
| 5 Expansion | Evaluate health archive, goals, trip planning, partner services, family-to-family collaboration | Feature-specific privacy and safety gates |
| 6 Hardware discovery | Research companion device use cases and feasibility | Evidence, unit economics, security lifecycle and separate investment approval |

## QA matrix
Unit: recurrence, timezone and permissions. Integration: identity, membership, sync and retries. End-to-end: private vs shared items, reminder completion, revocation, export/deletion. Security: cross-tenant access, injection, secret scanning, session theft, recovery. Accessibility: screen reader, contrast, localization. Reliability: offline transitions, interrupted notifications, backup restore. AI: grounded suggestions, refusal of unsafe action, consent boundaries and false-positive review.

## Success measures
Track weekly active households, reminder completion, missed obligations, time saved, opt-in adoption, sync/notification reliability, support burden and privacy incidents. Set numerical targets after baseline collection. Use consenting cohorts and avoid collecting unnecessary raw content. Stop or redesign on meaningful privacy harms or poor retention.
