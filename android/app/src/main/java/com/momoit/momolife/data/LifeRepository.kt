package com.momoit.momolife.data

import com.momoit.momolife.core.DraftProposal
import com.momoit.momolife.core.LifeRecord
import com.momoit.momolife.core.PrivacyLogger
import com.momoit.momolife.core.RecordKind
import com.momoit.momolife.core.RecordStatus
import com.momoit.momolife.core.ReferenceClock
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

sealed class ConfirmResult {
    data class Saved(val record: LifeRecord) : ConfirmResult()
    data class DuplicateIgnored(val existingRecordId: String) : ConfirmResult()
    data class ValidationFailed(val reasonEn: String, val reasonTe: String) : ConfirmResult()
}

class LifeRepository(
    val clock: ReferenceClock = ReferenceClock(),
    private val store: VaultStore = InMemoryVaultStore(sampleRecords())
) {
    private val records = mutableListOf<LifeRecord>()
    private var loaded = false

    suspend fun load(): PersistedAppPrefs {
        val (loadedRecords, prefs) = store.loadInitialSnapshot()
        records.clear()
        records.addAll(loadedRecords)
        loaded = true
        PrivacyLogger.debugEvent("vault_loaded", mapOf("count" to records.size.toString()))
        return prefs
    }

    private suspend fun ensureLoaded() {
        if (!loaded) load()
    }

    fun allRecords(): List<LifeRecord> = records.toList()

    fun findById(id: String): LifeRecord? = records.firstOrNull { it.id == id }

    private fun buildOutboxOp(
        recordId: String,
        operation: String,
        baseVersion: Int,
        payloadJson: String
    ): SyncOutboxEntity {
        val snap = clock.snapshot()
        return SyncOutboxEntity(
            opId = "op_${UUID.randomUUID().toString().replace("-", "").take(16)}",
            recordId = recordId,
            operation = operation,
            payloadJson = payloadJson,
            baseVersion = baseVersion,
            status = OutboxStatus.PENDING,
            retryCount = 0,
            createdAtIso = snap.zonedNow.toOffsetDateTime().toString()
        )
    }

    suspend fun confirmDraft(draft: DraftProposal): ConfirmResult {
        ensureLoaded()
        if (draft.safetyBlockedReasonEn != null) {
            return ConfirmResult.ValidationFailed(
                draft.safetyBlockedReasonEn,
                draft.safetyBlockedReasonTe ?: draft.safetyBlockedReasonEn
            )
        }
        if (draft.stale) {
            return ConfirmResult.ValidationFailed(
                "Source text changed. Re-interpret before saving.",
                "టెక్స్ట్ మారింది. దయచేసి మళ్ళీ విశ్లేషించండి."
            )
        }
        if ((draft.kind == RecordKind.TASK || draft.kind == RecordKind.RENEWAL) && (draft.dueDate == null || draft.dueTime == null)) {
            return ConfirmResult.ValidationFailed(
                "Choose an exact date and time before saving.",
                "ఖచ్చితమైన తేదీ మరియు సమయాన్ని ఎంచుకోండి."
            )
        }
        val amountPaise = if (draft.amountStr.isBlank()) null else {
            val parsed = draft.amountStr.toDoubleOrNull()
            if (parsed == null || parsed < 0.0) {
                return ConfirmResult.ValidationFailed(
                    "Enter a valid non-negative amount.",
                    "సరైన మొత్తాన్ని నమోదు చేయండి."
                )
            }
            kotlin.math.round(parsed * 100.0).toLong()
        }
        if (draft.kind == RecordKind.LOAN && amountPaise == null) {
            return ConfirmResult.ValidationFailed(
                "Loan requires an amount (enter 0 if intended).",
                "అప్పుకు మొత్తం తప్పనిసరి."
            )
        }
        store.findConfirmedRecordId(draft.draftId)?.let { existingId ->
            PrivacyLogger.debugEvent("confirm_duplicate_ignored", mapOf("draftId" to draft.draftId, "recordId" to existingId))
            return ConfirmResult.DuplicateIgnored(existingId)
        }

        val snap = clock.snapshot()
        val rec = LifeRecord(
            id = "r_${UUID.randomUUID().toString().take(8)}",
            kind = draft.kind,
            titleEn = draft.title.trim(),
            titleTe = draft.title.trim(),
            dueDate = if (draft.kind == RecordKind.MEMORY) null else draft.dueDate,
            dueTime = if (draft.kind == RecordKind.MEMORY) null else draft.dueTime,
            amountPaise = amountPaise,
            notesEn = draft.notes.ifBlank { "Confirmed from capture review." },
            notesTe = draft.notes.ifBlank { "మీ నిర్ధారణతో సేవ్ చేయబడింది." },
            source = draft.source,
            confirmedAt = "${snap.localDate} ${snap.localTime.toString().take(5)} IST",
            version = 1,
            status = RecordStatus.ACTIVE,
            reminderPref = draft.reminderPref
        )
        val outboxOp = buildOutboxOp(
            recordId = rec.id,
            operation = SyncOperation.CREATE,
            baseVersion = 0,
            payloadJson = PortableJsonCodec.encodeRecordPayload(rec)
        )
        store.insertRecord(rec, draft.draftId, outboxOp)
        records.add(0, rec)
        PrivacyLogger.debugEvent(
            "record_confirmed",
            mapOf("recordId" to rec.id, "kind" to rec.kind.name, "opId" to outboxOp.opId)
        )
        return ConfirmResult.Saved(rec)
    }

    suspend fun markCompleted(id: String): LifeRecord? {
        ensureLoaded()
        val idx = records.indexOfFirst { it.id == id }
        if (idx < 0) return null
        val cur = records[idx]
        val updated = cur.copy(status = RecordStatus.COMPLETED, version = cur.version + 1)
        val outboxOp = buildOutboxOp(
            recordId = id,
            operation = SyncOperation.COMPLETE,
            baseVersion = cur.version,
            payloadJson = PortableJsonCodec.encodeRecordPayload(updated)
        )
        store.updateRecord(updated, outboxOp)
        records[idx] = updated
        PrivacyLogger.debugEvent(
            "record_completed",
            mapOf("recordId" to id, "version" to updated.version.toString(), "opId" to outboxOp.opId)
        )
        return updated
    }

    suspend fun snoozeOneHour(id: String): LifeRecord? {
        ensureLoaded()
        val idx = records.indexOfFirst { it.id == id }
        if (idx < 0) return null
        val cur = records[idx]
        val nextTime = (cur.dueTime ?: LocalTime.of(15, 30)).plusHours(1)
        val updated = cur.copy(dueTime = nextTime, snoozedLabel = "Snoozed +1 hour", version = cur.version + 1)
        val outboxOp = buildOutboxOp(
            recordId = id,
            operation = SyncOperation.RESCHEDULE,
            baseVersion = cur.version,
            payloadJson = PortableJsonCodec.encodeRecordPayload(updated)
        )
        store.updateRecord(updated, outboxOp)
        records[idx] = updated
        PrivacyLogger.debugEvent(
            "record_snoozed",
            mapOf("recordId" to id, "version" to updated.version.toString(), "opId" to outboxOp.opId)
        )
        return updated
    }

    suspend fun reschedule(id: String, date: LocalDate, time: LocalTime): LifeRecord? {
        ensureLoaded()
        val idx = records.indexOfFirst { it.id == id }
        if (idx < 0) return null
        val cur = records[idx]
        val updated = cur.copy(dueDate = date, dueTime = time, snoozedLabel = "", version = cur.version + 1)
        val outboxOp = buildOutboxOp(
            recordId = id,
            operation = SyncOperation.RESCHEDULE,
            baseVersion = cur.version,
            payloadJson = PortableJsonCodec.encodeRecordPayload(updated)
        )
        store.updateRecord(updated, outboxOp)
        records[idx] = updated
        PrivacyLogger.debugEvent(
            "record_rescheduled",
            mapOf("recordId" to id, "version" to updated.version.toString(), "opId" to outboxOp.opId)
        )
        return updated
    }

    suspend fun editRecord(id: String, newTitle: String, newNotes: String, telugu: Boolean): LifeRecord? {
        ensureLoaded()
        val idx = records.indexOfFirst { it.id == id }
        if (idx < 0) return null
        val cur = records[idx]
        val updated = if (telugu) {
            cur.copy(titleTe = newTitle, notesTe = newNotes, version = cur.version + 1)
        } else {
            cur.copy(titleEn = newTitle, notesEn = newNotes, version = cur.version + 1)
        }
        val outboxOp = buildOutboxOp(
            recordId = id,
            operation = SyncOperation.UPDATE,
            baseVersion = cur.version,
            payloadJson = PortableJsonCodec.encodeRecordPayload(updated)
        )
        store.updateRecord(updated, outboxOp)
        records[idx] = updated
        PrivacyLogger.debugEvent(
            "record_edited",
            mapOf("recordId" to id, "version" to updated.version.toString(), "opId" to outboxOp.opId)
        )
        return updated
    }

    suspend fun deleteRecord(id: String): Boolean {
        ensureLoaded()
        val cur = records.firstOrNull { it.id == id }
        val outboxOp = cur?.let {
            buildOutboxOp(
                recordId = id,
                operation = SyncOperation.DELETE,
                baseVersion = it.version,
                payloadJson = "{\"id\":\"${PortableJsonCodec.escapeJson(id)}\",\"deleted\":true}"
            )
        }
        val removed = store.deleteRecord(id, outboxOp)
        records.removeIf { it.id == id }
        if (removed) {
            PrivacyLogger.debugEvent(
                "record_deleted",
                mapOf("recordId" to id, "opId" to (outboxOp?.opId ?: "none"))
            )
        }
        return removed
    }

    suspend fun purgeRecordPermanently(id: String): Boolean {
        ensureLoaded()
        val purgedStore = store.purgeRecordPermanently(id)
        val removedMem = records.removeIf { it.id == id }
        val purged = purgedStore || removedMem
        if (purged) {
            PrivacyLogger.debugEvent("record_purged_permanently", mapOf("recordId" to id))
        }
        return purged
    }

    suspend fun pendingOutboxOps(): List<SyncOutboxEntity> {
        ensureLoaded()
        return store.pendingOutboxOps()
    }

    suspend fun allOutboxOps(): List<SyncOutboxEntity> {
        ensureLoaded()
        return store.allOutboxOps()
    }

    suspend fun syncPending(engine: OfflineSyncEngine, isOffline: Boolean): SyncRunSummary {
        ensureLoaded()
        return engine.syncPending(store, isOffline)
    }

    suspend fun exportPortableJson(): String {
        ensureLoaded()
        val pendingCount = store.pendingOutboxOps().size
        return exportPortableJsonSync(pendingCount)
    }

    fun exportPortableJsonSync(pendingOutboxCount: Int = 0): String {
        val snap = clock.snapshot()
        val json = PortableJsonCodec.encodePortableExport(
            exportedAtIso = snap.zonedNow.toOffsetDateTime().toString(),
            clockZone = snap.zonedNow.zone.id,
            records = records.toList(),
            pendingOutboxCount = pendingOutboxCount
        )
        PrivacyLogger.debugEvent("vault_exported_json", mapOf("count" to records.size.toString()))
        return json
    }

    suspend fun savePreferences(prefs: PersistedAppPrefs) {
        ensureLoaded()
        store.savePreferences(prefs)
    }

    suspend fun resetSampleData(keepOnboarded: Boolean): PersistedAppPrefs {
        val prefs = store.resetToSeeds(sampleRecords(), keepOnboarded)
        records.clear()
        records.addAll(store.loadInitialSnapshot().first)
        PrivacyLogger.debugEvent("vault_reset_to_seeds", mapOf("count" to records.size.toString()))
        return prefs
    }

    companion object {
        fun sampleRecords(): List<LifeRecord> = listOf(
            LifeRecord(
                id = "r1",
                kind = RecordKind.RENEWAL,
                titleEn = "Airtel prepaid recharge",
                titleTe = "ఎయిర్‌టెల్ ప్రీపెయిడ్ రీచార్జ్",
                dueDate = LocalDate.of(2026, 12, 9),
                dueTime = LocalTime.of(14, 0),
                amountPaise = 29900,
                notesEn = "28-day family number plan renewal.",
                notesTe = "28 రోజుల ప్లాన్ రెన్యూవల్.",
                source = "Airtel prepaid recharge ₹299 on 2026-12-09T14:00:00+05:30",
                confirmedAt = "2026-12-08 09:15 IST"
            ),
            LifeRecord(
                id = "r2",
                kind = RecordKind.TASK,
                titleEn = "Honda Activa periodic service",
                titleTe = "హోండా యాక్టివా సర్వీసింగ్",
                dueDate = LocalDate.of(2026, 12, 9),
                dueTime = LocalTime.of(17, 30),
                notesEn = "Engine oil check and brake pad adjustment at local workshop.",
                notesTe = "ఇంజిన్ ఆయిల్ మరియు బ్రేక్ ప్యాడ్ తనిఖీ.",
                source = "Honda Activa periodic service on 2026-12-09T17:30:00+05:30",
                confirmedAt = "2026-12-08 18:40 IST"
            ),
            LifeRecord(
                id = "r3",
                kind = RecordKind.TASK,
                titleEn = "Monthly groceries (rice & cooking oil)",
                titleTe = "నెలవారీ కిరాణా (బియ్యం & నూనె)",
                dueDate = LocalDate.of(2026, 12, 10),
                dueTime = LocalTime.of(10, 0),
                amountPaise = 185000,
                notesEn = "Sona Masoori rice 25 kg bag and cold-pressed groundnut oil.",
                notesTe = "సోనా మసూరి బియ్యం 25 కేజీలు మరియు వంట నూనె.",
                source = "Monthly groceries ₹1,850 on 2026-12-10T10:00:00+05:30",
                confirmedAt = "2026-12-08 20:10 IST"
            ),
            LifeRecord(
                id = "r4",
                kind = RecordKind.RENEWAL,
                titleEn = "Two-wheeler third-party insurance",
                titleTe = "బైక్ థర్డ్-పార్టీ బీమా రెన్యూవల్",
                dueDate = LocalDate.of(2027, 1, 10),
                dueTime = LocalTime.of(10, 0),
                amountPaise = 145000,
                notesEn = "Annual policy renewal checklist.",
                notesTe = "వార్షిక పాలసీ రెన్యూవల్.",
                source = "Remind me to renew bike insurance on 2027-01-10T10:00:00+05:30",
                confirmedAt = "2026-12-07 11:00 IST"
            ),
            LifeRecord(
                id = "r5",
                kind = RecordKind.LOAN,
                titleEn = "Hand-loan to Ramesh (sample)",
                titleTe = "రమేష్‌కు ఇచ్చిన అప్పు (నమూనా)",
                amountPaise = 200000,
                notesEn = "Friendly cash help; check in gently next month.",
                notesTe = "స్నేహితుడికి ఇచ్చిన మొత్తం.",
                source = "స్నేహితుడికి ₹2,000 అప్పు ఇచ్చాను",
                confirmedAt = "2026-12-06 16:20 IST"
            ),
            LifeRecord(
                id = "r6",
                kind = RecordKind.MEMORY,
                titleEn = "Passport Seva Kendra appointment centre: Madhapur",
                titleTe = "పాస్‌పోర్ట్ సేవా కేంద్రం: మాదాపూర్",
                notesEn = "Counter B document verification reference.",
                notesTe = "కౌంటర్ B డాక్యుమెంట్ తనిఖీ వివరాలు.",
                source = "Passport Seva Kendra Madhapur",
                confirmedAt = "2026-11-28 14:15 IST"
            ),
            LifeRecord(
                id = "r7",
                kind = RecordKind.MEMORY,
                titleEn = "Family Health Policy Number (sample)",
                titleTe = "కుటుంబ ఆరోగ్య బీమా పాలసీ నంబర్ (నమూనా)",
                notesEn = "Provider customer helpline saved for emergencies.",
                notesTe = "అత్యవసర సహాయం కోసం పాలసీ వివరాలు.",
                source = "Health policy reference MH-9021-4829",
                confirmedAt = "2026-11-20 09:00 IST",
                status = RecordStatus.COMPLETED,
                maskedPreview = "•••• •••• 4829",
                unmaskedValue = "MH-9021-4829"
            )
        )
    }
}
