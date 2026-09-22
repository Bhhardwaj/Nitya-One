package com.nityaone.app.domain.repository

import com.nityaone.app.domain.model.DayWaterSummary
import com.nityaone.app.domain.model.HydrationStatus
import com.nityaone.app.domain.model.SleepQuality
import com.nityaone.app.domain.model.SleepSessionItem
import com.nityaone.app.domain.model.SleepStatus
import com.nityaone.app.domain.model.WaterLogItem
import com.nityaone.app.domain.model.WeightItem
import com.nityaone.app.domain.model.WeightStatus
import com.nityaone.app.domain.model.WellnessCheckInItem
import kotlinx.coroutines.flow.Flow

interface WellnessRepository {
    // Hydration
    fun getHydrationStatus(ownerUid: String, dateEpochDay: Long): Flow<HydrationStatus>
    fun getTodayWaterLogs(ownerUid: String, dateEpochDay: Long): Flow<List<WaterLogItem>>
    fun get7DayWaterHistory(ownerUid: String, todayEpochDay: Long): Flow<List<DayWaterSummary>>
    suspend fun logWater(ownerUid: String, amountMl: Int, dateEpochDay: Long, timestamp: Long = System.currentTimeMillis())
    suspend fun deleteWaterLog(id: String, ownerUid: String)
    suspend fun updateHydrationGoal(ownerUid: String, goalMl: Int)
    suspend fun updateHydrationReminderSettings(
        ownerUid: String,
        enabled: Boolean,
        intervalMinutes: Int,
        startTimeMinutes: Int,
        endTimeMinutes: Int
    )

    // Sleep
    fun getSleepStatus(ownerUid: String, todayEpochDay: Long): Flow<SleepStatus>
    fun get7DaySleepHistory(ownerUid: String, todayEpochDay: Long): Flow<List<SleepSessionItem>>
    suspend fun startSleepTracking(ownerUid: String, startMs: Long = System.currentTimeMillis())
    suspend fun finishSleepTracking(
        ownerUid: String,
        wakeMs: Long = System.currentTimeMillis(),
        quality: SleepQuality? = null,
        notes: String? = null
    )
    suspend fun cancelSleepTracking(ownerUid: String)
    suspend fun addManualSleepSession(
        ownerUid: String,
        sleepStartEpochMs: Long,
        wakeEpochMs: Long,
        quality: SleepQuality? = null,
        notes: String? = null
    )
    suspend fun updateSleepGoal(ownerUid: String, targetDurationMinutes: Int)
    suspend fun deleteSleepSession(id: String, ownerUid: String)

    // Weight & BMI
    fun getWeightStatus(ownerUid: String): Flow<WeightStatus>
    fun getWeightHistory(ownerUid: String, startEpochDay: Long, endEpochDay: Long): Flow<List<WeightItem>>
    suspend fun logWeight(ownerUid: String, weightKg: Float, dateEpochDay: Long, timestamp: Long = System.currentTimeMillis(), notes: String? = null)
    suspend fun deleteWeight(id: String, ownerUid: String)
    suspend fun saveHeight(ownerUid: String, heightCm: Float)
    suspend fun clearHeight(ownerUid: String)

    // Wellness Check-In
    fun getTodayCheckIn(ownerUid: String, dateEpochDay: Long): Flow<WellnessCheckInItem?>
    fun get7DayCheckIns(ownerUid: String, todayEpochDay: Long): Flow<List<WellnessCheckInItem>>
    suspend fun saveCheckIn(
        ownerUid: String,
        dateEpochDay: Long,
        moodScore: Int,
        energyScore: Int,
        stressScore: Int,
        notes: String? = null
    )
    suspend fun deleteCheckIn(id: String, ownerUid: String)
}
