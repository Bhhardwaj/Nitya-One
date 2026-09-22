package com.nityaone.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nityaone.app.data.auth.AuthRepository
import com.nityaone.app.data.auth.AuthUser
import com.nityaone.app.data.auth.FirebaseAuthRepository
import com.nityaone.app.data.preferences.UserPreferencesRepository
import com.nityaone.app.data.profile.FirestoreProfileRepository
import com.nityaone.app.data.subscription.SubscriptionRepository
import com.nityaone.app.models.SubscriptionTier
import com.nityaone.app.models.TrialInfo
import com.nityaone.app.models.UserProfile
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel @JvmOverloads constructor(
    application: Application,
    customAuthRepo: AuthRepository? = null,
    customProfileRepo: FirestoreProfileRepository? = null
) : AndroidViewModel(application) {

    private val authRepo: AuthRepository = customAuthRepo ?: FirebaseAuthRepository(application)
    private val profileRepo: FirestoreProfileRepository = customProfileRepo ?: FirestoreProfileRepository(application)
    private val prefsRepo = UserPreferencesRepository(application)
    private val subRepo = SubscriptionRepository()

    private val _userProfile = MutableStateFlow(UserProfile())
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    private val _trialInfo = MutableStateFlow(
        TrialInfo.calculate(System.currentTimeMillis(), System.currentTimeMillis())
    )
    val trialInfo: StateFlow<TrialInfo> = _trialInfo.asStateFlow()

    val isDarkMode: StateFlow<Boolean?> = prefsRepo.darkModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val voicePreferences: StateFlow<com.nityaone.app.voice.VoicePreferences> = prefsRepo.voicePreferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), com.nityaone.app.voice.VoicePreferences())

    private val _signOutEvent = MutableSharedFlow<Unit>()
    val signOutEvent: SharedFlow<Unit> = _signOutEvent.asSharedFlow()

    init {
        loadUserProfile()
    }

    fun loadUserProfile() {
        val user = authRepo.currentUser
        if (user == null) {
            // Guest fallback
            _userProfile.value = UserProfile(
                displayName = "Guest User",
                email = "guest@nityaone.app",
                plan = "starter"
            )
            _trialInfo.value = TrialInfo.calculate(0L, System.currentTimeMillis())
            return
        }

        viewModelScope.launch {
            // 1. Immediately emit cached profile from DataStore for instant offline render
            prefsRepo.cachedProfileFlow.collect { cached ->
                if (cached.uid == user.uid || cached.uid.isEmpty()) {
                    _userProfile.value = UserProfile(
                        uid = user.uid,
                        displayName = cached.displayName.ifBlank { user.displayName },
                        email = cached.email.ifBlank { user.email },
                        photoUrl = cached.photoUrl ?: user.photoUrl,
                        phoneNumber = user.phoneNumber ?: cached.phoneNumber,
                        phoneVerified = user.isPhoneVerified || cached.phoneVerified,
                        authProviders = (user.providers + cached.authProviders).distinct(),
                        focusAreas = cached.focusAreas,
                        wakeTime = cached.wakeTime,
                        sleepTime = cached.sleepTime,
                        planningTime = cached.planningTime,
                        communicationStyle = cached.communicationStyle,
                        reminderStyle = cached.reminderStyle,
                        preferredLanguage = cached.preferredLanguage,
                        personalizationCompleted = cached.personalizationCompleted,
                        trialStartedAtMs = cached.trialStartedAtMs,
                        trialEndsAtMs = cached.trialEndsAtMs,
                        isPremium = cached.isPremium
                    )

                    val tInfo = TrialInfo.calculate(
                        startedAtMs = cached.trialStartedAtMs,
                        currentTimeMs = System.currentTimeMillis(),
                        isPremiumOverride = cached.isPremium
                    )
                    _trialInfo.value = tInfo
                }
            }
        }

        // 2. Fetch authoritative profile from Firestore in background (cloud only where useful)
        viewModelScope.launch {
            val result = profileRepo.getUserProfile(user.uid)
            val profile = result.getOrNull()
            if (profile != null) {
                val mergedPhone = user.phoneNumber ?: profile.phoneNumber ?: _userProfile.value.phoneNumber
                val mergedVerified = user.isPhoneVerified || profile.phoneVerified || _userProfile.value.phoneVerified
                val mergedProviders = (user.providers + profile.authProviders + _userProfile.value.authProviders).distinct()
                val updatedProfile = profile.copy(
                    phoneNumber = mergedPhone,
                    phoneVerified = mergedVerified,
                    authProviders = mergedProviders
                )
                _userProfile.value = updatedProfile
                val tInfo = TrialInfo.calculate(
                    startedAtMs = profile.trialStartedAtMs,
                    currentTimeMs = System.currentTimeMillis(),
                    isPremiumOverride = profile.isPremium
                )
                _trialInfo.value = tInfo

                // Update local DataStore cache
                prefsRepo.updateCachedProfile(
                    uid = updatedProfile.uid,
                    displayName = updatedProfile.displayName,
                    email = updatedProfile.email,
                    photoUrl = updatedProfile.photoUrl,
                    focusAreas = updatedProfile.focusAreas,
                    wakeTime = updatedProfile.wakeTime,
                    sleepTime = updatedProfile.sleepTime,
                    planningTime = updatedProfile.planningTime,
                    communicationStyle = updatedProfile.communicationStyle,
                    reminderStyle = updatedProfile.reminderStyle,
                    preferredLanguage = updatedProfile.preferredLanguage,
                    personalizationCompleted = updatedProfile.personalizationCompleted,
                    trialStartedAtMs = updatedProfile.trialStartedAtMs,
                    trialEndsAtMs = updatedProfile.trialEndsAtMs,
                    isPremium = updatedProfile.isPremium,
                    phoneNumber = mergedPhone,
                    phoneVerified = mergedVerified,
                    authProviders = mergedProviders
                )
            }
        }
    }

    fun setDarkMode(dark: Boolean?) {
        viewModelScope.launch {
            prefsRepo.setDarkMode(dark)
        }
    }

    fun setVoiceResponsesEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setVoiceResponsesEnabled(enabled)
        }
    }

    fun setVoiceAutoSend(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setVoiceAutoSend(enabled)
        }
    }

    fun setSpeechRate(rate: com.nityaone.app.voice.SpeechRate) {
        viewModelScope.launch {
            prefsRepo.setSpeechRate(rate)
        }
    }

    fun setSpeakReminders(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setSpeakReminders(enabled)
        }
    }

    fun setRecognitionLanguage(lang: com.nityaone.app.voice.RecognitionLanguage) {
        viewModelScope.launch {
            prefsRepo.setRecognitionLanguage(lang)
        }
    }

    fun setVoiceQuietHours(enabled: Boolean, start: String, end: String) {
        viewModelScope.launch {
            prefsRepo.setVoiceQuietHours(enabled, start, end)
        }
    }

    fun updatePreferences(style: String, reminder: String, language: String) {
        val uid = _userProfile.value.uid
        _userProfile.value = _userProfile.value.copy(
            communicationStyle = style,
            reminderStyle = reminder,
            preferredLanguage = language
        )
        viewModelScope.launch {
            if (uid.isNotBlank()) {
                profileRepo.updatePreferences(uid, style, reminder, language)
            }
            prefsRepo.updateCachedProfile(
                uid = _userProfile.value.uid,
                displayName = _userProfile.value.displayName,
                email = _userProfile.value.email,
                photoUrl = _userProfile.value.photoUrl,
                focusAreas = _userProfile.value.focusAreas,
                wakeTime = _userProfile.value.wakeTime,
                sleepTime = _userProfile.value.sleepTime,
                planningTime = _userProfile.value.planningTime,
                communicationStyle = style,
                reminderStyle = reminder,
                preferredLanguage = language,
                personalizationCompleted = _userProfile.value.personalizationCompleted,
                trialStartedAtMs = _userProfile.value.trialStartedAtMs,
                trialEndsAtMs = _userProfile.value.trialEndsAtMs,
                isPremium = _userProfile.value.isPremium
            )
        }
    }

    fun signOut() {
        viewModelScope.launch {
            authRepo.signOut()
            prefsRepo.clearSessionCache()
            _userProfile.value = UserProfile(displayName = "Guest User", email = "guest@nityaone.app")
            _trialInfo.value = TrialInfo.calculate(0L, System.currentTimeMillis())
            _signOutEvent.emit(Unit)
        }
    }
}
