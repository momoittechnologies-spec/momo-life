package com.momoit.momolife.core

import java.time.LocalDate
import java.time.LocalTime

enum class RecordKind(val labelEn: String, val labelTe: String) {
    TASK("Task", "పని"),
    RENEWAL("Renewal", "రెన్యూవల్"),
    LOAN("Loan", "అప్పు"),
    MEMORY("Note", "నోట్")
}

enum class RecordStatus { ACTIVE, COMPLETED }

enum class RecordBucket { OVERDUE, TODAY, UPCOMING, HISTORICAL }

enum class AppLanguage { EN, TE }

enum class ThemePreference { SYSTEM, LIGHT, DARK }

enum class AppDestination {
    SPLASH,
    WELCOME,
    LANGUAGE,
    ONBOARDING,
    TODAY,
    MOMO_AI,
    CAPTURE,
    MEMORY
}

data class LifeRecord(
    val id: String,
    val kind: RecordKind,
    val titleEn: String,
    val titleTe: String,
    val dueDate: LocalDate? = null,
    val dueTime: LocalTime? = null,
    val amountPaise: Long? = null,
    val notesEn: String = "",
    val notesTe: String = "",
    val source: String,
    val confirmedAt: String,
    val version: Int = 1,
    val status: RecordStatus = RecordStatus.ACTIVE,
    val reminderPref: String = "15m",
    val maskedPreview: String? = null,
    val unmaskedValue: String? = null,
    val snoozedLabel: String = ""
)

data class DraftProposal(
    val draftId: String,
    val source: String,
    val kind: RecordKind,
    val title: String,
    val dueDate: LocalDate?,
    val dueTime: LocalTime?,
    val amountStr: String,
    val notes: String = "",
    val reminderPref: String = "15m",
    val ambiguous: Boolean,
    val stale: Boolean = false,
    val safetyBlockedReasonEn: String? = null,
    val safetyBlockedReasonTe: String? = null
)

data class AiMessage(
    val id: String,
    val isUser: Boolean,
    val textEn: String,
    val textTe: String,
    val sourceRecordIds: List<String> = emptyList(),
    val proposal: DraftProposal? = null
)

fun formatInr(paise: Long?): String {
    if (paise == null) return ""
    val rupees = paise / 100.0
    return "₹" + String.format(java.util.Locale("en", "IN"), "%,.2f", rupees)
}
