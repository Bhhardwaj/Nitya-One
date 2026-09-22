package com.nityaone.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nityaone.app.data.auth.FirebaseAuthRepository
import com.nityaone.app.data.preferences.UserPreferencesRepository
import com.nityaone.app.data.profile.FirestoreProfileRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class PersonalizationStep(val stepNumber: Int) {
    object Intro : PersonalizationStep(1)
    object FocusAreas : PersonalizationStep(2)
    object DailyRhythm : PersonalizationStep(3)
    object PersonalStyle : PersonalizationStep(4)
    object Ready : PersonalizationStep(5)
}

data class PersonalizationUiState(
    val currentStep: PersonalizationStep = PersonalizationStep.Intro,
    val preferredName: String = "",
    val selectedFocusAreas: Set<String> = emptySet(),
    val wakeTime: String = "06:30",
    val sleepTime: String = "23:00",
    val planningTime: String = "08:00",
    val communicationStyle: String = "Balanced",
    val reminderStyle: String = "Normal",
    val preferredLanguage: String = "English",
    val isSaving: Boolean = false,
    val errorMessage: String? = null
)

class PersonalizationViewModel(application: Application) : AndroidViewModel(application) {

    private val authRepo = FirebaseAuthRepository(application)
    private val profileRepo = FirestoreProfileRepository(application)
    private val prefsRepo = UserPreferencesRepository(application)

    private val _uiState = MutableStateFlow(PersonalizationUiState())
    val uiState: StateFlow<PersonalizationUiState> = _uiState.asStateFlow()

    private val _completeEvent = MutableSharedFlow<Unit>()
    val completeEvent: SharedFlow<Unit> = _completeEvent.asSharedFlow()

    init {
        // Pre-fill preferred name from auth user where available
        authRepo.currentUser?.let { user ->
            if (user.displayName.isNotBlank()) {
                _uiState.value = _uiState.value.copy(preferredName = user.displayName)
            }
        }
    }

    fun setPreferredName(name: String) {
        _uiState.value = _uiState.value.copy(preferredName = name)
    }

    fun toggleFocusArea(area: String) {
        val current = _uiState.value.selectedFocusAreas.toMutableSet()
        if (current.contains(area)) {
            current.remove(area)
        } else {
            current.add(area)
        }
        _uiState.value = _uiState.value.copy(selectedFocusAreas = current)
    }

    fun setWakeTime(time: String) {
        _uiState.value = _uiState.value.copy(wakeTime = time)
    }

    fun setSleepTime(time: String) {
        _uiState.value = _uiState.value.copy(sleepTime = time)
    }

    fun setPlanningTime(time: String) {
        _uiState.value = _uiState.value.copy(planningTime = time)
    }

    fun setCommunicationStyle(style: String) {
        _uiState.value = _uiState.value.copy(communicationStyle = style)
    }

    fun setReminderStyle(style: String) {
        _uiState.value = _uiState.value.copy(reminderStyle = style)
    }

    fun setPreferredLanguage(language: String) {
        _uiState.value = _uiState.value.copy(preferredLanguage = language)
    }

    fun nextStep() {
        val next = when (_uiState.value.currentStep) {
            PersonalizationStep.Intro -> PersonalizationStep.FocusAreas
            PersonalizationStep.FocusAreas -> PersonalizationStep.DailyRhythm
            PersonalizationStep.DailyRhythm -> PersonalizationStep.PersonalStyle
            PersonalizationStep.PersonalStyle -> PersonalizationStep.Ready
            PersonalizationStep.Ready -> PersonalizationStep.Ready
        }
        _uiState.value = _uiState.value.copy(currentStep = next)
    }

    fun previousStep() {
        val prev = when (_uiState.value.currentStep) {
            PersonalizationStep.Intro -> PersonalizationStep.Intro
            PersonalizationStep.FocusAreas -> PersonalizationStep.Intro
            PersonalizationStep.DailyRhythm -> PersonalizationStep.FocusAreas
            PersonalizationStep.PersonalStyle -> PersonalizationStep.DailyRhythm
            PersonalizationStep.Ready -> PersonalizationStep.PersonalStyle
        }
        _uiState.value = _uiState.value.copy(currentStep = prev)
    }

    fun completePersonalization() {
        val user = authRepo.currentUser
        val uid = user?.uid ?: ""
        val state = _uiState.value

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null)

            // 1. Save to cloud Firestore
            if (uid.isNotBlank()) {
                profileRepo.savePersonalization(
                    uid = uid,
                    displayName = state.preferredName.ifBlank { user?.displayName ?: "User" },
                    focusAreas = state.selectedFocusAreas.toList(),
                    wakeTime = state.wakeTime,
                    sleepTime = state.sleepTime,
                    planningTime = state.planningTime,
                    communicationStyle = state.communicationStyle,
                    reminderStyle = state.reminderStyle,
                    preferredLanguage = state.preferredLanguage
                )
            }

            // 2. Cache in local DataStore
            prefsRepo.setPersonalizationCompleted(true)
            prefsRepo.updateCachedProfile(
                uid = uid,
                displayName = state.preferredName.ifBlank { user?.displayName ?: "User" },
                email = user?.email ?: "",
                photoUrl = user?.photoUrl,
                focusAreas = state.selectedFocusAreas.toList(),
                wakeTime = state.wakeTime,
                sleepTime = state.sleepTime,
                planningTime = state.planningTime,
                communicationStyle = state.communicationStyle,
                reminderStyle = state.reminderStyle,
                preferredLanguage = state.preferredLanguage,
                personalizationCompleted = true,
                trialStartedAtMs = 0L, // Leave untouched
                trialEndsAtMs = 0L, // Leave untouched
                isPremium = false
            )

            _uiState.value = _uiState.value.copy(isSaving = false)
            _completeEvent.emit(Unit)
        }
    }
}
