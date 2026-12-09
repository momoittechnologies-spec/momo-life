package com.momoit.momolife.core

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

data class ClockSnapshot(
    val zonedNow: ZonedDateTime,
    val localDate: LocalDate,
    val localTime: LocalTime,
    val formattedDateEn: String,
    val formattedDateTe: String,
    val formattedTime12: String,
    val greetingEn: String,
    val greetingTe: String
)

class ReferenceClock(
    private var fixedNowIso: String = DEFAULT_REFERENCE_NOW_ISO
) {
    val zoneId: ZoneId = ZoneId.of("Asia/Kolkata")

    fun setFixedNow(iso: String) {
        fixedNowIso = iso
    }

    fun snapshot(): ClockSnapshot {
        val zdt = ZonedDateTime.parse(fixedNowIso).withZoneSameInstant(zoneId)
        val hour = zdt.hour
        val dayEn = zdt.dayOfWeek.name.lowercase().replaceFirstChar { it.uppercase() }
        val monthEn = MONTHS_EN[zdt.monthValue - 1]
        val dateEn = "$dayEn, ${zdt.dayOfMonth} $monthEn ${zdt.year}"
        val dayTe = WEEKDAYS_TE[zdt.dayOfWeek.value % 7]
        val monthTe = MONTHS_TE[zdt.monthValue - 1]
        val dateTe = "$dayTe, ${zdt.dayOfMonth} $monthTe ${zdt.year}"
        val time12 = zdt.format(DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH))
        val greetEn = when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }
        val greetTe = when {
            hour < 12 -> "శుభోదయం"
            hour < 17 -> "శుభ మధ్యాహ్నం"
            else -> "శుభ సాయంత్రం"
        }
        return ClockSnapshot(zdt, zdt.toLocalDate(), zdt.toLocalTime(), dateEn, dateTe, time12, greetEn, greetTe)
    }

    fun classifyBucket(dueDate: LocalDate?, dueTime: LocalTime?, status: RecordStatus, kind: RecordKind): RecordBucket {
        if (status == RecordStatus.COMPLETED || kind == RecordKind.MEMORY) return RecordBucket.HISTORICAL
        if (dueDate == null) return RecordBucket.UPCOMING
        val snap = snapshot()
        val dueZdt = ZonedDateTime.of(dueDate, dueTime ?: LocalTime.of(9, 0), zoneId)
        return when {
            dueZdt.isBefore(snap.zonedNow) -> RecordBucket.OVERDUE
            dueDate == snap.localDate -> RecordBucket.TODAY
            else -> RecordBucket.UPCOMING
        }
    }

    fun formatNaturalDue(dueDate: LocalDate?, dueTime: LocalTime?, telugu: Boolean, snoozedLabel: String = ""): String {
        if (snoozedLabel.isNotBlank()) return snoozedLabel
        if (dueDate == null) return if (telugu) "తేదీ నిర్ణయించలేదు" else "No date set"
        val snap = snapshot()
        val tStr = (dueTime ?: LocalTime.of(9, 0)).format(DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH))
        if (dueDate == snap.localDate) {
            return if (telugu) "ఈ రోజు · $tStr" else "Today · $tStr"
        }
        val mStr = if (telugu) MONTHS_TE[dueDate.monthValue - 1] else MONTHS_EN[dueDate.monthValue - 1]
        val yr = if (dueDate.year != snap.localDate.year) " ${dueDate.year}" else ""
        return "${dueDate.dayOfMonth} $mStr$yr · $tStr"
    }

    companion object {
        const val DEFAULT_REFERENCE_NOW_ISO = "2026-12-09T15:30:00+05:30"
        private val MONTHS_EN = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
        private val MONTHS_TE = listOf("జనవరి", "ఫిబ్రవరి", "మార్చి", "ఏప్రిల్", "మే", "జూన్", "జూలై", "ఆగస్టు", "సెప్టెంబర్", "అక్టోబర్", "నవంబర్", "డిసెంబర్")
        private val WEEKDAYS_TE = listOf("ఆదివారం", "సోమవారం", "మంగళవారం", "బుధవారం", "గురువారం", "శుక్రవారం", "శనివారం")
    }
}
