# QA Test Results & Risk Register

**Last Updated:** 9 December 2026  
**Branch:** `feat/v0.2-complete-implementation` (extends `fix/today-replan-target-and-slots` PR #5)

---

## 1. Executed Test Evidence (Actual Runs Only)

| Suite / Check | Scope | Result | Notes |
|---|---|---|---|
| `experiments/poc-v0.1` API Suite (`py -3 -W error -m unittest discover -s tests -v`) | 20 Python HTTP/SQLite integration tests | **20/20 PASSED** (2.043s) | Zero warnings after fixing `HTTPError` close leak in `tests/test_api.py`. |
| `experiments/poc-v0.1` JS Check (`node --check app/ui.js`) | POC browser UI syntax | **PASSED** (exit 0) | No syntax defects. |
| `experiments/poc-v0.1/tests/browser_smoke.py` | Playwright headless browser check | **NOT EXECUTED** | `playwright` not installed in environment; kept isolated/optional. |
| `design/prototype-v0.2` JS & Python Checks (`node --check`, `py_compile`) | Visual prototype `screens.js`, `app.js`, `serve.py` | **PASSED** | Zero syntax errors. |
| `design/prototype-v0.3` Browser, Contrast & E2E Audit (`http://127.0.0.1:8781`, `chromeless=1`) | 60 V0.3 captures + 11 V0.3.1 targeted captures (`05`, `06`, `08`, `09`, `16` Light/Dark/TE), local SIL OFL fonts, 12 E2E journeys + 6 ReferenceClock/progressive-disclosure regression tests | **71/71 & 18/18 PASSED** | `0` horizontal overflows, `0` touch targets below min, `0` low-contrast buttons, `0` broken images, `0` console errors; fixed Wednesday 9 Dec 2026 clock derivation, progressive disclosure, full AI source titles, Dark contrast (`#AEA8D8` 8.38:1). |
| Stage F.2 Encrypted Persistence Build, Unit Tests & Lint (`android\:app:testDebugUnitTest :app:lintDebug :app:assembleDebug` on `feat/android-stage-f2-encrypted-persistence`) | Room `2.7.1` + KSP `2.1.21-2.0.2` + `sqlcipher-android:4.6.1` + `SavedStateHandle` + `PrivacyLogger` + `DataExtractionRules` (`0.2.1-f2`, `versionCode = 2`) | **PASSED** (`6/6` JUnit tests `0.158s`; Lint `0` errors; `app-debug.apk` `42,398,086` B) | SHA-256 `f84cd1aa4043bae7daf5bf4ef189a87633ebfdd83fca963e50ded48accf7007f`; exported Room schema `1.json`. |
| Stage F.2 Emulator Persistence, Ciphertext & UI Polish Audit (`Pixel_6` AVD) | Cold restart (`am force-stop`), `momo_vault.db` salt/ciphertext check, `PrivacyLogger` logcat audit, `Memory` empty-search card, `Comfort Mode` vertical CTA stack, `Vault` sheet | **PASSED** (`2491 ms` fresh cold, `1533 ms` post-force-stop cold, `0` crashes, `0` permissions) | `స్నేహితుడికి అప్పు ఇచ్చాను` + `onboarded=true` persisted across `am force-stop`; `head -c 32 momo_vault.db` non-plaintext (`grep Airtel` = `0`); `logcat` sanitized (`recordId=r_...`). |
| `ui_regression_check.py --static-only` (`python design/prototype-v0.3/tests/ui_regression_check.py --static-only`) | V0.3.1 tokens, fonts & ReferenceClock static checks | **PASSED** (`STATIC_UI_CONTRACT: PASS`) | Executed alongside `node --check` on POC & V0.3 scripts. |
| Today Replan Target + Dynamic Clock + Calm First-Pass Redesign (`android\:app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:connectedDebugAndroidTest` on `fix/today-replan-target-and-slots`, `0.2.3-today`, `versionCode = 3`) | Targeted `replanTargetId`/`replanTargetTitle`, `ZoneId.systemDefault()`, midnight/timezone slots (without "free" claim), A/B reschedule isolation, `TodayScreen` priority layout (`NEXT ACTION`, `LATER TODAY`, `+ Add`, 1-line Brief below actions, single Quiet Day empty state, `skipPartiallyExpanded` sheet insets) | **PASSED** (`10/10` JUnit `0.184s`; `2/2` connected Android Compose UI tests on `Pixel_6` AVD `8.686s`; Lint `0` errors; Debug APK `42,640,278` B) | SHA-256 `CAF17EDDC94AF6FC2BD908EFE367E945E1BE362AA7248A80772A308BC541C21C`; Before/After screenshots & sheet verified under `docs/qa/android-mvp-screenshots/`. |
| V0.2 Offline Operation-ID Sync Backend (`experiments/sync-backend-v0.2/.venv/Scripts/python.exe -W error -m unittest discover -s tests -v`) | 11 FastAPI `TestClient` tests + PostgreSQL DDL (`owners`, `sessions`, `records`, `sync_operations`, `audit_events`) | **11/11 PASSED** (`1.011s`) | Zero warnings (`-W error`). Covers duplicate `op_id` replay, `409 Conflict` out-of-order versions, tenant isolation, session revocation, JSON export & hard purge. |
| V0.2 Full Plan Android Core, Migration, Notifications, Intelligence Eval & Calm UI Rollout (`0.2.5-plan`, `versionCode = 5`) | Room v1→v2 outbox migration (`2.json`), `FakeSyncTransport` replay & `409` conflict, `AlarmManager`/`WorkManager` reboot & timezone receivers, `ACTION_SEND` Share Sheet intent & EN/TE `RecognizerIntent` voice hook, `DeviceCapabilityAssessor`, 100-case (50 EN + 50 TE) `IntelligenceBenchmark`, calm UI rollout (`CaptureConfirmScreen`, `MemoryScreen`, `MomoAiScreen`, `TodayScreen` quick-prefs), `TodayReplanUiTest` + `PersonalMvpUiTest` | **PASSED** (`17/17` JUnit: `10/10` Core `0.219s` + `7/7` V0.2 `0.122s`; `7/7` connected Android Compose UI tests on `Pixel_6` AVD `16.497s`; Lint `0` errors; Debug APK `42,859,976` B) | SHA-256 `12C92D2240CC379E71C96FB83A684DE55A62C68485BA8865F0B30502D5573753`; 100/100 EN/TE benchmark pass (see `INTELLIGENCE_CORE_EVAL_REPORT_V0.2.md`); Share Sheet sanitization & non-auto-save verified; screenshots `25..28` verified. |
| Native Android Physical-Device Tests | 14-point checklist (`docs/qa/PHYSICAL_DEVICE_TEST_CHECKLIST.md`) including Doze, reboot, OEM savers & physical TalkBack | **PENDING HARDWARE** | No physical smartphone connected; checklist & signed SHA-256 APK staged for founder verification. |

---

## 2. Known Issues, Limitations & Updated Risk Register

| ID | Area | Severity | Issue / Risk | Mitigation / Gate |
|---|---|---|---|---|
| R-01 | Security | Critical | V0.1 POC uses public static Bearer tokens and plaintext SQLite (`demo.sqlite3`). | Strictly synthetic/local; V0.2 evaluates `Room` + `SQLCipher` + Android Keystore (`ADR-002`). |
| R-02 | Privacy / DPDP | High | V0.1 deletion uses tombstones (`status = 'deleted'`) without hard erasure or export. | V0.2/MVP adds portable JSON export and `secure_delete` hard purge (`Screen 16`). |
| R-03 | Android Reliability | High | Indian OEM skins (MIUI/HyperOS, ColorOS, Funtouch, OneUI) restrict background alarms in Doze. | Execute physical-device test matrix (`docs/engineering/ANDROID_ENV_READINESS.md`) before MVP sign-off. |
| R-04 | AI / Telugu | High | Deterministic keyword parser cannot handle natural Telugu/Tenglish or relative dates. | Evaluate provider-agnostic Intelligence Core on 50 TE + 50 EN synthetic cases in V0.2 (`ADR-004`). |
| R-05 | Family Chat vs AI | High | E2EE messaging vs server-side AI suggestions (`ML-06`/`ML-07`) conflict architecturally. | Resolve via dedicated P1 ADR before Family backend work; consent opt-in required. |
| R-06 | Offline Sync | High | Concurrent multi-device edits and revoked membership risk split-brain state. | Implement `op_id` idempotent outbox + version conflict checks (`ADR-003`). |
| R-07 | Brand Assets | Medium | Brand V2.0 full-colour artwork is derived from a 1536×1024 raster sheet; trademark pending. | Commission vector master & clear trademark before commercial launch (`docs/brand/BRAND_IDENTITY_V2.md`). |
| R-08 | Android Tooling | Low | `ANDROID_HOME` not set globally; `emulator`/`sdkmanager` not on PATH; global `gradle` is `9.0.0`. | Use Git-ignored `local.properties` + pinned Gradle Wrapper `8.14` (`docs/engineering/ANDROID_ENV_READINESS.md`). |
