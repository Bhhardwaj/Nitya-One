package com.nityaone.app.domain.repository

import com.nityaone.app.domain.model.GeneralReminder
import com.nityaone.app.domain.model.Habit
import com.nityaone.app.domain.model.Routine
import com.nityaone.app.domain.model.RoutineActivity
import com.nityaone.app.domain.model.ScheduledEvent
import com.nityaone.app.domain.model.Task
import kotlinx.coroutines.flow.Flow

interface LifeRepository {
    // Tasks
    fun getTasksForDate(dateEpochDay: Long): Flow<List<Task>>
    fun getTasksForDateRange(startEpochDay: Long, endEpochDay: Long): Flow<List<Task>>
    suspend fun saveTask(task: Task)
    suspend fun toggleTaskComplete(taskId: String)
    suspend fun deleteTask(taskId: String)

    // Reminders
    fun getActiveReminders(): Flow<List<GeneralReminder>>
    fun getAllReminders(): Flow<List<GeneralReminder>>
    suspend fun saveReminder(reminder: GeneralReminder)
    suspend fun setReminderEnabled(reminderId: String, enabled: Boolean)
    suspend fun deleteReminder(reminderId: String)

    // Events / Meetings
    fun getEventsForDate(dateEpochDay: Long): Flow<List<ScheduledEvent>>
    fun getEventsForDateRange(startEpochDay: Long, endEpochDay: Long): Flow<List<ScheduledEvent>>
    suspend fun saveEvent(event: ScheduledEvent)
    suspend fun deleteEvent(eventId: String)

    // Routines
    fun getRoutines(): Flow<List<Routine>>
    suspend fun saveRoutine(routine: Routine, activities: List<RoutineActivity>)
    suspend fun deleteRoutine(routineId: String)
    suspend fun toggleRoutineActivityCompleted(routineId: String, activityId: String, dateEpochDay: Long)
    suspend fun isActivityCompletedOnDate(activityId: String, dateEpochDay: Long): Boolean

    // Habits
    fun getHabitsWithStreaks(dateEpochDay: Long): Flow<List<Habit>>
    suspend fun saveHabit(habit: Habit)
    suspend fun toggleHabitCompleted(habitId: String, dateEpochDay: Long)
    suspend fun deleteHabit(habitId: String)
}
