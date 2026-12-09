package com.momoit.momolife.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.momoit.momolife.MainActivity
import com.momoit.momolife.core.LifeRecord
import com.momoit.momolife.core.PrivacyLogger
import com.momoit.momolife.core.RecordKind
import com.momoit.momolife.core.RecordStatus
import com.momoit.momolife.core.ReferenceClock
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

data class SafeNotificationContent(
    val channelId: String,
    val title: String,
    val body: String,
    val lockScreenVisibilityPrivate: Boolean
)

/**
 * Builds lock-screen-safe notification payloads without exposing titles, amounts, or notes.
 */
object ReminderNotificationPayload {
    const val CHANNEL_ID = "momo_reminders"
    const val EXTRA_RECORD_ID = "momo_record_id"

    fun buildSafeContent(record: LifeRecord, telugu: Boolean = false): SafeNotificationContent {
        // Intentionally ignores record.titleEn/titleTe/amountPaise/notes/source to protect lock-screen privacy.
        val _redactedId = record.id
        return buildSafeContent(telugu = telugu)
    }

    fun buildSafeContent(telugu: Boolean = false): SafeNotificationContent {
        return if (telugu) {
            SafeNotificationContent(
                channelId = CHANNEL_ID,
                title = "MOMO Life రిమైండర్",
                body = "మీకు ఒక MOMO Life రిమైండర్ షెడ్యూల్ చేయబడింది",
                lockScreenVisibilityPrivate = true
            )
        } else {
            SafeNotificationContent(
                channelId = CHANNEL_ID,
                title = "MOMO Life Reminder",
                body = "You have a scheduled MOMO Life reminder",
                lockScreenVisibilityPrivate = true
            )
        }
    }
}

interface ReminderBridge {
    fun scheduleForRecord(record: LifeRecord, clock: ReferenceClock)
    fun cancelForRecord(recordId: String)
    fun rescheduleAll(records: List<LifeRecord>, clock: ReferenceClock)
}

object NoOpReminderBridge : ReminderBridge {
    override fun scheduleForRecord(record: LifeRecord, clock: ReferenceClock) = Unit
    override fun cancelForRecord(recordId: String) = Unit
    override fun rescheduleAll(records: List<LifeRecord>, clock: ReferenceClock) = Unit
}

class AndroidReminderBridge(private val context: Context) : ReminderBridge {
    private val appContext = context.applicationContext ?: context

    override fun scheduleForRecord(record: LifeRecord, clock: ReferenceClock) {
        ReminderScheduler.scheduleReminder(appContext, record, clock)
    }

    override fun cancelForRecord(recordId: String) {
        ReminderScheduler.cancelReminder(appContext, recordId)
    }

    override fun rescheduleAll(records: List<LifeRecord>, clock: ReferenceClock) {
        ReminderScheduler.rescheduleAllActive(appContext, records, clock)
    }
}

object ReminderScheduler {
    private const val WORK_PREFIX = "momo_reminder_"

    fun ensureChannel(context: Context) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val existing = nm.getNotificationChannel(ReminderNotificationPayload.CHANNEL_ID)
        if (existing != null) return
        val channel = NotificationChannel(
            ReminderNotificationPayload.CHANNEL_ID,
            "MOMO Life Reminders",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Privacy-safe scheduled reminders from MOMO Life"
            lockscreenVisibility = NotificationCompat.VISIBILITY_PRIVATE
        }
        nm.createNotificationChannel(channel)
    }

    fun reminderOffsetMinutes(reminderPref: String): Long? {
        return when (reminderPref.lowercase()) {
            "none" -> null
            "at_time", "0m" -> 0L
            "15m" -> 15L
            "30m" -> 30L
            "1h", "60m" -> 60L
            else -> 15L
        }
    }

    fun computeTriggerInstant(record: LifeRecord, zoneId: ZoneId, nowInstant: Instant): Instant? {
        if (record.status != RecordStatus.ACTIVE || record.kind == RecordKind.MEMORY) return null
        val dueDate = record.dueDate ?: return null
        val dueTime = record.dueTime ?: return null
        val offsetMins = reminderOffsetMinutes(record.reminderPref) ?: return null

        val dueInstant = ZonedDateTime.of(dueDate, dueTime, zoneId).toInstant()
        if (!dueInstant.isAfter(nowInstant)) return null

        val preferred = dueInstant.minusSeconds(offsetMins * 60L)
        return if (preferred.isAfter(nowInstant)) preferred else dueInstant
    }

    fun scheduleReminder(context: Context, record: LifeRecord, clock: ReferenceClock) {
        val appCtx = context.applicationContext ?: context
        ensureChannel(appCtx)

        val nowInstant = clock.snapshot().zonedNow.toInstant()
        val triggerInstant = computeTriggerInstant(record, clock.zoneId, nowInstant)
        if (triggerInstant == null) {
            cancelReminder(appCtx, record.id)
            return
        }

        val delayMs = (triggerInstant.toEpochMilli() - nowInstant.toEpochMilli()).coerceAtLeast(1_000L)
        val alarmManager = appCtx.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
        val canUseExact = alarmManager != null && (
            Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                runCatching { alarmManager.canScheduleExactAlarms() }.getOrDefault(false)
            )

        if (canUseExact) {
            val pendingIntent = buildAlarmPendingIntent(appCtx, record.id, createIfMissing = true)
            if (pendingIntent != null) {
                val scheduledExact = scheduleExactAlarmGuarded(
                    alarmManager!!,
                    System.currentTimeMillis() + delayMs,
                    pendingIntent
                )
                if (scheduledExact) {
                    runCatching { WorkManager.getInstance(appCtx).cancelUniqueWork("$WORK_PREFIX${record.id}") }
                    PrivacyLogger.debugEvent(
                        "reminder_scheduled",
                        mapOf("recordId" to record.id, "status" to "exact_alarm")
                    )
                    return
                }
            }
        }

        scheduleWorkFallback(appCtx, record.id, delayMs)
    }

    @SuppressLint("MissingPermission")
    private fun scheduleExactAlarmGuarded(
        alarmManager: AlarmManager,
        triggerAtMillis: Long,
        pendingIntent: PendingIntent
    ): Boolean {
        return try {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
            true
        } catch (_: SecurityException) {
            false
        }
    }

    private fun scheduleWorkFallback(context: Context, recordId: String, delayMs: Long) {
        cancelAlarmOnly(context, recordId)
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .setInputData(workDataOf(ReminderNotificationPayload.EXTRA_RECORD_ID to recordId))
            .build()
        runCatching {
            WorkManager.getInstance(context).enqueueUniqueWork(
                "$WORK_PREFIX$recordId",
                ExistingWorkPolicy.REPLACE,
                request
            )
        }
        PrivacyLogger.debugEvent(
            "reminder_scheduled",
            mapOf("recordId" to recordId, "status" to "workmanager_fallback")
        )
    }

    fun cancelReminder(context: Context, recordId: String) {
        val appCtx = context.applicationContext ?: context
        cancelAlarmOnly(appCtx, recordId)
        runCatching {
            WorkManager.getInstance(appCtx).cancelUniqueWork("$WORK_PREFIX$recordId")
        }
        PrivacyLogger.debugEvent("reminder_cancelled", mapOf("recordId" to recordId))
    }

    private fun cancelAlarmOnly(context: Context, recordId: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val existing = buildAlarmPendingIntent(context, recordId, createIfMissing = false) ?: return
        runCatching {
            alarmManager.cancel(existing)
            existing.cancel()
        }
    }

    fun rescheduleAllActive(context: Context, records: List<LifeRecord>, clock: ReferenceClock) {
        val appCtx = context.applicationContext ?: context
        ensureChannel(appCtx)
        var scheduledCount = 0
        val nowInstant = clock.snapshot().zonedNow.toInstant()
        records.forEach { rec ->
            if (computeTriggerInstant(rec, clock.zoneId, nowInstant) != null) {
                scheduleReminder(appCtx, rec, clock)
                scheduledCount++
            } else {
                cancelReminder(appCtx, rec.id)
            }
        }
        PrivacyLogger.debugEvent(
            "reminders_rescheduled",
            mapOf("count" to scheduledCount.toString())
        )
    }

    fun postSafeNotification(context: Context, recordId: String, telugu: Boolean = false) {
        val appCtx = context.applicationContext ?: context
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                appCtx,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                PrivacyLogger.debugEvent("reminder_post_skipped_no_perm", mapOf("recordId" to recordId))
                return
            }
        }

        ensureChannel(appCtx)
        val payload = ReminderNotificationPayload.buildSafeContent(telugu = telugu)
        val launchIntent = Intent(appCtx, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            appCtx,
            recordId.hashCode(),
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val publicFallback = NotificationCompat.Builder(appCtx, payload.channelId)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(payload.title)
            .setContentText(payload.body)
            .setAutoCancel(true)
            .build()

        val notification = NotificationCompat.Builder(appCtx, payload.channelId)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(payload.title)
            .setContentText(payload.body)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setPublicVersion(publicFallback)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(appCtx).notify(recordId.hashCode(), notification)
            PrivacyLogger.debugEvent("reminder_notification_posted", mapOf("recordId" to recordId))
        }.onFailure { err ->
            PrivacyLogger.warnEvent("reminder_notification_error", err.javaClass.simpleName)
        }
    }

    private fun buildAlarmPendingIntent(
        context: Context,
        recordId: String,
        createIfMissing: Boolean
    ): PendingIntent? {
        val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            putExtra(ReminderNotificationPayload.EXTRA_RECORD_ID, recordId)
        }
        val flags = if (createIfMissing) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        }
        return PendingIntent.getBroadcast(context, recordId.hashCode(), intent, flags)
    }
}
