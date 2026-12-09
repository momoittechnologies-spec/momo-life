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

    @Query("DELETE FROM draft_confirmations")
    suspend fun deleteAllDraftConfirmations()

    @Query("SELECT * FROM user_preferences WHERE id = 1 LIMIT 1")
    suspend fun getPreferences(): UserPreferencesEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPreferences(prefs: UserPreferencesEntity)

    @Query("DELETE FROM user_preferences")
    suspend fun deletePreferences()
}

@Database(
    entities = [
        LifeRecordEntity::class,
        DraftConfirmationEntity::class,
        UserPreferencesEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class MomoVaultDatabase : RoomDatabase() {
    abstract fun vaultDao(): MomoVaultDao

    companion object {
        const val DB_NAME = "momo_vault.db"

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
