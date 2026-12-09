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

- **Version (`0.2.1-f2`, `versionCode = 2`):** Built cleanly (`42,398,086` bytes, SHA-256 `f84cd1aa4043bae7daf5bf4ef189a87633ebfdd83fca963e50ded48accf7007f`).
- **Unit tests (`MomoLifeCoreTest`):** **6/6 passed** (`0.158s`) covering `ReferenceClock`, ISO/natural date stripping & Telugu paise parsing, stale/ambiguous/duplicate confirmation guards, persistent repository reload + `draftId` replay protection, and `PrivacyLogger` sensitive-field redaction.
- **Room Schema (`ExportSchema = true`):** Exported `app/schemas/com.momoit.momolife.data.MomoVaultDatabase/1.json`.
- **Pixel 6 Emulator (`sdk_gphone64_x86_64`, ADB):**
  - Cold launch: `2,491 ms` (fresh install), `1,533 ms` (cold relaunch after `am force-stop`), `0` crashes (`AndroidRuntime:E`), **0 Android permissions requested**.
  - **Real Persistence Proof:** Confirmed a Telugu hand-loan (`స్నేహితుడికి ₹2,000 అప్పు ఇచ్చాను`), executed `adb shell am force-stop com.momoit.momolife.mvp`, relaunched directly into `Today` (`onboarded = true`), and verified the new Telugu record remained present in `Memory`.
  - **Ciphertext Byte Proof:** Raw bytes of `databases/momo_vault.db` on device (`head -c 32`) showed high-entropy SQLCipher ciphertext (not `SQLite format 3`), and plaintext byte grep for `Airtel` returned `0` matches.
  - **PrivacyLogger Logcat Proof:** Emitted only sanitized event tokens (`event=vault_loaded count=7`, `event=record_confirmed recordId=r_... kind=LOAN`).

---

## Honest MVP Scope & Limitations

- **Local Device Encryption Scope (Stage F.2):** Active personal records, draft confirmations, and preferences persist on device via **Room `2.7.1` + `net.zetetic:sqlcipher-android:4.6.1`** using an Android Keystore (`AES/GCM/NoPadding`) wrapped CSPRNG 256-bit DEK (`allowBackup="false"` + `dataExtractionRules`). Not yet synced to remote FastAPI/PostgreSQL (`ADR-003`).
- **Deterministic mock AI only:** `DeterministicMockIntelligenceProvider` performs local English/Telugu regex and keyword classification (`₹0.00` API cost). No live LLM network call occurs.
- **Physical device tests pending:** Hardware OEM Doze/battery-restriction behavior, TalkBack screen reader ergonomics, and physical fingerprint/biometric gate are still **pending physical smartphone** availability.
- **Explicit scope boundary:** Personal MVP only — no Family E2EE messaging, Business workflows, Trusted Circles, or public social feeds.
