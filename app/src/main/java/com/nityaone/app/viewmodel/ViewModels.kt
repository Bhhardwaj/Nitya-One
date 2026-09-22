package com.nityaone.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nityaone.app.data.repository.MockNityaRepository
import com.nityaone.app.data.repository.NityaRepository
import com.nityaone.app.models.ActivityMetric
import com.nityaone.app.models.ChatMessage
import com.nityaone.app.models.DayActivity
import com.nityaone.app.models.HabitItem
import com.nityaone.app.models.ItemType
import com.nityaone.app.models.NutritionMetric
import com.nityaone.app.models.PlanItem
import com.nityaone.app.models.PlanPriority
import com.nityaone.app.models.PlanTimeFilter
import com.nityaone.app.models.SleepMetric
import com.nityaone.app.models.TimelineCategory
import com.nityaone.app.models.TimelineItem
import com.nityaone.app.models.UserProfile
import com.nityaone.app.models.WaterMetric
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

// Global shared repository instance for Phase 1 (clean repository-ready architecture)
object ServiceLocator {
    val repository: NityaRepository = MockNityaRepository()
}

class TodayViewModel(
    application: android.app.Application
) : androidx.lifecycle.AndroidViewModel(application) {

    private val lifeViewModel = LifeViewModel(application)

    val timelineItems: StateFlow<List<TimelineItem>> = lifeViewModel.timelineItems
    val waterMetric: StateFlow<WaterMetric> = lifeViewModel.waterMetric
    val greeting: StateFlow<String> = lifeViewModel.greeting
    val insightAttentionCount: StateFlow<Int> = lifeViewModel.insightAttentionCount
    val showQuickActionSheet: StateFlow<ItemType?> = lifeViewModel.showQuickActionSheet

    fun toggleItem(id: String) {
        lifeViewModel.toggleTimelineItem(id)
    }

    fun openQuickAction(type: ItemType) {
        lifeViewModel.openQuickAction(type)
    }

    fun closeQuickAction() {
        lifeViewModel.closeQuickAction()
    }

    fun addQuickItem(title: String, category: TimelineCategory, type: ItemType, time: String) {
        lifeViewModel.addQuickItem(title, category, type, time)
    }

    fun quickLogWater(ml: Int) {
        lifeViewModel.quickLogWater(ml)
    }
}

class PlanViewModel(
    application: android.app.Application
) : androidx.lifecycle.AndroidViewModel(application) {

    private val lifeViewModel = LifeViewModel(application)

    val selectedFilter: StateFlow<PlanTimeFilter> = lifeViewModel.selectedFilter
    val selectedDateIndex: StateFlow<Int> = lifeViewModel.selectedDateIndex
    val showAddSheet: StateFlow<Boolean> = lifeViewModel.showAddSheet
    val planItems: StateFlow<List<PlanItem>> = lifeViewModel.planItems

    fun selectFilter(filter: PlanTimeFilter) {
        lifeViewModel.selectFilter(filter)
    }

    fun selectDate(index: Int) {
        lifeViewModel.selectDate(index)
    }

    fun togglePlanItem(id: String) {
        lifeViewModel.togglePlanItem(id)
    }

    fun openAddSheet() {
        lifeViewModel.openAddSheet()
    }

    fun closeAddSheet() {
        lifeViewModel.closeAddSheet()
    }

    fun createPlanItem(title: String, time: String, type: ItemType, category: String, priority: PlanPriority) {
        lifeViewModel.createPlanItem(title, time, type, category, priority)
    }
}

class ProgressViewModel(
    application: android.app.Application
) : androidx.lifecycle.AndroidViewModel(application) {

    private val lifeViewModel = LifeViewModel(application)
    private val repository: NityaRepository = ServiceLocator.repository

    val waterMetric: StateFlow<WaterMetric> = lifeViewModel.waterMetric

    val sleepMetric: StateFlow<SleepMetric> = repository.sleepMetric
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SleepMetric())

    val nutritionMetric: StateFlow<NutritionMetric> = repository.nutritionMetric
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NutritionMetric())

    val activityMetric: StateFlow<ActivityMetric> = repository.activityMetric
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ActivityMetric())

    // Connected to Room-backed habits with streaks
    val habits: StateFlow<List<HabitItem>> = lifeViewModel.habitsFlow.map { list ->
        list.map { habit ->
            HabitItem(
                id = habit.id,
                title = habit.title,
                isCompleted = habit.isCompletedToday,
                streakDays = habit.currentStreak,
                iconName = habit.iconIdentifier
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val weeklyProgress: StateFlow<List<DayActivity>> = repository.weeklyProgress
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun toggleHabit(id: String) {
        lifeViewModel.toggleHabit(id)
    }

    fun logWater(ml: Int) {
        lifeViewModel.quickLogWater(ml)
    }
}

