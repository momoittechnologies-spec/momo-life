<div align="center">

<img src="assets/brand/v2.0/02_Logo_PNG/Horizontal_With_Tagline_Transparent.png" alt="MOMO Life — One Life. Live It Better." width="440" />

<br />

### Private, Bilingual Everyday Companion for India

**Capture thoughts naturally in Telugu or English · Confirm before anything is saved · Keep life calm and offline-ready**

<p>
  <img src="https://img.shields.io/badge/Baseline-V1.1%20Provisional-141042?style=for-the-badge" alt="Baseline V1.1 Provisional" />
  <img src="https://img.shields.io/badge/Android%20MVP-Jetpack%20Compose%20%2B%20Kotlin-5F25D4?style=for-the-badge&logo=kotlin&logoColor=white" alt="Android Compose MVP" />
  <img src="https://img.shields.io/badge/POC%20v0.1-20%2F20%20Tests%20Passing-15803D?style=for-the-badge&logo=python&logoColor=white" alt="POC v0.1 Tests Passing" />
  <img src="https://img.shields.io/badge/Languages-English%20%C2%B7%20%E0%B0%A4%E0%B1%86%E0%B0%B2%E0%B1%81%E0%B0%97%E0%B1%81-E85D04?style=for-the-badge" alt="English and Telugu" />
  <img src="https://img.shields.io/badge/Privacy-Private%20by%20Default-0F172A?style=for-the-badge" alt="Private by Default" />
</p>

[Product Vision](#ecosystem-architecture-v11) •
[Visual Showcase](#visual-showcase-pixel-6-emulator) •
[Quick Start](#quick-start) •
[Verification Evidence](#verification--honest-engineering-status) •
[Documentation](#documentation-hub)

</div>

---

> [!IMPORTANT]
> **Flagship R&D Initiative by MOMO IT TECHNOLOGIES** ([momoittechnologies.com](https://www.momoittechnologies.com))
> MOMO Life is an active pre-commercial engineering baseline (`Product Baseline V1.1`, Brand Identity `V2.0`, `POC v0.1` + `V0.3.1` Design System + `Stage F` Android Personal MVP). All data shown is synthetic, trademark clearance is pending, and **Trusted Circles / public social feeds / followers are permanently excluded**.

---

## Why MOMO Life?

Most consumer productivity and messaging apps either clutter everyday life with noisy notifications and public feeds or lock basic organization behind English-first, cloud-dependent interfaces. **MOMO Life** is designed around four non-negotiable guarantees:

| Pillar | Guarantee in Code & UX |
|---|---|
| **Confirmed by You** | Natural thoughts captured via voice/text or AI stay **pending drafts** with clear human summaries until you review and tap **Confirm & Save**. |
| **Private by Default** | No public profiles, no social timelines, no cross-family discovery graphs. Sensitive IDs (e.g., policy references) render masked (`•••• •••• 4829`) until revealed. |
| **Bilingual India-First** | Designed simultaneously for **English** and **తెలుగు (Telugu)** script (`Noto Sans Telugu` + `Plus Jakarta Sans` + `Inter`), **IST (`Asia/Kolkata`)**, and **INR (`₹` / integer paise)**. |
| **Calm Accessibility** | Meets accessible touch-target (`48dp` default, `54dp` in **Comfort Mode**) and high-contrast light/dark standards tested directly on web & Pixel 6 emulator screens. |

---

## Visual Showcase (Pixel 6 Emulator)

Captured directly from the compiled native **Jetpack Compose** Personal MVP running on the `Pixel_6` emulator (`docs/qa/android-mvp-screenshots/`):

<div align="center">
<table>
  <tr>
    <td align="center"><strong>Today (Light)</strong></td>
    <td align="center"><strong>Today (Dark)</strong></td>
    <td align="center"><strong>Today (తెలుగు · Dark)</strong></td>
    <td align="center"><strong>MOMO AI</strong></td>
    <td align="center"><strong>Capture &amp; Confirm</strong></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/qa/android-mvp-screenshots/03_today.png" width="165" alt="Today Light" /></td>
    <td align="center"><img src="docs/qa/android-mvp-screenshots/08_today_dark.png" width="165" alt="Today Dark" /></td>
    <td align="center"><img src="docs/qa/android-mvp-screenshots/09_today_dark_telugu.png" width="165" alt="Today Telugu Dark" /></td>
    <td align="center"><img src="docs/qa/android-mvp-screenshots/04b_momo_ai_chat.png" width="165" alt="MOMO AI Chat" /></td>
    <td align="center"><img src="docs/qa/android-mvp-screenshots/05_capture_draft.png" width="165" alt="Capture Draft" /></td>
  </tr>
</table>
</div>

---

## Ecosystem Architecture (V1.1)

```
                         ┌─────────────────────────────────────┐
                         │      MOMO Life Intelligence Core    │
                         │  Provider-agnostic · Draft-only AI  │
                         └──────────────────┬──────────────────┘
                                            │
        ┌───────────────────┬───────────────┴───────────────┬───────────────────┐
        ▼                   ▼                               ▼                   ▼
┌───────────────┐   ┌───────────────┐               ┌───────────────┐   ┌───────────────┐
│   MOMO Life   │   │   MOMO Life   │               │   MOMO Life   │   │   MOMO Life   │
│   Personal    │   │    Family     │               │   Business    │   │    Devices    │
│ (Stage F MVP) │   │ (Gated Phase) │               │ (Gated Phase) │   │(Future R&D)   │
└───────────────┘   └───────────────┘               └───────────────┘   └───────────────┘
```

1. **MOMO Life Personal** — Private memory vault, reminders, renewals, loans, structured notes, and daily brief (`Stage F Android MVP`).
2. **MOMO Life Family** — Free private family messaging, explicit household spaces, and shared household lists *(planned gated phase; P1 E2EE vs AI resolution pending)*.
3. **MOMO Life Business** — Gated future commercial/partner workflows *(zero fund custody or unlicensed intermediation)*.
4. **MOMO Life Devices** — Future companion physical device integrations *(post-validation R&D only)*.
5. **MOMO Life Intelligence Core** — Consent-based, provider-agnostic drafting core with strict human confirmation gates (`ADR-004`).

> [!NOTE]
> **Permanently Excluded Scope:** Trusted Circles, cross-family networking, public social feeds, followers, and community discovery are explicitly prohibited across design, code, and roadmap docs.

---

## Repository Map

```text
momo-life/
├── android/                  # Stage F Native Android Personal MVP (Kotlin, Jetpack Compose, SQLCipher eval)
├── assets/brand/v2.0/        # Approved Brand Identity V2.0 raster/icon/token kit (58 files)
├── design/
│   ├── prototype-v0.2/       # 20-screen foundational design prototype
│   ├── prototype-v0.3/       # Refined V0.3.1 interactive 20-screen prototype + Playwright/axe regression suite
│   ├── review-v0.2/          # Founder visual review archive
│   └── review-v0.3/          # V0.3 visual audit contact sheets
├── docs/
│   ├── adr/                  # Architecture Decision Records (ADR-001 through ADR-004)
│   ├── brand/                # Brand V2.0 audit & token governance
│   ├── design-system/        # MOMO Life Design System V1, Accessibility Spec & Screen Specs
│   ├── engineering/          # Android Environment Readiness & V0.2 Feasibility Plan
│   └── qa/                   # QA Test Results, Risk Register & Pixel 6 Emulator Screenshots
└── experiments/poc-v0.1/     # Verified zero-dependency Python 3 + SQLite REST & UI reference POC
```

---

## Quick Start

### Option A — Native Android Personal MVP (`android/`)

> Requires Android SDK Platform 35, JDK 21 (or JDK 17), and the repo's pinned **Gradle Wrapper `8.14`**. See [`android/README.md`](android/README.md) for `local.properties` setup.

```powershell
cd android
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug

# Install & launch on a running emulator or connected ADB device
adb install -r app\build\outputs\apk\debug\app-debug.apk
adb shell am start -W -n com.momoit.momolife.mvp/com.momoit.momolife.MainActivity
```

### Option B — Python + SQLite Reference POC (`experiments/poc-v0.1/`)

Loopback-only HTTP/SQLite baseline implementing owner-scoped drafts, strict ISO 8601 confirmation idempotency, optimistic locking (`version`), and English/Telugu keyword parsing:

```powershell
cd experiments/poc-v0.1
py -3 -W error -m unittest discover -s tests -v
node --check app/ui.js
py -3 app/server.py
```

Open **`http://127.0.0.1:8765/`** locally (strictly loopback-only; runtime SQLite DBs stay untracked).

### Option C — Interactive 20-Screen Design Prototype (`design/prototype-v0.3/`)

```powershell
py -3 -B design/prototype-v0.3/serve.py
```

Open **`http://127.0.0.1:8781/`** to inspect all 20 screens across Light/Dark themes, Telugu mode, Comfort Mode, and foldable/tablet widths.

---

## Verification & Honest Engineering Status

Every metric below reflects actual executed checks on this workspace; unexecuted or pending checks are disclosed explicitly:

| Layer | Check Executed | Verified Result | Limitations & Pending Gates |
|---|---|---|---|
| **POC v0.1 Backend** | `py -3 -W error -m unittest discover -s tests -v` | **20/20 PASSED** (`2.055s`, 0 warnings) | Unencrypted SQLite demo (`demo.sqlite3`), static local `Bearer` demo tokens, deterministic regex parser. |
| **POC v0.1 Frontend** | `node --check app/ui.js` | **PASSED** (`exit 0`) | Optional Playwright browser smoke check not run where Playwright is absent. |
| **V0.3.1 Visual & Accessibility** | Chrome headless + Playwright audit (`127.0.0.1:8781`) | **71/71 captures · 18/18 E2E PASSED** | `0` horizontal overflows, `0` contrast failures, `0` undersized targets; design prototype uses mock data. |
| **Android Unit Tests** | `.\gradlew.bat :app:testDebugUnitTest` | **5/5 PASSED** (`0.089s`) | Covers `ReferenceClock`, Telugu/English parsing, confirmation guards & record lifecycle. |
| **Android APK & Emulator** | `:app:assembleDebug` + `Pixel_6` AVD | **PASSED** (`40.1 MiB` / `42,090,960 B` APK · Cold `2,197 ms` · `121,836 KB PSS` · `0` crashes) | Uses in-memory working set + `momo_eval_synthetic.sqlite3` SQLCipher probe; **physical phone OEM Doze & TalkBack hardware tests pending**. |

---

## Documentation Hub

| Document | Scope |
|---|---|
| [Product Vision](docs/PRODUCT_VISION.md) | Consumer mission, core philosophy & India-first positioning |
| [Requirements Baseline (V1.1)](docs/REQUIREMENTS.md) | Personal, Family, Business, Devices & Intelligence Core requirements |
| [Candidate Architecture](docs/ARCHITECTURE.md) | Offline-first sync model, module boundaries & data lifecycle |
| [Security & Privacy](docs/SECURITY.md) | Keystore/SQLCipher posture, privacy controls & DPDP alignment |
| [Architecture Decision Records](docs/adr/README.md) | Stack rationale, alternatives & operating cost assumptions (`ADR-001`–`004`) |
| [MOMO Life Design System V1](docs/design-system/MOMO_LIFE_DESIGN_SYSTEM_V1.md) | Brand V2.0 tokens, contrast ratios, typography & motion rules |
| [Accessibility & Multilingual Spec](docs/design-system/ACCESSIBILITY_SPEC.md) | English/Telugu rules, Comfort Mode & WCAG contrast targets |
| [Android Environment Readiness](docs/engineering/ANDROID_ENV_READINESS.md) | Local Windows SDK, JDK 21, Gradle 8.14 & emulator readiness audit |
| [QA Results & Risk Register](docs/qa/QA_TEST_RESULTS_AND_RISK_REGISTER.md) | Executed test evidence & open security/hardware risk gates |
| [Android Personal MVP Guide](android/README.md) | Build steps, verified emulator metrics & honest MVP boundaries |

---

## Working Principles & Governance

- **Human control & explicit consent:** No silent background sends, auto-confirmed records, or hidden tracking.
- **No PII or secrets in Git:** Synthetic test fixtures only; runtime databases, `local.properties`, and keystores are strictly gitignored.
- **Controlled branch workflow:** All changes go through pull requests (`feat/*`, `chore/*`); never commit directly to `main`.

---

<div align="center">

**© MOMO IT TECHNOLOGIES** — Proprietary project; no open-source license granted.

</div>
