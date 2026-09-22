package com.nityaone.app.voice

import android.content.Context
import android.os.Build
import android.speech.tts.TextToSpeech
import android.util.Log
import com.nityaone.app.voice.tts.AndroidTextToSpeech
import java.time.LocalTime
import java.time.format.DateTimeParseException
import java.util.Locale

/**
 * Manages optional local spoken reminders when notifications fire.
 * Strictly respects user privacy preferences (disabled by default) and quiet hours.
 */
object SpokenReminderHelper {
    private const val TAG = "SpokenReminderHelper"

    /**
     * Checks if current time is within configured quiet hours.
     * Supports overnight ranges (e.g. 22:00 to 07:00).
     */
    fun isWithinQuietHours(now: LocalTime, startStr: String, endStr: String): Boolean {
        val start = try {
            LocalTime.parse(startStr.trim())
        } catch (_: DateTimeParseException) {
            LocalTime.of(22, 0)
        }
        val end = try {
            LocalTime.parse(endStr.trim())
        } catch (_: DateTimeParseException) {
            LocalTime.of(7, 0)
        }

        return if (start.isBefore(end)) {
            // Daytime range (e.g. 13:00 to 15:00)
            !now.isBefore(start) && now.isBefore(end)
        } else {
            // Overnight range (e.g. 22:00 to 07:00)
            !now.isBefore(start) || now.isBefore(end)
        }
    }

    /**
     * Speaks a local notification reminder aloud if permitted by user preferences and quiet hours.
     * Notification is always primary; this spoken playback degrades silently if conditions are not met.
     */
    fun speakReminderIfAllowed(
        context: Context,
        reminderTitle: String,
        preferences: VoicePreferences
    ) {
        if (!preferences.speakReminders) {
            return
        }

        if (preferences.quietHoursEnabled) {
            val now = LocalTime.now()
            if (isWithinQuietHours(now, preferences.quietHoursStart, preferences.quietHoursEnd)) {
                Log.d(TAG, "Spoken reminder skipped: Current time ($now) is within quiet hours (${preferences.quietHoursStart} - ${preferences.quietHoursEnd})")
                return
            }
        }

        val speechText = AndroidTextToSpeech.sanitizeForSpeech("Reminder: $reminderTitle")
        if (speechText.isBlank()) return

        var localTts: TextToSpeech? = null
        localTts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                try {
                    localTts?.language = Locale.getDefault()
                    localTts?.setSpeechRate(preferences.speechRate.rate)
                    localTts?.speak(speechText, TextToSpeech.QUEUE_FLUSH, null, "reminder_speech")
                } catch (e: Exception) {
                    Log.w(TAG, "Failed playing spoken reminder: ${e.message}")
                }
            } else {
                Log.w(TAG, "Local TTS failed initialization for spoken reminder: $status")
            }
        }
    }
}
