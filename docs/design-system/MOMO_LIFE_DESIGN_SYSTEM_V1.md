# MOMO Life Design System V1

**Brand Baseline:** Brand Identity V2.0 (`assets/brand/v2.0/`) + Product Baseline V1.1  
**Target Platforms:** Native Android (Compact, Standard, Large Smartphones, Foldables, Tablets), Companion Web Prototype  
**Initial Languages:** English & Telugu (`తెలుగు`)

---

## 1. Design Philosophy & Navigation Architecture

MOMO Life is a **calm, private, intelligent life companion** — simple on the outside, intelligent on the inside, and never a generic dashboard or social feed.

1. **Clarity over card clutter:** Prefer editorial spacing, subtle hairline dividers, and focused daily priorities over dense grid widgets or decorative illustrations.
2. **Colour restraint (Section 5):** Use **Midnight Indigo (`#1A0F5C`)** and **Intelligence Violet (`#6A00FF`)** as primary identity anchors; apply **Humanity Pink (`#FF3D8F`)** and **Energy Orange (`#FF8A00`)** selectively for care/family and due-action emphasis—never all four on every screen.
3. **Human-in-the-loop trust:** AI suggestions (`Proposed Draft` / `AI Suggestion`) always look visibly distinct from confirmed user memory (`Confirmed Record`), citing source text and uncertainty.
4. **5-Destination Navigation (Section 9):**
   - **Today** (`ఈ రోజు`) — personalised daily brief, upcoming commitments, calm empty state.
   - **Memory** (`మెమరీ`) — search, notes, responsibilities, loans, dates, privacy filtering.
   - **MOMO AI** — elevated central signature conversational & capture entry point (no generic robot avatar).
   - **Family** (`కుటుంబం`) — clearly labelled **Future P1 Preview** during Personal MVP (no unapproved family backend).
   - **Me** (`నేను`) — profile, language, theme, accessibility, privacy permissions, export & deletion.

---

## 2. Color Token System

### 2.1 Core Brand Tokens (from `assets/brand/v2.0/07_Brand_Tokens/colors.json`)
- `brand.indigo`: `#1A0F5C` (Trust, Authority, Personal Vault)
- `brand.violet`: `#6A00FF` (Intelligence Core, AI Drafts)
- `brand.pink`: `#FF3D8F` (Care, Family Space, Humanity)
- `brand.orange`: `#FF8A00` (Action, Due Now, Energy)
- `brand.darkSurface`: `#100B35` (Deep Night Canvas)

### 2.2 Semantic Theme Mapping

| Semantic Token | Light Theme | Dark Theme | Purpose |
|---|---|---|---|
| `bg.canvas` | `#F8F7FC` | `#0B0724` | Calm primary background |
| `bg.surface` | `#FFFFFF` | `#100B35` | Primary sheets & containers |
| `bg.surfaceElevated` | `#F2EFFA` | `#19124B` | Secondary panels, draft comparison boxes |
| `bg.personalTint` | `#EEF0FF` | `#1D1754` | Private personal vault indicators |
| `bg.familyTint` | `#FFF0F6` | `#2B1239` | Family space boundary indicators (P1) |
| `text.primary` | `#120E36` | `#F7F6FF` | Primary headings & body (`>= 12:1` contrast) |
| `text.secondary` | `#48426E` | `#D2CDF0` | Metadata, timestamps, helper labels (`12.25:1` Dark) |
| `text.muted` | `#615B87` | `#AEA8D8` | Input placeholders & muted captions (`8.38:1` Dark AAA) |
| `accent.primary` | `#1A0F5C` | `#C6B4FF` | Primary interactive controls |
| `accent.ai` | `#5400CC` | `#5F25D4` / `#CFB8FF` | Text-safe AI actions & badges (toned saturation) |
| `accent.care` | `#C71D68` | `#FF7AB2` | Text-safe Family / care accents |
| `accent.due` | `#964600` | `#FFA940` | Text-safe due/renewal highlights (WCAG AA) |
| `status.success` | `#0E7C5B` | `#4ADEA8` | Confirmed records, encrypted OK |
| `status.warning` | `#A15C00` | `#FFC15E` | Ambiguous dates, Doze/OEM alerts |
| `status.danger` | `#C01E3E` | `#FF758F` | Destructive actions, errors |
| `border.subtle` | `#E3DFF2` | `#2A2262` | Hairlines & structural dividers |

---

## 3. Typography & Commercial Font Licensing (English & Telugu)

- **Latin / English:** `Plus Jakarta Sans` (variable font, display/headings) + `Inter` (variable font, UI/body) + system monospace fallback.
- **Telugu (`తెలుగు`):** `Noto Sans Telugu` (variable weight `100–900`).
- **Locally Bundled Font Assets (`design/prototype-v0.3/fonts/`):** `PlusJakartaSans-Variable.ttf`, `Inter-Variable.ttf`, `NotoSansTelugu-Variable.ttf`, and their `OFL-*.txt` license files are bundled directly for 100% offline rendering without external CDN calls.
- **Commercial Distribution Licensing:** All bundled families are licensed under the **SIL Open Font License 1.1 (OFL-1.1)**, permitting free bundling and commercial distribution inside proprietary Android/iOS/web applications without royalties.
- **Button Contrast Rule (V0.3):** Use solid high-contrast primary buttons (`#1A0F5C` / `#FFFFFF` at `16.58:1` Light; `#C6B4FF` / `#100B35` at `10.14:1` Dark; `#5400CC` / `#FFFFFF` at `9.34:1` AI violet). Reserve the multicolour Brand V2.0 gradient strictly for the Numeral-1 emblem and Voice orb halo.
- **Telugu Line-Height & Padding Rule:** Telugu vowel signs (గుణింతాలు) and stacked conjuncts (ఒత్తులు) extend above and below the baseline. All Telugu UI text **must** use `line-height >= 1.55` and `verticalPadding >= 4dp` to prevent vertical clipping.

| Scale Role | Smartphone | Tablet / Foldable | Elderly Mode |
|---|---|---|---|
| `display` | `28sp / 34sp` | `32sp / 40sp` | `34sp / 42sp` |
| `headline` | `22sp / 28sp` | `24sp / 32sp` | `26sp / 34sp` |
| `title` | `17sp / 24sp` | `18sp / 26sp` | `21sp / 30sp` |
| `body` | `15sp / 23sp` | `16sp / 24sp` | `19sp / 29sp` |
| `label` | `13sp / 18sp` | `13sp / 18sp` | `16sp / 22sp` |

---

## 4. Layout, Spacing, Radii & Motion

- **Spacing grid:** `4dp` base (`4, 8, 12, 16, 20, 24, 32, 48`).
- **Corner radii:** `12dp` inputs/pills, `18dp` content panels, `24dp` bottom sheets, `999dp` voice orb & chips.
- **Touch targets:** Minimum `48×48dp` everywhere; **`56×56dp`** in Elderly Comfort Mode.
- **Responsive breakpoints (Material 3 WindowSizeClass):**
  - *Compact (`< 600dp` — Smartphone):* Single-pane, bottom navigation (max 4 destinations: Today, Capture, Vault, Spaces/Settings), thumb-reachable capture bar.
  - *Medium (`600–839dp` — Foldable Unfolded / Small Tablet):* Navigation rail + adaptive dual-column detail or side-by-side Draft Review.
  - *Expanded (`>= 840dp` — Tablet):* Persistent rail + list-detail workspace (e.g., Today Timeline left, Intelligence Companion / Draft Review right).
- **Micro-interactions & Performance:** Subtle `180–240ms` ease-out transitions, GPU-light alpha/scale animations only (no heavy real-time Gaussian blurs), respecting `Settings.Global.ANIMATOR_DURATION_SCALE` / `prefers-reduced-motion` for low-end 3–4 GB RAM Android devices.

---

## 5. Reusable Component Catalog (`MomoDesignSystem`)

1. `MomoBrandHeader` — Adaptive Numeral-1 lockup (`Horizontal_With_Tagline_Transparent` on light, symbol + crisp wordmark or `Horizontal_With_Tagline_Dark` on `#100B35`), clear-space `>= 1/6` symbol width.
2. `MomoSpaceBadge` — High-clarity pill distinguishing `Private · Only You` vs `Household Space (P1)` vs `Local Encrypted`.
3. `MomoQuickCaptureBar` — Thumb-zone input supporting typing, Telugu/English voice trigger, and Share-Sheet paste preview.
4. `MomoDraftReviewCard` — Side-by-side **Source Text**, **Extracted Structured Fields** (`kind`, `title`, `due_at` IST, `amount_paise` INR), **Ambiguity Warning Banner**, and explicit **Confirm & Save / Edit / Discard** actions.
5. `MomoObligationRow` — Clean, non-cluttered row for `Renewal`, `Loan (₹)`, `Task`, or `Memory` with 1-tap `Complete` / `Reschedule` / `Inspect`.
6. `MomoVoiceOrb` — Accessible animated waveform / pulse ring (reduced-motion safe) for Telugu/English voice interaction.
7. `MomoConsentSwitch` — Explicit opt-in card with plain-language scope summary, participant indicator, and one-tap revocation.
8. `MomoSyncPill` — Quiet status pill (`Offline Saved · 2 pending ops` / `Synced · Encrypted`).
