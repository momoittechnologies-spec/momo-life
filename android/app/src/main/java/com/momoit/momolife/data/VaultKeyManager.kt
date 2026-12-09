package com.momoit.momolife.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyPermanentlyInvalidatedException
import android.security.keystore.KeyProperties
import android.util.Base64
import com.momoit.momolife.core.PrivacyLogger
import java.security.KeyStore
import java.security.SecureRandom
import java.util.Arrays
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

sealed class VaultKeyResult {
    data class Unlocked(val dek: ByteArray) : VaultKeyResult()
    data class KeyInvalidated(val reason: String) : VaultKeyResult()
    data class Error(val reason: String) : VaultKeyResult()
}

data class VaultHealthStatus(
    val encryptedActive: Boolean,
    val keystoreBacked: Boolean,
    val invalidated: Boolean = false,
    val recoverableError: Boolean = false,
    val consumerSummaryEn: String,
    val consumerSummaryTe: String,
    val diagnosticDetail: String
)

/**
 * Manages an Android Keystore AES-256-GCM KEK wrapping a CSPRNG 256-bit DEK for SQLCipher.
 * Fails closed: never silently falls back to plaintext SQLite or wipes existing user data on key error.
 */
object VaultKeyManager {
    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val KEY_ALIAS = "momo_life_vault_kek_v1"
    private const val PREFS_NAME = "momo_vault_envelope"
    private const val KEY_BLOB = "wrapped_dek_v1"

    fun obtainDatabaseKey(context: Context): VaultKeyResult {
        return try {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val existingBlob = prefs.getString(KEY_BLOB, null)
            val ks = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }

            if (existingBlob != null) {
                val entry = ks.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry
                    ?: return VaultKeyResult.KeyInvalidated("Keystore master key missing while encrypted vault envelope exists.")
                val parts = existingBlob.split(":")
                if (parts.size != 2) {
                    return VaultKeyResult.Error("Encrypted vault key envelope format is invalid.")
                }
                val iv = Base64.decode(parts[0], Base64.NO_WRAP)
                val ct = Base64.decode(parts[1], Base64.NO_WRAP)
                val cipher = Cipher.getInstance("AES/GCM/NoPadding")
                cipher.init(Cipher.DECRYPT_MODE, entry.secretKey, GCMParameterSpec(128, iv))
                VaultKeyResult.Unlocked(cipher.doFinal(ct))
            } else {
                val masterKey = getOrCreateMasterKey(ks)
                val dek = ByteArray(32).also { SecureRandom().nextBytes(it) }
                val cipher = Cipher.getInstance("AES/GCM/NoPadding")
                cipher.init(Cipher.ENCRYPT_MODE, masterKey)
                val ct = cipher.doFinal(dek)
                val blob = "${Base64.encodeToString(cipher.iv, Base64.NO_WRAP)}:${Base64.encodeToString(ct, Base64.NO_WRAP)}"
                val committed = prefs.edit().putString(KEY_BLOB, blob).commit()
                if (!committed) {
                    Arrays.fill(dek, 0.toByte())
                    return VaultKeyResult.Error("Unable to store wrapped encryption envelope safely.")
                }
                VaultKeyResult.Unlocked(dek)
            }
        } catch (e: KeyPermanentlyInvalidatedException) {
            PrivacyLogger.warnEvent("vault_key_invalidated", e.javaClass.simpleName)
            VaultKeyResult.KeyInvalidated("Device security key was invalidated by the system.")
        } catch (t: Throwable) {
            PrivacyLogger.warnEvent("vault_key_unlock_error", t.javaClass.simpleName)
            VaultKeyResult.Error("Unable to unlock local security key (${t.javaClass.simpleName}).")
        }
    }

    fun resetKeyAndDatabaseFiles(context: Context, dbFileName: String) {
        runCatching {
            val ks = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
            if (ks.containsAlias(KEY_ALIAS)) ks.deleteEntry(KEY_ALIAS)
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
        context.deleteDatabase(dbFileName)
        context.deleteDatabase("$dbFileName-wal")
        context.deleteDatabase("$dbFileName-shm")
    }

    private fun getOrCreateMasterKey(ks: KeyStore): SecretKey {
        if (ks.containsAlias(KEY_ALIAS)) {
            (ks.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry)?.let { return it.secretKey }
        }
        val gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        gen.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return gen.generateKey()
    }
}
