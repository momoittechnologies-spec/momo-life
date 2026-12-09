# MOMO Life — Native Android Personal MVP Review Package (`V0.2-mvp`)

**Date:** 9 December 2026  
**Branch:** `feat/android-personal-mvp`  
**Reviewed Code Commit:** `29cf8c7` (Design Baseline PR #2 open on `feat/v0.3-ui-refinement` at `36c39d3`)  
**Emulator Under Test:** `Pixel_6` (`sdk_gphone64_x86_64`, API 31 / Android 12, `1080×2400`, `420 dpi`)

---

## 1. Debug APK Delivery & Verification Metadata

| Property | Verified Value |
|---|---|
| **Repository APK Path** | `android/app/build/outputs/apk/debug/app-debug.apk` |
| **Delivered Testing Copy** | `D:\antigravity projects\MOMO Life\Testing\Android\MOMO_Life_Personal_MVP_v0.2.0-mvp_29cf8c7_debug.apk` |
| **File Size** | `42,081,388` bytes (~`40.13 MiB`) |
| **SHA-256 Checksum** | `4fa2a314c717a1309f3731aef256d56e6c2e831c6ee790d78cfb4c2ea7f86d4a` (`HASH_MATCH=True` after copy) |
| **Application ID** | `com.momoit.momolife.mvp` |
| **Version Name / Code** | `0.2.0-mvp` / `1` |
| **Min / Target / Compile SDK** | `26` (Android 8.0 Oreo) / `35` / `35` |
| **Build Result** | `BUILD SUCCESSFUL` (`clean :app:testDebugUnitTest :app:lintDebug :app:assembleDebug` — 52/52 tasks executed) |
| **Unit Tests (`MomoLifeCoreTest`)** | `5/5 PASSED` (`0.095s`) |
| **Android Lint (`lintDebug`)** | `0` errors, `34` warnings (non-blocking dependency/KTX/icon silhouette advisories) |
| **Pixel 6 Emulator Launch** | `LaunchState: COLD`, `TotalTime: 3400 ms` (fresh install), `2197 ms` (cached cold), `85 ms` (hot), `121,836 KB` `TOTAL PSS`, `0` uncaught `AndroidRuntime:E` crashes |

---

## 2. Complete Native Emulator Screenshot Index (`docs/qa/android-mvp-screenshots/`)

All **18** application state captures and **2** visual summary sheets are mirrored in `D:\antigravity projects\MOMO Life\Testing\Android\screenshots\`.

| # | State / Flow | Actual Screenshot File | Notes |
|---|---|---|---|
| 1 | Contact Sheet (All 18 States) | `android_mvp_contact_sheet.png` | Annotated overview across onboarding, themes, Telugu, keyboard & validation |
| 2 | Browser V0.3 vs Native Android Comparison | `comparison_browser_vs_native.png` | Side-by-side 5 primary experiences |
| 3 | Splash Screen | `01_splash.png` | Approved Brand V2.0 stacked mark, clean light canvas, brief ~1.1s handoff |
| 4 | Welcome Screen | `02_onboarding_welcome.png` | Value promises (*Confirmed by You*, *Private by Default*), compact Brand V2.0 mark |
| 5 | Language Selection | `02b_language.png` | `English (India)` / `తెలుగు (Telugu)` dual selection |
| 6 | Personal Setup | `02c_setup.png` | Preferred name, tone toggle, zero-permission notice |
| 7 | Today Dashboard (Light) | `03_today.png` | Derived `Wednesday, 9 Dec 2026 · 3:30 PM` clock, Personal Brief accent bar, `Overdue` vs `5:30 PM` split |
| 8 | MOMO AI Empty Welcome | `04_momo_ai_welcome.png` | Approved numeral-1 symbol, calm headline, natural English & Telugu prompt chips |
| 9 | MOMO AI Conversation | `04b_momo_ai_chat.png` | Mock-preview attribution pill, clean bubble spacing, source reference pills |
| 10 | Native Keyboard Interaction (`IME`) | `11_keyboard_momo_ai.png` | Soft keyboard lifted via `.imePadding()` without hiding text composer or mock disclosure |
| 11 | Capture & Confirmation (Ready) | `05_capture_draft.png` | Progressive disclosure summary + collapsible `"Edit details"` toggle |
| 12 | Capture Ambiguous Date & Expanded Editor | `05c_capture_ambiguous.png` | Date-needed warning card + inline date quick-picks + disabled `Confirm & Save` |
| 13 | Capture Source-Edit Invalidation (`Stale`) | `12_capture_stale_error.png` | Editing source clears extraction, disables `Confirm & Save`, shows amber warning + `Interpret Updated Text` |
| 14 | Memory Overview | `06_memory.png` | Search-first input, filter pills, `ACTIVE & UPCOMING` vs `SAVED NOTES & PAST`, masked sensitive policy |
| 15 | Memory Detail (Masked Sensitive Field) | `06b_memory_detail.png` | `•••• •••• 4829` masking in **both** value & source snippet, explicit `Reveal` toggle, Edit & Delete actions |
| 16 | Memory Empty Search State | `13_memory_empty_search.png` | Observed when filtering `"zzznotfound"` — records clear cleanly, **needs dedicated empty-state message card** (logged in §4) |
| 17 | Appearance & Comfort Sheet | `07_display_eval_sheet.png` | Theme switcher (`System`/`Light`/`Dark`), `Comfort Mode (Easy View)` toggle, instant English/Telugu switch |
| 18 | Today (Dark Mode) | `08_today_dark.png` | Midnight Indigo dark canvas, accessible `#D2CDF0` secondary text, crisp Intelligence Violet brief bar |
| 19 | Today (తెలుగు · Dark Mode) | `09_today_dark_telugu.png` | Natural Telugu script (`Noto Sans Telugu`), localized IST date/weekday/INR currency |
| 20 | Today (Comfort Mode — `1.24x`, `54dp`) | `10_comfort_mode_today.png` | Enlarged readable text & `54dp` circular check targets |

---

## 3. Native Android vs Browser Prototype (`V0.3`) Comparison

| Experience | Browser Prototype (`V0.3`) | Native Android MVP (`V0.2-mvp`) | Observed Improvement / Gap |
|---|---|---|---|
| **Welcome & Onboarding** | Fixed 390×844 HTML shell with simulated status bar | True edge-to-edge Compose surface, system insets, native touch targets | **Better:** Natural Android status/nav spacing; native soft keyboard during name entry. |
| **Today** | HTML card list with static CSS brief card | Compose `Personal Brief` with vertical violet bar, lightweight check circles, modal action sheet | **Better:** Smoother typography scaling (`Plus Jakarta Sans` + `Inter`), crisp Indigo Dark surfaces, haptic button feedback. **Gap:** Quick-capture mic button shows an explanatory notice (live STT not wired). |
| **MOMO AI** | Fixed bottom input mock without real soft keyboard physics | `.imePadding()` lifts composer cleanly above Android Gboard soft keyboard | **Better:** Authentic keyboard push-up and bubble spacing. **Gap:** Message streaming animation is simulated synchronously (instant mock reply). |
| **Capture & Confirm** | Browser DOM collapsible form | Native Compose progressive-disclosure card, inline `Set Today`/`Set Tomorrow` chips, sticky CTA bar | **Better:** Crisp disabled state contrast and single-line chip sizing. **Minor polish needed:** Expandable details scroll cleanly, but dedicated Android date/time picker dialogs are deferred. |
| **Memory** | Static HTML sheet with bottom-drawer mock | Compose `ModalBottomSheet` detail view, synchronous `Reveal`/`Hide` masking across value and source, edit/delete confirmation dialogs | **Better:** Native sheet scrim/drag dismiss, clean Telugu script shaping via `Noto Sans Telugu`. **Gap:** Empty-search state lacks a friendly empty card, and edits are session in-memory until Stage F Room/SQLCipher work. |

---

## 4. Honest UI/UX & Engineering Quality Observations

1. **Comfort Mode button wrapping (`10_comfort_mode_today.png`):** Under `1.24x` font scaling inside Personal Brief's 2-column button row, `"Ask MOMO AI"` wraps onto 2 lines (`Ask MOMO` / `AI`). In the next UI pass, stack those two buttons vertically whenever `comfortMode == true` (`width < compact`).
2. **Memory empty search UX (`13_memory_empty_search.png`):** Searching `"zzznotfound"` clears both sections correctly, leaving only the disclosure box (`SQLCipher + AndroidKeyStore evaluation active`). Add a calm `"No matching memories"` empty-state card with a one-tap **Clear search** button.
3. **Developer terminology in consumer Memory footer (`06_memory.png` / `13_memory_empty_search.png`):** Displaying `"SQLCipher + AndroidKeyStore evaluation active (synthetic sample DB)"` inside the Memory feed is developer-facing copy. Move diagnostics into `Settings -> App Info / Diagnostics` before public testing.
4. **Loading state observation:** Because `DeterministicMockIntelligenceProvider` responds in `<5 ms` locally, AI chat replies instantaneously without rendering a visible spinner/typing shimmer. Keep an explicit `isProcessing` shimmer/loading indicator hook ready for real async LLM calls in Stage F+.
5. **Responsive & tablet/foldable (`WindowWidthSizeClass`):** `MainActivity.kt` switches to `MomoNavRail` above `Medium`/`Expanded` width classes (`>=600dp`), verified structurally by Compose compilation; multi-pane `ListDetailPaneScaffold` and foldable emulator capture remain pending for the expanded-screen milestone.
6. **Lint advisories (`34 warnings, 0 errors`):** Pre-release Android Lint surfaced 1 `DataExtractionRules` manifest hint, 1 `ModifierParameter` signature advisory, and dependency minor-update hints; none block debug testing, and `DataExtractionRules` will be formalized alongside encrypted persistence.

---

## 5. Explicitly Unimplemented Screens & Capabilities (Stage F Scope Boundary)

The current milestone deliberately implements **only the 5 essential Personal experiences**. The following planned screens and backend capabilities from the 20-screen roadmap are **not implemented** in `0.2.0-mvp`:

- **Dedicated Full-Screen Sub-Flows:** Reminder Detail screen (`Screen 11`), Adaptive Replanning slot-picker (`Screen 12`), Action Centre (`Screen 13`), Personal Profile (`Screen 15`), dedicated Privacy & Data Erasure controls (`Screen 16`), dedicated Settings hub (`Screen 17`), Tablet/Foldable dual-pane detail (`Screen 19`), and Family P1 Preview (`Screen 14`).
- **Live Capabilities Deferred:** Real encrypted Room+SQLCipher persistence of user edits (`momo_eval_synthetic.sqlite3` is a probe table only), live Android `AlarmManager`/`WorkManager` OS notifications, real Android `SpeechRecognizer` microphone capture, FastAPI/PostgreSQL backend sync (`ADR-003`), live LLM calls (`ADR-004`), and `androidx.biometric` hardware lock.
- **Physical Device Validation:** Pending real smartphone execution per [PHYSICAL_DEVICE_TEST_CHECKLIST.md](PHYSICAL_DEVICE_TEST_CHECKLIST.md).
