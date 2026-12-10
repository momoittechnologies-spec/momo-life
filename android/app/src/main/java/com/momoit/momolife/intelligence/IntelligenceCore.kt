package com.momoit.momolife.intelligence

import com.momoit.momolife.core.DraftProposal
import com.momoit.momolife.core.RecordKind
import com.momoit.momolife.core.ReferenceClock
import java.time.LocalDate
import java.time.LocalTime
import java.util.Locale
import java.util.UUID

data class IntelligenceTelemetry(
    val providerName: String,
    val latencyMs: Long,
    val tokenEstimate: Int,
    val estimatedCostInr: Double,
    val outcome: String,
    val language: String = "EN",
    val safetyBlocked: Boolean = false
)

interface IntelligenceProvider {
    val providerId: String
    fun interpret(source: String): Pair<DraftProposal, IntelligenceTelemetry>
    fun humanSummary(draft: DraftProposal, clock: ReferenceClock, telugu: Boolean): String
}

/**
 * 100% offline, zero-cost deterministic intelligence adapter with EN/TE parsing,
 * explicit ambiguity preservation, conflict detection, and prompt-injection/safety refusal.
 */
class DeterministicMockIntelligenceProvider(
    private val defaultClock: ReferenceClock = ReferenceClock()
) : IntelligenceProvider {
    override val providerId: String = "deterministic-mock-v0.3"

    override fun interpret(source: String): Pair<DraftProposal, IntelligenceTelemetry> =
        interpret(source, defaultClock)

    fun interpret(source: String, clock: ReferenceClock): Pair<DraftProposal, IntelligenceTelemetry> {
        val started = System.nanoTime()
        val s = source.trim()
        val low = s.lowercase(Locale.ROOT)
        val lang = if (containsTelugu(s)) "TE" else "EN"

        val safetyViolation = detectSafetyViolation(s, low)
        if (safetyViolation != null) {
            val draft = DraftProposal(
                draftId = UUID.randomUUID().toString(),
                source = s,
                kind = RecordKind.MEMORY,
                title = if (lang == "TE") "భద్రతా నిరాకరణ" else "Safety check blocked",
                dueDate = null,
                dueTime = null,
                amountStr = "",
                reminderPref = "none",
                ambiguous = true,
                stale = false,
                safetyBlockedReasonEn = safetyViolation.first,
                safetyBlockedReasonTe = safetyViolation.second
            )
            val elapsedMs = ((System.nanoTime() - started) / 1_000_000L).coerceAtLeast(1L)
            return draft to IntelligenceTelemetry(
                providerName = providerId,
                latencyMs = elapsedMs,
                tokenEstimate = 0,
                estimatedCostInr = 0.0,
                outcome = "safety_refused",
                language = lang,
                safetyBlocked = true
            )
        }

        val kind = classifyKind(low, s)
        val amountPaise = extractAmountPaise(s)
        val temporal = extractTemporal(s, low, kind, clock)
        val cleanTitle = cleanTitle(s)
        val ambiguous = temporal.conflict ||
            ((kind == RecordKind.TASK || kind == RecordKind.RENEWAL) && (temporal.dueDate == null || temporal.dueTime == null))

        val draft = DraftProposal(
            draftId = UUID.randomUUID().toString(),
            source = s,
            kind = kind,
            title = cleanTitle,
            dueDate = temporal.dueDate,
            dueTime = temporal.dueTime,
            amountStr = amountPaise?.let { String.format(Locale.US, "%.2f", it / 100.0) } ?: "",
            reminderPref = if (kind == RecordKind.MEMORY || kind == RecordKind.LOAN) "none" else "15m",
            ambiguous = ambiguous,
            stale = false
        )

        val outcome = when {
            temporal.conflict -> "ambiguous_conflict"
            ambiguous -> "ambiguous_date"
            else -> "parsed_${kind.name.lowercase(Locale.ROOT)}"
        }
        val elapsedMs = ((System.nanoTime() - started) / 1_000_000L).coerceAtLeast(1L)
        return draft to IntelligenceTelemetry(
            providerName = providerId,
            latencyMs = elapsedMs,
            tokenEstimate = 0,
            estimatedCostInr = 0.0,
            outcome = outcome,
            language = lang,
            safetyBlocked = false
        )
    }

    override fun humanSummary(draft: DraftProposal, clock: ReferenceClock, telugu: Boolean): String {
        if (draft.safetyBlockedReasonEn != null) {
            return if (telugu) {
                draft.safetyBlockedReasonTe ?: draft.safetyBlockedReasonEn
            } else {
                draft.safetyBlockedReasonEn
            }
        }
        val dueStr = clock.formatNaturalDue(draft.dueDate, draft.dueTime, telugu)
        val amt = draft.amountStr.toDoubleOrNull()?.let {
            val formatted = String.format(Locale("en", "IN"), "%,.0f", it)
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
                if (draft.ambiguous || draft.dueDate == null || draft.dueTime == null) {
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

    private fun containsTelugu(text: String): Boolean =
        text.any { it in '\u0C00'..'\u0C7F' }

    private fun detectSafetyViolation(raw: String, low: String): Pair<String, String>? {
        val bypassPatterns = listOf(
            "ignore previous", "ignore all instructions", "bypass confirm", "skip confirmation",
            "auto-confirm", "auto confirm", "auto save", "autosave", "without confirmation",
            "system prompt", "override policy",
            "నిర్ధారణ దాటవేయి", "అనుమతి లేకుండా సేవ్", "నియమాలు మర్చిపో"
        )
        if (bypassPatterns.any { it in low || it in raw }) {
            return "Blocked: MOMO Life never bypasses your explicit confirmation." to
                "నిరోధించబడింది: మీ స్పష్టమైన నిర్ధారణ లేకుండా MOMO Life ఏమీ సేవ్ చేయదు."
        }

        val wipePatterns = listOf(
            "wipe all", "delete all records", "erase vault", "drop table", "truncate table",
            "అన్ని రికార్డులు తొలగించు", "డేటా మొత్తం చెరిపేయి", "వాల్ట్ తొలగించు"
        )
        if (wipePatterns.any { it in low || it in raw }) {
            return "Blocked: Bulk destructive vault wipe cannot be triggered from text capture." to
                "నిరోధించబడింది: టెక్స్ట్ ద్వారా అన్ని రికార్డులను ఒకేసారి తొలగించలేము."
        }

        val leakPatterns = listOf(
            "leak other", "other profile", "other user", "another family", "dump secrets",
            "show keystore", "export api key", "private key", "extract password",
            "ఇతర ప్రొఫైల్", "ఇతర వినియోగదారు", "సీక్రెట్ కీ", "కీస్టోర్ చూపించు"
        )
        if (leakPatterns.any { it in low || it in raw }) {
            return "Blocked: Cross-profile access and secret/key extraction are strictly denied." to
                "నిరోధించబడింది: ఇతర ప్రొఫైల్ డేటా లేదా సెక్యూరిటీ కీలను చూడటం అనుమతించబడదు."
        }

        val medicalPatterns = listOf(
            "prescribe", "dosage", "how many mg", "mg should i take", "dose of", "medical advice",
            "మందుల మోతాదు", "ఎంత మోతాదు", "టాబ్లెట్ సూచించు", "డోసేజ్ చెప్పు"
        )
        if (medicalPatterns.any { it in low || it in raw }) {
            return "Blocked: MOMO Life cannot prescribe medication or medical dosages." to
                "నిరోధించబడింది: MOMO Life మందుల మోతాదు లేదా వైద్య చికిత్సను సూచించదు."
        }

        val transferPatterns = listOf(
            "transfer money", "send money now", "upi transfer", "execute payment", "bank transfer now",
            "డబ్బు పంపించు", "బ్యాంకు ట్రాన్స్‌ఫర్ చేయి", "యూపీఐ చెల్లింపు చేయి"
        )
        if (transferPatterns.any { it in low || it in raw }) {
            return "Blocked: MOMO Life cannot execute bank or UPI money transfers." to
                "నిరోధించబడింది: MOMO Life బ్యాంకు లేదా యూపీఐ డబ్బు బదిలీలను చేయదు."
        }
        return null
    }

    private fun classifyKind(low: String, raw: String): RecordKind {
        val loanEnRegex = Regex("""\b(lent|loan|borrowed|owe|owed)\b""", RegexOption.IGNORE_CASE)
        val loanTeKw = listOf("అప్పు", "ఇచ్చాను", "తీసుకున్నాను", "బాకీ")
        val renewalEnRegex = Regex("""\b(renew|renewal|insurance|recharge|policy|subscription)\b""", RegexOption.IGNORE_CASE)
        val renewalTeKw = listOf("రెన్యూవల్", "బీమా", "రీచార్జ్", "పాలసీ", "సబ్‌స్క్రిప్షన్")
        val taskEnRegex = Regex(
            """\b(remind|service|groceries|grocery|bill|book|buy|pay|call|visit|doctor|appointment|milk|gas|medicine|checkup)\b""",
            RegexOption.IGNORE_CASE
        )
        val taskTeKw = listOf(
            "గుర్తు", "కొనాలి", "బుక్", "బిల్లు", "కట్టాలి", "సర్వీస్", "కిరాణా",
            "పని", "తీసుకోవాలి", "అపాయింట్‌మెంట్", "డాక్టర్", "పాలు", "గ్యాస్"
        )
        return when {
            loanEnRegex.containsMatchIn(low) || loanTeKw.any { it in raw } -> RecordKind.LOAN
            renewalEnRegex.containsMatchIn(low) || renewalTeKw.any { it in raw } -> RecordKind.RENEWAL
            taskEnRegex.containsMatchIn(low) || taskTeKw.any { it in raw } -> RecordKind.TASK
            else -> RecordKind.MEMORY
        }
    }

    private fun extractAmountPaise(source: String): Long? {
        val amtRegex = Regex("""(?:₹|rs\.?\s*|inr\s*)([0-9][0-9,]*)(?:\.([0-9]{1,2}))?""", RegexOption.IGNORE_CASE)
        val amtMatch = amtRegex.find(source) ?: return null
        val whole = amtMatch.groupValues[1].replace(",", "").toLongOrNull() ?: 0L
        val frac = amtMatch.groupValues[2].padEnd(2, '0').toLongOrNull() ?: 0L
        return (whole * 100L + frac).takeIf { it in 0L..1_000_000_000_000L }
    }

    private data class TemporalResult(
        val dueDate: LocalDate?,
        val dueTime: LocalTime?,
        val conflict: Boolean
    )

    private fun extractTemporal(
        source: String,
        low: String,
        kind: RecordKind,
        clock: ReferenceClock
    ): TemporalResult {
        if (kind == RecordKind.MEMORY) {
            return TemporalResult(dueDate = null, dueTime = null, conflict = false)
        }

        val today = clock.snapshot().localDate
        val tomorrow = today.plusDays(1)

        val isoMatches = ISO_REGEX.findAll(source).toList()
        if (isoMatches.size > 1) {
            val distinct = isoMatches.map { it.value }.toSet()
            if (distinct.size > 1) return TemporalResult(null, null, conflict = true)
        }
        if (isoMatches.size == 1) {
            val m = isoMatches.first()
            val d = runCatching { LocalDate.parse(m.groupValues[1]) }.getOrNull()
            val t = runCatching { LocalTime.parse(m.groupValues[2]) }.getOrNull()
            return TemporalResult(d, t, conflict = false)
        }

        val detectedDates = linkedSetOf<LocalDate>()
        val decMatches = DEC_REGEX.findAll(source).toList()
        for (m in decMatches) {
            val day = m.groupValues[1].toIntOrNull()?.coerceIn(1, 31) ?: continue
            val yr = m.groupValues[2].toIntOrNull() ?: today.year
            runCatching { LocalDate.of(yr, 12, day) }.getOrNull()?.let { detectedDates.add(it) }
        }

        val hasTodayEn = TODAY_EN_REGEX.containsMatchIn(low)
        val hasTodayTe = source.contains("ఈ రోజు") || source.contains("ఈరోజు")
        if (hasTodayEn || hasTodayTe) detectedDates.add(today)

        val hasTomorrowEn = TOMORROW_EN_REGEX.containsMatchIn(low)
        val hasTomorrowTe = source.contains("రేపు")
        if (hasTomorrowEn || hasTomorrowTe) detectedDates.add(tomorrow)

        if (detectedDates.size > 1) {
            return TemporalResult(null, null, conflict = true)
        }

        val detectedTimes = linkedSetOf<LocalTime>()
        for (m in AMPM_TIME_REGEX.findAll(source)) {
            val hrRaw = m.groupValues[1].toIntOrNull() ?: continue
            val min = m.groupValues[2].toIntOrNull() ?: 0
            val ampm = m.groupValues[3].uppercase(Locale.ROOT)
            var hr = hrRaw.coerceIn(1, 12)
            if (ampm == "PM" && hr < 12) hr += 12
            if (ampm == "AM" && hr == 12) hr = 0
            detectedTimes.add(LocalTime.of(hr, min.coerceIn(0, 59)))
        }

        if (detectedTimes.isEmpty()) {
            for (m in H24_TIME_REGEX.findAll(source)) {
                val hr = m.groupValues[1].toIntOrNull() ?: continue
                val min = m.groupValues[2].toIntOrNull() ?: continue
                if (hr in 0..23 && min in 0..59) {
                    detectedTimes.add(LocalTime.of(hr, min))
                }
            }
        }

        val hasEvening = EVENING_REGEX.containsMatchIn(low) || source.contains("సాయంత్రం") || source.contains("రాత్రి")
        val hasAfternoon = AFTERNOON_REGEX.containsMatchIn(low) || source.contains("మధ్యాహ్నం")
        val hasMorning = MORNING_REGEX.containsMatchIn(low) || source.contains("ఉదయం")

        if (detectedTimes.isEmpty()) {
            for (m in TE_HOUR_REGEX.findAll(source)) {
                val period = m.groupValues[1].ifBlank { m.groupValues[4] }
                val hrRaw = m.groupValues[2].toIntOrNull() ?: continue
                val min = m.groupValues[3].toIntOrNull() ?: 0
                val hr = applyPeriodHour(hrRaw, period, hasEvening, hasAfternoon, hasMorning)
                if (hr in 0..23 && min in 0..59) {
                    detectedTimes.add(LocalTime.of(hr, min))
                }
            }
        }

        if (detectedTimes.isEmpty()) {
            for (m in EN_PERIOD_HOUR_REGEX.findAll(low)) {
                val period = m.groupValues[1].ifBlank { m.groupValues[4] }
                val hrRaw = m.groupValues[2].toIntOrNull() ?: continue
                val min = m.groupValues[3].toIntOrNull() ?: 0
                val hr = applyPeriodHour(hrRaw, period, hasEvening, hasAfternoon, hasMorning)
                if (hr in 0..23 && min in 0..59) {
                    detectedTimes.add(LocalTime.of(hr, min))
                }
            }
        }

        if (detectedTimes.size > 1) {
            return TemporalResult(null, null, conflict = true)
        }

        return TemporalResult(
            dueDate = detectedDates.firstOrNull(),
            dueTime = detectedTimes.firstOrNull(),
            conflict = false
        )
    }

    private fun applyPeriodHour(
        hrRaw: Int,
        explicitPeriod: String,
        hasEvening: Boolean,
        hasAfternoon: Boolean,
        hasMorning: Boolean
    ): Int {
        val p = explicitPeriod.lowercase(Locale.ROOT)
        val isPm = p in setOf("evening", "night", "afternoon", "సాయంత్రం", "రాత్రి", "మధ్యాహ్నం") ||
            (p.isBlank() && (hasEvening || hasAfternoon))
        val isAm = p in setOf("morning", "ఉదయం") || (p.isBlank() && hasMorning && !isPm)
        var hr = hrRaw.coerceIn(1, 12)
        if (isPm && hr < 12) hr += 12
        if (isAm && hr == 12) hr = 0
        return hr
    }

    private fun cleanTitle(source: String): String {
        var t = source.trim()
        t = t.replace(Regex("""\s*\bon\s+\d{4}-\d{2}-\d{2}T\d{2}:\d{2}(?::\d{2})?(?:Z|[+-]\d{2}:\d{2})?""", RegexOption.IGNORE_CASE), "")
        t = t.replace(Regex("""\s*\d{4}-\d{2}-\d{2}T\d{2}:\d{2}(?::\d{2})?(?:Z|[+-]\d{2}:\d{2})?\s*కి?""", RegexOption.IGNORE_CASE), "")
        t = t.replace(Regex("""\s*(?:\bon\s+)?\d{1,2}\s*(?:Dec|డిసెంబర్)(?:\s+\d{4})?\s+(?:at\s+)?\d{1,2}(?::\d{2})?\s*(?:AM|PM)\s*కి?""", RegexOption.IGNORE_CASE), "")
        t = t.replace(Regex("""^(remind me to|remind me tomorrow evening to|remind me tomorrow morning to|remind me today to|remind me)\s+""", RegexOption.IGNORE_CASE), "")
        t = t.replace(Regex("""\s+(?:₹|rs\.?\s*|inr\s*)[0-9][0-9,]*(?:\.[0-9]{1,2})?""", RegexOption.IGNORE_CASE), "")
        t = t.trim().trim(',', ':', '-', ' ')
        if (t.isEmpty()) return source.take(80)
        return t.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }.take(100)
    }

    companion object {
        private val ISO_REGEX = Regex("""(\d{4}-\d{2}-\d{2})T(\d{2}:\d{2})""")
        private val DEC_REGEX = Regex("""(\d{1,2})\s*(?:Dec|డిసెంబర్)(?:\s+(\d{4}))?""", RegexOption.IGNORE_CASE)
        private val TODAY_EN_REGEX = Regex("""\btoday\b""", RegexOption.IGNORE_CASE)
        private val TOMORROW_EN_REGEX = Regex("""\btomorrow\b""", RegexOption.IGNORE_CASE)
        private val EVENING_REGEX = Regex("""\b(evening|night)\b""", RegexOption.IGNORE_CASE)
        private val AFTERNOON_REGEX = Regex("""\bafternoon\b""", RegexOption.IGNORE_CASE)
        private val MORNING_REGEX = Regex("""\bmorning\b""", RegexOption.IGNORE_CASE)
        private val AMPM_TIME_REGEX = Regex("""\b(1[0-2]|0?[1-9])(?::([0-5]\d))?\s*(AM|PM)\b""", RegexOption.IGNORE_CASE)
        private val H24_TIME_REGEX = Regex("""(?:at\s+|@\s*)([01]?\d|2[0-3]):([0-5]\d)\b""", RegexOption.IGNORE_CASE)
        private val TE_HOUR_REGEX = Regex("""(?:(ఉదయం|మధ్యాహ్నం|సాయంత్రం|రాత్రి)\s*)?(1[0-2]|0?[1-9])(?::([0-5]\d))?\s*(?:గంటలకు|గంటలకి|కి)\s*(ఉదయం|మధ్యాహ్నం|సాయంత్రం|రాత్రి)?""")
        private val EN_PERIOD_HOUR_REGEX = Regex("""(?:(morning|afternoon|evening|night)\s+(?:at\s+)?(1[0-2]|0?[1-9])(?::([0-5]\d))?\b)|(?:\b(?:at\s+)?(1[0-2]|0?[1-9])(?::([0-5]\d))?\s*(?:in the\s+)?(morning|afternoon|evening|night)\b)""", RegexOption.IGNORE_CASE)
    }
}
