package com.momoit.momolife.core

import java.time.Clock
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZonedDateTime
import java.time.ZoneId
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

data class ReplanSlot(
    val date: LocalDate,
    val time: LocalTime,
    val zonedDateTime: ZonedDateTime,
    val labelEn: String,
    val labelTe: String
)

class ReferenceClock private constructor(
    private var nowProvider: () -> ZonedDateTime,
    private var zoneProvider: () -> ZoneId
) {
    /**
     * App clock defaulting to the synthetic baseline date/time rendered in the device's active time zone.
     */
    constructor() : this(
        nowProvider = {
            val z = ZoneId.systemDefault()
            ZonedDateTime.of(2026, 12, 9, 15, 30, 0, 0, z)
        },
        zoneProvider = { ZoneId.systemDefault() }
    )

    constructor(fixedNowIso: String, overrideZone: ZoneId? = null) : this(
        nowProvider = {
            val parsed = ZonedDateTime.parse(fixedNowIso)
            val z = overrideZone ?: parsed.zone
            parsed.withZoneSameInstant(z)
        },
        zoneProvider = {
            overrideZone ?: ZonedDateTime.parse(fixedNowIso).zone
        }
    )

    constructor(clock: Clock) : this(
        nowProvider = { ZonedDateTime.now(clock) },
        zoneProvider = { clock.zone }
    )

    val zoneId: ZoneId
        get() = zoneProvider()

    fun setFixedNow(iso: String) {
        val parsed = ZonedDateTime.parse(iso)
        val z = parsed.zone
        nowProvider = { parsed.withZoneSameInstant(z) }
        zoneProvider = { z }
    }

    fun snapshot(): ClockSnapshot {
        val activeZone = zoneProvider()
        val zdt = nowProvider().withZoneSameInstant(activeZone)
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

    /**
     * Computes future candidate slots strictly after the app clock in its active time zone,
     * keeping reminders outside quiet hours (22:00 - 07:00).
     */
    fun suggestReplanSlots(
        count: Int = 3,
        quietStartHour: Int = 22,
        quietEndHour: Int = 7
    ): List<ReplanSlot> {
        val snap = snapshot()
        val now = snap.zonedNow
        val minLeadZdt = now.plusMinutes(30)
        val today = snap.localDate
        val zone = now.zone
        val timeFmt = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH)

        val candidateTimes = listOf(
            LocalTime.of(8, 30),
            LocalTime.of(10, 30),
            LocalTime.of(19, 30),
            LocalTime.of(20, 30)
        )

        val results = mutableListOf<ReplanSlot>()
        for (dayOffset in 0L..3L) {
            val candidateDate = today.plusDays(dayOffset)
            for (candidateTime in candidateTimes) {
                val candidateZdt = ZonedDateTime.of(candidateDate, candidateTime, zone)
                if (candidateZdt.isBefore(minLeadZdt)) continue
                if (candidateZdt.hour !in quietEndHour until quietStartHour) continue

                val time12 = candidateZdt.format(timeFmt)
                val (lblEn, lblTe) = when (dayOffset) {
                    0L -> if (candidateZdt.hour >= 17) {
                        "Tonight · $time12" to "ఈ రోజు రాత్రి · $time12"
                    } else {
                        "Today · $time12" to "ఈ రోజు · $time12"
                    }
                    1L -> "Tomorrow · $time12" to "రేపు · $time12"
                    else -> {
                        val mEn = MONTHS_EN[candidateDate.monthValue - 1]
                        val mTe = MONTHS_TE[candidateDate.monthValue - 1]
                        "${candidateDate.dayOfMonth} $mEn · $time12" to "${candidateDate.dayOfMonth} $mTe · $time12"
                    }
                }
                results += ReplanSlot(
                    date = candidateZdt.toLocalDate(),
                    time = candidateZdt.toLocalTime(),
                    zonedDateTime = candidateZdt,
                    labelEn = lblEn,
                    labelTe = lblTe
                )
                if (results.size >= count) return results
            }
        }
        return results
    }

    fun classifyBucket(dueDate: LocalDate?, dueTime: LocalTime?, status: RecordStatus, kind: RecordKind): RecordBucket {
        if (status == RecordStatus.COMPLETED || kind == RecordKind.MEMORY) return RecordBucket.HISTORICAL
        if (dueDate == null) return RecordBucket.UPCOMING
        val snap = snapshot()
        val dueZdt = ZonedDateTime.of(dueDate, dueTime ?: LocalTime.of(9, 0), snap.zonedNow.zone)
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
