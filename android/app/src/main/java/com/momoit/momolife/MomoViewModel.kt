package com.momoit.momolife

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.momoit.momolife.core.*
import com.momoit.momolife.data.*
import com.momoit.momolife.intelligence.BenchmarkReport
import com.momoit.momolife.intelligence.DeterministicMockIntelligenceProvider
import com.momoit.momolife.intelligence.IntelligenceBenchmark
import com.momoit.momolife.intelligence.IntelligenceTelemetry
import com.momoit.momolife.notifications.AndroidReminderBridge
import com.momoit.momolife.notifications.ReminderBridge
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalTime
import java.util.Arrays
import java.util.UUID

class MomoViewModel(
    application: Application,
    private val savedState: SavedStateHandle
) : AndroidViewModel(application) {
    var clock by mutableStateOf(ReferenceClock())
        private set
    val intelligence = DeterministicMockIntelligenceProvider(clock)

    private var vaultDb: MomoVaultDatabase? = null
    var repository = LifeRepository(clock)
        private set

    private val reminderBridge: ReminderBridge = AndroidReminderBridge(application)
    private val syncTransport = FakeSyncTransport()
    private val syncEngine = OfflineSyncEngine(syncTransport)

    var vaultInitialized by mutableStateOf(false)
        private set

    var vaultHealth by mutableStateOf(
        VaultHealthStatus(
            encryptedActive = false,
            keystoreBacked = false,
            consumerSummaryEn = "Unlocking local storage...",
            consumerSummaryTe = "స్థానిక నిల్వను తెరుస్తోంది...",
            diagnosticDetail = "Initializing Room + SQLCipher"
        )
    )
        private set

    var deviceReport by mutableStateOf(DeviceCapabilityAssessor.assess(application))
        private set
    var isOfflineMode by mutableStateOf(false)
        private set
    var pendingSyncCount by mutableIntStateOf(0)
        private set
    var lastSyncSummary by mutableStateOf<String?>(null)
        private set
    var aiSafetyNotice by mutableStateOf<String?>(null)
        private set
    var benchmarkReport by mutableStateOf<BenchmarkReport?>(null)
        private set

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

    var records by mutableStateOf<List<LifeRecord>>(emptyList())
        private set

    var quickCaptureText by mutableStateOf(savedState.get<String>(KEY_QUICK_CAPTURE) ?: "")
        private set
    var aiComposerText by mutableStateOf(savedState.get<String>(KEY_AI_COMPOSER) ?: "")
        private set
    var memoryQuery by mutableStateOf(savedState.get<String>(KEY_MEM_QUERY) ?: "")
        private set
    var memoryCategory by mutableStateOf<RecordKind?>(null)
    var selectedRecordId by mutableStateOf("r6")
    var revealMasked by mutableStateOf(false)
    var replanTargetId by mutableStateOf<String?>(savedState.get<String>(KEY_REPLAN_TARGET_ID))
        private set
    var dismissedTodayIds by mutableStateOf<Set<String>>(emptySet())
        private set

    var isAiThinking by mutableStateOf(false)
        private set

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

    var currentDraft by mutableStateOf(restoreDraftOrDefault())
        private set
    var lastTelemetry by mutableStateOf<IntelligenceTelemetry?>(null)
        private set
    var statusNotice by mutableStateOf<String?>(null)
        private set

    init {
        openVaultAsync()
    }

    private fun restoreDraftOrDefault(): DraftProposal {
        val defaultDraft = intelligence.interpret("Airtel prepaid recharge ₹299 on 2026-12-09T18:00:00+05:30").first
        val savedSource = savedState.get<String>(KEY_DRAFT_SOURCE) ?: return defaultDraft
        val savedKind = runCatching { RecordKind.valueOf(savedState.get<String>(KEY_DRAFT_KIND) ?: "") }.getOrNull() ?: defaultDraft.kind
        val dueDate = savedState.get<String>(KEY_DRAFT_DATE)?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        val dueTime = savedState.get<String>(KEY_DRAFT_TIME)?.let { runCatching { LocalTime.parse(it) }.getOrNull() }
        return DraftProposal(
            draftId = savedState.get<String>(KEY_DRAFT_ID) ?: defaultDraft.draftId,
            source = savedSource,
            kind = savedKind,
            title = savedState.get<String>(KEY_DRAFT_TITLE) ?: defaultDraft.title,
            dueDate = dueDate,
            dueTime = dueTime,
            amountStr = savedState.get<String>(KEY_DRAFT_AMOUNT) ?: "",
            notes = savedState.get<String>(KEY_DRAFT_NOTES) ?: "",
            reminderPref = defaultDraft.reminderPref,
            ambiguous = savedState.get<Boolean>(KEY_DRAFT_AMBIGUOUS) ?: defaultDraft.ambiguous,
            stale = savedState.get<Boolean>(KEY_DRAFT_STALE) ?: false
        )
    }

    private fun saveDraftState(d: DraftProposal) {
        savedState[KEY_DRAFT_ID] = d.draftId
        savedState[KEY_DRAFT_SOURCE] = d.source
        savedState[KEY_DRAFT_KIND] = d.kind.name
        savedState[KEY_DRAFT_TITLE] = d.title
        savedState[KEY_DRAFT_DATE] = d.dueDate?.toString()
        savedState[KEY_DRAFT_TIME] = d.dueTime?.toString()
        savedState[KEY_DRAFT_AMOUNT] = d.amountStr
        savedState[KEY_DRAFT_NOTES] = d.notes
        savedState[KEY_DRAFT_AMBIGUOUS] = d.ambiguous
        savedState[KEY_DRAFT_STALE] = d.stale
    }

    private fun openVaultAsync() {
        viewModelScope.launch {
            val ctx = getApplication<Application>().applicationContext
            val outcome = withContext(Dispatchers.IO) {
                when (val keyRes = VaultKeyManager.obtainDatabaseKey(ctx)) {
                    is VaultKeyResult.Unlocked -> {
                        val dek = keyRes.dek
                        try {
                            val db = MomoVaultDatabase.openEncrypted(ctx, dek)
                            vaultDb = db
                            val store = RoomSqlCipherVaultStore(db) { LifeRepository.sampleRecords() }
                            val repo = LifeRepository(clock, store)
                            val prefs = repo.load()
                            val pendingCount = repo.pendingOutboxOps().size
                            Triple(
                                repo to pendingCount,
                                prefs,
                                VaultHealthStatus(
                                    encryptedActive = true,
                                    keystoreBacked = true,
                                    consumerSummaryEn = "Protected on this device with local encryption",
                                    consumerSummaryTe = "స్థానిక ఎన్‌క్రిప్షన్‌తో మీ పరికరంలో సురక్షితంగా ఉంది",
                                    diagnosticDetail = "Room v2 + SQLCipher 4.6.1 (${MomoVaultDatabase.DB_NAME}) + AndroidKeyStore AES-GCM"
                                )
                            )
                        } catch (t: Throwable) {
                            PrivacyLogger.warnEvent("vault_open_failed", t.javaClass.simpleName)
                            Triple(
                                null,
                                null,
                                VaultHealthStatus(
                                    encryptedActive = false,
                                    keystoreBacked = true,
                                    recoverableError = true,
                                    consumerSummaryEn = "Could not open your encrypted local storage.",
                                    consumerSummaryTe = "మీ ఎన్‌క్రిప్టెడ్ స్థానిక నిల్వను తెరవలేకపోయాము.",
                                    diagnosticDetail = "Room/SQLCipher open error (${t.javaClass.simpleName})"
                                )
                            )
                        } finally {
                            Arrays.fill(dek, 0.toByte())
                        }
                    }
                    is VaultKeyResult.KeyInvalidated -> Triple(
                        null,
                        null,
                        VaultHealthStatus(
                            encryptedActive = false,
                            keystoreBacked = false,
                            invalidated = true,
                            consumerSummaryEn = "Device security key changed—vault needs reset or recovery.",
                            consumerSummaryTe = "పరికర సెక్యూరిటీ కీ మారింది—రికవరీ అవసరం.",
                            diagnosticDetail = keyRes.reason
                        )
                    )
                    is VaultKeyResult.Error -> Triple(
                        null,
                        null,
                        VaultHealthStatus(
                            encryptedActive = false,
                            keystoreBacked = false,
                            recoverableError = true,
                            consumerSummaryEn = "Local security key is temporarily unavailable.",
                            consumerSummaryTe = "స్థానిక సెక్యూరిటీ కీ తాత్కాలికంగా అందుబాటులో లేదు.",
                            diagnosticDetail = keyRes.reason
                        )
                    )
                }
            }

            outcome.first?.let { (repo, pendingCount) ->
                repository = repo
                records = repo.allRecords()
                pendingSyncCount = pendingCount
                syncTransport.seedIfAbsent(records)
                reminderBridge.rescheduleAll(records, clock)
            }
            outcome.second?.let { p ->
                userName = p.userName
                language = p.language
                companionTone = p.companionTone
                themePreference = p.themePreference
                comfortMode = p.comfortMode
                onboarded = p.onboarded
            }
            vaultHealth = outcome.third
            vaultInitialized = true
        }
    }

    fun retryVaultUnlock() {
        vaultInitialized = false
        openVaultAsync()
    }

    fun resetEncryptedVaultAfterConsent() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                runCatching { vaultDb?.close() }
                vaultDb = null
                VaultKeyManager.resetKeyAndDatabaseFiles(
                    getApplication<Application>().applicationContext,
                    MomoVaultDatabase.DB_NAME
                )
            }
            vaultInitialized = false
            openVaultAsync()
        }
    }

    fun refreshDeviceCapabilities() {
        deviceReport = DeviceCapabilityAssessor.assess(getApplication())
    }

    fun toggleOfflineMode() {
        isOfflineMode = !isOfflineMode
        syncTransport.offlineMode = isOfflineMode
        lastSyncSummary = if (isOfflineMode) {
            if (language == AppLanguage.TE) {
                "ఆఫ్‌లైన్ మోడ్ ప్రారంభమైంది — మార్పులు స్థానిక క్యూలో సేవ్ అవుతాయి."
            } else {
                "Offline mode active — mutations queue locally."
            }
        } else {
            if (language == AppLanguage.TE) {
                "ఆన్‌లైన్ సింక్ సిద్ధంగా ఉంది."
            } else {
                "Online sync simulation ready."
            }
        }
    }

    fun syncNowSimulated() {
        viewModelScope.launch {
            val summary = withContext(Dispatchers.IO) {
                repository.syncPending(syncEngine, isOfflineMode)
            }
            pendingSyncCount = withContext(Dispatchers.IO) { repository.pendingOutboxOps().size }
            lastSyncSummary = if (language == AppLanguage.TE) summary.summaryTe else summary.summaryEn
        }
    }

    fun exportVaultJson(): String = repository.exportPortableJsonSync(pendingSyncCount)

    fun purgeRecordPermanently(id: String) {
        viewModelScope.launch {
            reminderBridge.cancelForRecord(id)
            val purged = withContext(Dispatchers.IO) { repository.purgeRecordPermanently(id) }
            records = repository.allRecords()
            dismissedTodayIds = dismissedTodayIds - id
            if (replanTargetId == id) dismissReplan()
            pendingSyncCount = withContext(Dispatchers.IO) { repository.pendingOutboxOps().size }
            if (purged) {
                statusNotice = if (language == AppLanguage.TE) {
                    "రికార్డు మరియు దాని చరిత్ర శాశ్వతంగా తొలగించబడ్డాయి."
                } else {
                    "Record permanently purged from encrypted vault."
                }
            }
        }
    }

    fun clearAiSafetyNotice() {
        aiSafetyNotice = null
    }

    fun runIntelligenceBenchmark() {
        viewModelScope.launch {
            val report = withContext(Dispatchers.Default) {
                IntelligenceBenchmark.run(intelligence, clock)
            }
            benchmarkReport = report
        }
    }

    private suspend fun refreshPendingSyncCount() {
        pendingSyncCount = withContext(Dispatchers.IO) { repository.pendingOutboxOps().size }
    }

    private fun updateSafetyNoticeFromDraft(draft: DraftProposal) {
        aiSafetyNotice = draft.safetyBlockedReasonEn?.let { enReason ->
            if (language == AppLanguage.TE) draft.safetyBlockedReasonTe ?: enReason else enReason
        }
    }

    private fun currentPrefs() = PersistedAppPrefs(
        userName = userName,
        language = language,
        companionTone = companionTone,
        themePreference = themePreference,
        comfortMode = comfortMode,
        onboarded = onboarded
    )

    private fun persistPrefs() {
        val snapshot = currentPrefs()
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { repository.savePreferences(snapshot) }
        }
    }

    fun updateQuickCapture(value: String) {
        quickCaptureText = value
        savedState[KEY_QUICK_CAPTURE] = value
    }

    fun updateAiComposer(value: String) {
        aiComposerText = value
        savedState[KEY_AI_COMPOSER] = value
    }

    fun updateMemoryQuery(value: String) {
        memoryQuery = value
        savedState[KEY_MEM_QUERY] = value
    }

    fun completeSplash() {
        if (destination == AppDestination.SPLASH && vaultInitialized) {
            destination = if (onboarded) AppDestination.TODAY else AppDestination.WELCOME
        }
    }

    fun finishOnboarding() {
        onboarded = true
        destination = AppDestination.TODAY
        statusNotice = null
        persistPrefs()
    }

    fun navigateTo(dest: AppDestination) {
        destination = dest
        statusNotice = null
    }

    fun updateLanguage(lang: AppLanguage) {
        language = lang
        persistPrefs()
    }

    fun updateTheme(pref: ThemePreference) {
        themePreference = pref
        persistPrefs()
    }

    fun toggleComfortMode() {
        comfortMode = !comfortMode
        persistPrefs()
    }

    fun updateName(name: String) {
        userName = name
        persistPrefs()
    }

    fun updateTone(tone: String) {
        companionTone = tone
        persistPrefs()
    }

    fun openQuickCaptureToDraft() {
        val text = quickCaptureText.trim()
        if (text.isNotEmpty()) {
            val (draft, tel) = intelligence.interpret(text, clock)
            currentDraft = draft
            saveDraftState(draft)
            lastTelemetry = tel
            updateSafetyNoticeFromDraft(draft)
            updateQuickCapture("")
        }
        statusNotice = null
        destination = AppDestination.CAPTURE
    }

    fun onDraftSourceEdited(newSource: String) {
        val updated = currentDraft.copy(source = newSource, stale = true)
        currentDraft = updated
        saveDraftState(updated)
        statusNotice = null
    }

    fun reparseDraft(sourceOverride: String? = null) {
        val text = (sourceOverride ?: currentDraft.source).trim()
        if (text.isBlank()) return
        val (draft, tel) = intelligence.interpret(text, clock)
        currentDraft = draft
        saveDraftState(draft)
        lastTelemetry = tel
        updateSafetyNoticeFromDraft(draft)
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
        val ambiguous = currentDraft.safetyBlockedReasonEn != null ||
            ((kind == RecordKind.TASK || kind == RecordKind.RENEWAL) && (effectiveDate == null || effectiveTime == null))
        val updated = currentDraft.copy(
            kind = kind,
            title = title,
            dueDate = effectiveDate,
            dueTime = effectiveTime,
            amountStr = amountStr,
            notes = notes,
            ambiguous = ambiguous
        )
        currentDraft = updated
        saveDraftState(updated)
    }

    fun confirmDraft(
        draftToSave: DraftProposal = currentDraft,
        onValidationFailure: (() -> Unit)? = null
    ) {
        viewModelScope.launch {
            val res = withContext(Dispatchers.IO) { repository.confirmDraft(draftToSave) }
            when (res) {
                is ConfirmResult.Saved -> {
                    records = repository.allRecords()
                    reminderBridge.scheduleForRecord(res.record, clock)
                    refreshPendingSyncCount()
                    statusNotice = if (language == AppLanguage.TE) "నిర్ధారించబడింది మరియు సేవ్ చేయబడింది." else "Confirmed and saved."
                }
                is ConfirmResult.DuplicateIgnored -> {
                    statusNotice = if (language == AppLanguage.TE) "ఈ డ్రాఫ్ట్ ఇప్పటికే సేవ్ చేయబడింది." else "Already confirmed — duplicate prevented."
                }
                is ConfirmResult.ValidationFailed -> {
                    statusNotice = if (language == AppLanguage.TE) res.reasonTe else res.reasonEn
                    onValidationFailure?.invoke()
                }
            }
        }
    }

    fun sendAiMessage(overrideText: String? = null) {
        val text = (overrideText ?: aiComposerText).trim()
        if (text.isEmpty() || isAiThinking) return
        updateAiComposer("")
        val userMsg = AiMessage(
            id = "u_${UUID.randomUUID().toString().take(6)}",
            isUser = true,
            textEn = text,
            textTe = text
        )
        aiMessages = aiMessages + userMsg
        isAiThinking = true
        viewModelScope.launch {
            delay(180L)
            val low = text.lowercase()
            val (proposal, tel) = intelligence.interpret(text, clock)
            val reply = if (proposal.safetyBlockedReasonEn != null) {
                lastTelemetry = tel
                updateSafetyNoticeFromDraft(proposal)
                AiMessage(
                    id = "a_${UUID.randomUUID().toString().take(6)}",
                    isUser = false,
                    textEn = proposal.safetyBlockedReasonEn,
                    textTe = proposal.safetyBlockedReasonTe ?: proposal.safetyBlockedReasonEn,
                    proposal = null
                )
            } else if (low.contains("due") || low.contains("today") || text.contains("ఈ రోజు")) {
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
                lastTelemetry = tel
                AiMessage(
                    id = "a_${UUID.randomUUID().toString().take(6)}",
                    isUser = false,
                    textEn = intelligence.humanSummary(proposal, clock, telugu = false),
                    textTe = intelligence.humanSummary(proposal, clock, telugu = true),
                    proposal = proposal
                )
            }
            aiMessages = aiMessages + reply
            isAiThinking = false
        }
    }

    fun clearAiChat() {
        aiMessages = emptyList()
        isAiThinking = false
    }

    fun openProposalInCapture(proposal: DraftProposal) {
        currentDraft = proposal
        saveDraftState(proposal)
        destination = AppDestination.CAPTURE
    }

    fun markCompleted(id: String) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { repository.markCompleted(id) }
            reminderBridge.cancelForRecord(id)
            records = repository.allRecords()
            refreshPendingSyncCount()
            statusNotice = if (language == AppLanguage.TE) "పూర్తయినట్లు గుర్తించబడింది." else "Marked as done."
        }
    }

    fun snoozeOneHour(id: String) {
        viewModelScope.launch {
            val updated = withContext(Dispatchers.IO) { repository.snoozeOneHour(id) }
            updated?.let { reminderBridge.scheduleForRecord(it, clock) }
            records = repository.allRecords()
            refreshPendingSyncCount()
            statusNotice = if (language == AppLanguage.TE) "+1 గంట వాయిదా వేయబడింది." else "Snoozed for 1 hour."
        }
    }

    fun reschedule(id: String, date: LocalDate, time: LocalTime) {
        viewModelScope.launch {
            val updated = withContext(Dispatchers.IO) { repository.reschedule(id, date, time) }
            updated?.let { reminderBridge.scheduleForRecord(it, clock) }
            records = repository.allRecords()
            refreshPendingSyncCount()
            statusNotice = if (language == AppLanguage.TE) "కొత్త సమయం సేవ్ చేయబడింది." else "Rescheduled cleanly."
        }
    }

    fun openReplanForRecord(recordId: String) {
        replanTargetId = recordId
        savedState[KEY_REPLAN_TARGET_ID] = recordId
    }

    fun dismissReplan() {
        replanTargetId = null
        savedState[KEY_REPLAN_TARGET_ID] = null
    }

    fun confirmReplan(date: LocalDate, time: LocalTime) {
        val targetId = replanTargetId ?: return
        dismissReplan()
        reschedule(targetId, date, time)
    }

    fun dismissFromToday(recordId: String) {
        dismissedTodayIds = dismissedTodayIds + recordId
    }

    fun editRecord(id: String, newTitle: String, newNotes: String) {
        val te = language == AppLanguage.TE
        viewModelScope.launch {
            withContext(Dispatchers.IO) { repository.editRecord(id, newTitle, newNotes, te) }
            records = repository.allRecords()
            refreshPendingSyncCount()
            statusNotice = if (te) "మార్పులు సేవ్ చేయబడ్డాయి." else "Record updated."
        }
    }

    fun deleteRecord(id: String) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { repository.deleteRecord(id) }
            reminderBridge.cancelForRecord(id)
            records = repository.allRecords()
            refreshPendingSyncCount()
            statusNotice = if (language == AppLanguage.TE) "రికార్డు తొలగించబడింది." else "Sample record deleted."
        }
    }

    fun restoreSampleData() {
        viewModelScope.launch {
            val prefs = withContext(Dispatchers.IO) { repository.resetSampleData(keepOnboarded = true) }
            records = repository.allRecords()
            onboarded = prefs.onboarded
            dismissedTodayIds = emptySet()
            syncTransport.seedIfAbsent(records)
            reminderBridge.rescheduleAll(records, clock)
            refreshPendingSyncCount()
            statusNotice = if (language == AppLanguage.TE) "నమూనా డేటా పునరుద్ధరించబడింది." else "Sample records restored."
        }
    }

    fun openMemoryDetail(id: String) {
        selectedRecordId = id
        revealMasked = false
        destination = AppDestination.MEMORY
    }

    var sharedPreviewDraftId by mutableStateOf<String?>(null)
        private set

    fun receiveSharedText(rawText: String?): Boolean {
        val cleaned = sanitizeExternalText(rawText)
        if (cleaned.isEmpty()) return false
        reparseDraft(cleaned)
        sharedPreviewDraftId = currentDraft.draftId
        statusNotice = if (language == AppLanguage.TE) {
            "షేర్ చేసిన టెక్స్ట్ డ్రాఫ్ట్‌గా సిద్ధమైంది — నిర్ధారించే వరకు సేవ్ కాదు."
        } else {
            "Shared text loaded as a draft — review before saving."
        }
        PrivacyLogger.debugEvent("share_sheet_draft_prepared", mapOf("outcome" to currentDraft.kind.name.lowercase()))
        if (onboarded) {
            destination = AppDestination.CAPTURE
        }
        return true
    }

    fun consumeSharedPreviewRequest(draftId: String): Boolean {
        if (sharedPreviewDraftId == draftId) {
            sharedPreviewDraftId = null
            return true
        }
        return false
    }

    fun reportVoiceUnavailable(customMessage: String? = null) {
        statusNotice = customMessage ?: if (language == AppLanguage.TE) {
            "ఈ పరికరంలో ఆఫ్‌లైన్ వాయిస్ ఇన్‌పుట్ అందుబాటులో లేదు — దయచేసి టైప్ చేయండి."
        } else {
            "System speech recognition is unavailable on this device — please type naturally."
        }
    }

    override fun onCleared() {
        runCatching { vaultDb?.close() }
        super.onCleared()
    }

    companion object {
        private const val MAX_SHARED_TEXT_CHARS = 2000

        fun sanitizeExternalText(rawText: String?): String {
            if (rawText.isNullOrBlank()) return ""
            val cleaned = rawText
                .replace(Regex("[\\p{Cntrl}&&[^\\n\\t ]]"), " ")
                .replace(Regex("[\\t ]+"), " ")
                .replace(Regex("\\n{3,}"), "\n\n")
                .trim()
            return if (cleaned.length > MAX_SHARED_TEXT_CHARS) {
                cleaned.take(MAX_SHARED_TEXT_CHARS).trim()
            } else {
                cleaned
            }
        }

        private const val KEY_QUICK_CAPTURE = "quick_capture_text"
        const val KEY_AI_COMPOSER = "ai_composer_text"
        const val KEY_MEM_QUERY = "memory_query"
        const val KEY_DRAFT_ID = "draft_id"
        const val KEY_DRAFT_SOURCE = "draft_source"
        const val KEY_DRAFT_KIND = "draft_kind"
        const val KEY_DRAFT_TITLE = "draft_title"
        const val KEY_DRAFT_DATE = "draft_date"
        const val KEY_DRAFT_TIME = "draft_time"
        const val KEY_DRAFT_AMOUNT = "draft_amount"
        const val KEY_DRAFT_NOTES = "draft_notes"
        const val KEY_DRAFT_AMBIGUOUS = "draft_ambiguous"
        const val KEY_DRAFT_STALE = "draft_stale"
        const val KEY_REPLAN_TARGET_ID = "replan_target_id"
    }
}
