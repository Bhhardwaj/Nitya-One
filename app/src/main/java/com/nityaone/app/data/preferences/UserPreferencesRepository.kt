package com.nityaone.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import com.nityaone.app.voice.VoicePreferences
import com.nityaone.app.voice.SpeechRate
import com.nityaone.app.voice.RecognitionLanguage
import java.io.IOException

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "nitya_user_preferences")

class UserPreferencesRepository(private val context: Context) {

    private object PreferencesKeys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val PERSONALIZATION_COMPLETED = booleanPreferencesKey("personalization_completed")
        val IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")
        val HAS_DARK_MODE_PREF = booleanPreferencesKey("has_dark_mode_pref")
        val USER_NAME = stringPreferencesKey("cached_user_name")
        val USER_EMAIL = stringPreferencesKey("cached_user_email")
        val USER_PHOTO_URL = stringPreferencesKey("cached_user_photo_url")
        val USER_UID = stringPreferencesKey("cached_user_uid")
        val PHONE_NUMBER = stringPreferencesKey("cached_phone_number")
        val PHONE_VERIFIED = booleanPreferencesKey("cached_phone_verified")
        val AUTH_PROVIDERS_CSV = stringPreferencesKey("cached_auth_providers_csv")
        val COMMUNICATION_STYLE = stringPreferencesKey("communication_style")
        val REMINDER_STYLE = stringPreferencesKey("reminder_style")
        val PREFERRED_LANGUAGE = stringPreferencesKey("preferred_language")
        val WAKE_TIME = stringPreferencesKey("wake_time")
        val SLEEP_TIME = stringPreferencesKey("sleep_time")
        val PLANNING_TIME = stringPreferencesKey("planning_time")
        val FOCUS_AREAS_CSV = stringPreferencesKey("focus_areas_csv")
        val TRIAL_STARTED_AT_MS = longPreferencesKey("trial_started_at_ms")
        val TRIAL_ENDS_AT_MS = longPreferencesKey("trial_ends_at_ms")
        val IS_PREMIUM = booleanPreferencesKey("is_premium")
        val VOICE_RESPONSES_ENABLED = booleanPreferencesKey("voice_responses_enabled")
        val VOICE_AUTO_SEND = booleanPreferencesKey("voice_auto_send")
        val NITYA_VOICE_NAME = stringPreferencesKey("nitya_voice_name")
        val SPEECH_RATE = stringPreferencesKey("speech_rate")
        val SPEAK_REMINDERS = booleanPreferencesKey("speak_reminders")
        val VOICE_QUIET_HOURS_ENABLED = booleanPreferencesKey("voice_quiet_hours_enabled")
        val VOICE_QUIET_START = stringPreferencesKey("voice_quiet_start")
        val VOICE_QUIET_END = stringPreferencesKey("voice_quiet_end")
        val RECOGNITION_LANGUAGE = stringPreferencesKey("recognition_language")
    }

    val onboardingCompletedFlow: Flow<Boolean> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { preferences ->
            preferences[PreferencesKeys.ONBOARDING_COMPLETED] ?: false
        }

    val personalizationCompletedFlow: Flow<Boolean> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { preferences ->
            preferences[PreferencesKeys.PERSONALIZATION_COMPLETED] ?: false
        }

    val darkModeFlow: Flow<Boolean?> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { preferences ->
            if (preferences[PreferencesKeys.HAS_DARK_MODE_PREF] == true) {
                preferences[PreferencesKeys.IS_DARK_MODE]
            } else {
                null
            }
        }

    val cachedProfileFlow: Flow<CachedLocalProfile> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { preferences ->
            CachedLocalProfile(
                uid = preferences[PreferencesKeys.USER_UID] ?: "",
                displayName = preferences[PreferencesKeys.USER_NAME] ?: "User",
                email = preferences[PreferencesKeys.USER_EMAIL] ?: "",
                photoUrl = preferences[PreferencesKeys.USER_PHOTO_URL],
                phoneNumber = preferences[PreferencesKeys.PHONE_NUMBER],
                phoneVerified = preferences[PreferencesKeys.PHONE_VERIFIED] ?: false,
                authProviders = preferences[PreferencesKeys.AUTH_PROVIDERS_CSV]?.split(",")?.filter { it.isNotBlank() } ?: emptyList(),
                focusAreas = preferences[PreferencesKeys.FOCUS_AREAS_CSV]?.split(",")?.filter { it.isNotBlank() } ?: emptyList(),
                wakeTime = preferences[PreferencesKeys.WAKE_TIME] ?: "06:30",
                sleepTime = preferences[PreferencesKeys.SLEEP_TIME] ?: "23:00",
                planningTime = preferences[PreferencesKeys.PLANNING_TIME] ?: "08:00",
                communicationStyle = preferences[PreferencesKeys.COMMUNICATION_STYLE] ?: "Balanced",
                reminderStyle = preferences[PreferencesKeys.REMINDER_STYLE] ?: "Normal",
                preferredLanguage = preferences[PreferencesKeys.PREFERRED_LANGUAGE] ?: "English",
                personalizationCompleted = preferences[PreferencesKeys.PERSONALIZATION_COMPLETED] ?: false,
                trialStartedAtMs = preferences[PreferencesKeys.TRIAL_STARTED_AT_MS] ?: 0L,
                trialEndsAtMs = preferences[PreferencesKeys.TRIAL_ENDS_AT_MS] ?: 0L,
                isPremium = preferences[PreferencesKeys.IS_PREMIUM] ?: false
            )
        }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.ONBOARDING_COMPLETED] = completed
        }
    }

    suspend fun setPersonalizationCompleted(completed: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.PERSONALIZATION_COMPLETED] = completed
        }
    }

    suspend fun setDarkMode(darkMode: Boolean?) {
        context.dataStore.edit { preferences ->
            if (darkMode == null) {
                preferences[PreferencesKeys.HAS_DARK_MODE_PREF] = false
                preferences.remove(PreferencesKeys.IS_DARK_MODE)
            } else {
                preferences[PreferencesKeys.HAS_DARK_MODE_PREF] = true
                preferences[PreferencesKeys.IS_DARK_MODE] = darkMode
            }
        }
    }

    suspend fun updateCachedProfile(
        uid: String,
        displayName: String,
        email: String,
        photoUrl: String?,
        focusAreas: List<String>,
        wakeTime: String,
        sleepTime: String,
        planningTime: String,
        communicationStyle: String,
        reminderStyle: String,
        preferredLanguage: String,
        personalizationCompleted: Boolean,
        trialStartedAtMs: Long,
        trialEndsAtMs: Long,
        isPremium: Boolean,
        phoneNumber: String? = null,
        phoneVerified: Boolean = false,
        authProviders: List<String> = emptyList()
    ) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.USER_UID] = uid
            preferences[PreferencesKeys.USER_NAME] = displayName
            preferences[PreferencesKeys.USER_EMAIL] = email
            if (photoUrl != null) {
                preferences[PreferencesKeys.USER_PHOTO_URL] = photoUrl
            } else {
                preferences.remove(PreferencesKeys.USER_PHOTO_URL)
            }
            if (!phoneNumber.isNullOrBlank()) {
                preferences[PreferencesKeys.PHONE_NUMBER] = phoneNumber
                preferences[PreferencesKeys.PHONE_VERIFIED] = phoneVerified
            }
            if (authProviders.isNotEmpty()) {
                preferences[PreferencesKeys.AUTH_PROVIDERS_CSV] = authProviders.joinToString(",")
            }
            preferences[PreferencesKeys.FOCUS_AREAS_CSV] = focusAreas.joinToString(",")
            preferences[PreferencesKeys.WAKE_TIME] = wakeTime
            preferences[PreferencesKeys.SLEEP_TIME] = sleepTime
            preferences[PreferencesKeys.PLANNING_TIME] = planningTime
            preferences[PreferencesKeys.COMMUNICATION_STYLE] = communicationStyle
            preferences[PreferencesKeys.REMINDER_STYLE] = reminderStyle
            preferences[PreferencesKeys.PREFERRED_LANGUAGE] = preferredLanguage
            preferences[PreferencesKeys.PERSONALIZATION_COMPLETED] = personalizationCompleted
            if (trialStartedAtMs > 0L) {
                preferences[PreferencesKeys.TRIAL_STARTED_AT_MS] = trialStartedAtMs
            }
            if (trialEndsAtMs > 0L) {
                preferences[PreferencesKeys.TRIAL_ENDS_AT_MS] = trialEndsAtMs
            }
            preferences[PreferencesKeys.IS_PREMIUM] = isPremium
        }
    }

    suspend fun updateCachedPhone(
        phoneNumber: String,
        phoneVerified: Boolean,
        authProviders: List<String> = emptyList()
    ) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.PHONE_NUMBER] = phoneNumber
            preferences[PreferencesKeys.PHONE_VERIFIED] = phoneVerified
            if (authProviders.isNotEmpty()) {
                preferences[PreferencesKeys.AUTH_PROVIDERS_CSV] = authProviders.joinToString(",")
            }
        }
    }

    suspend fun clearSessionCache() {
        context.dataStore.edit { preferences ->
            preferences.remove(PreferencesKeys.USER_UID)
            preferences.remove(PreferencesKeys.USER_NAME)
            preferences.remove(PreferencesKeys.USER_EMAIL)
            preferences.remove(PreferencesKeys.USER_PHOTO_URL)
            preferences.remove(PreferencesKeys.PHONE_NUMBER)
            preferences.remove(PreferencesKeys.PHONE_VERIFIED)
            preferences.remove(PreferencesKeys.AUTH_PROVIDERS_CSV)
            preferences[PreferencesKeys.PERSONALIZATION_COMPLETED] = false
            // Note: Keep ONBOARDING_COMPLETED and theme preference so user doesn't repeat onboarding on sign-out
        }
    }

    val voicePreferencesFlow: Flow<VoicePreferences> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { preferences ->
            val rateString = preferences[PreferencesKeys.SPEECH_RATE] ?: "NORMAL"
            val speechRate = try {
                SpeechRate.valueOf(rateString)
            } catch (_: Exception) {
                SpeechRate.NORMAL
            }
            val langString = preferences[PreferencesKeys.RECOGNITION_LANGUAGE] ?: "AUTO"
            val recLang = RecognitionLanguage.fromCode(langString)

            VoicePreferences(
                voiceResponsesEnabled = preferences[PreferencesKeys.VOICE_RESPONSES_ENABLED] ?: true,
                voiceAutoSend = preferences[PreferencesKeys.VOICE_AUTO_SEND] ?: true,
                nityaVoiceName = preferences[PreferencesKeys.NITYA_VOICE_NAME] ?: "",
                speechRate = speechRate,
                speakReminders = preferences[PreferencesKeys.SPEAK_REMINDERS] ?: false,
                quietHoursEnabled = preferences[PreferencesKeys.VOICE_QUIET_HOURS_ENABLED] ?: true,
                quietHoursStart = preferences[PreferencesKeys.VOICE_QUIET_START] ?: "22:00",
                quietHoursEnd = preferences[PreferencesKeys.VOICE_QUIET_END] ?: "07:00",
                recognitionLanguage = recLang
            )
        }

    suspend fun updateVoicePreferences(prefs: VoicePreferences) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.VOICE_RESPONSES_ENABLED] = prefs.voiceResponsesEnabled
            preferences[PreferencesKeys.VOICE_AUTO_SEND] = prefs.voiceAutoSend
            preferences[PreferencesKeys.NITYA_VOICE_NAME] = prefs.nityaVoiceName
            preferences[PreferencesKeys.SPEECH_RATE] = prefs.speechRate.name
            preferences[PreferencesKeys.SPEAK_REMINDERS] = prefs.speakReminders
            preferences[PreferencesKeys.VOICE_QUIET_HOURS_ENABLED] = prefs.quietHoursEnabled
            preferences[PreferencesKeys.VOICE_QUIET_START] = prefs.quietHoursStart
            preferences[PreferencesKeys.VOICE_QUIET_END] = prefs.quietHoursEnd
            preferences[PreferencesKeys.RECOGNITION_LANGUAGE] = prefs.recognitionLanguage.code
        }
    }

    suspend fun setVoiceResponsesEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.VOICE_RESPONSES_ENABLED] = enabled
        }
    }

    suspend fun setVoiceAutoSend(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.VOICE_AUTO_SEND] = enabled
        }
    }

    suspend fun setSpeechRate(rate: SpeechRate) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.SPEECH_RATE] = rate.name
        }
    }

    suspend fun setSpeakReminders(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.SPEAK_REMINDERS] = enabled
        }
    }

    suspend fun setVoiceQuietHours(enabled: Boolean, start: String, end: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.VOICE_QUIET_HOURS_ENABLED] = enabled
            preferences[PreferencesKeys.VOICE_QUIET_START] = start
            preferences[PreferencesKeys.VOICE_QUIET_END] = end
        }
    }

    suspend fun setRecognitionLanguage(lang: RecognitionLanguage) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.RECOGNITION_LANGUAGE] = lang.code
        }
    }

    suspend fun setNityaVoiceName(name: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.NITYA_VOICE_NAME] = name
        }
    }
}

data class CachedLocalProfile(
    val uid: String,
    val displayName: String,
    val email: String,
    val photoUrl: String?,
    val phoneNumber: String? = null,
    val phoneVerified: Boolean = false,
    val authProviders: List<String> = emptyList(),
    val focusAreas: List<String>,
    val wakeTime: String,
    val sleepTime: String,
    val planningTime: String,
    val communicationStyle: String,
    val reminderStyle: String,
    val preferredLanguage: String,
    val personalizationCompleted: Boolean,
    val trialStartedAtMs: Long,
    val trialEndsAtMs: Long,
    val isPremium: Boolean
)
