package com.nityaone.app.data.repository

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.nityaone.app.data.local.database.NityaDatabase
import com.nityaone.app.data.local.entity.CompletionRecordEntity
import com.nityaone.app.data.local.entity.HabitEntity
import com.nityaone.app.data.local.entity.ReminderEntity
import com.nityaone.app.data.local.entity.RoutineActivityEntity
import com.nityaone.app.data.local.entity.RoutineEntity
import com.nityaone.app.data.local.entity.ScheduledEventEntity
import com.nityaone.app.data.local.entity.TaskEntity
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
import com.nityaone.app.notifications.NotificationHelper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.UUID

class RoomLifeRepository(
    private val context: Context,
    private val database: NityaDatabase = NityaDatabase.getInstance(context)
) : LifeRepository {

    // Retrieve active authenticated UID (or "offline_local_user" if offline guest or uninitialized)
    private val activeUid: String
        get() = try {
            if (com.google.firebase.FirebaseApp.getApps(context).isNotEmpty()) {
                FirebaseAuth.getInstance().currentUser?.uid ?: "offline_local_user"
            } else {
                "offline_local_user"
            }
        } catch (_: Exception) {
            "offline_local_user"
        }

    // ----------------------------------------------------------------------------------------
    // TASKS
    // ----------------------------------------------------------------------------------------
    override fun getTasksForDate(dateEpochDay: Long): Flow<List<Task>> {
        val uid = activeUid
        return database.taskDao().getTasksForDate(uid, dateEpochDay).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getTasksForDateRange(startEpochDay: Long, endEpochDay: Long): Flow<List<Task>> {
        val uid = activeUid
        return database.taskDao().getTasksForDateRange(uid, startEpochDay, endEpochDay).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun saveTask(task: Task) {
        val uid = activeUid
        val entity = task.copy(ownerUid = uid).toEntity()
        database.taskDao().insertTask(entity)

        // Schedule notification if reminder is enabled and time is set
        if (task.reminderEnabled && task.timeMinutes != null) {
            val taskTimeMs = (task.dateEpochDay * 86400000L) + (task.timeMinutes * 60000L) - (task.reminderMinutesBefore * 60000L)
            if (taskTimeMs > System.currentTimeMillis()) {
                NotificationHelper.scheduleLocalNotification(
                    context = context,
                    notificationId = task.id.hashCode(),
                    triggerAtMs = taskTimeMs,
                    title = "Task Reminder: ${task.title}",
                    message = if (task.notes.isNotBlank()) task.notes else "Scheduled for today",
                    type = "TASK",
                    itemId = task.id
                )
            }
        } else {
            NotificationHelper.cancelScheduledNotification(context, task.id.hashCode())
        }
    }

    override suspend fun toggleTaskComplete(taskId: String) {
        val uid = activeUid
        val existing = database.taskDao().getTaskById(taskId, uid) ?: return
        val newStatus = if (existing.status == ItemStatus.COMPLETED.name) {
            ItemStatus.PENDING.name
        } else {
            ItemStatus.COMPLETED.name
        }
        val completedAt = if (newStatus == ItemStatus.COMPLETED.name) System.currentTimeMillis() else null
        database.taskDao().updateTaskStatus(
            id = taskId,
            ownerUid = uid,
            status = newStatus,
            completedAt = completedAt,
            updatedAt = System.currentTimeMillis()
        )
    }

    override suspend fun deleteTask(taskId: String) {
        val uid = activeUid
        NotificationHelper.cancelScheduledNotification(context, taskId.hashCode())
        database.taskDao().deleteTask(taskId, uid)
    }

    // ----------------------------------------------------------------------------------------
    // REMINDERS
    // ----------------------------------------------------------------------------------------
    override fun getActiveReminders(): Flow<List<GeneralReminder>> {
        val uid = activeUid
        return database.reminderDao().getActiveReminders(uid).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getAllReminders(): Flow<List<GeneralReminder>> {
        val uid = activeUid
        return database.reminderDao().getAllReminders(uid).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun saveReminder(reminder: GeneralReminder) {
        val uid = activeUid
        val entity = reminder.copy(ownerUid = uid).toEntity()
        database.reminderDao().insertReminder(entity)

        if (reminder.enabled && reminder.targetEpochMs > System.currentTimeMillis()) {
            NotificationHelper.scheduleLocalNotification(
                context = context,
                notificationId = reminder.id.hashCode(),
                triggerAtMs = reminder.targetEpochMs,
                title = reminder.title,
                message = if (reminder.notes.isNotBlank()) reminder.notes else "Reminder from Nitya One",
                type = reminder.reminderType.name,
                itemId = reminder.id
            )
        } else {
            NotificationHelper.cancelScheduledNotification(context, reminder.id.hashCode())
        }
    }

    override suspend fun setReminderEnabled(reminderId: String, enabled: Boolean) {
        val uid = activeUid
        val reminder = database.reminderDao().getReminderById(reminderId, uid) ?: return
        database.reminderDao().setReminderEnabled(reminderId, uid, enabled, System.currentTimeMillis())
        if (enabled && reminder.targetEpochMs > System.currentTimeMillis()) {
            NotificationHelper.scheduleLocalNotification(
                context = context,
                notificationId = reminder.id.hashCode(),
                triggerAtMs = reminder.targetEpochMs,
                title = reminder.title,
                message = if (reminder.notes.isNotBlank()) reminder.notes else "Reminder from Nitya One",
                type = reminder.reminderType,
                itemId = reminder.id
            )
        } else {
            NotificationHelper.cancelScheduledNotification(context, reminder.id.hashCode())
        }
    }

    override suspend fun deleteReminder(reminderId: String) {
        val uid = activeUid
        NotificationHelper.cancelScheduledNotification(context, reminderId.hashCode())
        database.reminderDao().deleteReminder(reminderId, uid)
    }

    // ----------------------------------------------------------------------------------------
    // EVENTS / MEETINGS
    // ----------------------------------------------------------------------------------------
    override fun getEventsForDate(dateEpochDay: Long): Flow<List<ScheduledEvent>> {
        val uid = activeUid
        return database.scheduledEventDao().getEventsForDate(uid, dateEpochDay).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getEventsForDateRange(startEpochDay: Long, endEpochDay: Long): Flow<List<ScheduledEvent>> {
        val uid = activeUid
        return database.scheduledEventDao().getEventsForDateRange(uid, startEpochDay, endEpochDay).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun saveEvent(event: ScheduledEvent) {
        val uid = activeUid
        val entity = event.copy(ownerUid = uid).toEntity()
        database.scheduledEventDao().insertEvent(entity)

        // Schedule meeting reminder if in future
        val eventTimeMs = (event.dateEpochDay * 86400000L) + (event.startTimeMinutes * 60000L) - (event.reminderMinutesBefore * 60000L)
        if (eventTimeMs > System.currentTimeMillis()) {
            val alertMsg = buildString {
                if (event.reminderMinutesBefore > 0) append("Starts in ${event.reminderMinutesBefore} minutes. ")
                if (event.locationText.isNotBlank()) append("Location: ${event.locationText}")
            }.ifBlank { "Scheduled meeting today" }

            NotificationHelper.scheduleLocalNotification(
                context = context,
                notificationId = event.id.hashCode(),
                triggerAtMs = eventTimeMs,
                title = "Meeting: ${event.title}",
                message = alertMsg,
                type = "MEETING",
                itemId = event.id
            )
        }
    }

    override suspend fun deleteEvent(eventId: String) {
        val uid = activeUid
        NotificationHelper.cancelScheduledNotification(context, eventId.hashCode())
        database.scheduledEventDao().deleteEvent(eventId, uid)
    }

    // ----------------------------------------------------------------------------------------
    // ROUTINES
    // ----------------------------------------------------------------------------------------
    override fun getRoutines(): Flow<List<Routine>> {
        val uid = activeUid
        return database.routineDao().getRoutines(uid).map { routineEntities ->
            routineEntities.map { routineEntity ->
                // Note: routine activities can be loaded synchronously or attached
                routineEntity.toDomain()
            }
        }
    }

    override suspend fun saveRoutine(routine: Routine, activities: List<RoutineActivity>) {
        val uid = activeUid
        database.routineDao().insertRoutine(routine.copy(ownerUid = uid).toEntity())
        database.routineDao().deleteActivitiesForRoutine(routine.id)
        if (activities.isNotEmpty()) {
            database.routineDao().insertActivities(activities.map { it.toEntity() })
        }
    }

    override suspend fun deleteRoutine(routineId: String) {
        val uid = activeUid
        database.routineDao().deleteActivitiesForRoutine(routineId)
        database.routineDao().deleteRoutine(routineId, uid)
    }

    override suspend fun toggleRoutineActivityCompleted(routineId: String, activityId: String, dateEpochDay: Long) {
        val uid = activeUid
        val isCompleted = database.completionRecordDao().isCompletedOnDate(uid, activityId, dateEpochDay)
        if (isCompleted) {
            database.completionRecordDao().deleteRecord(uid, activityId, dateEpochDay)
        } else {
            database.completionRecordDao().insertRecord(
                CompletionRecordEntity(
                    id = UUID.randomUUID().toString(),
                    ownerUid = uid,
                    itemType = "ROUTINE_ACTIVITY",
                    itemId = activityId,
                    dateEpochDay = dateEpochDay,
                    completedAt = System.currentTimeMillis()
                )
            )
        }
    }

    override suspend fun isActivityCompletedOnDate(activityId: String, dateEpochDay: Long): Boolean {
        val uid = activeUid
        return database.completionRecordDao().isCompletedOnDate(uid, activityId, dateEpochDay)
    }

    // ----------------------------------------------------------------------------------------
    // HABITS
    // ----------------------------------------------------------------------------------------
    override fun getHabitsWithStreaks(dateEpochDay: Long): Flow<List<Habit>> {
        val uid = activeUid
        val habitsFlow = database.habitDao().getHabits(uid)
        val completionsFlow = database.completionRecordDao().getCompletionsForDate(uid, dateEpochDay)

        return habitsFlow.combine(completionsFlow) { habits, todayCompletions ->
            val completedHabitIds = todayCompletions.filter { it.itemType == "HABIT" }.map { it.itemId }.toSet()

            habits.map { habitEntity ->
                // Calculate streak locally from completion records
                val records = database.completionRecordDao().getCompletionsForItem(uid, "HABIT", habitEntity.id)
                val isCompletedToday = completedHabitIds.contains(habitEntity.id)
                val streak = calculateHabitStreak(records.map { it.dateEpochDay }, dateEpochDay)

                habitEntity.toDomain(
                    isCompletedToday = isCompletedToday,
                    currentStreak = streak.first,
                    bestStreak = streak.second
                )
            }
        }
    }

    override suspend fun saveHabit(habit: Habit) {
        val uid = activeUid
        database.habitDao().insertHabit(habit.copy(ownerUid = uid).toEntity())
    }

    override suspend fun toggleHabitCompleted(habitId: String, dateEpochDay: Long) {
        val uid = activeUid
        val isCompleted = database.completionRecordDao().isCompletedOnDate(uid, habitId, dateEpochDay)
        if (isCompleted) {
            database.completionRecordDao().deleteRecord(uid, habitId, dateEpochDay)
        } else {
            database.completionRecordDao().insertRecord(
                CompletionRecordEntity(
                    id = UUID.randomUUID().toString(),
                    ownerUid = uid,
                    itemType = "HABIT",
                    itemId = habitId,
                    dateEpochDay = dateEpochDay,
                    completedAt = System.currentTimeMillis()
                )
            )
        }
    }

    override suspend fun deleteHabit(habitId: String) {
        val uid = activeUid
        database.completionRecordDao().deleteAllRecordsForItem(habitId)
        database.habitDao().deleteHabit(habitId, uid)
    }

    companion object {
        fun calculateHabitStreak(completedDaysDesc: List<Long>, referenceEpochDay: Long): Pair<Int, Int> {
            if (completedDaysDesc.isEmpty()) return Pair(0, 0)
            val daySet = completedDaysDesc.toSet()

            var currentStreak = 0
            var checkDay = if (daySet.contains(referenceEpochDay)) referenceEpochDay else referenceEpochDay - 1
            while (daySet.contains(checkDay)) {
                currentStreak++
                checkDay--
            }

            // Calculate historical best streak
            val sortedAsc = daySet.sorted()
            var bestStreak = 0
            var run = 0
            var prev = Long.MIN_VALUE

            for (day in sortedAsc) {
                if (prev == Long.MIN_VALUE || day == prev + 1) {
                    run++
                } else {
                    run = 1
                }
                if (run > bestStreak) bestStreak = run
                prev = day
            }

            return Pair(currentStreak, bestStreak)
        }
    }

    // ----------------------------------------------------------------------------------------
    // MAPPERS
    // ----------------------------------------------------------------------------------------
    private fun TaskEntity.toDomain() = Task(
        id = id,
        ownerUid = ownerUid,
        title = title,
        notes = notes,
        dateEpochDay = dateEpochDay,
        timeMinutes = timeMinutes,
        priority = ItemPriority.valueOf(priority),
        status = ItemStatus.valueOf(status),
        category = category,
        reminderEnabled = reminderEnabled,
        reminderMinutesBefore = reminderMinutesBefore,
        createdAt = createdAt,
        updatedAt = updatedAt,
        completedAt = completedAt
    )

    private fun Task.toEntity() = TaskEntity(
        id = id,
        ownerUid = ownerUid,
        title = title,
        notes = notes,
        dateEpochDay = dateEpochDay,
        timeMinutes = timeMinutes,
        priority = priority.name,
        status = status.name,
        category = category,
        reminderEnabled = reminderEnabled,
        reminderMinutesBefore = reminderMinutesBefore,
        createdAt = createdAt,
        updatedAt = updatedAt,
        completedAt = completedAt
    )

    private fun ReminderEntity.toDomain() = GeneralReminder(
        id = id,
        ownerUid = ownerUid,
        title = title,
        notes = notes,
        targetEpochMs = targetEpochMs,
        repeatRule = ScheduleType.valueOf(repeatRule),
        repeatDaysMask = repeatDaysMask,
        enabled = enabled,
        reminderType = ReminderType.valueOf(reminderType),
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    private fun GeneralReminder.toEntity() = ReminderEntity(
        id = id,
        ownerUid = ownerUid,
        title = title,
        notes = notes,
        targetEpochMs = targetEpochMs,
        repeatRule = repeatRule.name,
        repeatDaysMask = repeatDaysMask,
        enabled = enabled,
        reminderType = reminderType.name,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    private fun ScheduledEventEntity.toDomain() = ScheduledEvent(
        id = id,
        ownerUid = ownerUid,
        title = title,
        notes = notes,
        dateEpochDay = dateEpochDay,
        startTimeMinutes = startTimeMinutes,
        endTimeMinutes = endTimeMinutes,
        locationText = locationText,
        reminderMinutesBefore = reminderMinutesBefore,
        status = ItemStatus.valueOf(status),
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    private fun ScheduledEvent.toEntity() = ScheduledEventEntity(
        id = id,
        ownerUid = ownerUid,
        title = title,
        notes = notes,
        dateEpochDay = dateEpochDay,
        startTimeMinutes = startTimeMinutes,
        endTimeMinutes = endTimeMinutes,
        locationText = locationText,
        reminderMinutesBefore = reminderMinutesBefore,
        status = status.name,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    private fun RoutineEntity.toDomain() = Routine(
        id = id,
        ownerUid = ownerUid,
        name = name,
        description = description,
        selectedDaysMask = selectedDaysMask,
        startTimeMinutes = startTimeMinutes,
        enabled = enabled,
        activities = emptyList(),
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    private fun Routine.toEntity() = RoutineEntity(
        id = id,
        ownerUid = ownerUid,
        name = name,
        description = description,
        selectedDaysMask = selectedDaysMask,
        startTimeMinutes = startTimeMinutes,
        enabled = enabled,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    private fun RoutineActivity.toEntity() = RoutineActivityEntity(
        id = id,
        routineId = routineId,
        title = title,
        orderIndex = orderIndex,
        timeOffsetMinutes = timeOffsetMinutes,
        enabled = enabled
    )

    private fun HabitEntity.toDomain(
        isCompletedToday: Boolean = false,
        currentStreak: Int = 0,
        bestStreak: Int = 0
    ) = Habit(
        id = id,
        ownerUid = ownerUid,
        title = title,
        iconIdentifier = iconIdentifier,
        selectedDaysMask = selectedDaysMask,
        reminderTimeMinutes = reminderTimeMinutes,
        enabled = enabled,
        currentStreak = currentStreak,
        bestStreak = bestStreak,
        isCompletedToday = isCompletedToday,
        createdAt = createdAt
    )

    private fun Habit.toEntity() = HabitEntity(
        id = id,
        ownerUid = ownerUid,
        title = title,
        iconIdentifier = iconIdentifier,
        selectedDaysMask = selectedDaysMask,
        reminderTimeMinutes = reminderTimeMinutes,
        enabled = enabled,
        createdAt = createdAt
    )
}
