# Android Environment Readiness & Device Test Protocol

**Audit Date:** 9 December 2026  
**Workstation:** Windows 11 (`10.0 amd64`)  
**Policy:** Read-only inspection performed first; no global environment variables altered.

---

## 1. Installed Environment Inventory (Verified)

| Component | Detected State | Path / Version |
|---|---|---|
| **Java (System)** | Ready | `JAVA_HOME = C:\Program Files\Eclipse Adoptium\jdk-21.0.10.7-hotspot\` (OpenJDK `21.0.10` LTS) |
| **Java (Android Studio JBR)** | Ready | `C:\Program Files\Android\Android Studio\jbr\bin\java.exe` (OpenJDK `21.0.9`) |
| **Android Studio** | Installed | `C:\Program Files\Android\Android Studio` |
| **Android SDK Root** | Installed | `C:\Users\Mohan\AppData\Local\Android\Sdk` |
| **SDK Platforms** | Installed | `android-31`, `android-33`, `android-34`, `android-35`, `android-36` |
| **Build-Tools** | Installed | `24.0.0`, `27.0.1`, `33.0.1`, `34.0.0`, `35.0.0`, `36.0.0`, `36.0.0-rc1` |
| **Command-Line Tools & NDK** | Installed | `cmdline-tools/latest`, `platform-tools` (`adb.exe`), `ndk`, `cmake` |
| **Emulator & AVD** | Installed | `Pixel_6` AVD (`android-31` & `android-33` `google_apis/x86_64` system images) |
| **Global Gradle** | Installed | `Gradle 9.0.0` (`C:\ProgramData\chocolatey\bin\gradle.exe`) |
| **Cached Gradle Wrappers** | Available locally | `gradle-8.11.1-all`, `gradle-8.12-all`, `gradle-8.14-all` in `~/.gradle/wrapper/dists` |

---

## 2. Identified Gaps & Resolution Plan (Step 4)

| Gap | Impact | Approved Resolution (Applied at V0.2 Scaffold) |
|---|---|---|
| `ANDROID_HOME` / `ANDROID_SDK_ROOT` not set in environment | CLI Gradle builds cannot locate the Android SDK automatically | Generate **Git-ignored** `local.properties` containing `sdk.dir=C\:\\Users\\Mohan\\AppData\\Local\\Android\\Sdk` (added to `.gitignore`). Do not modify global Windows env vars unnecessarily. |
| Global `gradle` on PATH is `9.0.0` | Running global `gradle` directly can conflict with AGP `8.x` | Include a pinned **Gradle Wrapper (`gradlew` / `gradlew.bat`)** locked to **`8.14`** (already cached locally). |
| `emulator` / `sdkmanager` not on `PATH` | Cannot run bare `emulator` without full path | Invoke via `"$env:LOCALAPPDATA\Android\Sdk\emulator\emulator.exe" -avd Pixel_6` during emulator validation. |
| No physical Android device attached (`adb devices -l` empty) | Real OEM battery/Doze behavior cannot be verified yet | Use `Pixel_6` AVD for initial UI/functional checks; keep physical-device tests explicitly marked **Pending physical hardware** until a smartphone is connected. |
| `playwright` not installed | `experiments/poc-v0.1/tests/browser_smoke.py` cannot run | Optionally install Playwright inside an isolated `.venv` only if browser automation is needed later (no global install). |

---

## 3. Pinned Kotlin / AGP / Compose Compatibility Matrix (V0.2 Target)

| Dependency | Pinned Target Version | Notes |
|---|---|---|
| **JDK** | `21` (Temurin `21.0.10` / Studio JBR `21.0.9`) | `jvmTarget = 17` bytecode for broad Android device compatibility |
| **Gradle Wrapper** | `8.14` | Already cached in `~/.gradle/wrapper/dists/gradle-8.14-all` |
| **Android Gradle Plugin (AGP)** | `8.10.1` (or `8.9.2`) | Fully compatible with Gradle `8.14`, JDK `21`, and `compileSdk = 35/36` |
| **Kotlin** | `2.1.21` (with `org.jetbrains.kotlin.plugin.compose`) | Native K2 Compose compiler plugin; eliminates separate Compose compiler version mismatch |
| **minSdk / targetSdk / compileSdk** | `26` / `35` / `35` (or `36`) | Covers Android 8.0+ (~95%+ active Indian Android devices) |
| **Jetpack Compose BOM** | `2025.05.00` (Material 3 + Adaptive + Icons Extended) | Supports smartphone, tablet, and foldable `WindowSizeClass` |
| **Room + SQLCipher** | `Room 2.7.x` + `net.zetetic:sqlcipher-android:4.6.x` | Encrypted local SQLite persistence backed by Android Keystore |
| **WorkManager** | `2.10.x` | Reboot-resilient scheduling + Doze-safe fallback |

---

## 4. Physical-Device Test Scenarios (Prepared for Execution Once Smartphone Connected)

No physical-device tests have been executed yet. Once a target smartphone (ideally mid-tier / budget Indian OEM Android such as Xiaomi/Redmi, Realme, Vivo, or Samsung) is connected over USB debugging, execute and record raw results per device/OS:

1. **Notification Permission States:** Grant, deny once, permanently deny (`POST_NOTIFICATIONS` on Android 13+), and verify graceful in-app banner + settings deep-link.
2. **Doze & App Standby:** Trigger `adb shell dumpsys deviceidle force-idle` and measure delivery delay for `WorkManager` vs `AlarmManager` (`SCHEDULE_EXACT_ALARM` vs inexact window).
3. **Reboot Recovery:** Schedule 3 reminders, reboot phone (`adb reboot`), do not open app manually, verify `BOOT_COMPLETED` receiver re-registers alarms and delivers on time.
4. **OEM Battery Optimization:** Test under default OEM battery saver (MIUI/HyperOS Autostart, ColorOS/Funtouch background lock); verify in-app guidance accuracy without claiming guaranteed bypass.
5. **Network Interruption & Offline Sync:** Capture & edit records in Airplane Mode, reconnect over flaky 3G/4G toggle, verify idempotent `op_id` replay with zero duplicate records.
6. **Low-Memory / Low-Storage Stress:** Test cold start, Telugu scroll performance, and SQLCipher open latency on a 3–4 GB RAM device and under low-storage warning conditions.
