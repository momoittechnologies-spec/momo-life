package com.momoit.momolife

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.momoit.momolife.core.*
import com.momoit.momolife.data.ConfirmResult
import com.momoit.momolife.data.LifeRepository
import com.momoit.momolife.data.SqlCipherVaultEvaluation
import com.momoit.momolife.data.VaultEvaluationStatus
import com.momoit.momolife.intelligence.DeterministicMockIntelligenceProvider
import com.momoit.momolife.intelligence.IntelligenceTelemetry
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

class MomoViewModel(application: Application) : AndroidViewModel(application) {
    val clock = ReferenceClock()
    val repository = LifeRepository(clock)
    val intelligence = DeterministicMockIntelligenceProvider()

    var destination by mutableStateOf(AppDestination.SPLASH)
        private set
    var onboarded by mutableStateOf(false)
        private set
    var language by mutableStateOf(AppLanguage.EN)
        private set
    var themePreference by mutableStateOf(ThemePreference.LIGHT)
        private set
    var comfortMode by mutableStateOf(false)
        private set
    var userName by mutableStateOf("Mohan")
        private set
    var companionTone by mutableStateOf("Calm & Concise")
        private set

    var records by mutableStateOf(repository.allRecords())
        private set
    var quickCaptureText by mutableStateOf("")
    var aiComposerText by mutableStateOf("")
    var aiMessages by mutableStateOf(
        listOf(
            AiMessage(
                id = "m1",
                isUser = true,
                textEn = "What's left for today?",
                textTe = "ఈ రోజు ఇంకా ఏ పనులు ఉన్నాయి?"
            ),
            AiMessage(
                id = "m2",
                isUser = false,
                textEn = "Two things need your attention today: your Airtel prepaid recharge from earlier this afternoon, and Honda Activa periodic service at 5:30 PM.",
                textTe = "ఈ రోజు రెండు ముఖ్యమైన అంశాలు ఉన్నాయి: మధ్యాహ్నం గడువు దాటిన ఎయిర్‌టెల్ రీచార్జ్, మరియు సాయంత్రం 5:30 కి హోండా యాక్టివా సర్వీసింగ్.",
                sourceRecordIds = listOf("r1", "r2")
            )
        )
    )
        private set

    var currentDraft by mutableStateOf(
        intelligence.interpret("Airtel prepaid recharge ₹299 on 2026-12-09T18:00:00+05:30").first
    )
        private set
    var lastTelemetry by mutableStateOf<IntelligenceTelemetry?>(null)
        private set
    var statusNotice by mutableStateOf<String?>(null)
        private set

    var memoryQuery by mutableStateOf("")
    var memoryCategory by mutableStateOf<RecordKind?>(null)
    var selectedRecordId by mutableStateOf("r6")
    var revealMasked by mutableStateOf(false)

    var vaultEvaluation by mutableStateOf(
        SqlCipherVaultEvaluation.verifyEncryptedVault(application.applicationContext)
    )
        private set

    fun completeSplash() {
        if (destination == AppDestination.SPLASH) {
            destination = if (onboarded) AppDestination.TODAY else AppDestination.WELCOME
        }
    }

    fun finishOnboarding() {
        onboarded = true
        destination = AppDestination.TODAY
        statusNotice = null
    }

    fun navigateTo(dest: AppDestination) {
        destination = dest
        statusNotice = null
    }

    fun updateLanguage(lang: AppLanguage) {
        language = lang
    }

    fun updateTheme(pref: ThemePreference) {
        themePreference = pref
    }

    fun toggleComfortMode() {
        comfortMode = !comfortMode
    }

    fun updateName(name: String) {
        userName = name
    }

    fun updateTone(tone: String) {
        companionTone = tone
    }

    fun openQuickCaptureToDraft() {
        val text = quickCaptureText.trim()
        if (text.isNotEmpty()) {
            val (draft, tel) = intelligence.interpret(text)
            currentDraft = draft
            lastTelemetry = tel
            quickCaptureText = ""
        }
        statusNotice = null
        destination = AppDestination.CAPTURE
    }

    fun onDraftSourceEdited(newSource: String) {
        currentDraft = currentDraft.copy(source = newSource, stale = true)
        statusNotice = null
    }

    fun reparseDraft(sourceOverride: String? = null) {
        val text = (sourceOverride ?: currentDraft.source).trim()
        if (text.isBlank()) return
        val (draft, tel) = intelligence.interpret(text)
        currentDraft = draft
        lastTelemetry = tel
        statusNotice = null
    }

    fun updateDraftFields(
        kind: RecordKind = currentDraft.kind,
        title: String = currentDraft.title,
        dueDate: LocalDate? = currentDraft.dueDate,
        dueTime: LocalTime? = currentDraft.dueTime,
        amountStr: String = currentDraft.amountStr,
        notes: String = currentDraft.notes
    ) {
        val effectiveDate = if (kind == RecordKind.MEMORY) null else dueDate
        val effectiveTime = if (kind == RecordKind.MEMORY) null else dueTime
        val ambiguous = (kind == RecordKind.TASK || kind == RecordKind.RENEWAL) && effectiveDate == null
        currentDraft = currentDraft.copy(
            kind = kind,
            title = title,
            dueDate = effectiveDate,
            dueTime = effectiveTime,
            amountStr = amountStr,
            notes = notes,
            ambiguous = ambiguous
        )
    }

    fun confirmDraft(draftToSave: DraftProposal = currentDraft): Boolean {
        return when (val res = repository.confirmDraft(draftToSave)) {
            is ConfirmResult.Saved -> {
                records = repository.allRecords()
                statusNotice = if (language == AppLanguage.TE) "నిర్ధారించబడింది మరియు సేవ్ చేయబడింది." else "Confirmed and saved."
                true
            }
            is ConfirmResult.DuplicateIgnored -> {
                statusNotice = if (language == AppLanguage.TE) "ఈ డ్రాఫ్ట్ ఇప్పటికే సేవ్ చేయబడింది." else "Already confirmed — duplicate prevented."
                false
            }
            is ConfirmResult.ValidationFailed -> {
                statusNotice = if (language == AppLanguage.TE) res.reasonTe else res.reasonEn
                false
            }
        }
    }

    fun sendAiMessage(overrideText: String? = null) {
        val text = (overrideText ?: aiComposerText).trim()
        if (text.isEmpty()) return
        aiComposerText = ""
        val userMsg = AiMessage(
            id = "u_${UUID.randomUUID().toString().take(6)}",
            isUser = true,
            textEn = text,
            textTe = text
        )
        val low = text.lowercase()
        val reply = if (low.contains("due") || low.contains("today") || text.contains("ఈ రోజు")) {
            val todayItems = records.filter {
                val b = clock.classifyBucket(it.dueDate, it.dueTime, it.status, it.kind)
                b == RecordBucket.OVERDUE || b == RecordBucket.TODAY
            }
            val namesEn = todayItems.joinToString(", ") { it.titleEn }.ifBlank { "nothing urgent" }
            val namesTe = todayItems.joinToString(", ") { it.titleTe }.ifBlank { "ఏమీ లేవు" }
            AiMessage(
                id = "a_${UUID.randomUUID().toString().take(6)}",
                isUser = false,
                textEn = "You have ${todayItems.size} item(s) for today: $namesEn.",
                textTe = "ఈ రోజు ${todayItems.size} అంశాలు ఉన్నాయి: $namesTe.",
                sourceRecordIds = todayItems.take(2).map { it.id }
            )
        } else {
            val (proposal, tel) = intelligence.interpret(text)
            lastTelemetry = tel
            AiMessage(
                id = "a_${UUID.randomUUID().toString().take(6)}",
                isUser = false,
                textEn = intelligence.humanSummary(proposal, clock, telugu = false),
                textTe = intelligence.humanSummary(proposal, clock, telugu = true),
                proposal = proposal
            )
        }
        aiMessages = aiMessages + userMsg + reply
    }

    fun clearAiChat() {
        aiMessages = emptyList()
    }

    fun openProposalInCapture(proposal: DraftProposal) {
        currentDraft = proposal
        destination = AppDestination.CAPTURE
    }

    fun markCompleted(id: String) {
        repository.markCompleted(id)
        records = repository.allRecords()
        statusNotice = if (language == AppLanguage.TE) "పూర్తయినట్లు గుర్తించబడింది." else "Marked as done."
    }

    fun snoozeOneHour(id: String) {
        repository.snoozeOneHour(id)
        records = repository.allRecords()
        statusNotice = if (language == AppLanguage.TE) "+1 గంట వాయిదా వేయబడింది." else "Snoozed for 1 hour."
    }

    fun reschedule(id: String, date: LocalDate, time: LocalTime) {
        repository.reschedule(id, date, time)
        records = repository.allRecords()
        statusNotice = if (language == AppLanguage.TE) "కొత్త సమయం సేవ్ చేయబడింది." else "Rescheduled cleanly."
    }

    fun editRecord(id: String, newTitle: String, newNotes: String) {
        repository.editRecord(id, newTitle, newNotes, language == AppLanguage.TE)
        records = repository.allRecords()
        statusNotice = if (language == AppLanguage.TE) "మార్పులు సేవ్ చేయబడ్డాయి." else "Record updated."
    }

    fun deleteRecord(id: String) {
        repository.deleteRecord(id)
        records = repository.allRecords()
        statusNotice = if (language == AppLanguage.TE) "రికార్డు తొలగించబడింది." else "Sample record deleted."
    }

    fun openMemoryDetail(id: String) {
        selectedRecordId = id
        revealMasked = false
        destination = AppDestination.MEMORY
    }
}
