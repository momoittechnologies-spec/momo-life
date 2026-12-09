package com.momoit.momolife.core

import android.Manifest
import android.app.ActivityManager
import android.app.AlarmManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

enum class DeviceTier(val labelEn: String, val labelTe: String) {
    ENTRY("Entry / Low-RAM", "ఎంట్రీ / తక్కువ RAM"),
    STANDARD("Standard", "సాధారణ"),
    HIGH("High-Memory", "అధిక RAM")
}

data class DeviceCapabilityReport(
    val tier: DeviceTier,
    val totalRamMb: Long,
    val availableRamMb: Long,
    val isLowRamDevice: Boolean,
    val sdkInt: Int,
    val manufacturer: String,
    val model: String,
    val notificationPermissionGranted: Boolean,
    val exactAlarmAllowed: Boolean,
    val batteryOptimizationIgnored: Boolean,
    val comfortRecommended: Boolean
)

/**
 * Assesses real Android device hardware/OS capabilities and provides pure-Kotlin
 * tier classification helpers for JVM unit testing.
 */
object DeviceCapabilityAssessor {
    private const val ENTRY_MAX_RAM_MB = 3072L
    private const val STANDARD_MAX_RAM_MB = 6144L
    private const val BYTES_PER_MB = 1024L * 1024L

    fun classifyTier(totalRamMb: Long, isLowRamDevice: Boolean): DeviceTier {
        if (isLowRamDevice || totalRamMb <= ENTRY_MAX_RAM_MB) return DeviceTier.ENTRY
        if (totalRamMb <= STANDARD_MAX_RAM_MB) return DeviceTier.STANDARD
        return DeviceTier.HIGH
    }

    fun shouldRecommendComfort(tier: DeviceTier, isLowRamDevice: Boolean): Boolean {
        return isLowRamDevice || tier == DeviceTier.ENTRY
    }

    fun buildReport(
        totalRamMb: Long,
        availableRamMb: Long,
        isLowRamDevice: Boolean,
        sdkInt: Int,
        manufacturer: String,
        model: String,
        notificationPermissionGranted: Boolean,
        exactAlarmAllowed: Boolean,
        batteryOptimizationIgnored: Boolean
    ): DeviceCapabilityReport {
        val safeTotal = totalRamMb.coerceAtLeast(0L)
        val safeAvail = availableRamMb.coerceIn(0L, safeTotal.coerceAtLeast(availableRamMb.coerceAtLeast(0L)))
        val tier = classifyTier(safeTotal, isLowRamDevice)
        return DeviceCapabilityReport(
            tier = tier,
            totalRamMb = safeTotal,
            availableRamMb = safeAvail,
            isLowRamDevice = isLowRamDevice,
            sdkInt = sdkInt,
            manufacturer = manufacturer.ifBlank { "Unknown" },
            model = model.ifBlank { "Device" },
            notificationPermissionGranted = notificationPermissionGranted,
            exactAlarmAllowed = exactAlarmAllowed,
            batteryOptimizationIgnored = batteryOptimizationIgnored,
            comfortRecommended = shouldRecommendComfort(tier, isLowRamDevice)
        )
    }

    fun assess(context: Context): DeviceCapabilityReport {
        val appCtx = context.applicationContext ?: context
        val memInfo = ActivityManager.MemoryInfo()
        val activityManager = runCatching {
            appCtx.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        }.getOrNull()

        val hasMemInfo = runCatching {
            activityManager?.getMemoryInfo(memInfo)
            activityManager != null
        }.getOrDefault(false)

        val totalRamMb = if (hasMemInfo) memInfo.totalMem / BYTES_PER_MB else 0L
        val availableRamMb = if (hasMemInfo) memInfo.availMem / BYTES_PER_MB else 0L
        val isLowRam = runCatching { activityManager?.isLowRamDevice ?: false }.getOrDefault(false)

        val sdkInt = Build.VERSION.SDK_INT
        val manufacturer = runCatching { Build.MANUFACTURER ?: "Unknown" }.getOrDefault("Unknown")
        val model = runCatching { Build.MODEL ?: "Device" }.getOrDefault("Device")

        val notificationGranted = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    appCtx,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                NotificationManagerCompat.from(appCtx).areNotificationsEnabled()
            }
        }.getOrDefault(false)

        val exactAlarmAllowed = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val alarmManager = appCtx.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
                alarmManager?.canScheduleExactAlarms() == true
            } else {
                true
            }
        }.getOrDefault(false)

        val batteryIgnored = runCatching {
            val powerManager = appCtx.getSystemService(Context.POWER_SERVICE) as? PowerManager
            powerManager?.isIgnoringBatteryOptimizations(appCtx.packageName) == true
        }.getOrDefault(false)

        return buildReport(
            totalRamMb = totalRamMb,
            availableRamMb = availableRamMb,
            isLowRamDevice = isLowRam,
            sdkInt = sdkInt,
            manufacturer = manufacturer,
            model = model,
            notificationPermissionGranted = notificationGranted,
            exactAlarmAllowed = exactAlarmAllowed,
            batteryOptimizationIgnored = batteryIgnored
        )
    }
}
