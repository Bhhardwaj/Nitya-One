package com.nityaone.app

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.nityaone.app.data.local.database.NityaDatabase
import com.nityaone.app.data.repository.RoomWellnessRepository
import com.nityaone.app.domain.model.SleepQuality
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.IOException

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Phase4WellnessEngineTest {

    private lateinit var db: NityaDatabase
    private lateinit var repository: RoomWellnessRepository

    private val userAlpha = "user_alpha_777"
    private val userBeta = "user_beta_888"
    private val testEpochDay = 20500L

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, NityaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = RoomWellnessRepository(
            hydrationDao = db.hydrationDao(),
            sleepDao = db.sleepDao(),
            weightDao = db.weightDao(),
            wellnessCheckInDao = db.wellnessCheckInDao()
        )
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        db.close()
    }

    @Test
    fun testHydrationTrackingAndIsolation() = runBlocking {
        // User Alpha logs 250ml and 500ml on testEpochDay
        repository.logWater(userAlpha, 250, testEpochDay)
        repository.logWater(userAlpha, 500, testEpochDay)

        // User Beta logs 300ml on testEpochDay
        repository.logWater(userBeta, 300, testEpochDay)

        val alphaStatus = repository.getHydrationStatus(userAlpha, testEpochDay).first()
        val betaStatus = repository.getHydrationStatus(userBeta, testEpochDay).first()

        assertEquals(750, alphaStatus.consumedTodayMl)
        assertEquals(300, betaStatus.consumedTodayMl)

        // Check logs list for Alpha
        val alphaLogs = repository.getTodayWaterLogs(userAlpha, testEpochDay).first()
        assertEquals(2, alphaLogs.size)

        // Delete first log
        repository.deleteWaterLog(alphaLogs[0].id, userAlpha)
        val alphaLogsAfter = repository.getTodayWaterLogs(userAlpha, testEpochDay).first()
        assertEquals(1, alphaLogsAfter.size)

        // Check goal setting update
        repository.updateHydrationGoal(userAlpha, 3000)
        val alphaStatusUpdated = repository.getHydrationStatus(userAlpha, testEpochDay).first()
        assertEquals(3000, alphaStatusUpdated.dailyGoalMl)
    }

    @Test
    fun testSleepTrackingAndWeeklyAverage() = runBlocking {
        // Configure Alpha target sleep to 8 hours (480 mins)
        repository.updateSleepGoal(userAlpha, 480)

        // Record a sleep session for Alpha: 7.5 hours (450 minutes) ending on testEpochDay
        val wakeMs = (testEpochDay * 86400000L) + (7 * 3600 * 1000L)
        val startMs = wakeMs - (450 * 60 * 1000L)
        repository.addManualSleepSession(
            ownerUid = userAlpha,
            sleepStartEpochMs = startMs,
            wakeEpochMs = wakeMs,
            quality = SleepQuality.GOOD,
            notes = "Felt rested"
        )

        val sleepStatus = repository.getSleepStatus(userAlpha, testEpochDay).first()
        assertEquals(480, sleepStatus.targetDurationMinutes)
        assertNotNull(sleepStatus.latestSession)
        assertEquals(450, sleepStatus.latestSession?.durationMinutes)
        assertEquals(SleepQuality.GOOD, sleepStatus.latestSession?.quality)
        assertEquals("Felt rested", sleepStatus.latestSession?.notes)

        // Verify weekly history
        val weeklySessions = repository.get7DaySleepHistory(userAlpha, testEpochDay).first()
        assertEquals(1, weeklySessions.size)
    }

    @Test
    fun testLiveSleepTrackingStartAndEnd() = runBlocking {
        val testStartMs = System.currentTimeMillis() - (8 * 3600 * 1000L) // 8 hours ago
        repository.startSleepTracking(userAlpha, testStartMs)

        var status = repository.getSleepStatus(userAlpha, testEpochDay).first()
        assertTrue(status.isTrackingActive)
        assertEquals(testStartMs, status.activeTrackingStartMs)

        // Stop tracking and save
        val wakeMs = System.currentTimeMillis()
        repository.finishSleepTracking(
            ownerUid = userAlpha,
            wakeMs = wakeMs,
            quality = SleepQuality.GREAT,
            notes = "Completed through live tracker"
        )

        status = repository.getSleepStatus(userAlpha, testEpochDay).first()
        assertFalse(status.isTrackingActive)
        assertNull(status.activeTrackingStartMs)
        assertNotNull(status.latestSession)
        assertEquals(SleepQuality.GREAT, status.latestSession?.quality)
    }

    @Test
    fun testWeightAndBmiEngine() = runBlocking {
        // Set height to 175 cm (1.75 m)
        repository.saveHeight(userAlpha, 175f)

        // Log weight 70 kg
        // BMI = 70 / (1.75 * 1.75) = 70 / 3.0625 = 22.86 -> 22.9
        repository.logWeight(userAlpha, 70f, testEpochDay)

        val weightStatus = repository.getWeightStatus(userAlpha).first()
        assertEquals(70f, weightStatus.latestWeightKg)
        assertEquals(175f, weightStatus.heightCm)
        assertNotNull(weightStatus.bmi)
        assertEquals(22.9f, weightStatus.bmi!!, 0.1f)

        // User logs updated weight
        repository.logWeight(userAlpha, 72f, testEpochDay + 1)
        val weightStatus2 = repository.getWeightStatus(userAlpha).first()
        assertEquals(72f, weightStatus2.latestWeightKg)
        assertEquals(70f, weightStatus2.previousWeightKg)
        assertEquals(2.0f, weightStatus2.changeFromPreviousKg)
    }

    @Test
    fun testDailyWellnessCheckIn() = runBlocking {
        repository.saveCheckIn(
            ownerUid = userAlpha,
            dateEpochDay = testEpochDay,
            moodScore = 5,
            energyScore = 4,
            stressScore = 2,
            notes = "Productive and balanced day."
        )

        val checkIn = repository.getTodayCheckIn(userAlpha, testEpochDay).first()
        assertNotNull(checkIn)
        assertEquals(5, checkIn?.moodScore)
        assertEquals(4, checkIn?.energyScore)
        assertEquals(2, checkIn?.stressScore)
        assertEquals("Productive and balanced day.", checkIn?.notes)

        // Beta check in should be null for this day
        val betaCheckIn = repository.getTodayCheckIn(userBeta, testEpochDay).first()
        assertNull(betaCheckIn)
    }
}
