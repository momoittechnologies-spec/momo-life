# Accessibility & Multilingual Specification (Section 18)

**Target Users:** Young adults, working parents, and older adults across India.  
**Initial Languages:** Telugu (`తెలుగు`) and English (India).

## 1. Visual & Contrast Standards
- **WCAG AA minimum:** `>= 4.5:1` for normal text, `>= 3.0:1` for large text and UI controls.
- **Comfort Mode (Easy View):** Renamed from "Elderly Comfort Mode" for universal clarity. Provides `>= 7.0:1` primary text contrast (`18.39:1` Light, `17.46:1` Dark), `1.24x` typography scale without shrinking text to avoid scrolling, `>= 54dp` touch targets, and stacked form fields on compact widths.
- **Solid Button Contrast Rule:** Primary CTAs avoid text over multi-stop gradients; every rendered button passes `>= 4.5:1` (verified `0` low-contrast buttons across all 60 V0.3 captures).
- **Colour-independent status indicators:** Every status (`Confirmed`, `Overdue`, `Draft`, `Offline`, `Error`, `Private`) pairs colour with a 24dp vector SVG icon and explicit text label—never colour alone.

## 2. Telugu & English Layout Consistency
- Bundle or verify `Noto Sans Telugu` (SIL OFL 1.1) with `line-height >= 1.5` and `4dp` vertical breathing room so Telugu vowel marks and conjuncts never clip.
- Allow multi-line button labels (`maxLines = 2`) and flexible pill widths so longer Telugu phrases (e.g., `+ కొత్తది నమోదు చేయి`, `నిర్ధారించి సేవ్ చేయి`) never truncate or overflow on `360dp` compact phones.

## 3. Assistive Technology & Motion
- **TalkBack / Screen Readers:** Every icon button (`Voice`, `Attach`, `Close`, `Nav tab`) carries explicit `contentDescription` / `aria-label`; confirmation cards announce source text + ambiguity warnings in logical top-to-bottom focus order.
- **Font & Display Scaling:** Test at `1.0x`, `1.3x`, and `1.5x` Android system font scales without overlapping elements.
- **Reduced Motion:** Respect `Settings.Global.ANIMATOR_DURATION_SCALE` and `prefers-reduced-motion`, replacing orb pulse/splash transitions with instant opacity fades.
