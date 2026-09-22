package com.nityaone.app.voice.stt

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import com.nityaone.app.voice.RecognitionLanguage
import java.util.Locale

/**
 * Interface abstracting Android Speech-to-Text lifecycle.
 */
interface NityaSpeechRecognizer {
    fun isRecognitionAvailable(): Boolean
    fun isOnDeviceAvailable(): Boolean
    fun startListening(
        language: RecognitionLanguage,
        onPartialResult: (String) -> Unit,
        onFinalResult: (String) -> Unit,
        onError: (String) -> Unit,
        onListeningStarted: () -> Unit
    )
    fun stopListening()
    fun cancel()
    fun destroy()
}

/**
 * Production Android SpeechRecognizer implementation using native system APIs.
 * Prefers on-device recognition where supported by Android 13+ and device engines.
 */
class AndroidSpeechRecognizer(
    private val context: Context
) : NityaSpeechRecognizer {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var speechRecognizer: SpeechRecognizer? = null
    private var isListening = false

    override fun isRecognitionAvailable(): Boolean {
        return SpeechRecognizer.isRecognitionAvailable(context)
    }

    override fun isOnDeviceAvailable(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            try {
                SpeechRecognizer.isOnDeviceRecognitionAvailable(context)
            } catch (_: Exception) {
                false
            }
        } else {
            false
        }
    }

    override fun startListening(
        language: RecognitionLanguage,
        onPartialResult: (String) -> Unit,
        onFinalResult: (String) -> Unit,
        onError: (String) -> Unit,
        onListeningStarted: () -> Unit
    ) {
        mainHandler.post {
            try {
                if (!isRecognitionAvailable()) {
                    onError("Speech recognition is not available on this device.")
                    return@post
                }

                // Cleanup previous recognizer if active
                cleanupInternal()

                // Preferred flow: create on-device recognizer if supported on Android 13+
                speechRecognizer = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && isOnDeviceAvailable()) {
                    try {
                        SpeechRecognizer.createOnDeviceSpeechRecognizer(context)
                    } catch (e: UnsupportedOperationException) {
                        Log.w(TAG, "On-device speech recognition unsupported, falling back to system recognizer: ${e.message}")
                        SpeechRecognizer.createSpeechRecognizer(context)
                    } catch (e: Exception) {
                        Log.w(TAG, "Failed creating on-device recognizer, falling back: ${e.message}")
                        SpeechRecognizer.createSpeechRecognizer(context)
                    }
                } else {
                    SpeechRecognizer.createSpeechRecognizer(context)
                }

                speechRecognizer?.setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        isListening = true
                        onListeningStarted()
                    }

                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() {
                        isListening = false
                    }

                    override fun onError(errorCode: Int) {
                        isListening = false
                        val friendlyMessage = mapErrorCodeToMessage(errorCode, language)
                        onError(friendlyMessage)
                    }

                    override fun onResults(results: Bundle?) {
                        isListening = false
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val text = matches?.firstOrNull()?.trim()
                        if (!text.isNullOrBlank()) {
                            onFinalResult(text)
                        } else {
                            onError("I didn't catch that. Tap the mic to try again.")
                        }
                    }

                    override fun onPartialResults(partialResults: Bundle?) {
                        val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val partial = matches?.firstOrNull()?.trim()
                        if (!partial.isNullOrBlank()) {
                            onPartialResult(partial)
                        }
                    }

                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })

                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)

                    when (language) {
                        RecognitionLanguage.ENGLISH -> {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN")
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "en-IN")
                        }
                        RecognitionLanguage.HINDI -> {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "hi-IN")
                        }
                        RecognitionLanguage.HINGLISH -> {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN")
                            putExtra("android.speech.extra.ADDITIONAL_LANGUAGES", arrayOf("hi-IN", "en-IN"))
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "en-IN")
                        }
                        RecognitionLanguage.AUTO -> {
                            val defaultLocale = Locale.getDefault().toLanguageTag()
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE, defaultLocale)
                        }
                    }
                }

                speechRecognizer?.startListening(intent)
            } catch (e: Exception) {
                isListening = false
                Log.e(TAG, "Error starting speech recognition: ${e.message}", e)
                onError("Failed to start speech recognition: ${e.localizedMessage ?: "Unknown error"}")
            }
        }
    }

    override fun stopListening() {
        mainHandler.post {
            try {
                if (isListening) {
                    speechRecognizer?.stopListening()
                    isListening = false
                }
            } catch (e: Exception) {
                Log.w(TAG, "Error stopping speech recognizer: ${e.message}")
            }
        }
    }

    override fun cancel() {
        mainHandler.post {
            try {
                speechRecognizer?.cancel()
                isListening = false
            } catch (e: Exception) {
                Log.w(TAG, "Error cancelling speech recognizer: ${e.message}")
            }
        }
    }

    override fun destroy() {
        mainHandler.post {
            cleanupInternal()
        }
    }

    private fun cleanupInternal() {
        try {
            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
        } catch (e: Exception) {
            Log.w(TAG, "Error destroying speech recognizer: ${e.message}")
        } finally {
            speechRecognizer = null
            isListening = false
        }
    }

    private fun mapErrorCodeToMessage(errorCode: Int, language: RecognitionLanguage): String {
        return when (errorCode) {
            SpeechRecognizer.ERROR_NO_MATCH ->
                "I didn't catch that. Tap the mic to try again."
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
                "No speech detected. Tap the mic when you're ready."
            SpeechRecognizer.ERROR_AUDIO ->
                "Audio recording issue. Please check your device microphone."
            SpeechRecognizer.ERROR_NETWORK,
            SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                "Speech network timeout. Please check your internet connection."
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY ->
                "Speech recognizer is busy. Please try again in a moment."
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                "Microphone permission required for voice commands."
            SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED,
            SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE -> {
                if (language == RecognitionLanguage.HINDI) {
                    "Hindi speech recognition is not installed on this device."
                } else {
                    "Selected speech language is not available on this device."
                }
            }
            SpeechRecognizer.ERROR_SERVER,
            SpeechRecognizer.ERROR_SERVER_DISCONNECTED ->
                "Speech server is currently unavailable."
            SpeechRecognizer.ERROR_TOO_MANY_REQUESTS ->
                "Too many speech requests. Please wait a moment."
            else ->
                "Speech recognition encountered an issue. Tap the mic to retry."
        }
    }

    companion object {
        private const val TAG = "NityaSpeechRecognizer"
    }
}

/**
 * Deterministic fake implementation of NityaSpeechRecognizer for unit tests.
 * Avoids native microphone / speech services completely.
 */
class FakeNityaSpeechRecognizer : NityaSpeechRecognizer {
    var isAvailable: Boolean = true
    var onDeviceAvailable: Boolean = false
    var isListening: Boolean = false
    var simulatedPartialResult: String? = null
    var simulatedFinalResult: String? = null
    var simulatedError: String? = null
    var activeLanguage: RecognitionLanguage? = null

    private var currentOnPartial: ((String) -> Unit)? = null
    private var currentOnFinal: ((String) -> Unit)? = null
    private var currentOnError: ((String) -> Unit)? = null
    private var currentOnStarted: (() -> Unit)? = null

    override fun isRecognitionAvailable(): Boolean = isAvailable
    override fun isOnDeviceAvailable(): Boolean = onDeviceAvailable

    override fun startListening(
        language: RecognitionLanguage,
        onPartialResult: (String) -> Unit,
        onFinalResult: (String) -> Unit,
        onError: (String) -> Unit,
        onListeningStarted: () -> Unit
    ) {
        activeLanguage = language
        currentOnPartial = onPartialResult
        currentOnFinal = onFinalResult
        currentOnError = onError
        currentOnStarted = onListeningStarted

        if (!isAvailable) {
            onError("Speech recognition is not available on this device.")
            return
        }

        isListening = true
        onListeningStarted()

        simulatedError?.let {
            isListening = false
            onError(it)
            return
        }

        simulatedPartialResult?.let {
            onPartialResult(it)
        }

        simulatedFinalResult?.let {
            isListening = false
            onFinalResult(it)
        }
    }

    fun emitPartial(partialText: String) {
        simulatedPartialResult = partialText
        currentOnPartial?.invoke(partialText)
    }

    fun emitFinal(finalText: String) {
        isListening = false
        simulatedFinalResult = finalText
        currentOnFinal?.invoke(finalText)
    }

    fun emitError(error: String) {
        isListening = false
        simulatedError = error
        currentOnError?.invoke(error)
    }

    override fun stopListening() {
        isListening = false
    }

    override fun cancel() {
        isListening = false
    }

    override fun destroy() {
        isListening = false
        currentOnPartial = null
        currentOnFinal = null
        currentOnError = null
        currentOnStarted = null
    }
}
