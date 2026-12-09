# MOMO Life — Founder Physical Smartphone Testing Checklist (`V0.2-mvp`)

**Important Honesty Notice:** No physical smartphone tests have been executed yet (verified `Pixel_6` emulator only). Do not mark any item as passed until executed on an actual Android handset (Android 8.0 / API 26 or newer).

---

## A. Pre-Test Setup & APK Verification

- **APK File:** `D:\antigravity projects\MOMO Life\Testing\Android\MOMO_Life_Personal_MVP_v0.2.0-mvp_29cf8c7_debug.apk`
- **Commit SHA:** `29cf8c75d1abb531b17c2b1da2484b4b05998549`
- **Expected SHA-256:** `4fa2a314c717a1309f3731aef256d56e6c2e831c6ee790d78cfb4c2ea7f86d4a`
- **Verify & Install via USB Debugging (`adb`):**
  ```powershell
  Get-FileHash "D:\antigravity projects\MOMO Life\Testing\Android\MOMO_Life_Personal_MVP_v0.2.0-mvp_29cf8c7_debug.apk" -Algorithm SHA256
  adb install -r "D:\antigravity projects\MOMO Life\Testing\Android\MOMO_Life_Personal_MVP_v0.2.0-mvp_29cf8c7_debug.apk"
  ```
- **Target Device Info (fill during test):**
  - Model & Android Version / OEM Skin (e.g., Pixel / Samsung One UI / Xiaomi HyperOS / OnePlus OxygenOS): `__________________`
  - RAM / Free Storage: `__________________`

---

## B. 14-Point Founder Test Checklist

| # | Category | What to Test on Smartphone | Expected Result | Pass / Notes |
|---|---|---|---|---|
| **1** | **Installation & First Launch** | Install `0.2.0-mvp` debug APK; tap **MOMO Life** launcher icon; confirm permission prompts. | App installs cleanly without Play Protect crash; opens with zero camera/location/contacts/microphone popups at startup. | `[ ] Pass  [ ] Fail` |
| **2** | **Logo & Splash Quality** | Observe app icon shape on home screen and Splash transition (`~1.1s`). | Crisp numeral-1 Brand V2.0 mark (`brand_stacked_*`), zero pixelation, smooth brief transition into Welcome. | `[ ] Pass  [ ] Fail` |
| **3** | **Onboarding Usability** | Complete Welcome -> Language -> Make It Yours (enter preferred name, choose tone). | Easy one-handed progression; `Continue` & `Start Using MOMO Life` buttons sit cleanly above system nav bar. | `[ ] Pass  [ ] Fail` |
| **4** | **Telugu & English Rendering** | Switch to `తెలుగు` in Language or top-right Appearance sheet; inspect Today, MOMO AI & Memory. | Conjuncts/matras (`తెలుగు`, `శుభ మధ్యాహ్నం`, `₹1,850.00`) render cleanly with no clipped glyphs (`Noto Sans Telugu`). | `[ ] Pass  [ ] Fail` |
| **5** | **Navigation & Back Gestures** | Switch across `Today`, `MOMO AI`, `Capture`, `Memory`; swipe system Back from sheets/dialogs. | Bottom sheets (`Memory Detail`, `Appearance & Comfort`) dismiss cleanly via Back gesture without closing the app unexpectedly. | `[ ] Pass  [ ] Fail` |
| **6** | **Keyboard Appearance (`IME`)** | Tap composer in `MOMO AI`, `Your thought` in `Capture`, and Search box in `Memory`. | Gboard opens smoothly; `.imePadding()` keeps the typed text and `Send` / `Confirm & Save` reachable cleanly. | `[ ] Pass  [ ] Fail` |
| **7** | **Text Capture & Confirmation** | Tap **Ambiguous** pill -> observe blocked Save -> select **Set Tomorrow** -> edit **Your thought** text -> re-interpret & confirm. | Source change immediately clears prior extraction (`Confirm & Save` disabled until re-interpreted); double-tap does not duplicate records. | `[ ] Pass  [ ] Fail` |
| **8** | **Memory Search & Editing** | Search `"Airtel"` and `"zzz"` -> open **Family Health Policy Number (sample)** -> tap **Reveal** -> Edit -> Delete. | Policy ID starts masked (`•••• •••• 4829`) in both value & source; Edit bumps version (`v2`); Delete asks confirmation first. *(Note empty `"zzz"` state polish needed.)* | `[ ] Pass  [ ] Fail` |
| **9** | **Theme Switching (`Light`/`Dark`/`System`)** | Open top-right Appearance button (`Today`); toggle **Light**, **Dark**, **System**. | Midnight Indigo Dark theme preserves readable secondary text, brief accent bar, and clear button contrast outdoors. | `[ ] Pass  [ ] Fail` |
| **10** | **Comfort Mode (`Easy View`)** | Toggle **Comfort Mode** ON in Appearance sheet; inspect text size & tap checkmarks on Today. | Larger `1.24x` typography and `54dp` touch targets feel comfortable for parents/elders. *(Note `"Ask MOMO AI"` wrapping on narrow widths.)* | `[ ] Pass  [ ] Fail` |
| **11** | **Smoothness & Responsiveness** | Scroll rapidly on Today/Memory, open/close sheets 5 times, test subtle haptic tick on primary buttons. | Zero dropped frames/stutter; subtle vibration feedback only on intentional primary actions. | `[ ] Pass  [ ] Fail` |
| **12** | **Application Restart Behaviour** | Confirm a new sample note, swipe **MOMO Life** away from Recents, and reopen it. | App restarts cleanly in `<2s` without crash. *(Known MVP limit: session edits currently reset to synthetic seed data until Room+SQLCipher stage.)* | `[ ] Pass  [ ] Fail` |
| **13** | **Offline Behaviour** | Enable **Airplane Mode**, force-stop and reopen **MOMO Life**, run Capture & MOMO AI mock prompts. | Zero network errors; Today, Capture, MOMO AI mock preview & Memory work identically offline. | `[ ] Pass  [ ] Fail` |
| **14** | **Battery & Memory Observations** | Leave app idle/backgrounded across 15 minutes + check Android **Settings -> Battery / App Info**. | Zero background wake-locks, zero unexpected battery drain, and normal app RAM footprint (`<150 MB` typical). *(OS Doze alarm tests deferred until WorkManager/AlarmManager implementation.)* | `[ ] Pass  [ ] Fail` |

---

## C. Sign-Off Note

After completing tests on your phone, record any screen glitches, OEM skin quirks (e.g. font size overrides or gesture-bar overlap), or preferred copy changes before authorizing **Stage F.2 (Room + SQLCipher Persistent Encrypted Memory)**.
