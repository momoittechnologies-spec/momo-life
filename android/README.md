# MOMO Life — Native Android Personal MVP (Stage F)

Controlled native Android implementation of **MOMO Life Personal** (**One Life. Live It Better.**) by **MOMO IT TECHNOLOGIES**, validating Jetpack Compose Design System V1, bilingual English/Telugu (`Plus Jakarta Sans` + `Inter` + `Noto Sans Telugu`), `ReferenceClock`, provider-agnostic mock Intelligence Core, and Android Keystore + SQLCipher evaluation across the **5 core personal experiences**:

1. **Splash & Onboarding** (`Splash`, `Welcome`, `Language Selection`, `Personal Setup`)
2. **Today** (injectable `ReferenceClock` fixed at `2026-12-09T15:30:00+05:30`, conversational brief, quick capture, smart overdue/active grouping, row actions sheet, Dark & Comfort Mode)
3. **MOMO AI** (simulated mock intelligence preview, natural date prompts, live draft handoff)
4. **Capture & Confirmation** (progressive disclosure summary, collapsible detail editor, source-edit invalidation, ambiguous-date blocking, duplicate confirmation prevention)
5. **Memory** (search, category chips, sensitive field masking with explicit reveal, detail sheet, edit/delete lifecycle, SQLCipher evaluation status)

---

## Tech Stack & Dependencies

- **Kotlin** `2.1.21` / **AGP** `8.9.1` / **Gradle Wrapper** `8.14`
- **Jetpack Compose** BOM `2025.05.00` + Material 3 + `material3-window-size-class` (Navigation Bar on compact phones, Navigation Rail on foldable/tablet widths)
- **Encrypted Storage Evaluation:** `net.zetetic:sqlcipher-android:4.6.1` + `androidx.sqlite:sqlite:2.4.0` + Android Keystore `AES/GCM/NoPadding` passphrase wrapping (`SqlCipherVaultEvaluation.kt`)
- **Min / Target / Compile SDK:** `26` / `35` / `35` (`jvmTarget = 17`)
- **Fonts & Brand Assets:** Embedded locally under `app/src/main/res/font/` (SIL OFL 1.1) and `app/src/main/res/drawable-nodpi/` (Brand Identity V2.0). No network font downloads.

---

## Prerequisites & Local Build

> [!NOTE]
> The global `gradle` binary on some developer machines may be Gradle `9.x`, which is incompatible with AGP `8.9.1`. Always execute `.\gradlew.bat` from inside `android/` (pinned to Gradle `8.14`).

1. Configure `android/local.properties` (Git-ignored):

   ```properties
   sdk.dir=C\:\\Users\\<YourUser>\\AppData\\Local\\Android\\Sdk
   ```

2. Run JUnit unit tests and assemble the debug APK (Windows PowerShell):

   ```powershell
   cd android
   .\gradlew.bat :app:testDebugUnitTest :app:assembleDebug
   ```

3. Install and launch on a running Android emulator or connected USB debugging device:

   ```powershell
   adb install -r app\build\outputs\apk\debug\app-debug.apk
   adb shell am start -W -n com.momoit.momolife.mvp/com.momoit.momolife.MainActivity
   ```

---

## Verified Build & Pixel 6 Emulator Evidence

- **Unit tests (`MomoLifeCoreTest`):** **5/5 passed** (`0.089s`) covering Wednesday `2026-12-09` clock derivation, overdue/non-overdue split (`2:00 PM` vs `5:30 PM`), ISO/natural date stripping & Telugu paise parsing, stale/ambiguous/duplicate confirmation guards, and record edit/complete/delete lifecycle.
- **Debug APK (`app-debug.apk`):** Built cleanly (`42,090,960` bytes).
- **Pixel 6 Emulator (`sdk_gphone64_x86_64`, ADB):**
  - Cold launch: `2,197 ms` | Hot resume: `85 ms` | Active memory (`dumpsys meminfo`): `121,836 KB` `TOTAL PSS` | `AndroidRuntime:E` logcat: `0` exceptions.
  - On-device encrypted storage evaluation created `databases/momo_eval_synthetic.sqlite3` (`8,192` bytes, `0600`) inside app-private storage.
  - Verified screenshots stored in `../docs/qa/android-mvp-screenshots/`.

---

## Honest MVP Scope & Limitations

- **Synthetic in-memory working set + SQLCipher probe:** Active UI state starts from synthetic fixtures (`LifeRepository.kt`) and runs an on-device Android Keystore + SQLCipher probe (`eval_probe` table) to validate native ABI packaging and key wrapping. Full `Room` schema migration and disk persistence of every user edit remain Stage F+ work.
- **Deterministic mock AI only:** `DeterministicMockIntelligenceProvider` performs local English/Telugu regex and keyword classification (`₹0.00` API cost). No live LLM network call occurs.
- **Physical device tests pending:** Hardware OEM Doze/battery-restriction behavior, TalkBack screen reader ergonomics, and physical fingerprint/biometric gate are still **pending physical smartphone** availability.
- **Explicit scope boundary:** Personal MVP only — no Family E2EE messaging, Business workflows, Trusted Circles, or public social feeds.
