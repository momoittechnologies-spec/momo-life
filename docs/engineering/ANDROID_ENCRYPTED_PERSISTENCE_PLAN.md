# MOMO Life — Encrypted Persistent Memory Implementation Plan (Stage F.2)

**Status:** Proposed architecture & engineering blueprint (**DO NOT start implementation until founder APK review and Stage F.2 authorization**).  
**Honest Baseline Disclosure:** Current MVP commit `29cf8c7` validates packaging and Keystore passphrase wrapping solely via an isolated probe (`SqlCipherVaultEvaluation.kt` -> `eval_probe` table inside `momo_eval_synthetic.sqlite3`). Active user records, drafts, and chat messages currently reside in memory (`LifeRepository.kt`) and **do not yet survive process kill**.

---

## 1. Compatibility Matrix (`Room` + `sqlcipher-android`)

| Dependency | Evaluated Version | Compatibility Note |
|---|---|---|
| `androidx.room:room-runtime` & `room-ktx` + `room-compiler` (KSP) | `2.7.1` (aligns with AGP `8.9.1`, Kotlin `2.1.21`, compileSdk `35`) | Uses `SupportSQLiteOpenHelper.Factory` via Room `.openHelperFactory(...)`. |
| `net.zetetic:sqlcipher-android` | `4.6.1` (already validated on `Pixel_6` APK!) | Official Zetetic replacement for deprecated `android-database-sqlcipher`; ships `SupportOpenHelperFactory(ByteArray, ...)`. |
| `androidx.sqlite:sqlite` | `2.4.0`+ | Matches Room `2.7.x` `SupportSQLite` interfaces cleanly. |
| `androidx.security:security-crypto`? | **Do NOT use** | Deprecated by Google; use direct **Android Keystore (`AES/GCM/NoPadding`) + CSPRNG Data Encryption Key (DEK)** wrapped into private `SharedPreferences` / protobuf DataStore instead. |

---

## 2. Key Management, Secure Key Generation & Rotation Architecture

1. **Key Hierarchy (Envelope Encryption):**
   - **Master Key (KEK):** Generated once inside Android Keystore (`KeyProperties.PURPOSE_ENCRYPT or PURPOSE_DECRYPT`, `AES/GCM/256-bit`, `KeyGenParameterSpec` alias `momo_life_vault_kek_v1`, non-exportable hardware-backed StrongBox/TEE when supported).
   - **Database Encryption Key (DEK):** 32 random bytes (`256-bit`) generated via `java.security.SecureRandom` -> zeroed after SQLCipher initialization (`Arrays.fill(dek, 0)`). Never derive DEK from device IDs, timestamps, or hardcoded constants.
   - **Persistence of Wrapped DEK:** Encrypted `DEK` + `12-byte GCM IV` stored in mode-private file (`datastore/vault_key.pb` or `MODE_PRIVATE` prefs — not plaintext DB).
2. **Android Keystore Unavailability / Failure Recovery:**
   - Wrap key access cleanly inside `VaultKeyResult` (`Success`, `KeyPermanentlyInvalidated`, `KeystoreLocked`, `CorruptedEnvelope`).
   - Do **not** silently wipe user records or recreate a new DB on transient Keystore binder errors! Present an explicit calm **Vault Recovery / Unlock Error** dialog distinguishing retryable OS lock errors from permanent biometric/key invalidation (`KeyPermanentlyInvalidatedException`), offering local safe reset only with explicit typed confirmation.

---

## 3. Room Schema, Migrations & Hard Deletion (`secure_delete`)

1. **Core Tables (`MomoVaultDatabase`, `version = 1`, `exportSchema = true`):**
   - `life_records`: `id (PK)`, `kind`, `title_en`, `title_te`, `due_epoch_ms`, `due_timezone`, `amount_paise`, `notes_en`, `notes_te`, `source_text`, `confirmed_at`, `version`, `status`, `reminder_pref`, `visibility`, `masked_preview`, `sensitive_ciphertext` (optional second layer or SQLCipher DB protection), `updated_at_ms`.
   - `draft_confirmations`: `draft_id (PK)`, `record_id`, `confirmed_at_ms` — enforces **persistent transactional idempotency** even across app restarts.
   - `outbox_ops`: `op_id (PK)`, `record_id`, `op_type`, `payload_json`, `status`, `retry_count` — prepares clean handoff to Stage G offline sync (`ADR-003`).
   - `user_preferences`: `user_name`, `language`, `ai_tone`, `theme_mode`, `comfort_mode`, `onboarding_completed`.
2. **Migrations & Hard Deletion:**
   - Export Room schema JSON under `android/app/schemas/` checked into Git (`ksp { arg("room.schemaLocation", "$projectDir/schemas") }`).
   - Write additive `Migration(1, 2)` scripts with automated `MigrationTestHelper` verification (no `fallbackToDestructiveMigration()` in production builds!).
   - Execute `PRAGMA cipher_memory_security = ON;` and `PRAGMA secure_delete = ON;` inside `SupportSQLiteOpenHelper.Callback.onOpen` so deleted personal records physically overwrite SQLite B-tree pages rather than leaving plaintext slack in the encrypted file.

---

## 4. Process-Death Recovery & Restart Persistence

- **Activity / Process Kill:** Replace singleton-style mutable `MomoViewModel` in-memory lists with reactive `Flow<List<LifeRecord>>` backed by Room DAO queries (`Dispatchers.IO`).
- **Transient Draft Recovery:** Persist unsaved `Capture` draft text and `draftId` via `SavedStateHandle` (handles OS background process kill cleanly while user switches apps to copy a message/bill number).
- **Seed Idempotency:** Insert starter synthetic fixtures **only on first vault creation** (`onboarding_completed == false && recordCount == 0`) or behind a visible `"Load sample data"` option — never overwriting real user edits on restart.

---

## 5. Backup, Data Extraction & Logging Boundaries

1. **Android Backup / Device Transfer Boundaries:**
   - Keep `android:allowBackup="false"` in `AndroidManifest.xml`.
   - Add explicit `android:dataExtractionRules="@xml/data_extraction_rules"` (API 31+) and `android:fullBackupContent="@xml/backup_rules"` (API <=30) explicitly excluding `databases/momo_vault.db*`, `shared_prefs/`, and `datastore/` from cloud Auto Backup and D2D transfer unless an explicit user-initiated encrypted export feature (`ADR-002`) is built later.
2. **Zero Sensitive Data in Logs:**
   - Wrap logging in a small internal `PrivacyLogger` that drops payloads in release (`BuildConfig.DEBUG` check) and redacts any record titles, notes, `source_text`, amounts, or policy numbers even in debug builds — logging only opaque UUIDs, operation types, latency, and SQLite error codes.
   - Configure ProGuard/R8 release rules to strip `Log.d`/`Log.v`.

---

## 6. Verification & Regression Test Plan (Stage F.2 Gate)

| Test Category | Target Verification |
|---|---|
| **Cipher Verification (Unit/Instrumented)** | Verify raw bytes of `momo_vault.db` on disk do **not** contain plaintext SQLite magic header (`SQLite format 3\u0000`) or inserted strings (`"Airtel"`, `"4829"`). |
| **Restart & Process-Death Instrumented Test** | Create/edit/delete record -> kill process via `am kill` / `ActivityScenario.recreate()` -> assert updated record `version`, draft text (`SavedStateHandle`), and deleted hard removal persist cleanly. |
| **Key Mismatch Negative Test** | Attempt opening `momo_vault.db` with an altered 1-bit wrong key -> assert fail-closed `SQLiteException`, never silent fallback to unencrypted SQLite. |
| **Migration Regression Test** | Run Room `MigrationTestHelper` across v1 -> v2 test fixtures validating schema integrity and INR paise precision. |
| **Idempotency Replay Test** | Attempt confirming same `draftId` twice across DB reopen -> assert single record row created. |
