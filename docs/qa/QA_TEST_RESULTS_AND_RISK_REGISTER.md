# QA Test Results & Risk Register

**Last Updated:** 9 December 2026  
**Branch:** `feat/android-personal-mvp` (extends `feat/v0.3-ui-refinement` PR #2)

---

## 1. Executed Test Evidence (Actual Runs Only)

| Suite / Check | Scope | Result | Notes |
|---|---|---|---|
| `experiments/poc-v0.1` API Suite (`py -3 -W error -m unittest discover -s tests -v`) | 20 Python HTTP/SQLite integration tests | **20/20 PASSED** (2.043s) | Zero warnings after fixing `HTTPError` close leak in `tests/test_api.py`. |
| `experiments/poc-v0.1` JS Check (`node --check app/ui.js`) | POC browser UI syntax | **PASSED** (exit 0) | No syntax defects. |
| `experiments/poc-v0.1/tests/browser_smoke.py` | Playwright headless browser check | **NOT EXECUTED** | `playwright` not installed in environment; kept isolated/optional. |
| `design/prototype-v0.2` JS & Python Checks (`node --check`, `py_compile`) | Visual prototype `screens.js`, `app.js`, `serve.py` | **PASSED** | Zero syntax errors. |
| `design/prototype-v0.3` Browser, Contrast & E2E Audit (`http://127.0.0.1:8781`, `chromeless=1`) | 60 V0.3 captures + 11 V0.3.1 targeted captures (`05`, `06`, `08`, `09`, `16` Light/Dark/TE), local SIL OFL fonts, 12 E2E journeys + 6 ReferenceClock/progressive-disclosure regression tests | **71/71 & 18/18 PASSED** | `0` horizontal overflows, `0` touch targets below min, `0` low-contrast buttons, `0` broken images, `0` console errors; fixed Wednesday 9 Dec 2026 clock derivation, progressive disclosure, full AI source titles, Dark contrast (`#AEA8D8` 8.38:1). |
| Native Android MVP Clean Build, Unit Tests & Lint (`android\:app:testDebugUnitTest :app:lintDebug :app:assembleDebug` at `29cf8c7`) | `MomoLifeCoreTest` (5 JUnit tests), Android Lint (`lintDebug`), Debug APK (`com.momoit.momolife.mvp` `0.2.0-mvp`) | **PASSED** (`5/5` tests `0.095s`; Lint `0` errors, `34` warnings; `app-debug.apk` `42,081,388` B) | SHA-256 `4fa2a314c717a1309f3731aef256d56e6c2e831c6ee790d78cfb4c2ea7f86d4a`; delivered to `D:\antigravity projects\MOMO Life\Testing\Android\MOMO_Life_Personal_MVP_v0.2.0-mvp_29cf8c7_debug.apk`. |
| Native Android Emulator Review (`Pixel_6` AVD) | 5 core experiences + Comfort Mode (`1.24x`/`54dp`), soft keyboard (`IME`), Capture stale/ambiguous, Memory search/detail mask, Dark & Telugu | **PASSED** (`TotalTime: 3400 ms` fresh cold, `2197 ms` cached cold, `85 ms` hot, `121,836 KB` PSS, `0` crashes) | Verified `momo_eval_synthetic.sqlite3` (`8192` B) via `sqlcipher-android:4.6.1` + `AndroidKeyStore`. `18` emulator screenshots + `2` comparison/contact sheets saved in `docs/qa/android-mvp-screenshots/`. See `docs/qa/ANDROID_MVP_REVIEW_V0.2.md`. |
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
