package com.nityaone.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.nityaone.app.data.local.database.NityaDatabase
import com.nityaone.app.data.repository.RoomWellnessRepository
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
import com.nityaone.app.notifications.HydrationReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class WellnessViewModel @JvmOverloads constructor(
    application: Application,
    private val repository: WellnessRepository = RoomWellnessRepository(
        hydrationDao = NityaDatabase.getInstance(application).hydrationDao(),
        sleepDao = NityaDatabase.getInstance(application).sleepDao(),
        weightDao = NityaDatabase.getInstance(application).weightDao(),
        wellnessCheckInDao = NityaDatabase.getInstance(application).wellnessCheckInDao()
    )
) : AndroidViewModel(application) {

    private val currentUid: String
        get() = try {
            val context = getApplication<Application>().applicationContext
            if (com.google.firebase.FirebaseApp.getApps(context).isNotEmpty()) {
                FirebaseAuth.getInstance().currentUser?.uid ?: "offline_local_user"
            } else {
                "offline_local_user"
            }
        } catch (_: Exception) {
            "offline_local_user"
        }

    private val todayEpochDay: Long
        get() = LocalDate.now().toEpochDay()

    // ----------------------------------------------------------------------------------------
    // HYDRATION STATE
    // ----------------------------------------------------------------------------------------
    val hydrationStatus: StateFlow<HydrationStatus> = repository
        .getHydrationStatus(currentUid, todayEpochDay)
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            HydrationStatus(ownerUid = currentUid)
        )

    val todayWaterLogs: StateFlow<List<WaterLogItem>> = repository
        .getTodayWaterLogs(currentUid, todayEpochDay)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val water7DayHistory: StateFlow<List<DayWaterSummary>> = repository
        .get7DayWaterHistory(currentUid, todayEpochDay)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ----------------------------------------------------------------------------------------
    // SLEEP STATE
    // ----------------------------------------------------------------------------------------
    val sleepStatus: StateFlow<SleepStatus> = repository
        .getSleepStatus(currentUid, todayEpochDay)
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            SleepStatus(ownerUid = currentUid)
        )

    val sleep7DayHistory: StateFlow<List<SleepSessionItem>> = repository
        .get7DaySleepHistory(currentUid, todayEpochDay)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ----------------------------------------------------------------------------------------
    // WEIGHT & BMI STATE
    // ----------------------------------------------------------------------------------------
    val weightStatus: StateFlow<WeightStatus> = repository
        .getWeightStatus(currentUid)
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            WeightStatus(ownerUid = currentUid)
        )

    val weightHistory: StateFlow<List<WeightItem>> = repository
        .getWeightHistory(currentUid, todayEpochDay - 90, todayEpochDay)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ----------------------------------------------------------------------------------------
    // WELLNESS CHECK-IN STATE
    // ----------------------------------------------------------------------------------------
    val todayCheckIn: StateFlow<WellnessCheckInItem?> = repository
        .getTodayCheckIn(currentUid, todayEpochDay)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val checkIns7Day: StateFlow<List<WellnessCheckInItem>> = repository
        .get7DayCheckIns(currentUid, todayEpochDay)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Unit toggle for weight display (kg vs lbs)
    private val _usePounds = MutableStateFlow(false)
    val usePounds: StateFlow<Boolean> = _usePounds.asStateFlow()

    fun toggleWeightUnit(pounds: Boolean) {
        _usePounds.value = pounds
    }

    // ----------------------------------------------------------------------------------------
    // USER ACTIONS: HYDRATION
    // ----------------------------------------------------------------------------------------
    fun logWater(amountMl: Int) {
        viewModelScope.launch {
            repository.logWater(currentUid, amountMl, todayEpochDay)
            HydrationReminderScheduler.evaluateAndSchedule(getApplication(), currentUid)
        }
    }

    fun deleteWaterLog(id: String) {
        viewModelScope.launch {
            repository.deleteWaterLog(id, currentUid)
            HydrationReminderScheduler.evaluateAndSchedule(getApplication(), currentUid)
        }
    }

    fun setHydrationGoal(goalMl: Int) {
        viewModelScope.launch {
            repository.updateHydrationGoal(currentUid, goalMl)
            HydrationReminderScheduler.evaluateAndSchedule(getApplication(), currentUid)
        }
    }

    fun setHydrationReminders(
        enabled: Boolean,
        intervalMinutes: Int = 120,
        startTimeMinutes: Int = 8 * 60,
        endTimeMinutes: Int = 22 * 60
    ) {
        viewModelScope.launch {
            repository.updateHydrationReminderSettings(
                ownerUid = currentUid,
                enabled = enabled,
                intervalMinutes = intervalMinutes,
                startTimeMinutes = startTimeMinutes,
                endTimeMinutes = endTimeMinutes
            )
            if (enabled) {
                HydrationReminderScheduler.evaluateAndSchedule(getApplication(), currentUid)
            } else {
                HydrationReminderScheduler.cancel(getApplication(), currentUid)
            }
        }
    }

    // ----------------------------------------------------------------------------------------
    // USER ACTIONS: SLEEP
    // ----------------------------------------------------------------------------------------
    fun startLiveSleep() {
        viewModelScope.launch {
            repository.startSleepTracking(currentUid)
        }
    }

    fun finishLiveSleep(quality: SleepQuality? = null, notes: String? = null) {
        viewModelScope.launch {
            repository.finishSleepTracking(currentUid, System.currentTimeMillis(), quality, notes)
        }
    }

    fun cancelLiveSleep() {
        viewModelScope.launch {
            repository.cancelSleepTracking(currentUid)
        }
    }

    fun logManualSleep(
        sleepStartEpochMs: Long,
        wakeEpochMs: Long,
        quality: SleepQuality? = null,
        notes: String? = null
    ) {
        viewModelScope.launch {
            repository.addManualSleepSession(currentUid, sleepStartEpochMs, wakeEpochMs, quality, notes)
        }
    }

    fun setSleepGoal(targetDurationMinutes: Int) {
        viewModelScope.launch {
            repository.updateSleepGoal(currentUid, targetDurationMinutes)
        }
    }

    fun deleteSleepSession(id: String) {
        viewModelScope.launch {
            repository.deleteSleepSession(id, currentUid)
        }
    }

    // ----------------------------------------------------------------------------------------
    // USER ACTIONS: WEIGHT & BMI
    // ----------------------------------------------------------------------------------------
    fun logWeight(weightKg: Float, notes: String? = null) {
        viewModelScope.launch {
            repository.logWeight(currentUid, weightKg, todayEpochDay, notes = notes)
        }
    }

    fun deleteWeight(id: String) {
        viewModelScope.launch {
            repository.deleteWeight(id, currentUid)
        }
    }

    fun saveHeight(heightCm: Float) {
        viewModelScope.launch {
            repository.saveHeight(currentUid, heightCm)
        }
    }

    fun clearHeight() {
        viewModelScope.launch {
            repository.clearHeight(currentUid)
        }
    }

    // ----------------------------------------------------------------------------------------
    // USER ACTIONS: CHECK-IN
    // ----------------------------------------------------------------------------------------
    fun saveDailyCheckIn(moodScore: Int, energyScore: Int, stressScore: Int, notes: String? = null) {
        viewModelScope.launch {
            repository.saveCheckIn(
                ownerUid = currentUid,
                dateEpochDay = todayEpochDay,
                moodScore = moodScore,
                energyScore = energyScore,
                stressScore = stressScore,
                notes = notes
            )
        }
    }

    fun deleteCheckIn(id: String) {
        viewModelScope.launch {
            repository.deleteCheckIn(id, currentUid)
        }
    }
}
