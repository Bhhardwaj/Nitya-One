package com.nityaone.app.voice.tts

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import com.nityaone.app.voice.NityaVoiceInfo
import java.util.Locale
import java.util.UUID

/**
 * Interface abstracting native Android Text-to-Speech lifecycle.
 */
interface NityaTextToSpeech {
    fun isReady(): Boolean
    fun speak(
        text: String,
        rate: Float = 1.0f,
        voiceName: String? = null,
        language: String? = null,
        onStart: () -> Unit = {},
        onDone: () -> Unit = {},
        onError: (String) -> Unit = {}
    )
    fun stop()
    fun isSpeaking(): Boolean
    fun getAvailableVoices(): List<NityaVoiceInfo>
    fun shutdown()
}

/**
 * Production Android TextToSpeech engine wrapper.
 * Utilizes the device's installed Android TTS engine with queue flushing and speech-safe text parsing.
 */
class AndroidTextToSpeech(
    context: Context,
    private val onInitResult: (Boolean) -> Unit = {}
) : NityaTextToSpeech, TextToSpeech.OnInitListener {

    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var initialized = false
    private var speaking = false

    private var activeOnStart: (() -> Unit)? = null
    private var activeOnDone: (() -> Unit)? = null
    private var activeOnError: ((String) -> Unit)? = null

    init {
        try {
            tts = TextToSpeech(appContext, this)
        } catch (e: Exception) {
            Log.e(TAG, "Failed initializing Android TextToSpeech: ${e.message}", e)
            onInitResult(false)
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            initialized = true
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    speaking = true
                    activeOnStart?.invoke()
                }

                override fun onDone(utteranceId: String?) {
                    speaking = false
                    activeOnDone?.invoke()
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    speaking = false
                    activeOnError?.invoke("Speech playback encountered an error.")
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    speaking = false
                    activeOnError?.invoke("Speech playback error: $errorCode")
                }
            })
            onInitResult(true)
        } else {
            initialized = false
            Log.w(TAG, "TextToSpeech init failed with status: $status")
            onInitResult(false)
        }
    }

    override fun isReady(): Boolean = initialized && tts != null

    override fun speak(
        text: String,
        rate: Float,
        voiceName: String?,
        language: String?,
        onStart: () -> Unit,
        onDone: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (!isReady()) {
            onError("Text-to-speech engine is not initialized.")
            return
        }

        activeOnStart = onStart
        activeOnDone = onDone
        activeOnError = onError

        val safeSpokenText = sanitizeForSpeech(text)
        if (safeSpokenText.isBlank()) {
            onDone()
            return
        }

        try {
            val engine = tts ?: return

            // Configure speech rate (clamped between 0.5f and 2.0f)
            engine.setSpeechRate(rate.coerceIn(0.5f, 2.0f))

            // Configure language / voice if provided
            if (!voiceName.isNullOrBlank()) {
                val matchedVoice = engine.voices?.firstOrNull { it.name == voiceName }
                if (matchedVoice != null) {
                    engine.voice = matchedVoice
                }
            } else if (!language.isNullOrBlank()) {
                val locale = Locale.forLanguageTag(language)
                val langResult = engine.setLanguage(locale)
                if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                    engine.language = Locale.getDefault()
                }
            } else {
                engine.language = Locale.getDefault()
            }

            val utteranceId = UUID.randomUUID().toString()
            val params = Bundle().apply {
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
            }

            // QUEUE_FLUSH ensures previous or outdated responses stop immediately
            val result = engine.speak(safeSpokenText, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
            if (result != TextToSpeech.SUCCESS) {
                speaking = false
                onError("Failed to queue speech.")
            }
        } catch (e: Exception) {
            speaking = false
            Log.e(TAG, "Error during TTS speak: ${e.message}", e)
            onError("Speech playback error: ${e.message}")
        }
    }

    override fun stop() {
        try {
            speaking = false
            tts?.stop()
        } catch (e: Exception) {
            Log.w(TAG, "Error stopping TTS: ${e.message}")
        }
    }

    override fun isSpeaking(): Boolean {
        return speaking || (tts?.isSpeaking ?: false)
    }

    override fun getAvailableVoices(): List<NityaVoiceInfo> {
        if (!isReady()) return emptyList()
        return try {
            val voices = tts?.voices ?: emptySet()
            voices.map { voice: Voice ->
                val localeStr = voice.locale?.displayName ?: "Default"
                NityaVoiceInfo(
                    name = voice.name,
                    displayName = "${voice.locale?.displayLanguage ?: "Voice"} (${voice.name.takeLast(4)})",
                    locale = localeStr,
                    isDefault = voice.isNetworkConnectionRequired.not()
                )
            }.sortedBy { it.displayName }
        } catch (e: Exception) {
            Log.w(TAG, "Error reading TTS voices: ${e.message}")
            emptyList()
        }
    }

    override fun shutdown() {
        try {
            stop()
            tts?.shutdown()
        } catch (e: Exception) {
            Log.w(TAG, "Error shutting down TTS: ${e.message}")
        } finally {
            tts = null
            initialized = false
            speaking = false
        }
    }

    companion object {
        private const val TAG = "NityaTextToSpeech"

        /**
         * Cleanses conversational text for speech synthesis:
         * - Strips Markdown headers, bold, italics, code blocks
         * - Removes bullet asterisks and formatting symbols
         * - Strips JSON structures, database IDs, and technical artifacts
         */
        fun sanitizeForSpeech(rawText: String): String {
            if (rawText.isBlank()) return ""

            var cleaned = rawText
                // Strip code blocks ``` ... ```
                .replace(Regex("```[\\s\\S]*?```"), "")
                // Strip inline code `...`
                .replace(Regex("`[^`]*`"), "")
                // Strip JSON objects { ... }
                .replace(Regex("\\{[^}]*\\}"), "")
                // Strip headers (# Header)
                .replace(Regex("^#{1,6}\\s+", RegexOption.MULTILINE), "")
                // Strip bold/italic markdown (**text**, *text*, __text__)
                .replace(Regex("\\*\\*([^*]+)\\*\\*"), "$1")
                .replace(Regex("\\*([^*]+)\\*"), "$1")
                .replace(Regex("__([^_]+)__"), "$1")
                .replace(Regex("_([^_]+)_"), "$1")
                // Strip bullet markers (- , • , * )
                .replace(Regex("^[\\s]*[-*•]\\s+", RegexOption.MULTILINE), "")
                // Strip horizontal rules
                .replace(Regex("^-{3,}|_{3,}|\\*{3,}$", RegexOption.MULTILINE), "")
                // Strip raw emoji characters so TTS speaks natural language without reading symbol descriptions
                .replace(Regex("[\\p{So}\\p{Cn}]|[\\uD83C-\\uDBFF\\uDC00-\\uDFFF]"), "")
                // Clean up excessive whitespace and line breaks
                .replace(Regex("\\n{2,}"), ". ")
                .replace(Regex("\\n"), " ")
                .replace(Regex("\\s{2,}"), " ")
                .trim()

            return cleaned
        }
    }
}

/**
 * Deterministic fake implementation of NityaTextToSpeech for unit tests.
 */
class FakeNityaTextToSpeech : NityaTextToSpeech {
    var ready: Boolean = true
    var isCurrentlySpeaking: Boolean = false
    var lastSpokenText: String? = null
    var lastSpokenRate: Float? = null
    var lastSpokenVoice: String? = null
    var speechHistory: MutableList<String> = mutableListOf()
    var availableVoicesList: List<NityaVoiceInfo> = listOf(
        NityaVoiceInfo("voice_en_1", "English 1", "en-IN", true),
        NityaVoiceInfo("voice_hi_1", "Hindi 1", "hi-IN", false)
    )

    override fun isReady(): Boolean = ready

    override fun speak(
        text: String,
        rate: Float,
        voiceName: String?,
        language: String?,
        onStart: () -> Unit,
        onDone: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (!ready) {
            onError("TTS not ready")
            return
        }

        val sanitized = AndroidTextToSpeech.sanitizeForSpeech(text)
        lastSpokenText = sanitized
        lastSpokenRate = rate
        lastSpokenVoice = voiceName
        speechHistory.add(sanitized)

        isCurrentlySpeaking = true
        onStart()
        isCurrentlySpeaking = false
        onDone()
    }

    override fun stop() {
        isCurrentlySpeaking = false
    }

    override fun isSpeaking(): Boolean = isCurrentlySpeaking

    override fun getAvailableVoices(): List<NityaVoiceInfo> = availableVoicesList

    override fun shutdown() {
        ready = false
        isCurrentlySpeaking = false
    }
}
