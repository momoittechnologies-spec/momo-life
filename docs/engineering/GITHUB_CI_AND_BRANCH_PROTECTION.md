# GitHub CI Proposal & Main Branch Protection Recommendations

**Repository:** `momoittechnologies-spec/momo-life`  
**Verified Repo Metadata (9 Dec 2026):** `visibility: PRIVATE`, `owner_type: User`, `defaultBranch: main`.

---

## 1. Proposed GitHub Actions CI Workflow (`.github/workflows/ci.yml`)

*(Proposal ready for review — not committed as an active paid workflow without founder approval; triggers on PRs to `main`, `feat/*`, and `chore/*`.)*

| Job | Runner | Exact Commands / Scope | Purpose |
|---|---|---|---|
| **`poc-backend`** | `ubuntu-latest` (Python `3.12`) | `cd experiments/poc-v0.1 && python -W error -m unittest discover -s tests -v` | Ensures all 20 V0.1 API/SQLite/isolation tests stay zero-warning & green. |
| **`web-and-hygiene`** | `ubuntu-latest` (Node `20`) | `node --check experiments/poc-v0.1/app/ui.js && node --check design/prototype-v0.3/app.js && node --check design/prototype-v0.3/screens.js` + Gitleaks / forbidden-file check | Blocks committed `*.sqlite*`, `local.properties`, `*.keystore`, `*.jks`, `secrets`, and API keys. |
| **`android-mvp`** | `ubuntu-latest` (JDK `17`, Gradle cache) | `cd android && chmod +x gradlew && ./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug` | Validates Kotlin compilation, `MomoLifeCoreTest` (`5/5`), zero Android Lint errors, and reproducible debug APK assembly. *(Optional artifact upload retained 7 days inside private repo only; never public.)* |
| **`prototype-e2e` (Scheduled / PR-opt-in)** | `ubuntu-latest` | Playwright Chromium check against `design/prototype-v0.3` (`18/18` regression + contrast audit) | Prevents layout overflow or dark-mode contrast regressions in design baselines. |

### Sample Workflow YAML Blueprint

```yaml
name: MOMO Life Verification CI
on:
  pull_request:
    branches: [main, "feat/**"]

jobs:
  poc-backend-and-hygiene:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-python@v5
        with: { python-version: "3.12" }
      - uses: actions/setup-node@v4
        with: { node-version: "20" }
      - name: Verify no banned runtime or secret files
        run: |
          ! git ls-files | grep -E '\.(sqlite3?|db|keystore|jks)$|android/local\.properties$'
      - name: Run V0.1 POC tests (warnings as errors)
        run: |
          cd experiments/poc-v0.1
          python -W error -m unittest discover -s tests -v
          node --check app/ui.js
      - name: Run V0.3 JS syntax checks
        run: |
          node --check design/prototype-v0.3/app.js
          node --check design/prototype-v0.3/screens.js

  android-mvp:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: "temurin"
          java-version: "17"
      - uses: gradle/actions/setup-gradle@v4
      - name: Android Unit Tests, Lint & Debug APK
        run: |
          cd android
          chmod +x gradlew
          ./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug --no-daemon
```

---

## 2. GitHub Account Reality Check & `main` Branch Protection Recommendations

Direct read-only verification against GitHub API (`gh api repos/momoittechnologies-spec/momo-life/branches/main/protection` & `/rulesets`) returned:

> `HTTP 403: Upgrade to GitHub Pro or make this repository public to enable this feature.`

### Actionable Options Compatible with Actual Repo Plan

1. **Recommended Now (If Keeping Repo Private under Current Account):**
   - Because GitHub enforces **Pro / Team / Enterprise** licensing to activate branch protection rulesets on **private repositories**, upgrade the `momoittechnologies-spec` account to **GitHub Pro** (or create a **GitHub Team Organization** for MOMO IT TECHNOLOGIES) before shipping commercial code.
   - **Interim free safeguards available immediately on private Free tier:**
     - Continue strict PR-only discipline (`feat/*` -> `main`, never push directly to `main`).
     - Enable GitHub **Secret Scanning & Push Protection** if/when available on the repo Security tab, plus add the GitHub Actions CI workflow above (GitHub Actions includes **2,000 free minutes/month** even on private Free repositories!).
     - Optionally enable **Signed Commits / Vigilant Mode** locally (`git config commit.gpgsign true`).
2. **Target `main` Branch Protection Policy (Once GitHub Pro / Team Is Active):**
   - **Require pull request before merging:** Minimum `1` approving review (dismiss stale approvals on new pushes).
   - **Require status checks to pass before merging:** `poc-backend-and-hygiene`, `android-mvp`.
   - **Restrict force pushes & branch deletions:** Enabled for everyone (including administrators on `main`).
   - **Require linear history or squash/merge commit consistency** + disallow direct pushes to `main`.
   - **Never disable protections via admin bypass** for routine merges.

---

## 3. Clean PR Stacking Procedure (PR #2 -> PR #3 Reconciliation)

1. `PR #2` targets `main` from `feat/v0.3-ui-refinement` (`36c39d3`).
2. **Android PR (`#3`) targets `feat/v0.3-ui-refinement`** as its base branch so reviewers inspect **only** Stage F native Android files, review artifacts, docs, and updated `README.md` without re-reviewing all V0.3 design commits.
3. **Once founder approves & merges `PR #2` into `main`:**
   - Retarget `PR #3`'s base branch on GitHub from `feat/v0.3-ui-refinement` to `main` (`gh pr edit 3 --base main`).
   - Merge/rebase `origin/main` cleanly into `feat/android-personal-mvp`, rerun `.\gradlew.bat :app:testDebugUnitTest :app:lintDebug :app:assembleDebug` and `experiments/poc-v0.1` tests, and verify green before merging `PR #3`.
