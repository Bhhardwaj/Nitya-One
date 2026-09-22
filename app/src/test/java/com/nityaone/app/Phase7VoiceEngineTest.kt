package com.nityaone.app

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.nityaone.app.ai.executor.NityaActionExecutor
import com.nityaone.app.ai.model.PendingConfirmation
import com.nityaone.app.ai.orchestrator.NityaAiOrchestrator
import com.nityaone.app.ai.service.FakeNityaAiService
import com.nityaone.app.data.local.database.NityaDatabase
import com.nityaone.app.data.repository.RoomLifeRepository
import com.nityaone.app.data.repository.RoomLifestyleRepository
import com.nityaone.app.data.repository.RoomWellnessRepository
import com.nityaone.app.voice.NityaVoiceInfo
import com.nityaone.app.voice.RecognitionLanguage
import com.nityaone.app.voice.SpeechRate
import com.nityaone.app.voice.SpokenReminderHelper
import com.nityaone.app.voice.VoiceConversationController
import com.nityaone.app.voice.VoicePreferences
import com.nityaone.app.voice.VoiceState
import com.nityaone.app.voice.stt.FakeNityaSpeechRecognizer
import com.nityaone.app.voice.tts.AndroidTextToSpeech
import com.nityaone.app.voice.tts.NityaTextToSpeech
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalTime

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Phase7VoiceEngineTest {

    private lateinit var context: Context
    private lateinit var db: NityaDatabase
    private lateinit var lifeRepo: RoomLifeRepository
    private lateinit var wellnessRepo: RoomWellnessRepository
    private lateinit var lifestyleRepo: RoomLifestyleRepository
    private lateinit var executor: NityaActionExecutor
    private lateinit var fakeAiService: FakeNityaAiService
    private lateinit var orchestrator: NityaAiOrchestrator

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext<Context>()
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
    fun tearDown() {
        db.close()
    }

    @Test
    fun testVoicePreferencesDefaults() {
        val prefs = VoicePreferences()
        assertTrue("Voice responses should be enabled by default", prefs.voiceResponsesEnabled)
        assertTrue("Voice auto-send should be enabled by default", prefs.voiceAutoSend)
        assertEquals("Default speech rate should be NORMAL", SpeechRate.NORMAL, prefs.speechRate)
        assertEquals("Default recognition language should be AUTO", RecognitionLanguage.AUTO, prefs.recognitionLanguage)
        assertFalse("Spoken reminders should be disabled by default for privacy", prefs.speakReminders)
        assertTrue("Quiet hours should be enabled by default", prefs.quietHoursEnabled)
        assertEquals("22:00", prefs.quietHoursStart)
        assertEquals("07:00", prefs.quietHoursEnd)
    }

    @Test
    fun testTtsSanitizeMarkdownAndEmojis() {
        val rawAssistantResponse = """
            **Nitya Summary**:
            * Task 1: Complete report [link](http://test.com)
            * Task 2: Drink `#water` 💧
            
            ```json
            {"status": "ok"}
            ```
            All done! 🎉
        """.trimIndent()

        val sanitized = AndroidTextToSpeech.sanitizeForSpeech(rawAssistantResponse)

        assertFalse("Markdown asterisks should be stripped", sanitized.contains("**"))
        assertFalse("Code block markers should be stripped", sanitized.contains("```"))
        assertFalse("JSON curly braces should be stripped", sanitized.contains("{"))
        assertFalse("Raw emoji water drop should be stripped", sanitized.contains("💧"))
        assertFalse("Raw party emoji should be stripped", sanitized.contains("🎉"))
        assertTrue("Summary text should be preserved", sanitized.contains("Nitya Summary"))
        assertTrue("Task text should be preserved", sanitized.contains("Complete report"))
        assertTrue("Ending text should be preserved", sanitized.contains("All done"))
    }

    @Test
    fun testVoiceStateTransitionsAndInterrupt() {
        var spokenText = ""
        var speechStopped = false

        val fakeTts = object : NityaTextToSpeech {
            override fun isReady(): Boolean = true
            override fun isSpeaking(): Boolean = spokenText.isNotEmpty() && !speechStopped
            override fun speak(
                text: String,
                rate: Float,
                voiceName: String?,
                language: String?,
                onStart: () -> Unit,
                onDone: () -> Unit,
                onError: (String) -> Unit
            ) {
                spokenText = text
                speechStopped = false
                onStart()
                onDone()
            }
            override fun stop() {
                speechStopped = true
            }
            override fun getAvailableVoices(): List<NityaVoiceInfo> = emptyList()
            override fun shutdown() {}
        }

        val fakeStt = FakeNityaSpeechRecognizer()
        val controller = VoiceConversationController(
            orchestrator = orchestrator,
            speechRecognizer = fakeStt,
            textToSpeech = fakeTts
        )

        assertEquals("Initial state must be IDLE", VoiceState.IDLE, controller.voiceState.value)

        controller.startListening(VoicePreferences())
        assertEquals("State must transition to LISTENING", VoiceState.LISTENING, controller.voiceState.value)

        controller.stopVoice()
        assertEquals("State must transition back to IDLE", VoiceState.IDLE, controller.voiceState.value)

        controller.speakResponse("Hello User", VoicePreferences())
        assertEquals("Spoken text must match", "Hello User", spokenText)

        // Starting listening while speaking stops active speech
        controller.startListening(VoicePreferences())
        assertTrue("Active speech should be stopped when listening starts", speechStopped)
    }

    @Test
    fun testPendingConfirmationVoiceInterception() = runTest {
        val fakeTts = object : NityaTextToSpeech {
            override fun isReady(): Boolean = true
            override fun isSpeaking(): Boolean = false
            override fun speak(
                text: String,
                rate: Float,
                voiceName: String?,
                language: String?,
                onStart: () -> Unit,
                onDone: () -> Unit,
                onError: (String) -> Unit
            ) {
                onDone()
            }
            override fun stop() {}
            override fun getAvailableVoices(): List<NityaVoiceInfo> = emptyList()
            override fun shutdown() {}
        }

        val fakeStt = FakeNityaSpeechRecognizer()
        var confirmationAccepted = false
        var confirmationRejected = false

        val controller = VoiceConversationController(
            orchestrator = orchestrator,
            speechRecognizer = fakeStt,
            textToSpeech = fakeTts
        )

        val pending = PendingConfirmation(
            confirmationId = "test_conf_1",
            prompt = "Delete 3 meetings?",
            actionName = "delete_calendar_event",
            actionArgsJson = "{}",
            affectedItemCount = 3
        )

        controller.setPendingConfirmation(
            confirmation = pending,
            onDismiss = { confirmationRejected = true },
            onConfirm = { confirmationAccepted = true }
        )

        // Simulate user saying "Yes proceed"
        controller.processVoiceInput(
            transcript = "Haan bilkul confirm kar do",
            ownerUid = "test_uid",
            preferences = VoicePreferences()
        )
        assertTrue("Confirmation should be accepted", confirmationAccepted)
        assertFalse("Confirmation should not be rejected", confirmationRejected)

        // Reset and test rejection
        confirmationAccepted = false
        controller.setPendingConfirmation(
            confirmation = pending,
            onDismiss = { confirmationRejected = true },
            onConfirm = { confirmationAccepted = true }
        )

        controller.processVoiceInput(
            transcript = "Nahi cancel karo",
            ownerUid = "test_uid",
            preferences = VoicePreferences()
        )
        assertFalse("Confirmation should not be accepted", confirmationAccepted)
        assertTrue("Confirmation should be rejected", confirmationRejected)
    }

    @Test
    fun testAffirmativeAndNegativeTokenMatchers() {
        assertTrue(VoiceConversationController.isAffirmativeAnswer("yes"))
        assertTrue(VoiceConversationController.isAffirmativeAnswer("haan"))
        assertTrue(VoiceConversationController.isAffirmativeAnswer("karo"))
        assertTrue(VoiceConversationController.isAffirmativeAnswer("confirm"))
        assertTrue(VoiceConversationController.isAffirmativeAnswer("ha bilkul"))

        assertTrue(VoiceConversationController.isNegativeAnswer("no"))
        assertTrue(VoiceConversationController.isNegativeAnswer("cancel"))
        assertTrue(VoiceConversationController.isNegativeAnswer("nahi"))
        assertTrue(VoiceConversationController.isNegativeAnswer("mat karo"))
        assertTrue(VoiceConversationController.isNegativeAnswer("rehne do"))

        assertFalse(VoiceConversationController.isAffirmativeAnswer("what is my schedule"))
        assertFalse(VoiceConversationController.isNegativeAnswer("add 250ml water"))
    }

    @Test
    fun testSpokenReminderQuietHoursHelper() {
        // 23:30 is during overnight quiet hours (22:00 to 07:00)
        val isQuietAtNight = SpokenReminderHelper.isWithinQuietHours(LocalTime.of(23, 30), "22:00", "07:00")
        assertTrue("23:30 should be recognized as quiet hours", isQuietAtNight)

        // 04:15 is during overnight quiet hours
        val isQuietEarlyMorning = SpokenReminderHelper.isWithinQuietHours(LocalTime.of(4, 15), "22:00", "07:00")
        assertTrue("04:15 should be recognized as quiet hours", isQuietEarlyMorning)

        // 14:00 is outside quiet hours
        val isQuietAfternoon = SpokenReminderHelper.isWithinQuietHours(LocalTime.of(14, 0), "22:00", "07:00")
        assertFalse("14:00 should not be quiet hours", isQuietAfternoon)
    }
}
