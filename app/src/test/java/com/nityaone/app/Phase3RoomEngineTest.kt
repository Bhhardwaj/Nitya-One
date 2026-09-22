package com.nityaone.app

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.nityaone.app.data.local.database.NityaDatabase
import com.nityaone.app.data.local.entity.CompletionRecordEntity
import com.nityaone.app.data.local.entity.HabitEntity
import com.nityaone.app.data.local.entity.ReminderEntity
import com.nityaone.app.data.local.entity.RoutineActivityEntity
import com.nityaone.app.data.local.entity.RoutineEntity
import com.nityaone.app.data.local.entity.ScheduledEventEntity
import com.nityaone.app.data.local.entity.TaskEntity
import com.nityaone.app.data.repository.RoomLifeRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.IOException

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Phase3RoomEngineTest {

    private lateinit var db: NityaDatabase
    private val user1 = "user_alpha_123"
    private val user2 = "user_beta_456"

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, NityaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        db.close()
    }

    @Test
    fun testTaskCrudAndIsolation() = runBlocking {
        val taskDao = db.taskDao()
        val task1 = TaskEntity(
            id = "t1",
            ownerUid = user1,
            title = "Alpha task",
            notes = "Notes for alpha",
            dateEpochDay = 20000L,
            timeMinutes = 600,
            priority = "HIGH",
            status = "PENDING",
            category = "Work",
            reminderEnabled = true,
            reminderMinutesBefore = 10,
            createdAt = 1000L,
            updatedAt = 1000L,
            completedAt = null
        )
        val task2 = TaskEntity(
            id = "t2",
            ownerUid = user2,
            title = "Beta task",
            notes = "Notes for beta",
            dateEpochDay = 20000L,
            timeMinutes = 700,
            priority = "NORMAL",
            status = "PENDING",
            category = "Personal",
            reminderEnabled = false,
            reminderMinutesBefore = 0,
            createdAt = 1000L,
            updatedAt = 1000L,
            completedAt = null
        )

        taskDao.insertTask(task1)
        taskDao.insertTask(task2)

        // Verify User 1 only sees their task
        val user1Tasks = taskDao.getTasksForDate(user1, 20000L).first()
        assertEquals(1, user1Tasks.size)
        assertEquals("t1", user1Tasks[0].id)
        assertEquals("Alpha task", user1Tasks[0].title)

        // Verify User 2 only sees their task
        val user2Tasks = taskDao.getTasksForDate(user2, 20000L).first()
        assertEquals(1, user2Tasks.size)
        assertEquals("t2", user2Tasks[0].id)

        // Update status for User 1
        taskDao.updateTaskStatus("t1", user1, "COMPLETED", 2000L, 2000L)
        val updatedTask = taskDao.getTaskById("t1", user1)
        assertNotNull(updatedTask)
        assertEquals("COMPLETED", updatedTask?.status)

        // Delete task
        taskDao.deleteTask("t1", user1)
        val emptyList = taskDao.getTasksForDate(user1, 20000L).first()
        assertTrue(emptyList.isEmpty())
    }

    @Test
    fun testEventCrudAndRange() = runBlocking {
        val eventDao = db.scheduledEventDao()
        val event = ScheduledEventEntity(
            id = "e1",
            ownerUid = user1,
            title = "Quarterly Strategy Review",
            notes = "Boardroom A",
            dateEpochDay = 20001L,
            startTimeMinutes = 630,
            endTimeMinutes = 720,
            locationText = "Building 4, Room 201",
            reminderMinutesBefore = 15,
            status = "PENDING",
            createdAt = 1000L,
            updatedAt = 1000L
        )
        eventDao.insertEvent(event)

        val eventsForDate = eventDao.getEventsForDate(user1, 20001L).first()
        assertEquals(1, eventsForDate.size)
        assertEquals("Quarterly Strategy Review", eventsForDate[0].title)

        val rangeEvents = eventDao.getEventsForDateRange(user1, 20000L, 20005L).first()
        assertEquals(1, rangeEvents.size)

        // Confirm user2 does not see user1's event
        val user2Events = eventDao.getEventsForDate(user2, 20001L).first()
        assertTrue(user2Events.isEmpty())
    }

    @Test
    fun testReminderCrudAndToggle() = runBlocking {
        val reminderDao = db.reminderDao()
        val reminder = ReminderEntity(
            id = "r1",
            ownerUid = user1,
            title = "Meditation bell",
            notes = "10 minutes mindful breathing",
            targetEpochMs = 1700000000000L,
            repeatRule = "DAILY",
            repeatDaysMask = 127,
            enabled = true,
            reminderType = "ROUTINE",
            createdAt = 1000L,
            updatedAt = 1000L
        )
        reminderDao.insertReminder(reminder)

        val activeList = reminderDao.getActiveReminders(user1).first()
        assertEquals(1, activeList.size)

        reminderDao.setReminderEnabled("r1", user1, false, 2000L)
        val activeAfterDisable = reminderDao.getActiveReminders(user1).first()
        assertTrue(activeAfterDisable.isEmpty())
    }

    @Test
    fun testHabitStreaksCalculation() {
        val today = 20000L

        // Scenario 1: Completed today and yesterday
        val days1 = listOf(20000L, 19999L, 19998L)
        val streak1 = RoomLifeRepository.calculateHabitStreak(days1, today)
        assertEquals(3, streak1.first)
        assertEquals(3, streak1.second)

        // Scenario 2: Completed yesterday but not yet today
        val days2 = listOf(19999L, 19998L)
        val streak2 = RoomLifeRepository.calculateHabitStreak(days2, today)
        assertEquals(2, streak2.first)
        assertEquals(2, streak2.second)

        // Scenario 3: Broken streak (missed yesterday)
        val days3 = listOf(19997L, 19996L)
        val streak3 = RoomLifeRepository.calculateHabitStreak(days3, today)
        assertEquals(0, streak3.first)
        assertEquals(2, streak3.second)
    }

    @Test
    fun testRoutineActivities() = runBlocking {
        val routineDao = db.routineDao()
        val routine = RoutineEntity(
            id = "rt1",
            ownerUid = user1,
            name = "Morning Awakening",
            description = "Start day with focus",
            selectedDaysMask = 127,
            startTimeMinutes = 420,
            enabled = true,
            createdAt = 1000L,
            updatedAt = 1000L
        )
        routineDao.insertRoutine(routine)

        val activities = listOf(
            RoutineActivityEntity("a1", "rt1", "Hydrate with water", 0, 0, true),
            RoutineActivityEntity("a2", "rt1", "10m meditation", 1, 10, true)
        )
        routineDao.insertActivities(activities)

        val storedActivities = routineDao.getActivitiesForRoutine("rt1").first()
        assertEquals(2, storedActivities.size)
        assertEquals("Hydrate with water", storedActivities[0].title)
    }
}
