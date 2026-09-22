package com.nityaone.app.data.subscription

import com.nityaone.app.models.SubscriptionTier
import com.nityaone.app.models.TrialInfo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class SubscriptionRepository {

    private val _trialInfo = MutableStateFlow(
        TrialInfo.calculate(
            startedAtMs = System.currentTimeMillis(),
            currentTimeMs = System.currentTimeMillis(),
            isPremiumOverride = false
        )
    )
    val trialInfo: Flow<TrialInfo> = _trialInfo.asStateFlow()

    fun updateTrial(startedAtMs: Long, isPremium: Boolean) {
        val calculated = TrialInfo.calculate(
            startedAtMs = startedAtMs,
            currentTimeMs = System.currentTimeMillis(),
            isPremiumOverride = isPremium
        )
        _trialInfo.value = calculated
    }

    fun getCurrentTrialInfo(): TrialInfo = _trialInfo.value
}
