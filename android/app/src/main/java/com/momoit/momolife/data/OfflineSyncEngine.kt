package com.momoit.momolife.data

import com.momoit.momolife.core.LifeRecord
import com.momoit.momolife.core.PrivacyLogger

object OutboxStatus {
    const val PENDING = "PENDING"
    const val SYNCED = "SYNCED"
    const val CONFLICT = "CONFLICT"
    const val FAILED = "FAILED"
}

object SyncOperation {
    const val CREATE = "create"
    const val UPDATE = "update"
    const val COMPLETE = "complete"
    const val RESCHEDULE = "reschedule"
    const val DELETE = "delete"
}

sealed class SyncPushResult {
    data class Accepted(val serverVersion: Int) : SyncPushResult()
    data class DuplicateReplay(val serverVersion: Int) : SyncPushResult()
    data class Conflict(val serverVersion: Int, val reason: String) : SyncPushResult()
    data class OfflineUnavailable(val reason: String) : SyncPushResult()
}

interface SyncTransport {
    fun pushOp(op: SyncOutboxEntity): SyncPushResult
}

/**
 * Deterministic in-memory sync server simulator implementing idempotent op_id replay,
 * optimistic baseVersion 409 Conflict detection, and simulated offline queue behavior.
 */
class FakeSyncTransport(
    var offlineMode: Boolean = false
) : SyncTransport {
    private val appliedOpVersions = mutableMapOf<String, Int>()
    private val serverVersions = mutableMapOf<String, Int>()

    fun seedServerState(recordId: String, version: Int) {
        serverVersions[recordId] = version
    }

    fun seedIfAbsent(records: List<LifeRecord>) {
        records.forEach { rec ->
            serverVersions.putIfAbsent(rec.id, rec.version)
        }
    }

    fun currentServerVersion(recordId: String): Int? = serverVersions[recordId]

    fun appliedOpCount(): Int = appliedOpVersions.size

    override fun pushOp(op: SyncOutboxEntity): SyncPushResult {
        if (offlineMode) {
            return SyncPushResult.OfflineUnavailable("Offline queue mode enabled")
        }
        appliedOpVersions[op.opId]?.let { prevVersion ->
            return SyncPushResult.DuplicateReplay(prevVersion)
        }
        val currentServerVer = serverVersions[op.recordId] ?: 0
        if (op.operation == SyncOperation.CREATE) {
            if (currentServerVer > 0) {
                return SyncPushResult.Conflict(
                    serverVersion = currentServerVer,
                    reason = "409 Conflict: record already exists at v$currentServerVer"
                )
            }
            val nextVer = 1
            serverVersions[op.recordId] = nextVer
            appliedOpVersions[op.opId] = nextVer
            return SyncPushResult.Accepted(nextVer)
        }

        if (op.baseVersion != currentServerVer) {
            return SyncPushResult.Conflict(
                serverVersion = currentServerVer,
                reason = "409 Conflict: expected baseVersion=$currentServerVer, got ${op.baseVersion}"
            )
        }
        val nextVer = currentServerVer + 1
        serverVersions[op.recordId] = nextVer
        appliedOpVersions[op.opId] = nextVer
        return SyncPushResult.Accepted(nextVer)
    }
}

data class SyncRunSummary(
    val attempted: Int,
    val synced: Int,
    val duplicateReplayed: Int,
    val conflicts: Int,
    val deferredOffline: Int,
    val summaryEn: String,
    val summaryTe: String
)

class OfflineSyncEngine(
    private val transport: SyncTransport
) {
    suspend fun syncPending(store: VaultStore, isOffline: Boolean): SyncRunSummary {
        val pending = store.pendingOutboxOps()
        if (isOffline) {
            PrivacyLogger.debugEvent("offline_sync_deferred", mapOf("count" to pending.size.toString()))
            return SyncRunSummary(
                attempted = 0,
                synced = 0,
                duplicateReplayed = 0,
                conflicts = 0,
                deferredOffline = pending.size,
                summaryEn = "Offline queue active: ${pending.size} pending op(s) retained locally.",
                summaryTe = "ఆఫ్‌లైన్ క్యూ సక్రియంగా ఉంది: ${pending.size} మార్పులు స్థానికంగా భద్రంగా ఉన్నాయి."
            )
        }
        if (pending.isEmpty()) {
            return SyncRunSummary(
                attempted = 0,
                synced = 0,
                duplicateReplayed = 0,
                conflicts = 0,
                deferredOffline = 0,
                summaryEn = "Everything synced — 0 pending outbox ops.",
                summaryTe = "అన్నీ సింక్ అయ్యాయి — పెండింగ్ మార్పులు లేవు."
            )
        }

        var synced = 0
        var replayed = 0
        var conflicts = 0
        var deferred = 0

        for (op in pending) {
            when (val res = transport.pushOp(op)) {
                is SyncPushResult.Accepted -> {
                    synced++
                    store.updateOutboxOpStatus(op.opId, OutboxStatus.SYNCED, op.retryCount)
                }
                is SyncPushResult.DuplicateReplay -> {
                    replayed++
                    store.updateOutboxOpStatus(op.opId, OutboxStatus.SYNCED, op.retryCount)
                }
                is SyncPushResult.Conflict -> {
                    conflicts++
                    store.updateOutboxOpStatus(op.opId, OutboxStatus.CONFLICT, op.retryCount + 1)
                    PrivacyLogger.warnEvent("sync_op_conflict", "409_Conflict")
                }
                is SyncPushResult.OfflineUnavailable -> {
                    deferred++
                    store.updateOutboxOpStatus(op.opId, OutboxStatus.PENDING, op.retryCount + 1)
                }
            }
        }

        PrivacyLogger.debugEvent(
            "offline_sync_completed",
            mapOf("count" to pending.size.toString(), "status" to "synced=$synced,conflicts=$conflicts")
        )

        return SyncRunSummary(
            attempted = pending.size,
            synced = synced,
            duplicateReplayed = replayed,
            conflicts = conflicts,
            deferredOffline = deferred,
            summaryEn = "Synced $synced (replayed $replayed, conflicts $conflicts, queued $deferred).",
            summaryTe = "$synced సింక్ అయ్యాయి (రీప్లే $replayed, విభేదాలు $conflicts, క్యూ $deferred)."
        )
    }
}

/**
 * Pure-Kotlin JSON serializer so outbox payloads and portable exports run identically on Android and JVM tests.
 */
object PortableJsonCodec {
    fun escapeJson(raw: String): String {
        val sb = StringBuilder(raw.length + 8)
        for (ch in raw) {
            when (ch) {
                '\\' -> sb.append("\\\\")
                '"' -> sb.append("\\\"")
                '\b' -> sb.append("\\b")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                else -> {
                    if (ch.code < 0x20) {
                        sb.append(String.format(java.util.Locale.US, "\\u%04x", ch.code))
                    } else {
                        sb.append(ch)
                    }
                }
            }
        }
        return sb.toString()
    }

    private fun q(v: String): String = "\"${escapeJson(v)}\""
    private fun qNullable(v: String?): String = if (v == null) "null" else q(v)

    fun encodeRecordPayload(record: LifeRecord): String {
        return buildString {
            append('{')
            append("\"id\":").append(q(record.id)).append(',')
            append("\"kind\":").append(q(record.kind.name)).append(',')
            append("\"titleEn\":").append(q(record.titleEn)).append(',')
            append("\"titleTe\":").append(q(record.titleTe)).append(',')
            append("\"dueDate\":").append(qNullable(record.dueDate?.toString())).append(',')
            append("\"dueTime\":").append(qNullable(record.dueTime?.toString())).append(',')
            append("\"amountPaise\":").append(record.amountPaise?.toString() ?: "null").append(',')
            append("\"notesEn\":").append(q(record.notesEn)).append(',')
            append("\"notesTe\":").append(q(record.notesTe)).append(',')
            append("\"confirmedAt\":").append(q(record.confirmedAt)).append(',')
            append("\"version\":").append(record.version).append(',')
            append("\"status\":").append(q(record.status.name)).append(',')
            append("\"reminderPref\":").append(q(record.reminderPref))
            append('}')
        }
    }

    fun encodePortableExport(
        exportedAtIso: String,
        clockZone: String,
        records: List<LifeRecord>,
        pendingOutboxCount: Int
    ): String {
        return buildString {
            append("{\n")
            append("  \"schemaVersion\": 2,\n")
            append("  \"format\": \"momo-life-portable-v2\",\n")
            append("  \"syntheticDemoData\": true,\n")
            append("  \"exportedAt\": ").append(q(exportedAtIso)).append(",\n")
            append("  \"clockZone\": ").append(q(clockZone)).append(",\n")
            append("  \"pendingOutboxCount\": ").append(pendingOutboxCount).append(",\n")
            append("  \"recordCount\": ").append(records.size).append(",\n")
            append("  \"records\": [\n")
            records.forEachIndexed { idx, rec ->
                append("    ").append(encodeRecordPayload(rec))
                if (idx < records.lastIndex) append(',')
                append('\n')
            }
            append("  ]\n")
            append('}')
        }
    }
}
