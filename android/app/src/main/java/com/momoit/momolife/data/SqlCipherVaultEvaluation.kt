package com.momoit.momolife.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import net.zetetic.database.sqlcipher.SQLiteDatabase
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

data class VaultEvaluationStatus(
    val sqlCipherLoaded: Boolean,
    val keystoreActive: Boolean,
    val message: String
)

/**
 * Evaluates AndroidKeyStore AES-GCM key wrapping + SQLCipher encrypted SQLite opening.
 * Honest evaluation spike: stores synthetic demo records only; not certified production custody.
 */
object SqlCipherVaultEvaluation {
    private const val KEY_ALIAS = "momo_life_v02_eval_wrap"
    private const val PREFS = "momo_eval_vault_meta"
    private const val KEY_BLOB = "wrapped_db_key"

    fun verifyEncryptedVault(context: Context): VaultEvaluationStatus {
        return try {
            System.loadLibrary("sqlcipher")
            val passphrase = getOrCreateWrappedPassphrase(context)
            val dbFile = context.getDatabasePath("momo_eval_synthetic.sqlite3")
            dbFile.parentFile?.mkdirs()
            val db = SQLiteDatabase.openOrCreateDatabase(dbFile, passphrase, null, null)
            db.use {
                it.execSQL("CREATE TABLE IF NOT EXISTS eval_probe (id INTEGER PRIMARY KEY, checked_at TEXT NOT NULL);")
                it.execSQL("INSERT OR REPLACE INTO eval_probe(id, checked_at) VALUES (1, 'ok');")
            }
            VaultEvaluationStatus(
                sqlCipherLoaded = true,
                keystoreActive = true,
                message = "SQLCipher + AndroidKeyStore evaluation active (synthetic sample DB)"
            )
        } catch (t: Throwable) {
            VaultEvaluationStatus(
                sqlCipherLoaded = false,
                keystoreActive = false,
                message = "SQLCipher fallback (${t.javaClass.simpleName}): in-memory synthetic store active"
            )
        }
    }

    private fun getOrCreateWrappedPassphrase(context: Context): ByteArray {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val existing = prefs.getString(KEY_BLOB, null)
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val secretKey = if (ks.containsAlias(KEY_ALIAS)) {
            (ks.getEntry(KEY_ALIAS, null) as KeyStore.SecretKeyEntry).secretKey
        } else {
            val gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
            gen.init(
                KeyGenParameterSpec.Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .build()
            )
            gen.generateKey()
        }

        if (existing != null) {
            val parts = existing.split(":")
            val iv = Base64.decode(parts[0], Base64.NO_WRAP)
            val ct = Base64.decode(parts[1], Base64.NO_WRAP)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(128, iv))
            return cipher.doFinal(ct)
        }

        val raw = ByteArray(32).also { SecureRandom().nextBytes(it) }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, secretKey)
        val ct = cipher.doFinal(raw)
        val blob = "${Base64.encodeToString(cipher.iv, Base64.NO_WRAP)}:${Base64.encodeToString(ct, Base64.NO_WRAP)}"
        prefs.edit().putString(KEY_BLOB, blob).apply()
        return raw
    }
}
