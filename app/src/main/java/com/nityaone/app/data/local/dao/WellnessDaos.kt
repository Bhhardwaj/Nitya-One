package com.nityaone.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.nityaone.app.data.local.entity.HydrationSettingsEntity
import com.nityaone.app.data.local.entity.SleepSessionEntity
import com.nityaone.app.data.local.entity.SleepSettingsEntity
import com.nityaone.app.data.local.entity.UserHeightEntity
import com.nityaone.app.data.local.entity.WaterLogEntity
import com.nityaone.app.data.local.entity.WeightEntryEntity
import com.nityaone.app.data.local.entity.WellnessCheckInEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HydrationDao {
    @Query("SELECT * FROM hydration_settings WHERE ownerUid = :ownerUid LIMIT 1")
    fun getSettingsFlow(ownerUid: String): Flow<HydrationSettingsEntity?>

    @Query("SELECT * FROM hydration_settings WHERE ownerUid = :ownerUid LIMIT 1")
    suspend fun getSettings(ownerUid: String): HydrationSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateSettings(settings: HydrationSettingsEntity)

    @Query("SELECT * FROM water_logs WHERE ownerUid = :ownerUid AND dateEpochDay = :dateEpochDay ORDER BY timestamp DESC")
    fun getLogsForDate(ownerUid: String, dateEpochDay: Long): Flow<List<WaterLogEntity>>

    @Query("SELECT * FROM water_logs WHERE ownerUid = :ownerUid AND dateEpochDay >= :startEpochDay AND dateEpochDay <= :endEpochDay ORDER BY timestamp ASC")
    fun getLogsForDateRange(ownerUid: String, startEpochDay: Long, endEpochDay: Long): Flow<List<WaterLogEntity>>

    @Query("SELECT SUM(amountMl) FROM water_logs WHERE ownerUid = :ownerUid AND dateEpochDay = :dateEpochDay")
    fun getTotalMlForDate(ownerUid: String, dateEpochDay: Long): Flow<Int?>

    @Query("SELECT MAX(timestamp) FROM water_logs WHERE ownerUid = :ownerUid AND dateEpochDay = :dateEpochDay")
    suspend fun getLatestLogTimestampForDate(ownerUid: String, dateEpochDay: Long): Long?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: WaterLogEntity)

    @Query("DELETE FROM water_logs WHERE id = :id AND ownerUid = :ownerUid")
    suspend fun deleteLogById(id: String, ownerUid: String)

    @Query("DELETE FROM water_logs WHERE ownerUid = :ownerUid")
    suspend fun deleteAllLogs(ownerUid: String)
}

@Dao
interface SleepDao {
    @Query("SELECT * FROM sleep_settings WHERE ownerUid = :ownerUid LIMIT 1")
    fun getSettingsFlow(ownerUid: String): Flow<SleepSettingsEntity?>

    @Query("SELECT * FROM sleep_settings WHERE ownerUid = :ownerUid LIMIT 1")
    suspend fun getSettings(ownerUid: String): SleepSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateSettings(settings: SleepSettingsEntity)

    @Query("UPDATE sleep_settings SET activeSleepTrackingStartMs = :startMs, updatedAt = :now WHERE ownerUid = :ownerUid")
    suspend fun updateActiveTrackingStart(ownerUid: String, startMs: Long?, now: Long = System.currentTimeMillis())

    @Query("SELECT * FROM sleep_sessions WHERE ownerUid = :ownerUid ORDER BY wakeEpochMs DESC LIMIT 1")
    fun getLatestSleepSession(ownerUid: String): Flow<SleepSessionEntity?>

    @Query("SELECT * FROM sleep_sessions WHERE ownerUid = :ownerUid AND wakeDateEpochDay >= :startEpochDay AND wakeDateEpochDay <= :endEpochDay ORDER BY wakeEpochMs ASC")
    fun getSleepSessionsForDateRange(ownerUid: String, startEpochDay: Long, endEpochDay: Long): Flow<List<SleepSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: SleepSessionEntity)

    @Update
    suspend fun updateSession(session: SleepSessionEntity)

    @Query("DELETE FROM sleep_sessions WHERE id = :id AND ownerUid = :ownerUid")
    suspend fun deleteSessionById(id: String, ownerUid: String)

    @Query("DELETE FROM sleep_sessions WHERE ownerUid = :ownerUid")
    suspend fun deleteAllSessions(ownerUid: String)
}

@Dao
interface WeightDao {
    @Query("SELECT * FROM weight_entries WHERE ownerUid = :ownerUid ORDER BY timestamp DESC LIMIT 1")
    fun getLatestWeight(ownerUid: String): Flow<WeightEntryEntity?>

    @Query("SELECT * FROM weight_entries WHERE ownerUid = :ownerUid ORDER BY timestamp DESC LIMIT 2")
    suspend fun getLatestTwoEntries(ownerUid: String): List<WeightEntryEntity>

    @Query("SELECT * FROM weight_entries WHERE ownerUid = :ownerUid ORDER BY timestamp DESC")
    fun getAllWeightEntries(ownerUid: String): Flow<List<WeightEntryEntity>>

    @Query("SELECT * FROM weight_entries WHERE ownerUid = :ownerUid AND dateEpochDay >= :startEpochDay AND dateEpochDay <= :endEpochDay ORDER BY timestamp ASC")
    fun getWeightEntriesForDateRange(ownerUid: String, startEpochDay: Long, endEpochDay: Long): Flow<List<WeightEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeight(entry: WeightEntryEntity)

    @Update
    suspend fun updateWeight(entry: WeightEntryEntity)

    @Query("DELETE FROM weight_entries WHERE id = :id AND ownerUid = :ownerUid")
    suspend fun deleteWeightById(id: String, ownerUid: String)

    // Optional Height
    @Query("SELECT * FROM user_height WHERE ownerUid = :ownerUid LIMIT 1")
    fun getHeightFlow(ownerUid: String): Flow<UserHeightEntity?>

    @Query("SELECT * FROM user_height WHERE ownerUid = :ownerUid LIMIT 1")
    suspend fun getHeight(ownerUid: String): UserHeightEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateHeight(height: UserHeightEntity)

    @Query("DELETE FROM user_height WHERE ownerUid = :ownerUid")
    suspend fun deleteHeight(ownerUid: String)
}

@Dao
interface WellnessCheckInDao {
    @Query("SELECT * FROM wellness_check_ins WHERE ownerUid = :ownerUid AND dateEpochDay = :dateEpochDay LIMIT 1")
    fun getCheckInForDate(ownerUid: String, dateEpochDay: Long): Flow<WellnessCheckInEntity?>

    @Query("SELECT * FROM wellness_check_ins WHERE ownerUid = :ownerUid AND dateEpochDay = :dateEpochDay LIMIT 1")
    suspend fun getCheckInForDateSync(ownerUid: String, dateEpochDay: Long): WellnessCheckInEntity?

    @Query("SELECT * FROM wellness_check_ins WHERE ownerUid = :ownerUid AND dateEpochDay >= :startEpochDay AND dateEpochDay <= :endEpochDay ORDER BY dateEpochDay ASC")
    fun getCheckInsForDateRange(ownerUid: String, startEpochDay: Long, endEpochDay: Long): Flow<List<WellnessCheckInEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateCheckIn(checkIn: WellnessCheckInEntity)

    @Query("DELETE FROM wellness_check_ins WHERE id = :id AND ownerUid = :ownerUid")
    suspend fun deleteCheckInById(id: String, ownerUid: String)
}
