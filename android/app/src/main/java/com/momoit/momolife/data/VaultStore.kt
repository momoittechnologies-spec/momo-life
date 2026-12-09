package com.momoit.momolife.data

import com.momoit.momolife.core.LifeRecord

/**
 * Storage contract separating encrypted SQLCipher/Room persistence on Android from fast JVM testing.
 */
interface VaultStore {
    suspend fun loadInitialSnapshot(): Pair<List<LifeRecord>, PersistedAppPrefs>
    suspend fun insertRecord(record: LifeRecord, draftId: String?)
    suspend fun updateRecord(record: LifeRecord)
    suspend fun deleteRecord(id: String): Boolean
    suspend fun findConfirmedRecordId(draftId: String): String?
    suspend fun savePreferences(prefs: PersistedAppPrefs)
    suspend fun resetToSeeds(seedRecords: List<LifeRecord>, keepOnboarded: Boolean): PersistedAppPrefs
}

class InMemoryVaultStore(
    initialSeeds: List<LifeRecord>,
    initialPrefs: PersistedAppPrefs = PersistedAppPrefs()
) : VaultStore {
    private val items = initialSeeds.toMutableList()
    private val confirmedDrafts = mutableMapOf<String, String>()
    private var prefs = initialPrefs

    override suspend fun loadInitialSnapshot(): Pair<List<LifeRecord>, PersistedAppPrefs> =
        items.toList() to prefs

    override suspend fun insertRecord(record: LifeRecord, draftId: String?) {
        items.add(0, record)
        if (draftId != null) confirmedDrafts[draftId] = record.id
    }

    override suspend fun updateRecord(record: LifeRecord) {
        val idx = items.indexOfFirst { it.id == record.id }
        if (idx >= 0) items[idx] = record
    }

    override suspend fun deleteRecord(id: String): Boolean = items.removeIf { it.id == id }

    override suspend fun findConfirmedRecordId(draftId: String): String? = confirmedDrafts[draftId]

    override suspend fun savePreferences(prefs: PersistedAppPrefs) {
        this.prefs = prefs
    }

    override suspend fun resetToSeeds(seedRecords: List<LifeRecord>, keepOnboarded: Boolean): PersistedAppPrefs {
        items.clear()
        items.addAll(seedRecords)
        confirmedDrafts.clear()
        prefs = prefs.copy(onboarded = keepOnboarded)
        return prefs
    }
}

class RoomSqlCipherVaultStore(
    private val db: MomoVaultDatabase,
    private val seedProvider: () -> List<LifeRecord>
) : VaultStore {
    private val dao = db.vaultDao()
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
            dao.insertRecords(entities)
            val initPrefs = PersistedAppPrefs(onboarded = false)
            dao.upsertPreferences(initPrefs.toEntity())
            return seeds to initPrefs
        }
        existingRecords.forEach { orderMap[it.id] = it.sortOrder }
        return existingRecords.map { it.toDomain() } to (existingPrefs?.toDomain() ?: PersistedAppPrefs())
    }

    override suspend fun insertRecord(record: LifeRecord, draftId: String?) {
        val sort = System.currentTimeMillis()
        orderMap[record.id] = sort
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
    }

    override suspend fun updateRecord(record: LifeRecord) {
        val sort = orderMap[record.id] ?: System.currentTimeMillis()
        dao.updateRecord(record.toEntity(sort))
    }

    override suspend fun deleteRecord(id: String): Boolean {
        orderMap.remove(id)
        return dao.deleteRecordById(id) > 0
    }

    override suspend fun findConfirmedRecordId(draftId: String): String? =
        dao.getConfirmedRecordId(draftId)

    override suspend fun savePreferences(prefs: PersistedAppPrefs) {
        dao.upsertPreferences(prefs.toEntity())
    }

    override suspend fun resetToSeeds(seedRecords: List<LifeRecord>, keepOnboarded: Boolean): PersistedAppPrefs {
        dao.deleteAllRecords()
        dao.deleteAllDraftConfirmations()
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
        return cur
    }
}
