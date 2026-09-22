package com.nityaone.app

import com.nityaone.app.models.SubscriptionTier
import com.nityaone.app.models.TrialInfo
import com.nityaone.app.models.TrialState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase2TrialLogicTest {

    private val dayInMs = 24L * 60 * 60 * 1000L

    @Test
    fun `trial is active when current time is within 7 days`() {
        val startedAtMs = 1000000000000L
        val currentTimeMs = startedAtMs + (2 * dayInMs) // 2 days in

        val trialInfo = TrialInfo.calculate(startedAtMs, currentTimeMs)

        assertEquals(TrialState.ACTIVE, trialInfo.state)
        assertEquals(SubscriptionTier.STARTER, trialInfo.currentTier)
        assertTrue(trialInfo.isTrialActive)
        assertTrue(trialInfo.canUsePremiumFeatures)
        assertEquals(5, trialInfo.daysRemaining)
    }

    @Test
    fun `trial is expired when current time exceeds 7 days`() {
        val startedAtMs = 1000000000000L
        val currentTimeMs = startedAtMs + (8 * dayInMs) // 8 days later

        val trialInfo = TrialInfo.calculate(startedAtMs, currentTimeMs)

        assertEquals(TrialState.EXPIRED, trialInfo.state)
        assertEquals(SubscriptionTier.FREE_LITE, trialInfo.currentTier)
        assertFalse(trialInfo.isTrialActive)
        assertFalse(trialInfo.canUsePremiumFeatures)
        assertEquals(0, trialInfo.daysRemaining)
    }

    @Test
    fun `premium override takes precedence regardless of trial duration`() {
        val startedAtMs = 1000000000000L
        val currentTimeMs = startedAtMs + (30 * dayInMs)

        val trialInfo = TrialInfo.calculate(startedAtMs, currentTimeMs, isPremiumOverride = true)

        assertEquals(SubscriptionTier.PREMIUM, trialInfo.currentTier)
        assertTrue(trialInfo.canUsePremiumFeatures)
    }

    @Test
    fun `new account starts with 7 full days of starter trial`() {
        val currentTimeMs = System.currentTimeMillis()
        val trialInfo = TrialInfo.calculate(startedAtMs = 0L, currentTimeMs = currentTimeMs)

        assertEquals(TrialState.ACTIVE, trialInfo.state)
        assertEquals(SubscriptionTier.STARTER, trialInfo.currentTier)
        assertEquals(7, trialInfo.daysRemaining)
        assertTrue(trialInfo.isTrialActive)
    }
}
