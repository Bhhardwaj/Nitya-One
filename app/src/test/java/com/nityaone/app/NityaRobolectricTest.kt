package com.nityaone.app

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.nityaone.app.data.auth.AuthUser
import com.nityaone.app.data.auth.FakeAuthRepository
import com.nityaone.app.data.auth.PhoneAuthUtils
import com.nityaone.app.data.preferences.UserPreferencesRepository
import com.nityaone.app.viewmodel.SplashViewModel
import com.nityaone.app.viewmodel.StartupDestination
import com.nityaone.app.viewmodel.TodayViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NityaRobolectricTest {

    @Test
    fun `verify app name resource`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val appName = app.getString(R.string.app_name)
        assertEquals("Nitya One", appName)
    }

    @Test
    fun `verify today view model initial state`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = TodayViewModel(app)
        assertNotNull(viewModel.greeting.value)
        assertEquals(0, viewModel.insightAttentionCount.value)
        assertEquals(0, viewModel.timelineItems.value.size)
    }

    @Test
    fun `verify all view models can be created via ViewModelProvider`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val factory = androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.getInstance(app)
        val wellnessVm = factory.create(com.nityaone.app.viewmodel.WellnessViewModel::class.java)
        assertNotNull(wellnessVm)
        val todayVm = factory.create(com.nityaone.app.viewmodel.TodayViewModel::class.java)
        assertNotNull(todayVm)
        val planVm = factory.create(com.nityaone.app.viewmodel.PlanViewModel::class.java)
        assertNotNull(planVm)
        val progressVm = factory.create(com.nityaone.app.viewmodel.ProgressViewModel::class.java)
        assertNotNull(progressVm)
    }

    @Test
    fun `verify phone number normalization and validation`() {
        // India (+91)
        val normalizedIn = PhoneAuthUtils.normalizeToE164("+91", "98765 43210")
        assertEquals("+919876543210", normalizedIn)
        assertNull(PhoneAuthUtils.isValidPhoneNumber("+91", "9876543210"))
        assertNotNull(PhoneAuthUtils.isValidPhoneNumber("+91", "123")) // Too short

        // US (+1)
        val normalizedUs = PhoneAuthUtils.normalizeToE164("+1", "(202) 555-0123")
        assertEquals("+12025550123", normalizedUs)
        assertNull(PhoneAuthUtils.isValidPhoneNumber("+1", "2025550123"))

        // UAE (+971)
        val normalizedUae = PhoneAuthUtils.normalizeToE164("+971", "50 123 4567")
        assertEquals("+971501234567", normalizedUae)
    }

    @Test
    fun `verify phone number masking for OTP and Profile display`() {
        val otpMask = PhoneAuthUtils.maskPhoneForOtp("+919876543210")
        assertEquals("+91 ••••••3210", otpMask)

        val profileMask = PhoneAuthUtils.maskPhoneForProfile("+919876543210")
        assertEquals("+91 98••• ••210", profileMask)
    }

    @Test
    fun `verify mandatory phone verification in Splash startup flow`() = runTest {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val prefs = UserPreferencesRepository(app)
        prefs.setOnboardingCompleted(true)

        // 1. Not Authenticated -> Auth
        val unauthRepo = FakeAuthRepository(initialUser = null)
        val unauthSplash = SplashViewModel(
            application = app,
            customAuthRepo = unauthRepo,
            customPrefsRepo = prefs
        )
        unauthSplash.evaluateSessionDirect()
        assertEquals(StartupDestination.Auth, unauthSplash.startupDestination.value)

        // 2. Authenticated with Google/Email but phone not verified -> PhoneVerification
        val googleUserWithoutPhone = AuthUser(
            uid = "test_google_uid",
            email = "test@example.com",
            displayName = "Test User",
            phoneNumber = null,
            isPhoneVerified = false,
            providers = listOf("google.com")
        )
        val authNoPhoneRepo = FakeAuthRepository(initialUser = googleUserWithoutPhone)
        assertFalse(authNoPhoneRepo.hasVerifiedPhone())

        val unverifiedPhoneSplash = SplashViewModel(
            application = app,
            customAuthRepo = authNoPhoneRepo,
            customPrefsRepo = prefs
        )
        unverifiedPhoneSplash.evaluateSessionDirect()
        assertEquals(StartupDestination.PhoneVerification, unverifiedPhoneSplash.startupDestination.value)

        // 3. Authenticated + Phone Verified -> MainApp (or Personalization if incomplete)
        val verifiedPhoneUser = AuthUser(
            uid = "test_verified_uid",
            email = "verified@example.com",
            displayName = "Verified User",
            phoneNumber = "+919876543210",
            isPhoneVerified = true,
            providers = listOf("google.com", "phone")
        )
        val verifiedRepo = FakeAuthRepository(initialUser = verifiedPhoneUser)
        assertTrue(verifiedRepo.hasVerifiedPhone())

        prefs.setPersonalizationCompleted(true)
        val readySplash = SplashViewModel(
            application = app,
            customAuthRepo = verifiedRepo,
            customPrefsRepo = prefs
        )
        readySplash.evaluateSessionDirect()
        assertEquals(StartupDestination.MainApp, readySplash.startupDestination.value)
    }

    @Test
    fun `verify phone linking flow in FakeAuthRepository`() = runTest {
        val initialUser = AuthUser(
            uid = "user_123",
            email = "john@example.com",
            displayName = "John",
            phoneNumber = null,
            isPhoneVerified = false,
            providers = listOf("password")
        )
        val repo = FakeAuthRepository(initialUser = initialUser)
        assertFalse(repo.hasVerifiedPhone())

        // Send OTP
        repo.sendPhoneOtp(
            activity = null,
            phoneNumberE164 = "+919876543210",
            forceResendingToken = null,
            onVerificationCompleted = {},
            onVerificationFailed = {},
            onCodeSent = { _, _ -> }
        )

        // Link with OTP
        val linkResult = repo.linkPhoneWithOtp("dummy_v_id", "123456")
        assertTrue(linkResult is com.nityaone.app.data.auth.AuthResult.Success)
        val linkedUser = (linkResult as com.nityaone.app.data.auth.AuthResult.Success).user
        assertEquals("+919876543210", linkedUser.phoneNumber)
        assertTrue(linkedUser.isPhoneVerified)
        assertTrue(linkedUser.providers.contains("phone"))
        assertTrue(repo.hasVerifiedPhone())
    }

    @Test
    fun `verify phone auth flow and session state management in AuthRepository`() = runTest {
        val repo = FakeAuthRepository(initialUser = null)
        assertFalse(repo.isAuthenticated)
        assertNull(repo.currentUser)

        // 1. sendPhoneOtp records phone number and creates verification ID
        repo.sendPhoneOtp(
            activity = null,
            phoneNumberE164 = "+919876543210",
            forceResendingToken = null,
            onVerificationCompleted = {},
            onVerificationFailed = {},
            onCodeSent = { _, _ -> }
        )
        assertEquals("+919876543210", repo.lastSentPhoneNumber)
        assertNotNull(repo.lastSentVerificationId)

        // 2. verifyPhoneOtp for new phone session
        val authResult = repo.verifyPhoneOtp(repo.lastSentVerificationId!!, "123456")
        assertTrue(authResult is com.nityaone.app.data.auth.AuthResult.Success)
        assertTrue(repo.isAuthenticated)
        assertNotNull(repo.currentUser)
        assertEquals("+919876543210", repo.currentUser?.phoneNumber)
        assertTrue(repo.hasVerifiedPhone())

        // 3. reloadUser updates session state successfully
        val reloadResult = repo.reloadUser()
        assertTrue(reloadResult.isSuccess)
        assertEquals(repo.currentUser?.uid, reloadResult.getOrNull()?.uid)

        // 4. Session state management: signOut resets session and auth state
        repo.signOut()
        assertFalse(repo.isAuthenticated)
        assertNull(repo.currentUser)
        assertFalse(repo.hasVerifiedPhone())
    }
}
