package com.nityaone.app

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.nityaone.app.ai.context.NityaContextBuilder
import com.nityaone.app.ai.executor.NityaActionExecutor
import com.nityaone.app.ai.orchestrator.NityaAiOrchestrator
import com.nityaone.app.ai.registry.NityaToolRegistry
import com.nityaone.app.ai.service.AiFunctionCall
import com.nityaone.app.ai.service.FakeNityaAiService
import com.nityaone.app.ai.validator.NityaActionValidator
import com.nityaone.app.data.local.database.NityaDatabase
import com.nityaone.app.data.local.entity.AiChatMessageEntity
import com.nityaone.app.data.repository.RoomLifeRepository
import com.nityaone.app.data.repository.RoomLifestyleRepository
import com.nityaone.app.data.repository.RoomWellnessRepository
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
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Phase6AiEngineTest {

    private lateinit var db: NityaDatabase
    private lateinit var lifeRepo: RoomLifeRepository
    private lateinit var wellnessRepo: RoomWellnessRepository
    private lateinit var lifestyleRepo: RoomLifestyleRepository
    private lateinit var executor: NityaActionExecutor
    private lateinit var fakeAiService: FakeNityaAiService
    private lateinit var orchestrator: NityaAiOrchestrator

    private val testUid = "ai_test_user_999"

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, NityaDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        lifeRepo = RoomLifeRepository(context, db)
        wellnessRepo = RoomWellnessRepository(context, db)
        lifestyleRepo = RoomLifestyleRepository(
            nutritionDao = db.nutritionDao(),
            fitnessDao = db.fitnessDao(),
            personalCareDao = db.personalCareDao()
        )

        executor = NityaActionExecutor(
            context = context,
            lifeRepository = lifeRepo,
            wellnessRepository = wellnessRepo,
            lifestyleRepository = lifestyleRepo,
            database = db
        )

        fakeAiService = FakeNityaAiService()
        orchestrator = NityaAiOrchestrator(
            context = context,
            aiService = fakeAiService,
            actionExecutor = executor,
            database = db,
            chatDao = db.aiChatDao()
        )
    }

    @After
    @Throws(IOException::class)
    fun tearDown() {
        db.close()
    }

    @Test
    fun testActionValidatorRejectsMalformedInput() {
        // Invalid time format
        val invalidTimeResult = NityaActionValidator.validateCreateMeeting(
            mapOf("title" to "Meeting", "date" to "2026-09-22", "startTime" to "25:99"),
            testUid
        )
        assertFalse(invalidTimeResult.isValid)
        assertTrue(invalidTimeResult.errorMessage!!.contains("startTime"))

        // Negative water amount
        val invalidWaterResult = NityaActionValidator.validateLogWater(
            mapOf("amountMl" to -100),
            testUid
        )
        assertFalse(invalidWaterResult.isValid)

        // Missing task title
        val invalidTaskResult = NityaActionValidator.validateCreateTask(
            mapOf("title" to ""),
            testUid
        )
        assertFalse(invalidTaskResult.isValid)
    }

    @Test
    fun testToolRegistrySelectsCompactToolSubset() {
        // Water query selects hydration tools
        val waterTools = NityaToolRegistry.selectToolsForPrompt("250 ml water log karo")
        assertEquals(1, waterTools.size)

        // Nutrition query selects nutrition tools
        val foodTools = NityaToolRegistry.selectToolsForPrompt("Breakfast mein 2 roti aur 3 eggs khaye")
        assertEquals(1, foodTools.size)

        // Ambiguous/general prompt selects balanced set, not overwhelming the token context
        val allTools = NityaToolRegistry.selectToolsForPrompt("Plan my day and check everything")
        assertTrue(allTools.size in 1..4)
    }

    @Test
    fun testContextBuilderDoesNotDumpRoomDatabase() {
        val messages = listOf(
            AiChatMessageEntity(id = "1", conversationId = "c1", ownerUid = testUid, role = "USER", content = "Hello", createdAt = 1000L),
            AiChatMessageEntity(id = "2", conversationId = "c1", ownerUid = testUid, role = "ASSISTANT", content = "Hi!", createdAt = 2000L)
        )
        val history = NityaContextBuilder.buildHistoryContents(messages)
        assertEquals(2, history.size)

        val sysInstruction = NityaContextBuilder.buildSystemInstruction(
            userName = "Vikram",
            preferredLanguage = "Hinglish",
            communicationStyle = "Short & Direct"
        )
        assertNotNull(sysInstruction)
    }

    @Test
    fun testMeetingCreationAndUndo() = runBlocking {
        val convId = orchestrator.getOrCreateActiveConversation(testUid)

        // Process user message asking to create CA meeting
        val tomorrow = LocalDate.now().plusDays(1).toString()
        fakeAiService.nextFunctionCall = AiFunctionCall(
            name = "create_meeting",
            args = mapOf(
                "title" to "CA Meeting",
                "date" to tomorrow,
                "startTime" to "11:00"
            )
        )

        val reply = orchestrator.processUserMessage(
            conversationId = convId,
            userText = "Kal 11 baje CA meeting add karo",
            ownerUid = testUid
        )

        assertNotNull(reply.actionCard)
        assertEquals("create_meeting", reply.actionCard?.actionName)
        assertTrue(reply.actionCard?.canUndo == true)

        // Verify meeting was added in Room
        val meetings = lifeRepo.getEventsForDate(LocalDate.now().plusDays(1).toEpochDay()).first()
        assertTrue(meetings.any { it.title == "CA Meeting" })

        // Execute UNDO without network
        val undoResult = orchestrator.undoMessageAction(reply.id, testUid)
        assertTrue(undoResult.isSuccess)

        // Verify meeting was removed from Room
        val meetingsAfterUndo = lifeRepo.getEventsForDate(LocalDate.now().plusDays(1).toEpochDay()).first()
        assertFalse(meetingsAfterUndo.any { it.title == "CA Meeting" })

        // Check message status in chat history is now UNDONE
        val updatedMsg = db.aiChatDao().getMessageById(reply.id)
        assertEquals("UNDONE", updatedMsg?.actionStatus)
    }

    @Test
    fun testWaterLoggingAndUndo() = runBlocking {
        val convId = orchestrator.getOrCreateActiveConversation(testUid)

        val reply = orchestrator.processUserMessage(
            conversationId = convId,
            userText = "250 ml water log karo",
            ownerUid = testUid
        )

        assertNotNull(reply.actionCard)
        assertEquals("log_water", reply.actionCard?.actionName)

        val todayWater = wellnessRepo.getHydrationStatus(testUid, LocalDate.now().toEpochDay()).first().consumedTodayMl
        assertEquals(250, todayWater)

        // Undo water log
        val undoResult = orchestrator.undoMessageAction(reply.id, testUid)
        assertTrue(undoResult.isSuccess)

        val waterAfterUndo = wellnessRepo.getHydrationStatus(testUid, LocalDate.now().toEpochDay()).first().consumedTodayMl
        assertEquals(0, waterAfterUndo)
    }

    @Test
    fun testMealLoggingViaCatalog() = runBlocking {
        val convId = orchestrator.getOrCreateActiveConversation(testUid)

        val reply = orchestrator.processUserMessage(
            conversationId = convId,
            userText = "Breakfast mein 2 roti aur 3 eggs khaye",
            ownerUid = testUid
        )

        assertNotNull(reply.actionCard)
        assertEquals("log_meal", reply.actionCard?.actionName)

        val meals = lifestyleRepo.getMealsForDate(testUid, LocalDate.now().toEpochDay()).first()
        assertTrue(meals.isNotEmpty())
        assertTrue(meals.any { it.manualName.contains("Roti", ignoreCase = true) })
        assertTrue(meals.any { it.manualName.contains("Egg", ignoreCase = true) })
    }

    @Test
    fun testWorkoutStartAction() = runBlocking {
        val convId = orchestrator.getOrCreateActiveConversation(testUid)

        val reply = orchestrator.processUserMessage(
            conversationId = convId,
            userText = "Push Day workout start karo",
            ownerUid = testUid
        )

        assertNotNull(reply.actionCard)
        assertEquals("start_workout", reply.actionCard?.actionName)

        val activeWorkout = lifestyleRepo.getActiveWorkoutSession(testUid).first()
        assertNotNull(activeWorkout)
        assertEquals("Push Day", activeWorkout?.name)
    }
}
