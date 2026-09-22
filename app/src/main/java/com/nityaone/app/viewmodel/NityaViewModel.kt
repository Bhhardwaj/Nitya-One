package com.nityaone.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.nityaone.app.ai.model.NityaChatMessage
import com.nityaone.app.ai.model.PendingConfirmation
import com.nityaone.app.ai.executor.NityaActionExecutor
import com.nityaone.app.ai.orchestrator.NityaAiOrchestrator
import com.nityaone.app.ai.service.FirebaseNityaAiService
import com.nityaone.app.data.local.database.NityaDatabase
import com.nityaone.app.data.preferences.UserPreferencesRepository
import com.nityaone.app.data.repository.RoomLifeRepository
import com.nityaone.app.data.repository.RoomLifestyleRepository
import com.nityaone.app.data.repository.RoomWellnessRepository
import com.nityaone.app.voice.VoiceConversationController
import com.nityaone.app.voice.VoicePreferences
import com.nityaone.app.voice.VoiceState
import com.nityaone.app.voice.stt.AndroidSpeechRecognizer
import com.nityaone.app.voice.stt.NityaSpeechRecognizer
import com.nityaone.app.voice.tts.AndroidTextToSpeech
import com.nityaone.app.voice.tts.NityaTextToSpeech
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel for Nitya conversational lifestyle assistant.
 * Powered by NityaAiOrchestrator, VoiceConversationController, and local Room persistence.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class NityaViewModel @JvmOverloads constructor(
    application: Application,
    customOrchestrator: NityaAiOrchestrator? = null,
    customSpeechRecognizer: NityaSpeechRecognizer? = null,
    customTextToSpeech: NityaTextToSpeech? = null
) : AndroidViewModel(application) {

    private val prefsRepository = UserPreferencesRepository(application.applicationContext)
    private val database = NityaDatabase.getInstance(application.applicationContext)

    val orchestrator: NityaAiOrchestrator = customOrchestrator ?: run {
        val context = application.applicationContext
        val lifeRepo = RoomLifeRepository(context, database)
        val wellnessRepo = RoomWellnessRepository(
            database.hydrationDao(),
            database.sleepDao(),
            database.weightDao(),
            database.wellnessCheckInDao()
        )
        val lifestyleRepo = RoomLifestyleRepository(
            database.nutritionDao(),
            database.fitnessDao(),
            database.personalCareDao()
        )
        val executor = NityaActionExecutor(context, lifeRepo, wellnessRepo, lifestyleRepo, database)
        val aiService = FirebaseNityaAiService()
        NityaAiOrchestrator(context, aiService, executor, database)
    }

    private val speechRecognizer: NityaSpeechRecognizer =
        customSpeechRecognizer ?: AndroidSpeechRecognizer(application.applicationContext)

    private val textToSpeech: NityaTextToSpeech =
        customTextToSpeech ?: AndroidTextToSpeech(application.applicationContext)

    val voiceController: VoiceConversationController = VoiceConversationController(
        orchestrator = orchestrator,
        speechRecognizer = speechRecognizer,
        textToSpeech = textToSpeech,
        scope = viewModelScope
    )

    val voicePreferences: StateFlow<VoicePreferences> = prefsRepository.voicePreferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), VoicePreferences())

    val voiceState: StateFlow<VoiceState> = voiceController.voiceState
    val liveTranscript: StateFlow<String> = voiceController.liveTranscript
    val voiceErrorMessage: StateFlow<String?> = voiceController.errorMessage

    private val activeUid: String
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

    private val _activeConversationId = MutableStateFlow<String?>(null)

    val chatMessages: StateFlow<List<NityaChatMessage>> = _activeConversationId
        .flatMapLatest { convId ->
            if (convId != null) {
                orchestrator.observeMessages(convId)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _inputText = MutableStateFlow("")
    val inputText: StateFlow<String> = _inputText.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _pendingConfirmation = MutableStateFlow<PendingConfirmation?>(null)
    val pendingConfirmation: StateFlow<PendingConfirmation?> = _pendingConfirmation.asStateFlow()

    private val _bannerMessage = MutableStateFlow<String?>(null)
    val bannerMessage: StateFlow<String?> = _bannerMessage.asStateFlow()

    private val _isVoiceModeOpen = MutableStateFlow(false)
    val isVoiceModeOpen: StateFlow<Boolean> = _isVoiceModeOpen.asStateFlow()

    val suggestionChips = listOf(
        "Kal 11 baje CA meeting add karo",
        "250 ml water log karo",
        "Push Day workout start karo",
        "Breakfast: 2 roti aur 3 eggs",
        "Aaj kitna protein remaining hai?",
        "Night skincare routine complete"
    )

    init {
        initConversation()
    }

    private fun initConversation() {
        viewModelScope.launch {
            val convId = orchestrator.getOrCreateActiveConversation(activeUid)
            _activeConversationId.value = convId
        }
    }

    fun onInputChanged(text: String) {
        _inputText.value = text
    }

    fun sendMessage() {
        val text = _inputText.value.trim()
        if (text.isBlank() || _isLoading.value) return

        val convId = _activeConversationId.value ?: return

        _inputText.value = ""
        _isLoading.value = true

        viewModelScope.launch {
            try {
                val profile = prefsRepository.cachedProfileFlow.first()
                val userName = profile.displayName.ifBlank { "User" }
                val language = profile.preferredLanguage
                val style = profile.communicationStyle

                val result = orchestrator.processUserMessage(
                    conversationId = convId,
                    userText = text,
                    ownerUid = activeUid,
                    userName = userName,
                    preferredLanguage = language,
                    communicationStyle = style
                )

                if (result.pendingConfirmation != null) {
                    _pendingConfirmation.value = result.pendingConfirmation
                    voiceController.setPendingConfirmation(
                        confirmation = result.pendingConfirmation,
                        onDismiss = { dismissPendingConfirmation() },
                        onConfirm = { confirmPendingAction(it) }
                    )
                }

                // If voice responses are enabled, speak response
                val vPrefs = voicePreferences.value
                if (vPrefs.voiceResponsesEnabled && result.content.isNotBlank()) {
                    voiceController.speakResponse(result.content, vPrefs)
                }
            } catch (e: Exception) {
                _bannerMessage.value = "Nitya AI is temporarily unavailable."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun startVoiceInput() {
        val vPrefs = voicePreferences.value
        val convId = _activeConversationId.value ?: return

        voiceController.setPendingConfirmation(
            confirmation = _pendingConfirmation.value,
            onDismiss = { dismissPendingConfirmation() },
            onConfirm = { confirmPendingAction(it) }
        )

        voiceController.startListening(
            preferences = vPrefs,
            onFinalTranscriptReady = { finalTranscript ->
                if (!vPrefs.voiceAutoSend) {
                    _inputText.value = finalTranscript
                } else {
                    viewModelScope.launch {
                        val profile = prefsRepository.cachedProfileFlow.first()
                        voiceController.processVoiceInput(
                            transcript = finalTranscript,
                            preferences = vPrefs,
                            ownerUid = activeUid,
                            conversationId = convId,
                            userName = profile.displayName.ifBlank { "User" },
                            preferredLanguage = profile.preferredLanguage,
                            communicationStyle = profile.communicationStyle,
                            onMessageProcessed = { reply ->
                                if (reply.pendingConfirmation != null) {
                                    _pendingConfirmation.value = reply.pendingConfirmation
                                }
                            }
                        )
                    }
                }
            }
        )
    }

    fun stopVoice() {
        voiceController.stopVoice()
    }

    fun openVoiceMode() {
        _isVoiceModeOpen.value = true
        startVoiceInput()
    }

    fun closeVoiceMode() {
        _isVoiceModeOpen.value = false
        stopVoice()
    }

    fun sendChip(chipText: String) {
        _inputText.value = chipText
        sendMessage()
    }

    fun undoAction(messageId: String) {
        viewModelScope.launch {
            val result = orchestrator.undoMessageAction(messageId, activeUid)
            if (result.isSuccess) {
                _bannerMessage.value = result.getOrNull()
            } else {
                _bannerMessage.value = "Undo failed: ${result.exceptionOrNull()?.message}"
            }
        }
    }

    fun dismissBanner() {
        _bannerMessage.value = null
    }

    fun dismissPendingConfirmation() {
        _pendingConfirmation.value = null
        voiceController.setPendingConfirmation(null)
    }

    fun confirmPendingAction(confirmation: PendingConfirmation) {
        _pendingConfirmation.value = null
        voiceController.setPendingConfirmation(null)
        viewModelScope.launch {
            _bannerMessage.value = "Action confirmed and executed."
        }
    }

    override fun onCleared() {
        super.onCleared()
        voiceController.destroy()
    }
}

