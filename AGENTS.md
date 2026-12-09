---
description: Permanent Autonomous GitHub Development Directive, UI/UX P0 standards, privacy boundaries, and workflow rules for MOMO Life.
---

# MOMO Life — Project Governance & Agent Instructions (`AGENTS.md`)

**Authorized by:** Mohan Damerla, Founder & CEO, MOMO IT TECHNOLOGIES  
**Repository:** `https://github.com/momoittechnologies-spec/momo-life`  
**Baseline:** Product Baseline V1.1 | Brand Identity V2.0 | UI/UX V0.3.1 | Stage F Android MVP

---

## 1. Standing Authorization (Routine Git & GitHub Workflow)

Agents working on MOMO Life are authorized to independently perform routine version-control operations on feature and chore branches (`feat/*`, `chore/*`, `docs/*`, `fix/*`) without repeatedly requesting approval:

- Fetch, inspect status/diffs, switch or create development branches, sync safely from the approved base branch, stage verified files, commit locally, push feature branches with upstream tracking, open/update pull requests, monitor GitHub Actions CI, fix test/lint/CI failures, and keep QA/architecture documentation up to date.
- Reuse existing secure authentication (`gh auth`, Git Credential Manager). Never store tokens, API keys, passwords, keystores, or runtime databases in repository files.
- Complete every verified change through the continuous loop: inspect branch -> implement -> run tests/lint/security scans -> inspect full `git diff` -> confirm zero secrets/PII -> commit -> push -> open/update PR -> verify CI -> report evidence.

---

## 2. Hard Repository & Security Guardrails

- **NEVER** push directly to `main`.
- **NEVER** force push (`--force` / `--force-with-lease` onto shared history), delete protected branches, rewrite published history, or bypass Ruleset `MOMO Life - Main Protection`.
- **NEVER** merge pull requests into `main` without explicit founder approval.
- **NEVER** change repository visibility, billing, or team permissions autonomously.
- **NEVER** introduce paid external AI APIs, public deployments, Google Play releases, or production databases without founder authorization.
- **Synthetic Data Only:** Never commit real personal, family, medical, or financial information, `.sqlite*` files, `android/local.properties`, or keystores.

---

## 3. Product Scope & Privacy Boundaries (V1.1)

- **Included Ecosystem:** MOMO Life Personal, Family (gated P1 private household spaces), Business (gated future workflows), Devices (future R&D), and provider-agnostic MOMO Life Intelligence Core (`Capture -> Understand -> Verify -> Confirm -> Remember -> Assist -> Learn`).
- **Permanently Excluded:** Trusted Circles, cross-family networking, public social feeds, followers, and community discovery.
- **Human-in-the-Loop:** AI interpretations stay drafts until explicit user confirmation; ambiguous dates must never be auto-resolved or auto-saved silently.
- **Time & Currency Standards:** Single injectable `ReferenceClock` in fixtures/tests (`Asia/Kolkata` IST), integer paise (`₹` INR), bilingual **English & తెలుగు (Telugu)** UX.

---

## 4. Mandatory P0 UI/UX Quality Standards

Preserve Brand Identity V2.0 (numeral-1 mark; Midnight Indigo `#1A0F5C`, Intelligence Violet `#6A00FF`, selective Humanity Pink `#FF3D8F` & Energy Orange `#FF8A00`) and V0.3.1 design standards:

- Premium native Android feel (Jetpack Compose Design System V1), crisp typography (`Plus Jakarta Sans`, `Inter`, `Noto Sans Telugu`), clean visual hierarchy, subtle purposeful haptics/motion, soft-keyboard `.imePadding()`, edge-to-edge insets, Comfort Mode (`1.24x` scale, `54dp` targets), Light/Dark/System themes, responsive `WindowWidthSizeClass` layouts, and authentic loading/empty/error/offline states.
- Never replace honest capability disclosures with fake security/AI/hardware-test claims.

---

## 5. Standard Local Verification Commands

```powershell
# POC v0.1 Backend + JS Hygiene
cd experiments/poc-v0.1
py -3 -W error -m unittest discover -s tests -v
node --check app/ui.js

# V0.3 Prototype JS & Static UI Checks
cd ../..
node --check design/prototype-v0.3/app.js
node --check design/prototype-v0.3/screens.js
py -3 design/prototype-v0.3/tests/ui_regression_check.py --static-only

# Native Android MVP (uses repo Gradle Wrapper 8.14, not global gradle 9.x)
cd android
.\gradlew.bat :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```
