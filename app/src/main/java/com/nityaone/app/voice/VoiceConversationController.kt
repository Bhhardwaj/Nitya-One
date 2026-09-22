package com.nityaone.app.voice

import android.content.Context
import com.nityaone.app.ai.model.AiActionCard
import com.nityaone.app.ai.model.NityaChatMessage
import com.nityaone.app.ai.model.PendingConfirmation
import com.nityaone.app.ai.orchestrator.NityaAiOrchestrator
import com.nityaone.app.voice.stt.NityaSpeechRecognizer
import com.nityaone.app.voice.tts.AndroidTextToSpeech
import com.nityaone.app.voice.tts.NityaTextToSpeech
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Controller orchestrating Voice STT -> Existing Nitya AI Orchestrator -> Android TTS.
 * Ensures:
 * 1. Zero paid speech services used.
 * 2. Never calls AI with partial transcripts; only validates final transcripts.
 * 3. Never records or persists raw microphone audio.
 * 4. Context-aware voice confirmation handling ("yes" / "no" for pending destructive actions).
 * 5. Clean interrupt behavior: stops speaking immediately when user taps microphone.
 */
class VoiceConversationController(
    private val orchestrator: NityaAiOrchestrator,
    private val speechRecognizer: NityaSpeechRecognizer,
    private val textToSpeech: NityaTextToSpeech,
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.Main + Job())
) {
    private val _voiceState = MutableStateFlow(VoiceState.IDLE)
    val voiceState: StateFlow<VoiceState> = _voiceState.asStateFlow()

    private val _liveTranscript = MutableStateFlow("")
    val liveTranscript: StateFlow<String> = _liveTranscript.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _lastAiResponseText = MutableStateFlow<String?>(null)
    val lastAiResponseText: StateFlow<String?> = _lastAiResponseText.asStateFlow()

    private var activePendingConfirmation: PendingConfirmation? = null
    private var onPendingConfirmationDismissed: (() -> Unit)? = null
    private var onPendingConfirmationConfirmed: ((PendingConfirmation) -> Unit)? = null

    fun setPendingConfirmation(
        confirmation: PendingConfirmation?,
        onDismiss: () -> Unit = {},
        onConfirm: (PendingConfirmation) -> Unit = {}
    ) {
        this.activePendingConfirmation = confirmation
        this.onPendingConfirmationDismissed = onDismiss
        this.onPendingConfirmationConfirmed = onConfirm
    }

    /**
     * Starts listening for user speech.
     * Interrupts any active TTS speech playback immediately.
     */
    fun startListening(
        preferences: VoicePreferences,
        onFinalTranscriptReady: (String) -> Unit = {}
    ) {
        // Interrupt logic: If Nitya is currently speaking, stop TTS first
        if (_voiceState.value == VoiceState.SPEAKING || textToSpeech.isSpeaking()) {
            textToSpeech.stop()
        }

        _errorMessage.value = null
        _liveTranscript.value = ""

        if (!speechRecognizer.isRecognitionAvailable()) {
            _voiceState.value = VoiceState.ERROR
            _errorMessage.value = "Speech recognition is not available on this device."
            return
        }

        speechRecognizer.startListening(
            language = preferences.recognitionLanguage,
            onListeningStarted = {
                _voiceState.value = VoiceState.LISTENING
            },
            onPartialResult = { partial ->
                // Live UI preview only; NEVER sent to AI
                _liveTranscript.value = partial
            },
            onFinalResult = { finalTranscript ->
                _voiceState.value = VoiceState.PROCESSING_SPEECH
                _liveTranscript.value = finalTranscript

                onFinalTranscriptReady(finalTranscript)

                if (preferences.voiceAutoSend) {
                    processVoiceInput(
                        transcript = finalTranscript,
                        preferences = preferences
                    )
                } else {
                    _voiceState.value = VoiceState.IDLE
                }
            },
            onError = { error ->
                _voiceState.value = VoiceState.ERROR
                _errorMessage.value = error
            }
        )
    }

    /**
     * Executes the final recognized voice transcript through the existing Nitya AI Brain.
     */
    fun processVoiceInput(
        transcript: String,
        preferences: VoicePreferences,
        ownerUid: String = "guest_local_user",
        conversationId: String = "default_conv",
        userName: String = "User",
        preferredLanguage: String = "English",
        communicationStyle: String = "Balanced",
        onMessageProcessed: (NityaChatMessage) -> Unit = {}
    ) {
        val cleanText = transcript.trim()
        if (cleanText.isBlank()) {
            _voiceState.value = VoiceState.IDLE
            return
        }

        // =========================================================================
        // PENDING CONFIRMATION CONTEXT CHECK
        // If a destructive action confirmation is awaiting user answer,
        // intercept short affirmative/negative answers before sending to Gemini!
        // =========================================================================
        val pending = activePendingConfirmation
        if (pending != null) {
            val lower = cleanText.lowercase()
            val isAffirmative = isAffirmativeAnswer(lower)
            val isNegative = isNegativeAnswer(lower)

            if (isAffirmative) {
                activePendingConfirmation = null
                onPendingConfirmationConfirmed?.invoke(pending)
                _voiceState.value = VoiceState.IDLE
                val spokenReply = "Confirmed. Executing action."
                _lastAiResponseText.value = spokenReply
                if (preferences.voiceResponsesEnabled) {
                    speakResponse(spokenReply, preferences)
                }
                return
            } else if (isNegative) {
                activePendingConfirmation = null
                onPendingConfirmationDismissed?.invoke()
                _voiceState.value = VoiceState.IDLE
                val spokenReply = "Cancelled. Action was not executed."
                _lastAiResponseText.value = spokenReply
                if (preferences.voiceResponsesEnabled) {
                    speakResponse(spokenReply, preferences)
                }
                return
            }
        }

        // =========================================================================
        // REGULAR AI PROCESSING VIA EXISTING ORCHESTRATOR
        // =========================================================================
        _voiceState.value = VoiceState.THINKING
        scope.launch {
            try {
                val reply = orchestrator.processUserMessage(
                    conversationId = conversationId,
                    userText = cleanText,
                    ownerUid = ownerUid,
                    userName = userName,
                    preferredLanguage = preferredLanguage,
                    communicationStyle = communicationStyle
                )

                onMessageProcessed(reply)
                _lastAiResponseText.value = reply.content

                // Update active pending confirmation if generated by the AI
                if (reply.pendingConfirmation != null) {
                    activePendingConfirmation = reply.pendingConfirmation
                }

                if (preferences.voiceResponsesEnabled && reply.content.isNotBlank()) {
                    speakResponse(reply.content, preferences)
                } else {
                    _voiceState.value = VoiceState.IDLE
                }
            } catch (e: Exception) {
                _voiceState.value = VoiceState.ERROR
                _errorMessage.value = "Nitya encountered an issue: ${e.localizedMessage ?: "Unknown error"}"
            }
        }
    }

    /**
     * Speaks the assistant reply using Android Text-to-Speech.
     */
    fun speakResponse(
        text: String,
        preferences: VoicePreferences,
        onDone: () -> Unit = {}
    ) {
        if (!textToSpeech.isReady()) {
            _voiceState.value = VoiceState.IDLE
            return
        }

        _voiceState.value = VoiceState.SPEAKING
        textToSpeech.speak(
            text = text,
            rate = preferences.speechRate.rate,
            voiceName = preferences.nityaVoiceName.ifBlank { null },
            language = preferences.recognitionLanguage.localeTag.ifBlank { null },
            onStart = {
                _voiceState.value = VoiceState.SPEAKING
            },
            onDone = {
                _voiceState.value = VoiceState.IDLE
                onDone()
            },
            onError = { err ->
                _voiceState.value = VoiceState.IDLE
                _errorMessage.value = err
            }
        )
    }

    /**
     * Immediately stops speech recognition or TTS speech playback.
     */
    fun stopVoice() {
        speechRecognizer.stopListening()
        speechRecognizer.cancel()
        textToSpeech.stop()
        _voiceState.value = VoiceState.IDLE
    }

    fun dismissError() {
        _errorMessage.value = null
        if (_voiceState.value == VoiceState.ERROR) {
            _voiceState.value = VoiceState.IDLE
        }
    }

    fun destroy() {
        stopVoice()
        speechRecognizer.destroy()
        textToSpeech.shutdown()
    }

    companion object {
        fun isAffirmativeAnswer(text: String): Boolean {
            val affirmativeTokens = setOf(
                "yes", "yeah", "yep", "sure", "confirm", "confirmed",
                "do it", "please do", "haan", "ha", "theek hai", "karo", "kar do",
                "yes do it", "yes please", "proceed"
            )
            return text.trim() in affirmativeTokens || affirmativeTokens.any { text.startsWith(it) }
        }

        fun isNegativeAnswer(text: String): Boolean {
            val negativeTokens = setOf(
                "no", "nope", "cancel", "cancelled", "don't", "stop",
                "nahi", "na", "mat karo", "rehne do", "chhod do", "discard"
            )
            return text.trim() in negativeTokens || negativeTokens.any { text.startsWith(it) }
        }
    }
}
