package com.nityaone.app.models

enum class SubscriptionTier(val label: String) {
    STARTER("Starter Trial"),
    FREE_LITE("Free Lite"),
    PREMIUM("Premium")
}

enum class TrialState {
    ACTIVE,
    EXPIRED,
    NOT_APPLICABLE
}

data class TrialInfo(
    val state: TrialState = TrialState.ACTIVE,
    val currentTier: SubscriptionTier = SubscriptionTier.STARTER,
    val trialStartedAtMs: Long = 0L,
    val trialEndsAtMs: Long = 0L,
    val daysRemaining: Int = 7,
    val hoursRemaining: Int = 0,
    val isTrialActive: Boolean = true,
    val canUsePremiumFeatures: Boolean = true
) {
    companion object {
        const val TRIAL_DURATION_DAYS = 7
        const val DAY_IN_MS = 24L * 60 * 60 * 1000L
        const val HOUR_IN_MS = 60L * 60 * 1000L

        fun calculate(startedAtMs: Long, currentTimeMs: Long, isPremiumOverride: Boolean = false): TrialInfo {
            if (isPremiumOverride) {
                return TrialInfo(
                    state = TrialState.NOT_APPLICABLE,
                    currentTier = SubscriptionTier.PREMIUM,
                    trialStartedAtMs = startedAtMs,
                    trialEndsAtMs = startedAtMs + (TRIAL_DURATION_DAYS * DAY_IN_MS),
                    daysRemaining = 0,
                    hoursRemaining = 0,
                    isTrialActive = false,
                    canUsePremiumFeatures = true
                )
            }

            if (startedAtMs <= 0L) {
                // New or uninitialized: 7-day default
                return TrialInfo(
                    state = TrialState.ACTIVE,
                    currentTier = SubscriptionTier.STARTER,
                    trialStartedAtMs = currentTimeMs,
                    trialEndsAtMs = currentTimeMs + (TRIAL_DURATION_DAYS * DAY_IN_MS),
                    daysRemaining = TRIAL_DURATION_DAYS,
                    hoursRemaining = 0,
                    isTrialActive = true,
                    canUsePremiumFeatures = true
                )
            }

            val endsAtMs = startedAtMs + (TRIAL_DURATION_DAYS * DAY_IN_MS)
            val diffMs = endsAtMs - currentTimeMs

            return if (diffMs > 0) {
                val daysRemaining = (diffMs / DAY_IN_MS).toInt()
                val hoursRemaining = ((diffMs % DAY_IN_MS) / HOUR_IN_MS).toInt()
                TrialInfo(
                    state = TrialState.ACTIVE,
                    currentTier = SubscriptionTier.STARTER,
                    trialStartedAtMs = startedAtMs,
                    trialEndsAtMs = endsAtMs,
                    daysRemaining = daysRemaining,
                    hoursRemaining = hoursRemaining,
                    isTrialActive = true,
                    canUsePremiumFeatures = true
                )
            } else {
                TrialInfo(
                    state = TrialState.EXPIRED,
                    currentTier = SubscriptionTier.FREE_LITE,
                    trialStartedAtMs = startedAtMs,
                    trialEndsAtMs = endsAtMs,
                    daysRemaining = 0,
                    hoursRemaining = 0,
                    isTrialActive = false,
                    canUsePremiumFeatures = false
                )
            }
        }
    }
}
