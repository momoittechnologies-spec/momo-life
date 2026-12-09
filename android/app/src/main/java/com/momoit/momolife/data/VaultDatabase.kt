package com.momoit.momolife.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.momoit.momolife.core.AppLanguage
import com.momoit.momolife.core.LifeRecord
import com.momoit.momolife.core.RecordKind
import com.momoit.momolife.core.RecordStatus
import com.momoit.momolife.core.ThemePreference
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory
import java.time.LocalDate
import java.time.LocalTime
import java.util.Arrays

@Entity(tableName = "life_records")
data class LifeRecordEntity(
    @PrimaryKey val id: String,
    val kind: String,
    val titleEn: String,
    val titleTe: String,
    val dueDateIso: String?,
    val dueTimeIso: String?,
    val amountPaise: Long?,
    val notesEn: String,
    val notesTe: String,
    val source: String,
    val confirmedAt: String,
    val version: Int,
    val status: String,
    val reminderPref: String,
    val maskedPreview: String?,
    val unmaskedValue: String?,
    val snoozedLabel: String,
    val sortOrder: Long
)

@Entity(tableName = "draft_confirmations")
data class DraftConfirmationEntity(
    @PrimaryKey val draftId: String,
    val recordId: String,
    val confirmedEpochMs: Long
)

@Entity(tableName = "user_preferences")
data class UserPreferencesEntity(
    @PrimaryKey val id: Int = 1,
    val userName: String,
    val language: String,
    val companionTone: String,
    val themePreference: String,
    val comfortMode: Boolean,
    val onboarded: Boolean
)

@Entity(tableName = "sync_outbox")
data class SyncOutboxEntity(
    @PrimaryKey val opId: String,
    val recordId: String,
    val operation: String,
    val payloadJson: String,
    val baseVersion: Int,
    val status: String,
    val retryCount: Int,
    val createdAtIso: String
)

@Dao
interface MomoVaultDao {
    @Query("SELECT * FROM life_records ORDER BY sortOrder DESC")
    suspend fun getAllRecords(): List<LifeRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(entity: LifeRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecords(entities: List<LifeRecordEntity>)

    @Update
    suspend fun updateRecord(entity: LifeRecordEntity)

    @Query("DELETE FROM life_records WHERE id = :id")
    suspend fun deleteRecordById(id: String): Int

    @Query("DELETE FROM life_records")
    suspend fun deleteAllRecords()

    @Query("SELECT recordId FROM draft_confirmations WHERE draftId = :draftId LIMIT 1")
    suspend fun getConfirmedRecordId(draftId: String): String?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDraftConfirmation(entity: DraftConfirmationEntity): Long

    @Query("DELETE FROM draft_confirmations WHERE recordId = :recordId")
    suspend fun deleteDraftConfirmationsByRecordId(recordId: String): Int

    @Query("DELETE FROM draft_confirmations")
    suspend fun deleteAllDraftConfirmations()

    @Query("SELECT * FROM user_preferences WHERE id = 1 LIMIT 1")
    suspend fun getPreferences(): UserPreferencesEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPreferences(prefs: UserPreferencesEntity)

    @Query("DELETE FROM user_preferences")
    suspend fun deletePreferences()
}

@Dao
interface SyncOutboxDao {
    @Query("SELECT * FROM sync_outbox WHERE status = 'PENDING' ORDER BY createdAtIso ASC")
    suspend fun getPendingOps(): List<SyncOutboxEntity>

    @Query("SELECT * FROM sync_outbox ORDER BY createdAtIso ASC")
    suspend fun getAllOps(): List<SyncOutboxEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertOp(op: SyncOutboxEntity): Long

    @Update
    suspend fun updateOp(op: SyncOutboxEntity)

    @Query("UPDATE sync_outbox SET status = :status, retryCount = :retryCount WHERE opId = :opId")
    suspend fun updateStatus(opId: String, status: String, retryCount: Int)

    @Query("DELETE FROM sync_outbox WHERE recordId = :recordId")
    suspend fun deleteByRecordId(recordId: String): Int

    @Query("DELETE FROM sync_outbox")
    suspend fun deleteAllOps()

    @Query("SELECT COUNT(*) FROM sync_outbox WHERE status = 'PENDING'")
    suspend fun countPendingOps(): Int
}

@Database(
    entities = [
        LifeRecordEntity::class,
        DraftConfirmationEntity::class,
        UserPreferencesEntity::class,
        SyncOutboxEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class MomoVaultDatabase : RoomDatabase() {
    abstract fun vaultDao(): MomoVaultDao
    abstract fun syncOutboxDao(): SyncOutboxDao

    companion object {
        const val DB_NAME = "momo_vault.db"

        const val MIGRATION_1_2_SQL = """
            CREATE TABLE IF NOT EXISTS `sync_outbox` (
                `opId` TEXT NOT NULL,
                `recordId` TEXT NOT NULL,
                `operation` TEXT NOT NULL,
                `payloadJson` TEXT NOT NULL,
                `baseVersion` INTEGER NOT NULL,
                `status` TEXT NOT NULL,
                `retryCount` INTEGER NOT NULL,
                `createdAtIso` TEXT NOT NULL,
                PRIMARY KEY(`opId`)
            )
        """

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(MIGRATION_1_2_SQL.trimIndent())
            }
        }

        fun openEncrypted(context: Context, dek: ByteArray): MomoVaultDatabase {
            System.loadLibrary("sqlcipher")
            val dekCopy = dek.copyOf()
            val factory = SupportOpenHelperFactory(dekCopy)
            return Room.databaseBuilder(
                context.applicationContext,
                MomoVaultDatabase::class.java,
                DB_NAME
            )
                .openHelperFactory(factory)
                .addMigrations(MIGRATION_1_2)
                .addCallback(object : Callback() {
                    override fun onOpen(db: SupportSQLiteDatabase) {
                        super.onOpen(db)
                        runCatching { db.query("PRAGMA cipher_memory_security = ON").close() }
                        runCatching { db.query("PRAGMA secure_delete = ON").close() }
                    }
                })
                .build()
                .also {
                    // Force SQLite open early inside IO context so key verification fails closed now.
                    it.openHelper.writableDatabase
                    Arrays.fill(dekCopy, 0.toByte())
                }
        }
    }
}

fun LifeRecordEntity.toDomain(): LifeRecord = LifeRecord(
    id = id,
    kind = RecordKind.valueOf(kind),
    titleEn = titleEn,
    titleTe = titleTe,
    dueDate = dueDateIso?.let { LocalDate.parse(it) },
    dueTime = dueTimeIso?.let { LocalTime.parse(it) },
    amountPaise = amountPaise,
    notesEn = notesEn,
    notesTe = notesTe,
    source = source,
    confirmedAt = confirmedAt,
    version = version,
    status = RecordStatus.valueOf(status),
    reminderPref = reminderPref,
    maskedPreview = maskedPreview,
    unmaskedValue = unmaskedValue,
    snoozedLabel = snoozedLabel
)

fun LifeRecord.toEntity(sortOrder: Long): LifeRecordEntity = LifeRecordEntity(
    id = id,
    kind = kind.name,
    titleEn = titleEn,
    titleTe = titleTe,
    dueDateIso = dueDate?.toString(),
    dueTimeIso = dueTime?.toString(),
    amountPaise = amountPaise,
    notesEn = notesEn,
    notesTe = notesTe,
    source = source,
    confirmedAt = confirmedAt,
    version = version,
    status = status.name,
    reminderPref = reminderPref,
    maskedPreview = maskedPreview,
    unmaskedValue = unmaskedValue,
    snoozedLabel = snoozedLabel,
    sortOrder = sortOrder
)

data class PersistedAppPrefs(
    val userName: String = "Mohan",
    val language: AppLanguage = AppLanguage.EN,
    val companionTone: String = "Calm & Concise",
    val themePreference: ThemePreference = ThemePreference.LIGHT,
    val comfortMode: Boolean = false,
    val onboarded: Boolean = false
)

fun UserPreferencesEntity.toDomain(): PersistedAppPrefs = PersistedAppPrefs(
    userName = userName,
    language = runCatching { AppLanguage.valueOf(language) }.getOrDefault(AppLanguage.EN),
    companionTone = companionTone,
    themePreference = runCatching { ThemePreference.valueOf(themePreference) }.getOrDefault(ThemePreference.LIGHT),
    comfortMode = comfortMode,
    onboarded = onboarded
)

fun PersistedAppPrefs.toEntity(): UserPreferencesEntity = UserPreferencesEntity(
    id = 1,
    userName = userName,
    language = language.name,
    companionTone = companionTone,
    themePreference = themePreference.name,
    comfortMode = comfortMode,
    onboarded = onboarded
)
