package com.nityaone.app.data.repository

import android.content.Context
import com.nityaone.app.data.local.database.NityaDatabase
import com.nityaone.app.data.local.dao.HydrationDao
import com.nityaone.app.data.local.dao.SleepDao
import com.nityaone.app.data.local.dao.WeightDao
import com.nityaone.app.data.local.dao.WellnessCheckInDao
import com.nityaone.app.data.local.entity.HydrationSettingsEntity
import com.nityaone.app.data.local.entity.SleepSessionEntity
import com.nityaone.app.data.local.entity.SleepSettingsEntity
import com.nityaone.app.data.local.entity.UserHeightEntity
import com.nityaone.app.data.local.entity.WaterLogEntity
import com.nityaone.app.data.local.entity.WeightEntryEntity
import com.nityaone.app.data.local.entity.WellnessCheckInEntity
import com.nityaone.app.domain.model.DayWaterSummary
import com.nityaone.app.domain.model.HydrationStatus
import com.nityaone.app.domain.model.SleepQuality
import com.nityaone.app.domain.model.SleepSessionItem
import com.nityaone.app.domain.model.SleepStatus
import com.nityaone.app.domain.model.WaterLogItem
import com.nityaone.app.domain.model.WeightItem
import com.nityaone.app.domain.model.WeightStatus
import com.nityaone.app.domain.model.WellnessCheckInItem
import com.nityaone.app.domain.repository.WellnessRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class RoomWellnessRepository(
    private val hydrationDao: HydrationDao,
    private val sleepDao: SleepDao,
    private val weightDao: WeightDao,
    private val wellnessCheckInDao: WellnessCheckInDao
) : WellnessRepository {

    constructor(context: Context, database: NityaDatabase) : this(
        database.hydrationDao(),
        database.sleepDao(),
        database.weightDao(),
        database.wellnessCheckInDao()
    )

    // ----------------------------------------------------------------------------------------
    // HYDRATION
    // ----------------------------------------------------------------------------------------

    override fun getHydrationStatus(ownerUid: String, dateEpochDay: Long): Flow<HydrationStatus> {
        return combine(
            hydrationDao.getSettingsFlow(ownerUid),
            hydrationDao.getTotalMlForDate(ownerUid, dateEpochDay)
        ) { settings, totalMl ->
            HydrationStatus(
                ownerUid = ownerUid,
                dailyGoalMl = settings?.dailyGoalMl ?: 2500,
                consumedTodayMl = totalMl ?: 0,
                reminderEnabled = settings?.reminderEnabled ?: false,
                reminderIntervalMinutes = settings?.reminderIntervalMinutes ?: 120,
                reminderStartTimeMinutes = settings?.reminderStartTimeMinutes ?: (8 * 60),
                reminderEndTimeMinutes = settings?.reminderEndTimeMinutes ?: (22 * 60)
            )
        }
    }

    override fun getTodayWaterLogs(ownerUid: String, dateEpochDay: Long): Flow<List<WaterLogItem>> {
        return hydrationDao.getLogsForDate(ownerUid, dateEpochDay).map { list ->
            list.map {
                WaterLogItem(
                    id = it.id,
                    ownerUid = it.ownerUid,
                    amountMl = it.amountMl,
                    timestamp = it.timestamp,
                    dateEpochDay = it.dateEpochDay
                )
            }
        }
    }

    override fun get7DayWaterHistory(ownerUid: String, todayEpochDay: Long): Flow<List<DayWaterSummary>> {
        val startEpochDay = todayEpochDay - 6
        val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())
        return combine(
            hydrationDao.getSettingsFlow(ownerUid),
            hydrationDao.getLogsForDateRange(ownerUid, startEpochDay, todayEpochDay)
        ) { settings, logs ->
            val goalMl = settings?.dailyGoalMl ?: 2500
            val grouped = logs.groupBy { it.dateEpochDay }
            (startEpochDay..todayEpochDay).map { day ->
                val dateMs = day * 86400000L + (12 * 3600000L)
                val label = dayFormat.format(Date(dateMs))
                val total = grouped[day]?.sumOf { it.amountMl } ?: 0
                DayWaterSummary(
                    dateEpochDay = day,
                    dayLabel = label,
                    totalMl = total,
                    goalMl = goalMl
                )
            }
        }
    }

    override suspend fun logWater(ownerUid: String, amountMl: Int, dateEpochDay: Long, timestamp: Long) {
        val log = WaterLogEntity(
            id = UUID.randomUUID().toString(),
            ownerUid = ownerUid,
            amountMl = amountMl,
            timestamp = timestamp,
            dateEpochDay = dateEpochDay
        )
        hydrationDao.insertLog(log)
    }

    override suspend fun deleteWaterLog(id: String, ownerUid: String) {
        hydrationDao.deleteLogById(id, ownerUid)
    }

    override suspend fun updateHydrationGoal(ownerUid: String, goalMl: Int) {
        val existing = hydrationDao.getSettings(ownerUid)
        val updated = existing?.copy(dailyGoalMl = goalMl, updatedAt = System.currentTimeMillis())
            ?: HydrationSettingsEntity(ownerUid = ownerUid, dailyGoalMl = goalMl)
        hydrationDao.insertOrUpdateSettings(updated)
    }

    override suspend fun updateHydrationReminderSettings(
        ownerUid: String,
        enabled: Boolean,
        intervalMinutes: Int,
        startTimeMinutes: Int,
        endTimeMinutes: Int
    ) {
        val existing = hydrationDao.getSettings(ownerUid)
        val updated = existing?.copy(
            reminderEnabled = enabled,
            reminderIntervalMinutes = intervalMinutes,
            reminderStartTimeMinutes = startTimeMinutes,
            reminderEndTimeMinutes = endTimeMinutes,
            updatedAt = System.currentTimeMillis()
        ) ?: HydrationSettingsEntity(
            ownerUid = ownerUid,
            reminderEnabled = enabled,
            reminderIntervalMinutes = intervalMinutes,
            reminderStartTimeMinutes = startTimeMinutes,
            reminderEndTimeMinutes = endTimeMinutes
        )
        hydrationDao.insertOrUpdateSettings(updated)
    }

    // ----------------------------------------------------------------------------------------
    // SLEEP
    // ----------------------------------------------------------------------------------------

    override fun getSleepStatus(ownerUid: String, todayEpochDay: Long): Flow<SleepStatus> {
        val start7Day = todayEpochDay - 6
        return combine(
            sleepDao.getSettingsFlow(ownerUid),
            sleepDao.getLatestSleepSession(ownerUid),
            sleepDao.getSleepSessionsForDateRange(ownerUid, start7Day, todayEpochDay)
        ) { settings, latestEntity, recentSessions ->
            val targetMinutes = settings?.targetDurationMinutes ?: 480
            val activeStart = settings?.activeSleepTrackingStartMs
            val latestItem = latestEntity?.let { mapSleepEntityToItem(it) }
            val avgMinutes = if (recentSessions.isNotEmpty()) {
                recentSessions.sumOf { it.durationMinutes } / recentSessions.size
            } else 0

            SleepStatus(
                ownerUid = ownerUid,
                targetDurationMinutes = targetMinutes,
                latestSession = latestItem,
                activeTrackingStartMs = activeStart,
                weeklyAverageMinutes = avgMinutes
            )
        }
    }

    override fun get7DaySleepHistory(ownerUid: String, todayEpochDay: Long): Flow<List<SleepSessionItem>> {
        val start7Day = todayEpochDay - 6
        return sleepDao.getSleepSessionsForDateRange(ownerUid, start7Day, todayEpochDay).map { list ->
            list.map { mapSleepEntityToItem(it) }
        }
    }

    override suspend fun startSleepTracking(ownerUid: String, startMs: Long) {
        val existing = sleepDao.getSettings(ownerUid)
        if (existing == null) {
            sleepDao.insertOrUpdateSettings(
                SleepSettingsEntity(
                    ownerUid = ownerUid,
                    activeSleepTrackingStartMs = startMs
                )
            )
        } else {
            sleepDao.updateActiveTrackingStart(ownerUid, startMs)
        }
    }

    override suspend fun finishSleepTracking(
        ownerUid: String,
        wakeMs: Long,
        quality: SleepQuality?,
        notes: String?
    ) {
        val settings = sleepDao.getSettings(ownerUid)
        val startMs = settings?.activeSleepTrackingStartMs ?: (wakeMs - (7 * 3600000L))
        val durationMinutes = ((wakeMs - startMs) / 60000L).coerceAtLeast(0L).toInt()
        val wakeDateEpochDay = wakeMs / 86400000L

        val session = SleepSessionEntity(
            id = UUID.randomUUID().toString(),
            ownerUid = ownerUid,
            sleepStartEpochMs = startMs,
            wakeEpochMs = wakeMs,
            durationMinutes = durationMinutes,
            wakeDateEpochDay = wakeDateEpochDay,
            quality = quality?.name,
            notes = notes
        )
        sleepDao.insertSession(session)
        sleepDao.updateActiveTrackingStart(ownerUid, null)
    }

    override suspend fun cancelSleepTracking(ownerUid: String) {
        sleepDao.updateActiveTrackingStart(ownerUid, null)
    }

    override suspend fun addManualSleepSession(
        ownerUid: String,
        sleepStartEpochMs: Long,
        wakeEpochMs: Long,
        quality: SleepQuality?,
        notes: String?
    ) {
        val durationMinutes = ((wakeEpochMs - sleepStartEpochMs) / 60000L).coerceAtLeast(0L).toInt()
        val wakeDateEpochDay = wakeEpochMs / 86400000L
        val session = SleepSessionEntity(
            id = UUID.randomUUID().toString(),
            ownerUid = ownerUid,
            sleepStartEpochMs = sleepStartEpochMs,
            wakeEpochMs = wakeEpochMs,
            durationMinutes = durationMinutes,
            wakeDateEpochDay = wakeDateEpochDay,
            quality = quality?.name,
            notes = notes
        )
        sleepDao.insertSession(session)
    }

    override suspend fun updateSleepGoal(ownerUid: String, targetDurationMinutes: Int) {
        val existing = sleepDao.getSettings(ownerUid)
        val updated = existing?.copy(
            targetDurationMinutes = targetDurationMinutes,
            updatedAt = System.currentTimeMillis()
        ) ?: SleepSettingsEntity(
            ownerUid = ownerUid,
            targetDurationMinutes = targetDurationMinutes
        )
        sleepDao.insertOrUpdateSettings(updated)
    }

    override suspend fun deleteSleepSession(id: String, ownerUid: String) {
        sleepDao.deleteSessionById(id, ownerUid)
    }

    private fun mapSleepEntityToItem(entity: SleepSessionEntity): SleepSessionItem {
        val q = entity.quality?.let {
            try { SleepQuality.valueOf(it) } catch (_: Exception) { null }
        }
        return SleepSessionItem(
            id = entity.id,
            ownerUid = entity.ownerUid,
            sleepStartEpochMs = entity.sleepStartEpochMs,
            wakeEpochMs = entity.wakeEpochMs,
            durationMinutes = entity.durationMinutes,
            wakeDateEpochDay = entity.wakeDateEpochDay,
            quality = q,
            notes = entity.notes
        )
    }

    // ----------------------------------------------------------------------------------------
    // WEIGHT & BMI
    // ----------------------------------------------------------------------------------------

    override fun getWeightStatus(ownerUid: String): Flow<WeightStatus> {
        return combine(
            weightDao.getLatestWeight(ownerUid),
            weightDao.getHeightFlow(ownerUid)
        ) { latestWeight, heightEntity ->
            val latestTwo = weightDao.getLatestTwoEntries(ownerUid)
            val previousWeight = if (latestTwo.size > 1) latestTwo[1].weightKg else null
            WeightStatus(
                ownerUid = ownerUid,
                latestWeightKg = latestWeight?.weightKg,
                previousWeightKg = previousWeight,
                heightCm = heightEntity?.heightCm,
                usePounds = false
            )
        }
    }

    override fun getWeightHistory(ownerUid: String, startEpochDay: Long, endEpochDay: Long): Flow<List<WeightItem>> {
        return weightDao.getWeightEntriesForDateRange(ownerUid, startEpochDay, endEpochDay).map { list ->
            list.map {
                WeightItem(
                    id = it.id,
                    ownerUid = it.ownerUid,
                    weightKg = it.weightKg,
                    timestamp = it.timestamp,
                    dateEpochDay = it.dateEpochDay,
                    notes = it.notes
                )
            }
        }
    }

    override suspend fun logWeight(ownerUid: String, weightKg: Float, dateEpochDay: Long, timestamp: Long, notes: String?) {
        val entry = WeightEntryEntity(
            id = UUID.randomUUID().toString(),
            ownerUid = ownerUid,
            weightKg = weightKg,
            timestamp = timestamp,
            dateEpochDay = dateEpochDay,
            notes = notes
        )
        weightDao.insertWeight(entry)
    }

    override suspend fun deleteWeight(id: String, ownerUid: String) {
        weightDao.deleteWeightById(id, ownerUid)
    }

    override suspend fun saveHeight(ownerUid: String, heightCm: Float) {
        weightDao.insertOrUpdateHeight(UserHeightEntity(ownerUid = ownerUid, heightCm = heightCm))
    }

    override suspend fun clearHeight(ownerUid: String) {
        weightDao.deleteHeight(ownerUid)
    }

    // ----------------------------------------------------------------------------------------
    // WELLNESS CHECK-IN
    // ----------------------------------------------------------------------------------------

    override fun getTodayCheckIn(ownerUid: String, dateEpochDay: Long): Flow<WellnessCheckInItem?> {
        return wellnessCheckInDao.getCheckInForDate(ownerUid, dateEpochDay).map { entity ->
            entity?.let {
                WellnessCheckInItem(
                    id = it.id,
                    ownerUid = it.ownerUid,
                    dateEpochDay = it.dateEpochDay,
                    moodScore = it.moodScore,
                    energyScore = it.energyScore,
                    stressScore = it.stressScore,
                    notes = it.notes
                )
            }
        }
    }

    override fun get7DayCheckIns(ownerUid: String, todayEpochDay: Long): Flow<List<WellnessCheckInItem>> {
        val start7Day = todayEpochDay - 6
        return wellnessCheckInDao.getCheckInsForDateRange(ownerUid, start7Day, todayEpochDay).map { list ->
            list.map {
                WellnessCheckInItem(
                    id = it.id,
                    ownerUid = it.ownerUid,
                    dateEpochDay = it.dateEpochDay,
                    moodScore = it.moodScore,
                    energyScore = it.energyScore,
                    stressScore = it.stressScore,
                    notes = it.notes
                )
            }
        }
    }

    override suspend fun saveCheckIn(
        ownerUid: String,
        dateEpochDay: Long,
        moodScore: Int,
        energyScore: Int,
        stressScore: Int,
        notes: String?
    ) {
        val existing = wellnessCheckInDao.getCheckInForDateSync(ownerUid, dateEpochDay)
        val id = existing?.id ?: UUID.randomUUID().toString()
        val entry = WellnessCheckInEntity(
            id = id,
            ownerUid = ownerUid,
            dateEpochDay = dateEpochDay,
            moodScore = moodScore,
            energyScore = energyScore,
            stressScore = stressScore,
            notes = notes,
            createdAt = existing?.createdAt ?: System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        wellnessCheckInDao.insertOrUpdateCheckIn(entry)
    }

    override suspend fun deleteCheckIn(id: String, ownerUid: String) {
        wellnessCheckInDao.deleteCheckInById(id, ownerUid)
    }
}
