# 20-Screen Specifications & State Matrix (V0.2 Visual Gate)

Aligned with **MOMO Life Master Directive Sections 9–17, 24, and 26** and **Product Baseline V1.1**.

## 1. Navigation Architecture (Section 9)
Five-destination structure evaluated in the visual prototype:
1. **Today (`ఈ రోజు`)** — Personalised daily brief, upcoming responsibilities, quick capture.
2. **Memory (`మెమరీ`)** — Search, confirmed records, historical notes, loans, renewals, privacy scope.
3. **MOMO AI** — Central conversational & voice capture hub (no generic robot avatar; Numeral-1 intelligence symbol).
4. **Family (`కుటుంబం`)** — Clearly labelled **Future P1 Preview** (zero cross-family/social feeds).
5. **Me (`నేను`)** — Profile, AI personality, privacy controls, settings, export & permanent deletion.

## 2. The 20 High-Fidelity Screen Concepts (Section 26)

| # | Screen | Navigation | Key Elements & Purpose |
|---|---|---|---|
| 01 | **Splash screen** | None (auto-transitions) | Clean Numeral-1 emblem centered optically (`1.45s` / `0.55s` reduced-motion) automatically transitioning to Welcome (new user) or Today (returning user). No duplicated tagline, no CTA button, no bottom nav. |
| 02 | **Welcome screen** | None | Calm privacy-first positioning with primary `Continue` CTA (no bottom nav). |
| 03 | **Language selection** | None | English & Telugu (`తెలుగు`) immediate toggle with live script preview and IST/INR localization note (no bottom nav). |
| 04 | **Onboarding** | None | Preferred name, what matters most, companion style, privacy pledge—no bottom nav, long forms, or premature permissions. |
| 05 | **Today dashboard** | Today | Personal greeting, IST date, daily AI briefing distinguishing confirmed facts vs suggestions vs pending actions, due reminders, calm empty state. |
| 06 | **MOMO AI chat** | MOMO AI | Text input, voice & attachment entry points (clearly marked demo-only until wired), streaming/processing/retry/offline indicators, editable confirmation cards, source snippets. |
| 07 | **Voice interaction concept** | MOMO AI | Restrained Numeral-1 voice orb, bilingual TE/EN transcript preview, explicit demo indicator (no false live-mic claim). |
| 08 | **Capture and confirmation** | MOMO AI | Capture -> Understand -> Verify -> Confirm flow; ambiguity banner when relative dates exist; never auto-saves. |
| 09 | **Memory overview** | Memory | Instant search, category filters (`Renewal`, `Loan`, `Task`, `Memory`), clear distinction between Confirmed Facts, Unconfirmed Drafts, Historical, and Private vs Family-visible. |
| 10 | **Memory detail** | Memory | Full record detail, original source text, optimistic version, edit/delete actions, explicit privacy lock (`Private · Only You`). |
| 11 | **Reminder detail** | Today / Memory | Complete lifecycle (`Schedule`, `Complete`, `Snooze`, `Reschedule`, `Cancel`), transparent UTC/IST explanation. |
| 12 | **Adaptive replanning** | Today | Non-judgmental missed-reminder slot suggestion respecting quiet hours (`22:00–07:00 IST`); requires explicit approval. |
| 13 | **Action Centre** | Today | Single prioritized queue of pending drafts, due items, and suggested actions—prevents notification fatigue. |
| 14 | **Family concept** | Family (P1) | Clearly labelled **Future P1 Preview**: free private family chat, shared groceries/tasks, family calendar, private photos, goals, and consent-based chat-to-action suggestions. |
| 15 | **Personal profile** | Me | Preferred name, AI communication tone, memory summary counts, usage/plan placeholder. |
| 16 | **Privacy controls** | Me | Plain-language permissions, AI consent toggles, JSON/human-readable export, permanent deletion (`Hard Purge`), zero hidden menus. |
| 17 | **Settings** | Me | Language, Light/Dark theme, notifications/quiet hours, Elderly Comfort accessibility, device info, secure recovery. |
| 18 | **Dark mode** | System-wide | `#0B0724` / `#100B35` dark canvas validation using WCAG-checked accents and dark-surface brand lockups. |
| 19 | **Tablet or foldable layout** | Adaptive | `WindowSizeClass` Medium/Expanded dual-pane workspace (Navigation Rail + Today/Memory left + MOMO AI/Draft Review right). |
| 20 | **Offline and error states** | System-wide | Interactive showcase of all 10 mandatory Section 24 screen states. |

## 3. Mandatory Screen States Matrix (Section 24)
Every implemented V0.2 screen must explicitly handle:
1. Initial loading · 2. Empty content · 3. Successful operation · 4. Error · 5. Retry · 6. Offline operation · 7. Permission denied · 8. Disabled / demo-only functionality · 9. Partial data (e.g., ambiguous date / missing amount) · 10. Confirmation required.

## 4. UI/UX Justification (Section 6 Alignment)
- Avoids multi-card dashboard clutter, excessive gradients behind text, generic robot avatars, social feed tropes, and decorative illustrations.
- Uses Midnight Indigo (`#1A0F5C`) and Intelligence Violet (`#6A00FF`) as calm anchors, reserving Pink/Orange strictly for Family/Care and Due-Action cues.
