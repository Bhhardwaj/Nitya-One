package com.nityaone.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.nityaone.app.data.local.entity.CompletionRecordEntity
import com.nityaone.app.data.local.entity.HabitEntity
import com.nityaone.app.data.local.entity.ReminderEntity
import com.nityaone.app.data.local.entity.RoutineActivityEntity
import com.nityaone.app.data.local.entity.RoutineEntity
import com.nityaone.app.data.local.entity.ScheduledEventEntity
import com.nityaone.app.data.local.entity.TaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks WHERE ownerUid = :ownerUid AND dateEpochDay = :dateEpochDay ORDER BY CASE WHEN timeMinutes IS NULL THEN 1 ELSE 0 END, timeMinutes ASC, createdAt ASC")
    fun getTasksForDate(ownerUid: String, dateEpochDay: Long): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE ownerUid = :ownerUid AND dateEpochDay BETWEEN :startEpochDay AND :endEpochDay ORDER BY dateEpochDay ASC, CASE WHEN timeMinutes IS NULL THEN 1 ELSE 0 END, timeMinutes ASC")
    fun getTasksForDateRange(ownerUid: String, startEpochDay: Long, endEpochDay: Long): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE ownerUid = :ownerUid AND status = 'PENDING' ORDER BY dateEpochDay ASC, CASE WHEN timeMinutes IS NULL THEN 1 ELSE 0 END, timeMinutes ASC")
    fun getAllPendingTasks(ownerUid: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE id = :id AND ownerUid = :ownerUid LIMIT 1")
    suspend fun getTaskById(id: String, ownerUid: String): TaskEntity?

    @Query("SELECT * FROM tasks WHERE reminderEnabled = 1 AND status = 'PENDING'")
    suspend fun getAllActiveReminderTasks(): List<TaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity)

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Query("UPDATE tasks SET status = :status, completedAt = :completedAt, updatedAt = :updatedAt WHERE id = :id AND ownerUid = :ownerUid")
    suspend fun updateTaskStatus(id: String, ownerUid: String, status: String, completedAt: Long?, updatedAt: Long)

    @Query("DELETE FROM tasks WHERE id = :id AND ownerUid = :ownerUid")
    suspend fun deleteTask(id: String, ownerUid: String)
}

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders WHERE ownerUid = :ownerUid ORDER BY targetEpochMs ASC")
    fun getAllReminders(ownerUid: String): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders WHERE ownerUid = :ownerUid AND enabled = 1 ORDER BY targetEpochMs ASC")
    fun getActiveReminders(ownerUid: String): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders WHERE enabled = 1")
    suspend fun getAllSystemActiveReminders(): List<ReminderEntity>

    @Query("SELECT * FROM reminders WHERE id = :id AND ownerUid = :ownerUid LIMIT 1")
    suspend fun getReminderById(id: String, ownerUid: String): ReminderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: ReminderEntity)

    @Update
    suspend fun updateReminder(reminder: ReminderEntity)

    @Query("UPDATE reminders SET enabled = :enabled, updatedAt = :updatedAt WHERE id = :id AND ownerUid = :ownerUid")
    suspend fun setReminderEnabled(id: String, ownerUid: String, enabled: Boolean, updatedAt: Long)

    @Query("DELETE FROM reminders WHERE id = :id AND ownerUid = :ownerUid")
    suspend fun deleteReminder(id: String, ownerUid: String)
}

@Dao
interface ScheduledEventDao {
    @Query("SELECT * FROM scheduled_events WHERE ownerUid = :ownerUid AND dateEpochDay = :dateEpochDay ORDER BY startTimeMinutes ASC")
    fun getEventsForDate(ownerUid: String, dateEpochDay: Long): Flow<List<ScheduledEventEntity>>

    @Query("SELECT * FROM scheduled_events WHERE ownerUid = :ownerUid AND dateEpochDay BETWEEN :startEpochDay AND :endEpochDay ORDER BY dateEpochDay ASC, startTimeMinutes ASC")
    fun getEventsForDateRange(ownerUid: String, startEpochDay: Long, endEpochDay: Long): Flow<List<ScheduledEventEntity>>

    @Query("SELECT * FROM scheduled_events WHERE id = :id AND ownerUid = :ownerUid LIMIT 1")
    suspend fun getEventById(id: String, ownerUid: String): ScheduledEventEntity?

    @Query("SELECT * FROM scheduled_events WHERE status = 'PENDING'")
    suspend fun getAllPendingEvents(): List<ScheduledEventEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: ScheduledEventEntity)

    @Update
    suspend fun updateEvent(event: ScheduledEventEntity)

    @Query("DELETE FROM scheduled_events WHERE id = :id AND ownerUid = :ownerUid")
    suspend fun deleteEvent(id: String, ownerUid: String)
}

@Dao
interface RoutineDao {
    @Query("SELECT * FROM routines WHERE ownerUid = :ownerUid ORDER BY createdAt ASC")
    fun getRoutines(ownerUid: String): Flow<List<RoutineEntity>>

    @Query("SELECT * FROM routines WHERE ownerUid = :ownerUid AND enabled = 1")
    fun getEnabledRoutines(ownerUid: String): Flow<List<RoutineEntity>>

    @Query("SELECT * FROM routine_activities WHERE routineId = :routineId ORDER BY orderIndex ASC")
    fun getActivitiesForRoutine(routineId: String): Flow<List<RoutineActivityEntity>>

    @Query("SELECT * FROM routine_activities WHERE routineId IN (:routineIds) AND enabled = 1 ORDER BY orderIndex ASC")
    suspend fun getActivitiesForRoutines(routineIds: List<String>): List<RoutineActivityEntity>

    @Query("SELECT * FROM routines WHERE id = :id AND ownerUid = :ownerUid LIMIT 1")
    suspend fun getRoutineById(id: String, ownerUid: String): RoutineEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(routine: RoutineEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivities(activities: List<RoutineActivityEntity>)

    @Query("DELETE FROM routine_activities WHERE routineId = :routineId")
    suspend fun deleteActivitiesForRoutine(routineId: String)

    @Update
    suspend fun updateRoutine(routine: RoutineEntity)

    @Query("DELETE FROM routines WHERE id = :id AND ownerUid = :ownerUid")
    suspend fun deleteRoutine(id: String, ownerUid: String)
}

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits WHERE ownerUid = :ownerUid ORDER BY createdAt ASC")
    fun getHabits(ownerUid: String): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits WHERE id = :id AND ownerUid = :ownerUid LIMIT 1")
    suspend fun getHabitById(id: String, ownerUid: String): HabitEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: HabitEntity)

    @Update
    suspend fun updateHabit(habit: HabitEntity)

    @Query("DELETE FROM habits WHERE id = :id AND ownerUid = :ownerUid")
    suspend fun deleteHabit(id: String, ownerUid: String)
}

@Dao
interface CompletionRecordDao {
    @Query("SELECT * FROM completion_records WHERE ownerUid = :ownerUid AND dateEpochDay = :dateEpochDay")
    fun getCompletionsForDate(ownerUid: String, dateEpochDay: Long): Flow<List<CompletionRecordEntity>>

    @Query("SELECT * FROM completion_records WHERE ownerUid = :ownerUid AND itemType = :itemType AND itemId = :itemId ORDER BY dateEpochDay DESC")
    suspend fun getCompletionsForItem(ownerUid: String, itemType: String, itemId: String): List<CompletionRecordEntity>

    @Query("SELECT * FROM completion_records WHERE ownerUid = :ownerUid AND itemType = 'HABIT' AND dateEpochDay BETWEEN :startEpochDay AND :endEpochDay")
    fun getHabitCompletionsInRange(ownerUid: String, startEpochDay: Long, endEpochDay: Long): Flow<List<CompletionRecordEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM completion_records WHERE ownerUid = :ownerUid AND itemId = :itemId AND dateEpochDay = :dateEpochDay LIMIT 1)")
    suspend fun isCompletedOnDate(ownerUid: String, itemId: String, dateEpochDay: Long): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: CompletionRecordEntity)

    @Query("DELETE FROM completion_records WHERE ownerUid = :ownerUid AND itemId = :itemId AND dateEpochDay = :dateEpochDay")
    suspend fun deleteRecord(ownerUid: String, itemId: String, dateEpochDay: Long)

    @Query("DELETE FROM completion_records WHERE itemId = :itemId")
    suspend fun deleteAllRecordsForItem(itemId: String)
}
