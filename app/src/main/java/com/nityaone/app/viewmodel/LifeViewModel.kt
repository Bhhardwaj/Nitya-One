package com.nityaone.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.nityaone.app.data.local.LocalDataSeeder
import com.nityaone.app.data.repository.RoomLifeRepository
import com.nityaone.app.domain.model.GeneralReminder
import com.nityaone.app.domain.model.Habit
import com.nityaone.app.domain.model.ItemPriority
import com.nityaone.app.domain.model.ItemStatus
import com.nityaone.app.domain.model.ReminderType
import com.nityaone.app.domain.model.Routine
import com.nityaone.app.domain.model.RoutineActivity
import com.nityaone.app.domain.model.ScheduleType
import com.nityaone.app.domain.model.ScheduledEvent
import com.nityaone.app.domain.model.Task
import com.nityaone.app.domain.repository.LifeRepository
import com.nityaone.app.models.ItemType
import com.nityaone.app.models.PlanItem
import com.nityaone.app.models.PlanPriority
import com.nityaone.app.models.PlanTimeFilter
import com.nityaone.app.models.TimelineCategory
import com.nityaone.app.models.TimelineItem
import com.nityaone.app.models.WaterMetric
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.Calendar
import java.util.UUID

class LifeViewModel @JvmOverloads constructor(
    application: Application,
    private val repository: LifeRepository = RoomLifeRepository(application)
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

    private val todayEpochDay = LocalDate.now().toEpochDay()

    // Current selected date index in Plan screen (0 = today, 1 = tomorrow, ..., 6)
    private val _selectedDateIndex = MutableStateFlow(0)
    val selectedDateIndex: StateFlow<Int> = _selectedDateIndex.asStateFlow()

    private val _selectedFilter = MutableStateFlow(PlanTimeFilter.TODAY)
    val selectedFilter: StateFlow<PlanTimeFilter> = _selectedFilter.asStateFlow()

    private val _showAddSheet = MutableStateFlow(false)
    val showAddSheet: StateFlow<Boolean> = _showAddSheet.asStateFlow()

    private val _showQuickActionSheet = MutableStateFlow<ItemType?>(null)
    val showQuickActionSheet: StateFlow<ItemType?> = _showQuickActionSheet.asStateFlow()

    // Local Water Metric state (Kept for Phase 4 placeholder)
    private val _waterMetric = MutableStateFlow(WaterMetric(currentLiters = 0.0f, targetLiters = 2.5f))
    val waterMetric: StateFlow<WaterMetric> = _waterMetric.asStateFlow()

    val greeting: StateFlow<String> = MutableStateFlow(computeGreeting()).asStateFlow()

    // Raw Room flows for Today
    private val todayTasksFlow = repository.getTasksForDate(todayEpochDay)
    private val todayEventsFlow = repository.getEventsForDate(todayEpochDay)
    private val routinesFlow = repository.getRoutines()
    val habitsFlow: StateFlow<List<Habit>> = repository.getHabitsWithStreaks(todayEpochDay)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ----------------------------------------------------------------------------------------
    // MAPPED TIMELINE ITEMS FOR TODAY SCREEN
    // ----------------------------------------------------------------------------------------
    val timelineItems: StateFlow<List<TimelineItem>> = combine(
        todayTasksFlow,
        todayEventsFlow,
        routinesFlow,
        habitsFlow
    ) { tasks, events, routines, habits ->
        val list = mutableListOf<TimelineItem>()

        // 1. Map Meetings / Events
        events.forEach { event ->
            val timeStr = formatMinutesToTime(event.startTimeMinutes)
            val category = determineCategoryFromMinutes(event.startTimeMinutes)
            list.add(
                TimelineItem(
                    id = event.id,
                    title = event.title,
                    timeOrDetail = timeStr,
                    category = category,
                    type = ItemType.MEETING,
                    isCompleted = event.status == ItemStatus.COMPLETED,
                    subtitle = event.locationText.ifBlank { "Scheduled meeting" }
                )
            )
        }

        // 3. Map Tasks
        tasks.forEach { task ->
            val timeStr = if (task.timeMinutes != null) formatMinutesToTime(task.timeMinutes) else "Anytime"
            val category = if (task.timeMinutes != null) {
                determineCategoryFromMinutes(task.timeMinutes)
            } else {
                when (task.category.lowercase()) {
                    "morning" -> TimelineCategory.MORNING
                    "work" -> TimelineCategory.WORK
                    "health" -> TimelineCategory.HEALTH
                    "evening" -> TimelineCategory.EVENING
                    "night" -> TimelineCategory.NIGHT
                    else -> TimelineCategory.WORK
                }
            }
            list.add(
                TimelineItem(
                    id = task.id,
                    title = task.title,
                    timeOrDetail = timeStr,
                    category = category,
                    type = ItemType.TASK,
                    isCompleted = task.status == ItemStatus.COMPLETED,
                    subtitle = task.notes.ifBlank { null }
                )
            )
        }

        // 4. Map Routines
        routines.filter { it.enabled }.forEach { routine ->
            val timeStr = if (routine.startTimeMinutes != null) formatMinutesToTime(routine.startTimeMinutes) else "Daily Routine"
            val category = if (routine.startTimeMinutes != null) {
                determineCategoryFromMinutes(routine.startTimeMinutes)
            } else {
                if (routine.name.contains("Morning", ignoreCase = true)) TimelineCategory.MORNING
                else if (routine.name.contains("Evening", ignoreCase = true)) TimelineCategory.EVENING
                else TimelineCategory.MORNING
            }
            list.add(
                TimelineItem(
                    id = routine.id,
                    title = routine.name,
                    timeOrDetail = timeStr,
                    category = category,
                    type = ItemType.ROUTINE,
                    isCompleted = false,
                    subtitle = routine.description.ifBlank { null }
                )
            )
        }

        // 5. Map Habits into Morning / Health
        habits.filter { it.enabled }.forEach { habit ->
            list.add(
                TimelineItem(
                    id = habit.id,
                    title = habit.title,
                    timeOrDetail = "${habit.currentStreak} day streak 🔥",
                    category = TimelineCategory.HEALTH,
                    type = ItemType.ROUTINE,
                    isCompleted = habit.isCompletedToday,
                    subtitle = "Streak: ${habit.currentStreak} days"
                )
            )
        }

        list
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Dynamic attention count: Pending tasks + pending events today
    val insightAttentionCount: StateFlow<Int> = combine(todayTasksFlow, todayEventsFlow) { tasks, events ->
        val pendingTasks = tasks.count { it.status == ItemStatus.PENDING }
        val pendingEvents = events.count { it.status == ItemStatus.PENDING }
        pendingTasks + pendingEvents
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // ----------------------------------------------------------------------------------------
    // PLAN SCREEN ITEMS (Based on selectedDateIndex or selectedFilter)
    // ----------------------------------------------------------------------------------------
    private val selectedTargetEpochDay: Long
        get() = todayEpochDay + _selectedDateIndex.value

    val planItems: StateFlow<List<PlanItem>> = combine(
        _selectedDateIndex,
        _selectedFilter,
        repository.getTasksForDateRange(todayEpochDay, todayEpochDay + 7),
        repository.getEventsForDateRange(todayEpochDay, todayEpochDay + 7)
    ) { dateIndex, filter, tasks, events ->
        val targetDay = when (filter) {
            PlanTimeFilter.TODAY -> todayEpochDay
            PlanTimeFilter.TOMORROW -> todayEpochDay + 1
            PlanTimeFilter.THIS_WEEK -> todayEpochDay + dateIndex
        }

        val filteredTasks = tasks.filter { it.dateEpochDay == targetDay }
        val filteredEvents = events.filter { it.dateEpochDay == targetDay }

        val list = mutableListOf<PlanItem>()

        filteredEvents.forEach { event ->
            list.add(
                PlanItem(
                    id = event.id,
                    title = event.title,
                    time = formatMinutesToTime(event.startTimeMinutes),
                    type = ItemType.MEETING,
                    isCompleted = event.status == ItemStatus.COMPLETED,
                    categoryLabel = "Meeting",
                    locationOrNotes = event.locationText.ifBlank { event.notes.ifBlank { null } },
                    priority = PlanPriority.HIGH
                )
            )
        }

        filteredTasks.forEach { task ->
            list.add(
                PlanItem(
                    id = task.id,
                    title = task.title,
                    time = if (task.timeMinutes != null) formatMinutesToTime(task.timeMinutes) else "Anytime",
                    type = ItemType.TASK,
                    isCompleted = task.status == ItemStatus.COMPLETED,
                    categoryLabel = task.category,
                    locationOrNotes = task.notes.ifBlank { null },
                    priority = when (task.priority) {
                        ItemPriority.HIGH -> PlanPriority.HIGH
                        ItemPriority.LOW -> PlanPriority.LOW
                        else -> PlanPriority.MEDIUM
                    }
                )
            )
        }

        list
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ----------------------------------------------------------------------------------------
    // USER ACTIONS
    // ----------------------------------------------------------------------------------------
    fun toggleTimelineItem(id: String) {
        viewModelScope.launch {
            if (id == "health_water") {
                quickLogWater(250)
                return@launch
            }

            // Check if it's a habit
            val currentHabits = habitsFlow.value
            val habit = currentHabits.firstOrNull { it.id == id }
            if (habit != null) {
                repository.toggleHabitCompleted(id, todayEpochDay)
                return@launch
            }

            // Check if it's a task
            repository.toggleTaskComplete(id)
        }
    }

    fun togglePlanItem(id: String) {
        viewModelScope.launch {
            repository.toggleTaskComplete(id)
        }
    }

    fun toggleHabit(habitId: String) {
        viewModelScope.launch {
            repository.toggleHabitCompleted(habitId, todayEpochDay)
        }
    }

    fun selectFilter(filter: PlanTimeFilter) {
        _selectedFilter.value = filter
        when (filter) {
            PlanTimeFilter.TODAY -> _selectedDateIndex.value = 0
            PlanTimeFilter.TOMORROW -> _selectedDateIndex.value = 1
            PlanTimeFilter.THIS_WEEK -> {}
        }
    }

    fun selectDate(index: Int) {
        _selectedDateIndex.value = index
        _selectedFilter.value = PlanTimeFilter.THIS_WEEK
    }

    fun openAddSheet() {
        _showAddSheet.value = true
    }

    fun closeAddSheet() {
        _showAddSheet.value = false
    }

    fun openQuickAction(type: ItemType) {
        _showQuickActionSheet.value = type
    }

    fun closeQuickAction() {
        _showQuickActionSheet.value = null
    }

    fun quickLogWater(ml: Int) {
        val litersToAdd = ml / 1000f
        val updated = (_waterMetric.value.currentLiters + litersToAdd).coerceAtMost(5.0f)
        _waterMetric.value = _waterMetric.value.copy(
            currentLiters = (Math.round(updated * 10f) / 10f)
        )
        closeQuickAction()
    }

    fun addQuickItem(title: String, category: TimelineCategory, type: ItemType, time: String) {
        viewModelScope.launch {
            val minutes = parseTimeStringToMinutes(time)
            when (type) {
                ItemType.TASK -> {
                    val task = Task(
                        id = UUID.randomUUID().toString(),
                        ownerUid = currentUid,
                        title = title,
                        dateEpochDay = todayEpochDay,
                        timeMinutes = minutes,
                        priority = ItemPriority.NORMAL,
                        category = category.title,
                        reminderEnabled = minutes != null,
                        reminderMinutesBefore = 10
                    )
                    repository.saveTask(task)
                }
                ItemType.REMINDER -> {
                    val targetEpochMs = System.currentTimeMillis() + (60 * 60 * 1000L) // 1 hour from now
                    val reminder = GeneralReminder(
                        id = UUID.randomUUID().toString(),
                        ownerUid = currentUid,
                        title = title,
                        notes = "Scheduled via quick add",
                        targetEpochMs = targetEpochMs,
                        repeatRule = ScheduleType.ONE_TIME,
                        reminderType = ReminderType.GENERAL
                    )
                    repository.saveReminder(reminder)
                }
                ItemType.ROUTINE -> {
                    val routine = Routine(
                        id = UUID.randomUUID().toString(),
                        ownerUid = currentUid,
                        name = title,
                        startTimeMinutes = minutes ?: (8 * 60),
                        enabled = true
                    )
                    repository.saveRoutine(routine, emptyList())
                }
                ItemType.MEETING -> {
                    val event = ScheduledEvent(
                        id = UUID.randomUUID().toString(),
                        ownerUid = currentUid,
                        title = title,
                        dateEpochDay = todayEpochDay,
                        startTimeMinutes = minutes ?: (11 * 60),
                        reminderMinutesBefore = 10
                    )
                    repository.saveEvent(event)
                }
                ItemType.METRIC -> {
                    quickLogWater(250)
                }
            }
            closeQuickAction()
        }
    }

    fun createPlanItem(title: String, time: String, type: ItemType, category: String, priority: PlanPriority) {
        viewModelScope.launch {
            val targetDay = todayEpochDay + _selectedDateIndex.value
            val minutes = parseTimeStringToMinutes(time)

            if (type == ItemType.MEETING) {
                val event = ScheduledEvent(
                    id = UUID.randomUUID().toString(),
                    ownerUid = currentUid,
                    title = title,
                    dateEpochDay = targetDay,
                    startTimeMinutes = minutes ?: (10 * 60),
                    reminderMinutesBefore = 10
                )
                repository.saveEvent(event)
            } else {
                val task = Task(
                    id = UUID.randomUUID().toString(),
                    ownerUid = currentUid,
                    title = title,
                    dateEpochDay = targetDay,
                    timeMinutes = minutes,
                    priority = when (priority) {
                        PlanPriority.HIGH -> ItemPriority.HIGH
                        PlanPriority.LOW -> ItemPriority.LOW
                        else -> ItemPriority.NORMAL
                    },
                    category = category,
                    reminderEnabled = minutes != null,
                    reminderMinutesBefore = 10
                )
                repository.saveTask(task)
            }
            closeAddSheet()
        }
    }

    private fun computeGreeting(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when {
            hour in 5..11 -> "Good morning"
            hour in 12..16 -> "Good afternoon"
            hour in 17..21 -> "Good evening"
            else -> "Good night"
        }
    }

    private fun determineCategoryFromMinutes(minutes: Int): TimelineCategory {
        val hour = minutes / 60
        return when {
            hour < 11 -> TimelineCategory.MORNING
            hour in 11..16 -> TimelineCategory.WORK
            hour in 17..20 -> TimelineCategory.EVENING
            else -> TimelineCategory.NIGHT
        }
    }

    private fun formatMinutesToTime(minutes: Int): String {
        val h = minutes / 60
        val m = minutes % 60
        val amPm = if (h < 12) "AM" else "PM"
        val displayHour = when {
            h == 0 -> 12
            h > 12 -> h - 12
            else -> h
        }
        return String.format("%d:%02d %s", displayHour, m, amPm)
    }

    private fun parseTimeStringToMinutes(timeStr: String): Int? {
        try {
            val clean = timeStr.trim().uppercase()
            val isPm = clean.contains("PM")
            val isAm = clean.contains("AM")
            val numbers = clean.replace("AM", "").replace("PM", "").trim()
            val parts = numbers.split(":")
            if (parts.isNotEmpty()) {
                var hour = parts[0].trim().toIntOrNull() ?: return null
                val min = if (parts.size > 1) parts[1].trim().toIntOrNull() ?: 0 else 0
                if (isPm && hour < 12) hour += 12
                if (isAm && hour == 12) hour = 0
                return (hour * 60) + min
            }
        } catch (_: Exception) {}
        return null
    }
}
