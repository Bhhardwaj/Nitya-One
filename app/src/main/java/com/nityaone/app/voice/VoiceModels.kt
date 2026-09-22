package com.nityaone.app.voice

/**
 * State machine representing the active voice interaction lifecycle.
 */
enum class VoiceState {
    IDLE,
    REQUESTING_PERMISSION,
    LISTENING,
    PROCESSING_SPEECH,
    THINKING,
    SPEAKING,
    ERROR
}

/**
 * Android TTS speech rate configuration.
 */
enum class SpeechRate(val rate: Float, val label: String) {
    SLOW(0.85f, "Slow"),
    NORMAL(1.0f, "Normal"),
    FAST(1.25f, "Fast");

    companion object {
        fun fromRate(rate: Float): SpeechRate {
            return when {
                rate < 0.95f -> SLOW
                rate > 1.15f -> FAST
                else -> NORMAL
            }
        }
    }
}

/**
 * Preferred recognition language configuration.
 */
enum class RecognitionLanguage(val code: String, val displayName: String, val localeTag: String) {
    AUTO("auto", "Auto (Default)", ""),
    ENGLISH("en-IN", "English (India)", "en-IN"),
    HINDI("hi-IN", "Hindi", "hi-IN"),
    HINGLISH("hinglish", "Hinglish (Mixed)", "en-IN,hi-IN");

    companion object {
        fun fromCode(code: String): RecognitionLanguage {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: AUTO
        }
    }
}

/**
 * Persisted voice user preferences stored via DataStore.
 */
data class VoicePreferences(
    val voiceResponsesEnabled: Boolean = true,
    val voiceAutoSend: Boolean = true,
    val nityaVoiceName: String = "",
    val speechRate: SpeechRate = SpeechRate.NORMAL,
    val speakReminders: Boolean = false,
    val quietHoursEnabled: Boolean = true,
    val quietHoursStart: String = "22:00",
    val quietHoursEnd: String = "07:00",
    val recognitionLanguage: RecognitionLanguage = RecognitionLanguage.AUTO
)

/**
 * Representation of a system-exposed TextToSpeech voice.
 */
data class NityaVoiceInfo(
    val name: String,
    val displayName: String,
    val locale: String,
    val isDefault: Boolean = false
)
