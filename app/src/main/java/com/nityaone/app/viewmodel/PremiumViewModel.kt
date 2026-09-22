package com.nityaone.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nityaone.app.data.auth.FirebaseAuthRepository
import com.nityaone.app.data.preferences.UserPreferencesRepository
import com.nityaone.app.data.profile.FirestoreProfileRepository
import com.nityaone.app.models.SubscriptionTier
import com.nityaone.app.models.TrialInfo
import com.nityaone.app.models.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PremiumViewModel(application: Application) : AndroidViewModel(application) {

    private val authRepo = FirebaseAuthRepository(application)
    private val profileRepo = FirestoreProfileRepository(application)
    private val prefsRepo = UserPreferencesRepository(application)

    private val _trialInfo = MutableStateFlow(
        TrialInfo.calculate(System.currentTimeMillis(), System.currentTimeMillis())
    )
    val trialInfo: StateFlow<TrialInfo> = _trialInfo.asStateFlow()

    init {
        loadSubscriptionState()
    }

    fun loadSubscriptionState() {
        viewModelScope.launch {
            val cached = prefsRepo.cachedProfileFlow.first()
            _trialInfo.value = TrialInfo.calculate(
                startedAtMs = cached.trialStartedAtMs,
                currentTimeMs = System.currentTimeMillis(),
                isPremiumOverride = cached.isPremium
            )

            val user = authRepo.currentUser
            if (user != null) {
                val cloudProfile = profileRepo.getUserProfile(user.uid).getOrNull()
                if (cloudProfile != null) {
                    _trialInfo.value = TrialInfo.calculate(
                        startedAtMs = cloudProfile.trialStartedAtMs,
                        currentTimeMs = System.currentTimeMillis(),
                        isPremiumOverride = cloudProfile.isPremium
                    )
                }
            }
        }
    }
}
