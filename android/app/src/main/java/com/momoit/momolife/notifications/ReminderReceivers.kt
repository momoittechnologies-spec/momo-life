package com.momoit.momolife.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.momoit.momolife.core.AppLanguage
import com.momoit.momolife.core.PrivacyLogger
import com.momoit.momolife.core.ReferenceClock
import com.momoit.momolife.data.MomoVaultDatabase
import com.momoit.momolife.data.VaultKeyManager
import com.momoit.momolife.data.VaultKeyResult
import com.momoit.momolife.data.toDomain
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Arrays

class ReminderAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val recordId = intent.getStringExtra(ReminderNotificationPayload.EXTRA_RECORD_ID) ?: return
        PrivacyLogger.debugEvent("reminder_alarm_fired", mapOf("recordId" to recordId))
        ReminderScheduler.postSafeNotification(context, recordId)
    }
}

class ReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val recordId = inputData.getString(ReminderNotificationPayload.EXTRA_RECORD_ID)
            ?: return Result.failure()
        PrivacyLogger.debugEvent("reminder_worker_fired", mapOf("recordId" to recordId))
        ReminderScheduler.postSafeNotification(applicationContext, recordId)
        return Result.success()
    }
}

/**
 * Reschedules active future reminders from encrypted storage after device reboot or timezone change.
 */
class ReminderRebootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_TIMEZONE_CHANGED) {
            return
        }
        val pendingResult = goAsync()
        val appCtx = context.applicationContext ?: context
        CoroutineScope(Dispatchers.IO).launch {
            var db: MomoVaultDatabase? = null
            try {
                when (val keyResult = VaultKeyManager.obtainDatabaseKey(appCtx)) {
                    is VaultKeyResult.Unlocked -> {
                        val dek = keyResult.dek
                        try {
                            db = MomoVaultDatabase.openEncrypted(appCtx, dek)
                            val dao = db.vaultDao()
                            val records = dao.getAllRecords().map { it.toDomain() }
                            val prefs = dao.getPreferences()?.toDomain()
                            val clock = ReferenceClock()
                            ReminderScheduler.rescheduleAllActive(appCtx, records, clock)
                            PrivacyLogger.debugEvent(
                                "reminders_recovered",
                                mapOf(
                                    "count" to records.size.toString(),
                                    "status" to if (prefs?.language == AppLanguage.TE) "te" else "en"
                                )
                            )
                        } finally {
                            Arrays.fill(dek, 0.toByte())
                        }
                    }
                    is VaultKeyResult.KeyInvalidated,
                    is VaultKeyResult.Error -> {
                        PrivacyLogger.warnEvent("reminders_recovery_vault_locked", action)
                    }
                }
            } catch (t: Throwable) {
                PrivacyLogger.warnEvent("reminders_recovery_failed", t.javaClass.simpleName)
            } finally {
                runCatching { db?.close() }
                pendingResult.finish()
            }
        }
    }
}
