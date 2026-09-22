package com.nityaone.app.data.local

import android.content.Context
import com.nityaone.app.data.local.database.NityaDatabase
import com.nityaone.app.data.local.entity.HabitEntity
import com.nityaone.app.data.local.entity.RoutineActivityEntity
import com.nityaone.app.data.local.entity.RoutineEntity
import com.nityaone.app.data.local.entity.ScheduledEventEntity
import com.nityaone.app.data.local.entity.TaskEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate

/**
 * LocalDataSeeder
 *
 * NOTE: For Previews, Robolectric tests, and debug fixtures ONLY.
 * MUST NOT be called in normal production app launch or user creation flows.
 * Every newly authenticated real user must start with 0 tasks, 0 meetings, 0 routines, and 0 habits.
 */
object LocalDataSeeder {

    suspend fun seedDefaultsIfEmpty(context: Context, ownerUid: String) = withContext(Dispatchers.IO) {
        val db = NityaDatabase.getInstance(context)
        val todayEpochDay = LocalDate.now().toEpochDay()

        // 1. Seed Habits if empty
        val existingHabits = db.habitDao().getHabitById("seed_habit_1", ownerUid)
        if (existingHabits == null) {
            val habits = listOf(
                HabitEntity(
                    id = "seed_habit_1",
                    ownerUid = ownerUid,
                    title = "Morning hydration (500ml)",
                    iconIdentifier = "water_drop",
                    selectedDaysMask = 127,
                    reminderTimeMinutes = 7 * 60,
                    enabled = true,
                    createdAt = System.currentTimeMillis()
                ),
                HabitEntity(
                    id = "seed_habit_2",
                    ownerUid = ownerUid,
                    title = "Read 20 pages",
                    iconIdentifier = "menu_book",
                    selectedDaysMask = 127,
                    reminderTimeMinutes = 21 * 60,
                    enabled = true,
                    createdAt = System.currentTimeMillis()
                ),
                HabitEntity(
                    id = "seed_habit_3",
                    ownerUid = ownerUid,
                    title = "Daily 30 min movement",
                    iconIdentifier = "fitness_center",
                    selectedDaysMask = 127,
                    reminderTimeMinutes = 17 * 60,
                    enabled = true,
                    createdAt = System.currentTimeMillis()
                ),
                HabitEntity(
                    id = "seed_habit_4",
                    ownerUid = ownerUid,
                    title = "Evening wind down (No screens)",
                    iconIdentifier = "bedtime",
                    selectedDaysMask = 127,
                    reminderTimeMinutes = 22 * 60,
                    enabled = true,
                    createdAt = System.currentTimeMillis()
                )
            )
            habits.forEach { db.habitDao().insertHabit(it) }
        }

        // 2. Seed Sample Routines if empty
        val existingRoutine = db.routineDao().getRoutineById("seed_routine_morning", ownerUid)
        if (existingRoutine == null) {
            val morningRoutine = RoutineEntity(
                id = "seed_routine_morning",
                ownerUid = ownerUid,
                name = "Morning Awakening Ritual",
                description = "Energizing start with hydration and mindfulness",
                selectedDaysMask = 127,
                startTimeMinutes = 7 * 60,
                enabled = true,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            db.routineDao().insertRoutine(morningRoutine)
            val morningActs = listOf(
                RoutineActivityEntity("act_m1", "seed_routine_morning", "500ml fresh lemon water", 0, 0, true),
                RoutineActivityEntity("act_m2", "seed_routine_morning", "10-minute mindfulness breathing", 1, 10, true),
                RoutineActivityEntity("act_m3", "seed_routine_morning", "Dynamic joint mobility warmup", 2, 20, true)
            )
            db.routineDao().insertActivities(morningActs)

            val eveningRoutine = RoutineEntity(
                id = "seed_routine_evening",
                ownerUid = ownerUid,
                name = "Deep Rest & Wind-Down",
                description = "Prepare mind and nervous system for restful sleep",
                selectedDaysMask = 127,
                startTimeMinutes = 21 * 60 + 30,
                enabled = true,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            db.routineDao().insertRoutine(eveningRoutine)
            val eveningActs = listOf(
                RoutineActivityEntity("act_e1", "seed_routine_evening", "Screen curfew & blue light filter", 0, 0, true),
                RoutineActivityEntity("act_e2", "seed_routine_evening", "Chamomile tea & daily reflection", 1, 15, true),
                RoutineActivityEntity("act_e3", "seed_routine_evening", "Bedroom darkness & cooling prep", 2, 30, true)
            )
            db.routineDao().insertActivities(eveningActs)
        }

        // 3. Seed Today's Tasks & Meetings if empty
        val existingTask = db.taskDao().getTaskById("seed_task_1", ownerUid)
        if (existingTask == null) {
            val tasks = listOf(
                TaskEntity(
                    id = "seed_task_1",
                    ownerUid = ownerUid,
                    title = "Review product roadmap & sprint deliverables",
                    notes = "Align team goals with quarterly objectives",
                    dateEpochDay = todayEpochDay,
                    timeMinutes = 9 * 60 + 30,
                    priority = "HIGH",
                    status = "PENDING",
                    category = "Work",
                    reminderEnabled = true,
                    reminderMinutesBefore = 10,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis(),
                    completedAt = null
                ),
                TaskEntity(
                    id = "seed_task_2",
                    ownerUid = ownerUid,
                    title = "Refine architecture specs & API schemas",
                    notes = "Document room entities and DAOs",
                    dateEpochDay = todayEpochDay,
                    timeMinutes = 14 * 60,
                    priority = "NORMAL",
                    status = "PENDING",
                    category = "Work",
                    reminderEnabled = false,
                    reminderMinutesBefore = 0,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis(),
                    completedAt = null
                ),
                TaskEntity(
                    id = "seed_task_3",
                    ownerUid = ownerUid,
                    title = "Evening 45 min strength workout",
                    notes = "Upper body push focus and core",
                    dateEpochDay = todayEpochDay,
                    timeMinutes = 18 * 60,
                    priority = "NORMAL",
                    status = "PENDING",
                    category = "Health",
                    reminderEnabled = true,
                    reminderMinutesBefore = 15,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis(),
                    completedAt = null
                )
            )
            tasks.forEach { db.taskDao().insertTask(it) }

            val meeting = ScheduledEventEntity(
                id = "seed_event_1",
                ownerUid = ownerUid,
                title = "Leadership Sync & Weekly Planning",
                notes = "Google Meet: meet.google.com/abc-def-ghi",
                dateEpochDay = todayEpochDay,
                startTimeMinutes = 11 * 60 + 30,
                endTimeMinutes = 12 * 60 + 15,
                locationText = "Conference Room A / Virtual",
                reminderMinutesBefore = 10,
                status = "PENDING",
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            db.scheduledEventDao().insertEvent(meeting)
        }
    }
}
