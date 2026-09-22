package com.nityaone.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nityaone.app.data.auth.AuthRepository
import com.nityaone.app.data.auth.FirebaseAuthRepository
import com.nityaone.app.data.preferences.UserPreferencesRepository
import com.nityaone.app.data.profile.FirestoreProfileRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

sealed class StartupDestination {
    object Loading : StartupDestination()
    object Onboarding : StartupDestination()
    object Auth : StartupDestination()
    object PhoneVerification : StartupDestination()
    object Personalization : StartupDestination()
    object MainApp : StartupDestination()
}

class SplashViewModel @JvmOverloads constructor(
    application: Application,
    customAuthRepo: AuthRepository? = null,
    customProfileRepo: FirestoreProfileRepository? = null,
    customPrefsRepo: UserPreferencesRepository? = null
) : AndroidViewModel(application) {

    private val authRepo: AuthRepository = customAuthRepo ?: FirebaseAuthRepository(application)
    private val prefsRepo: UserPreferencesRepository = customPrefsRepo ?: UserPreferencesRepository(application)
    private val profileRepo: FirestoreProfileRepository = customProfileRepo ?: FirestoreProfileRepository(application)

    private val _startupDestination = MutableStateFlow<StartupDestination>(StartupDestination.Loading)
    val startupDestination: StateFlow<StartupDestination> = _startupDestination.asStateFlow()

    suspend fun evaluateSessionDirect() {
        // Check onboarding state first
        val onboardingCompleted = prefsRepo.onboardingCompletedFlow.first()
        if (!onboardingCompleted) {
            _startupDestination.value = StartupDestination.Onboarding
            return
        }

        // 1. Session Check: Not Authenticated -> Authentication
        val user = authRepo.currentUser
        if (user == null) {
            _startupDestination.value = StartupDestination.Auth
            return
        }

        // 2. Mandatory Phone Check: Authenticated but phone number not verified/linked -> Mandatory Phone Verification
        val hasVerifiedPhone = authRepo.hasVerifiedPhone()
        if (!hasVerifiedPhone) {
            _startupDestination.value = StartupDestination.PhoneVerification
            return
        }

        // 3. Personalization Check: Authenticated + Phone Verified but personalization incomplete -> Personalization
        val localCached = prefsRepo.cachedProfileFlow.first()
        if (localCached.personalizationCompleted) {
            _startupDestination.value = StartupDestination.MainApp
            return
        }

        // If local cache says incomplete, verify with cloud Firestore
        val cloudProfile = profileRepo.getUserProfile(user.uid).getOrNull()
        if (cloudProfile != null && cloudProfile.personalizationCompleted) {
            prefsRepo.setPersonalizationCompleted(true)
            _startupDestination.value = StartupDestination.MainApp
        } else {
            _startupDestination.value = StartupDestination.Personalization
        }
    }

    fun evaluateSession(): Job = viewModelScope.launch {
        evaluateSessionDirect()
    }
}
