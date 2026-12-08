# QA Test Results & Risk Register

**Last Updated:** 9 December 2026  
**Branch:** `feat/v0.2-design-and-android`

---

## 1. Executed Test Evidence (Actual Runs Only)

| Suite / Check | Scope | Result | Notes |
|---|---|---|---|
| `experiments/poc-v0.1` API Suite (`py -3 -W error -m unittest discover -s tests -v`) | 20 Python HTTP/SQLite integration tests | **20/20 PASSED** (2.043s) | Zero warnings after fixing `HTTPError` close leak in `tests/test_api.py`. |
| `experiments/poc-v0.1` JS Check (`node --check app/ui.js`) | POC browser UI syntax | **PASSED** (exit 0) | No syntax defects. |
| `experiments/poc-v0.1/tests/browser_smoke.py` | Playwright headless browser check | **NOT EXECUTED** | `playwright` not installed in environment; kept isolated/optional. |
| `design/prototype-v0.2` JS & Python Checks (`node --check`, `py_compile`) | Visual prototype `screens.js`, `app.js`, `serve.py` | **PASSED** | Zero syntax errors. |
| `design/prototype-v0.2` Browser QA (`http://127.0.0.1:8780`) | Light/Dark compare, Telugu/English, Capture -> Confirm, 20-Screen Overview, Design System | **PASSED** | Zero console/network errors; all Brand V2.0 lockups loaded cleanly. |
| Native Android Physical-Device Tests | Doze, reboot, OEM battery savers, SQLCipher latency | **PENDING HARDWARE** | `adb devices -l` returned no attached physical smartphone. |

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
