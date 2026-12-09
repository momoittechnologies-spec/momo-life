# GitHub CI & Main Branch Protection Status

**Repository:** `momoittechnologies-spec/momo-life`  
**Verified Status (9 December 2026):** `visibility: PUBLIC`, `owner_type: User`, `defaultBranch: main`.

---

## 1. Implemented GitHub Actions CI ([`.github/workflows/ci.yml`](../../.github/workflows/ci.yml))

Prepared on `feat/android-personal-mvp` (PR #3) with `contents: read` minimal token permissions:

1. **`poc-and-hygiene` (`ubuntu-latest`):**
   - Verifies zero tracked `.sqlite`, `.sqlite3`, `.db`, `.keystore`, `.jks`, `.pem`, `.env`, or `local.properties` files.
   - Scans non-binary tracked files for common API key / private key regex signatures.
   - Runs `experiments/poc-v0.1` test suite with warnings as errors (`python3 -W error -m unittest discover -s tests -v`).
   - Runs `node --check` on POC `app/ui.js` and V0.3 prototype `app.js` + `screens.js`.
2. **`android-mvp` (`ubuntu-latest`, JDK 17 Temurin, Gradle cache):**
   - Runs `./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug --no-daemon`.
   - Uploads debug APK, lint HTML report, and JUnit XML results as a 7-day PR review artifact.

---

## 2. Verified Main Branch Protection (`MOMO Life - Main Protection`)

Inspected directly via `gh api repos/momoittechnologies-spec/momo-life/rulesets/29068241`:

| Control | Observed Setting | Recommendation |
|---|---|---|
| **Visibility** | `PUBLIC` | Confirmed public |
| **Ruleset Enforcement** | `active` on `~DEFAULT_BRANCH` (`main`) | Active & non-bypassable (`current_user_can_bypass: never`) |
| **Block Branch Deletion (`deletion`)** | **Enabled** | Keep enabled |
| **Block Force Push (`non_fast_forward`)** | **Enabled** | Keep enabled |
| **Require Pull Request (`pull_request`)** | **Enabled** (`required_review_thread_resolution: true`) | Keep enabled |
| **Required Approving Reviews** | Currently `0` | Increase to `1` + `dismiss_stale_reviews_on_push: true` once a second reviewer account reviews PRs (single author cannot approve own GitHub PR) |
| **Required Status Checks** | None attached yet | After `.github/workflows/ci.yml` runs on `PR #3`, attach `POC Tests, JS Syntax & Repo Hygiene` and `Android Unit Tests, Lint & Debug APK` in Ruleset `29068241` |

---

## 3. Pull Request Stacking Workflow

1. **PR #2** (`feat/v0.3-ui-refinement` -> `main`): Design Baseline V0.3.1 review gate.
2. **PR #3** (`feat/android-personal-mvp` -> `feat/v0.3-ui-refinement`): Native Android MVP, CI workflow, APK delivery evidence, checklists & security audit.
3. Once PR #2 is approved and merged into `main`, retarget PR #3 (`gh pr edit 3 --base main`), merge `origin/main` into `feat/android-personal-mvp`, confirm CI green, and seek final approval to merge PR #3.
