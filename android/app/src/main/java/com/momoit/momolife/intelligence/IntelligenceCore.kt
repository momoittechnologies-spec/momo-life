package com.momoit.momolife.intelligence

import com.momoit.momolife.core.DraftProposal
import com.momoit.momolife.core.RecordKind
import com.momoit.momolife.core.ReferenceClock
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

data class IntelligenceTelemetry(
    val providerName: String,
    val latencyMs: Long,
    val tokenEstimate: Int,
    val estimatedCostInr: Double,
    val outcome: String
)

interface IntelligenceProvider {
    val providerId: String
    fun interpret(source: String): Pair<DraftProposal, IntelligenceTelemetry>
    fun humanSummary(draft: DraftProposal, clock: ReferenceClock, telugu: Boolean): String
}

class DeterministicMockIntelligenceProvider : IntelligenceProvider {
    override val providerId: String = "deterministic-mock-v0.2"

    override fun interpret(source: String): Pair<DraftProposal, IntelligenceTelemetry> {
        val started = System.nanoTime()
        val s = source.trim()
        val low = s.lowercase()

        val kind = when {
            listOf("lent", "loan", "అప్పు", "ఇచ్చాను").any { it in low } -> RecordKind.LOAN
            listOf("renew", "insurance", "recharge", "బీమా", "రీచార్జ్").any { it in low } -> RecordKind.RENEWAL
            listOf("remind", "service", "grocer", "bill", "book", "buy", "గుర్తు", "కొనాలి", "బుక్", "బిల్లు").any { it in low } -> RecordKind.TASK
            else -> RecordKind.MEMORY
        }

        val amtRegex = Regex("""(?:₹|rs\.?\s*|inr\s*)([0-9][0-9,]*)(?:\.([0-9]{1,2}))?""", RegexOption.IGNORE_CASE)
        val amtMatch = amtRegex.find(s)
        val amountPaise: Long? = amtMatch?.let { m ->
            val whole = m.groupValues[1].replace(",", "").toLongOrNull() ?: 0L
            val frac = m.groupValues[2].padEnd(2, '0').toLongOrNull() ?: 0L
            (whole * 100L + frac).takeIf { it in 0L..1_000_000_000_000L }
        }

        var dueDate: LocalDate? = null
        var dueTime: LocalTime? = null
        val isoRegex = Regex("""(\d{4}-\d{2}-\d{2})T(\d{2}:\d{2})""")
        val isoMatch = isoRegex.find(s)
        if (isoMatch != null && kind != RecordKind.MEMORY) {
            dueDate = runCatching { LocalDate.parse(isoMatch.groupValues[1]) }.getOrNull()
            dueTime = runCatching { LocalTime.parse(isoMatch.groupValues[2]) }.getOrNull()
        } else if (kind != RecordKind.MEMORY) {
            val decRegex = Regex("""(\d{1,2})\s*(?:Dec|డిసెంబర్)(?:\s+2026)?\s+(?:at\s+)?(\d{1,2})(?::(\d{2}))?\s*(AM|PM)""", RegexOption.IGNORE_CASE)
            val decMatch = decRegex.find(s)
            if (decMatch != null) {
                val day = decMatch.groupValues[1].toIntOrNull()?.coerceIn(1, 31) ?: 9
                var hr = decMatch.groupValues[2].toIntOrNull()?.coerceIn(1, 12) ?: 10
                val min = decMatch.groupValues[3].toIntOrNull()?.coerceIn(0, 59) ?: 0
                val ampm = decMatch.groupValues[4].uppercase()
                if (ampm == "PM" && hr < 12) hr += 12
                if (ampm == "AM" && hr == 12) hr = 0
                dueDate = LocalDate.of(2026, 12, day)
                dueTime = LocalTime.of(hr, min)
            }
        }

        val cleanTitle = cleanTitle(s)
        val ambiguous = (kind == RecordKind.TASK || kind == RecordKind.RENEWAL) && dueDate == null

        val draft = DraftProposal(
            draftId = UUID.randomUUID().toString(),
            source = s,
            kind = kind,
            title = cleanTitle,
            dueDate = dueDate,
            dueTime = dueTime ?: if (dueDate != null) LocalTime.of(10, 0) else null,
            amountStr = amountPaise?.let { String.format(java.util.Locale.US, "%.2f", it / 100.0) } ?: "",
            reminderPref = if (kind == RecordKind.MEMORY) "none" else "15m",
            ambiguous = ambiguous,
            stale = false
        )
        val elapsedMs = ((System.nanoTime() - started) / 1_000_000L).coerceAtLeast(1L)
        val telemetry = IntelligenceTelemetry(
            providerName = providerId,
            latencyMs = elapsedMs,
            tokenEstimate = 0,
            estimatedCostInr = 0.0,
            outcome = if (ambiguous) "ambiguous_date" else "parsed_${kind.name.lowercase()}"
        )
        return draft to telemetry
    }

    override fun humanSummary(draft: DraftProposal, clock: ReferenceClock, telugu: Boolean): String {
        val dueStr = clock.formatNaturalDue(draft.dueDate, draft.dueTime, telugu)
        val amt = draft.amountStr.toDoubleOrNull()?.let {
            val formatted = String.format(java.util.Locale("en", "IN"), "%,.0f", it)
            " (₹$formatted)"
        } ?: ""

        return when (draft.kind) {
            RecordKind.LOAN -> if (telugu) {
                "నేను “${draft.title}”$amt ను మీ వ్యక్తిగత అప్పుల జాబితాలో సేవ్ చేస్తాను."
            } else {
                "I'll save “${draft.title}”$amt in your personal loans list."
            }
            RecordKind.MEMORY -> if (telugu) {
                "నేను “${draft.title}” ను మీ ప్రైవేట్ మెమరీలో సేవ్ చేస్తాను."
            } else {
                "I'll keep “${draft.title}” as a private personal note."
            }
            RecordKind.TASK, RecordKind.RENEWAL -> {
                if (draft.dueDate == null) {
                    if (telugu) "“${draft.title}”$amt కోసం ఖచ్చితమైన తేదీ మరియు సమయాన్ని ఎంచుకోండి."
                    else "Please choose an exact date and time below for “${draft.title}”$amt."
                } else if (telugu) {
                    "$dueStr కు “${draft.title}”$amt గురించి మీకు గుర్తు చేస్తాను."
                } else {
                    val natural = if (dueStr.startsWith("Today · ")) {
                        dueStr.replace("Today · ", "today at ")
                    } else {
                        "on ${dueStr.replace(" · ", " at ")}"
                    }
                    "I'll remind you about “${draft.title}”$amt $natural."
                }
            }
        }
    }

    private fun cleanTitle(source: String): String {
        var t = source.trim()
        t = t.replace(Regex("""\s*\bon\s+\d{4}-\d{2}-\d{2}T\d{2}:\d{2}(?::\d{2})?(?:Z|[+-]\d{2}:\d{2})?""", RegexOption.IGNORE_CASE), "")
        t = t.replace(Regex("""\s*\d{4}-\d{2}-\d{2}T\d{2}:\d{2}(?::\d{2})?(?:Z|[+-]\d{2}:\d{2})?\s*కి?""", RegexOption.IGNORE_CASE), "")
        t = t.replace(Regex("""\s*(?:\bon\s+)?\d{1,2}\s*(?:Dec|డిసెంబర్)(?:\s+2026)?\s+(?:at\s+)?\d{1,2}(?::\d{2})?\s*(?:AM|PM)\s*కి?""", RegexOption.IGNORE_CASE), "")
        t = t.replace(Regex("""^(remind me to|remind me tomorrow evening to|remind me)\s+""", RegexOption.IGNORE_CASE), "")
        t = t.replace(Regex("""\s+(?:₹|rs\.?\s*|inr\s*)[0-9][0-9,]*(?:\.[0-9]{1,2})?""", RegexOption.IGNORE_CASE), "")
        t = t.trim().trim(',', ':', '-', ' ')
        if (t.isEmpty()) return source.take(80)
        return t.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }.take(100)
    }
}
