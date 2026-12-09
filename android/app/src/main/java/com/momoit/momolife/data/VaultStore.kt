package com.momoit.momolife.data

import androidx.room.withTransaction
import com.momoit.momolife.core.LifeRecord

/**
 * Storage contract separating encrypted SQLCipher/Room persistence on Android from fast JVM testing.
 */
interface VaultStore {
    suspend fun loadInitialSnapshot(): Pair<List<LifeRecord>, PersistedAppPrefs>
    suspend fun insertRecord(record: LifeRecord, draftId: String?, outboxOp: SyncOutboxEntity? = null)
    suspend fun updateRecord(record: LifeRecord, outboxOp: SyncOutboxEntity? = null)
    suspend fun deleteRecord(id: String, outboxOp: SyncOutboxEntity? = null): Boolean
    suspend fun purgeRecordPermanently(id: String): Boolean
    suspend fun findConfirmedRecordId(draftId: String): String?
    suspend fun pendingOutboxOps(): List<SyncOutboxEntity>
    suspend fun allOutboxOps(): List<SyncOutboxEntity>
    suspend fun updateOutboxOpStatus(opId: String, status: String, retryCount: Int)
    suspend fun savePreferences(prefs: PersistedAppPrefs)
    suspend fun resetToSeeds(seedRecords: List<LifeRecord>, keepOnboarded: Boolean): PersistedAppPrefs
}

class InMemoryVaultStore(
    initialSeeds: List<LifeRecord>,
    initialPrefs: PersistedAppPrefs = PersistedAppPrefs()
) : VaultStore {
    private val items = initialSeeds.toMutableList()
    private val confirmedDrafts = mutableMapOf<String, String>()
    private val outboxOps = linkedMapOf<String, SyncOutboxEntity>()
    private var prefs = initialPrefs

    override suspend fun loadInitialSnapshot(): Pair<List<LifeRecord>, PersistedAppPrefs> =
        items.toList() to prefs

    override suspend fun insertRecord(record: LifeRecord, draftId: String?, outboxOp: SyncOutboxEntity?) {
        items.add(0, record)
        if (draftId != null) confirmedDrafts[draftId] = record.id
        if (outboxOp != null) outboxOps.putIfAbsent(outboxOp.opId, outboxOp)
    }

    override suspend fun updateRecord(record: LifeRecord, outboxOp: SyncOutboxEntity?) {
        val idx = items.indexOfFirst { it.id == record.id }
        if (idx >= 0) {
            items[idx] = record
            if (outboxOp != null) outboxOps.putIfAbsent(outboxOp.opId, outboxOp)
        }
    }

    override suspend fun deleteRecord(id: String, outboxOp: SyncOutboxEntity?): Boolean {
        val removed = items.removeIf { it.id == id }
        if (removed && outboxOp != null) {
            outboxOps.putIfAbsent(outboxOp.opId, outboxOp)
        }
        return removed
    }

    override suspend fun purgeRecordPermanently(id: String): Boolean {
        val removedRecord = items.removeIf { it.id == id }
        val draftKeys = confirmedDrafts.entries.filter { it.value == id }.map { it.key }
        draftKeys.forEach { confirmedDrafts.remove(it) }
        val opKeys = outboxOps.entries.filter { it.value.recordId == id }.map { it.key }
        opKeys.forEach { outboxOps.remove(it) }
        return removedRecord || draftKeys.isNotEmpty() || opKeys.isNotEmpty()
    }

    override suspend fun findConfirmedRecordId(draftId: String): String? = confirmedDrafts[draftId]

    fun hasConfirmedDraftForRecord(recordId: String): Boolean =
        confirmedDrafts.values.any { it == recordId }

    override suspend fun pendingOutboxOps(): List<SyncOutboxEntity> =
        outboxOps.values.filter { it.status == OutboxStatus.PENDING }

    override suspend fun allOutboxOps(): List<SyncOutboxEntity> =
        outboxOps.values.toList()

    override suspend fun updateOutboxOpStatus(opId: String, status: String, retryCount: Int) {
        val cur = outboxOps[opId] ?: return
        outboxOps[opId] = cur.copy(status = status, retryCount = retryCount)
    }

    override suspend fun savePreferences(prefs: PersistedAppPrefs) {
        this.prefs = prefs
    }

    override suspend fun resetToSeeds(seedRecords: List<LifeRecord>, keepOnboarded: Boolean): PersistedAppPrefs {
        items.clear()
        items.addAll(seedRecords)
        confirmedDrafts.clear()
        outboxOps.clear()
        prefs = prefs.copy(onboarded = keepOnboarded)
        return prefs
    }
}

class RoomSqlCipherVaultStore(
    private val db: MomoVaultDatabase,
    private val seedProvider: () -> List<LifeRecord>
) : VaultStore {
    private val dao = db.vaultDao()
    private val outboxDao = db.syncOutboxDao()
    private val orderMap = mutableMapOf<String, Long>()

    override suspend fun loadInitialSnapshot(): Pair<List<LifeRecord>, PersistedAppPrefs> {
        val existingPrefs = dao.getPreferences()
        val existingRecords = dao.getAllRecords()
        if (existingPrefs == null && existingRecords.isEmpty()) {
            val seeds = seedProvider()
            val baseOrder = System.currentTimeMillis()
            val entities = seeds.mapIndexed { idx, rec ->
                val sort = baseOrder - idx
                orderMap[rec.id] = sort
                rec.toEntity(sort)
            }
            db.withTransaction {
                dao.insertRecords(entities)
                val initPrefs = PersistedAppPrefs(onboarded = false)
                dao.upsertPreferences(initPrefs.toEntity())
            }
            return seeds to PersistedAppPrefs(onboarded = false)
        }
        existingRecords.forEach { orderMap[it.id] = it.sortOrder }
        return existingRecords.map { it.toDomain() } to (existingPrefs?.toDomain() ?: PersistedAppPrefs())
    }

    override suspend fun insertRecord(record: LifeRecord, draftId: String?, outboxOp: SyncOutboxEntity?) {
        val sort = System.currentTimeMillis()
        orderMap[record.id] = sort
        db.withTransaction {
            dao.insertRecord(record.toEntity(sort))
            if (draftId != null) {
                dao.insertDraftConfirmation(
                    DraftConfirmationEntity(
                        draftId = draftId,
                        recordId = record.id,
                        confirmedEpochMs = sort
                    )
                )
            }
            if (outboxOp != null) {
                outboxDao.insertOp(outboxOp)
            }
        }
    }

    override suspend fun updateRecord(record: LifeRecord, outboxOp: SyncOutboxEntity?) {
        val sort = orderMap[record.id] ?: System.currentTimeMillis()
        db.withTransaction {
            dao.updateRecord(record.toEntity(sort))
            if (outboxOp != null) {
                outboxDao.insertOp(outboxOp)
            }
        }
    }

    override suspend fun deleteRecord(id: String, outboxOp: SyncOutboxEntity?): Boolean {
        orderMap.remove(id)
        return db.withTransaction {
            val deleted = dao.deleteRecordById(id) > 0
            if (deleted && outboxOp != null) {
                outboxDao.insertOp(outboxOp)
            }
            deleted
        }
    }

    override suspend fun purgeRecordPermanently(id: String): Boolean {
        orderMap.remove(id)
        return db.withTransaction {
            val delRec = dao.deleteRecordById(id)
            val delDrafts = dao.deleteDraftConfirmationsByRecordId(id)
            val delOps = outboxDao.deleteByRecordId(id)
            delRec > 0 || delDrafts > 0 || delOps > 0
        }
    }

    override suspend fun findConfirmedRecordId(draftId: String): String? =
        dao.getConfirmedRecordId(draftId)

    override suspend fun pendingOutboxOps(): List<SyncOutboxEntity> =
        outboxDao.getPendingOps()

    override suspend fun allOutboxOps(): List<SyncOutboxEntity> =
        outboxDao.getAllOps()

    override suspend fun updateOutboxOpStatus(opId: String, status: String, retryCount: Int) {
        outboxDao.updateStatus(opId, status, retryCount)
    }

    override suspend fun savePreferences(prefs: PersistedAppPrefs) {
        dao.upsertPreferences(prefs.toEntity())
    }

    override suspend fun resetToSeeds(seedRecords: List<LifeRecord>, keepOnboarded: Boolean): PersistedAppPrefs {
        return db.withTransaction {
            dao.deleteAllRecords()
            dao.deleteAllDraftConfirmations()
            outboxDao.deleteAllOps()
            orderMap.clear()
            val baseOrder = System.currentTimeMillis()
            val entities = seedRecords.mapIndexed { idx, rec ->
                val sort = baseOrder - idx
                orderMap[rec.id] = sort
                rec.toEntity(sort)
            }
            dao.insertRecords(entities)
            val cur = (dao.getPreferences()?.toDomain() ?: PersistedAppPrefs()).copy(onboarded = keepOnboarded)
            dao.upsertPreferences(cur.toEntity())
            cur
        }
    }
}
