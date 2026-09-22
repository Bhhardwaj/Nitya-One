package com.nityaone.app.viewmodel

import android.app.Activity
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthProvider
import com.nityaone.app.data.auth.AuthRepository
import com.nityaone.app.data.auth.AuthResult
import com.nityaone.app.data.auth.AuthState
import com.nityaone.app.data.auth.AuthUser
import com.nityaone.app.data.auth.FirebaseAuthRepository
import com.nityaone.app.data.auth.PhoneAuthUtils
import com.nityaone.app.data.preferences.UserPreferencesRepository
import com.nityaone.app.data.profile.FirestoreProfileRepository
import com.nityaone.app.data.subscription.SubscriptionRepository
import com.nityaone.app.models.UserProfile
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class AuthUiState {
    object Idle : AuthUiState()
    object Loading : AuthUiState()
    data class Error(val message: String) : AuthUiState()
    data class PasswordResetSent(val email: String) : AuthUiState()
}

sealed class AuthEvent {
    data class ShowToast(val message: String) : AuthEvent()
    object NavigateToPhoneVerification : AuthEvent()
    object NavigateToPersonalization : AuthEvent()
    object NavigateToMainApp : AuthEvent()
}

class AuthViewModel @JvmOverloads constructor(
    application: Application,
    customAuthRepo: AuthRepository? = null,
    customProfileRepo: FirestoreProfileRepository? = null
) : AndroidViewModel(application) {

    private val authRepo: AuthRepository = customAuthRepo ?: FirebaseAuthRepository(application)
    private val profileRepo: FirestoreProfileRepository = customProfileRepo ?: FirestoreProfileRepository(application)
    private val prefsRepo = UserPreferencesRepository(application)
    private val subRepo = SubscriptionRepository()

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _authState = MutableStateFlow<AuthState>(AuthState.PhoneEntry())
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _authEvent = MutableSharedFlow<AuthEvent>()
    val authEvent: SharedFlow<AuthEvent> = _authEvent.asSharedFlow()

    val currentUser: StateFlow<AuthUser?> = authRepo.authStateFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, authRepo.currentUser)

    // Form states
    private val _countryCode = MutableStateFlow("+91")
    val countryCode: StateFlow<String> = _countryCode.asStateFlow()

    private val _phoneNumber = MutableStateFlow("")
    val phoneNumber: StateFlow<String> = _phoneNumber.asStateFlow()

    private val _phoneError = MutableStateFlow<String?>(null)
    val phoneError: StateFlow<String?> = _phoneError.asStateFlow()

    private val _otpInput = MutableStateFlow("")
    val otpInput: StateFlow<String> = _otpInput.asStateFlow()

    private val _otpError = MutableStateFlow<String?>(null)
    val otpError: StateFlow<String?> = _otpError.asStateFlow()

    private val _resendCooldownSeconds = MutableStateFlow(0)
    val resendCooldownSeconds: StateFlow<Int> = _resendCooldownSeconds.asStateFlow()

    private var activeVerificationId: String? = null
    private var resendToken: PhoneAuthProvider.ForceResendingToken? = null
    private var cooldownJob: Job? = null
    private var activeNormalizedPhone: String = ""

    fun onPhoneChanged(number: String) {
        _phoneNumber.value = number
        _phoneError.value = null
    }

    fun onCountryCodeSelected(code: String) {
        _countryCode.value = code
        _phoneError.value = null
    }

    fun onOtpChanged(otp: String) {
        _otpInput.value = otp.filter { it.isDigit() }.take(6)
        _otpError.value = null
    }

    fun clearError() {
        _phoneError.value = null
        _otpError.value = null
        _uiState.value = AuthUiState.Idle
    }

    fun changePhoneNumber() {
        _otpInput.value = ""
        _otpError.value = null
        activeVerificationId = null
        _authState.value = AuthState.PhoneEntry(
            countryCode = _countryCode.value,
            rawNumber = _phoneNumber.value
        )
    }

    fun sendPhoneOtp(activity: Activity?, isLinking: Boolean = false) {
        val raw = _phoneNumber.value.trim()
        val dial = _countryCode.value.trim()
        val validationErr = PhoneAuthUtils.isValidPhoneNumber(dial, raw)
        if (validationErr != null) {
            _phoneError.value = validationErr
            _uiState.value = AuthUiState.Error(validationErr)
            return
        }

        val e164 = PhoneAuthUtils.normalizeToE164(dial, raw)
        activeNormalizedPhone = e164
        _uiState.value = AuthUiState.Loading
        _phoneError.value = null
        _otpError.value = null

        authRepo.sendPhoneOtp(
            activity = activity,
            phoneNumberE164 = e164,
            forceResendingToken = null,
            onVerificationCompleted = { credential ->
                handleAutoPhoneVerification(credential, isLinking)
            },
            onVerificationFailed = { exception ->
                val errorMsg = exception.localizedMessage ?: "Failed to send verification code. Please check the number."
                _phoneError.value = errorMsg
                _uiState.value = AuthUiState.Error(errorMsg)
            },
            onCodeSent = { verificationId, token ->
                activeVerificationId = verificationId
                resendToken = token
                _uiState.value = AuthUiState.Idle
                val masked = PhoneAuthUtils.maskPhoneForOtp(e164)
                _authState.value = AuthState.OtpSent(
                    phoneNumber = e164,
                    maskedPhone = masked,
                    verificationId = verificationId,
                    resendCooldownSeconds = 30,
                    canResend = false,
                    isLinking = isLinking
                )
                startResendCooldown(30)
            }
        )
    }

    fun resendPhoneOtp(activity: Activity?, isLinking: Boolean = false) {
        if (_resendCooldownSeconds.value > 0) return
        val e164 = activeNormalizedPhone.ifBlank {
            PhoneAuthUtils.normalizeToE164(_countryCode.value, _phoneNumber.value)
        }
        if (e164.isBlank()) return

        _uiState.value = AuthUiState.Loading
        authRepo.sendPhoneOtp(
            activity = activity,
            phoneNumberE164 = e164,
            forceResendingToken = resendToken,
            onVerificationCompleted = { credential ->
                handleAutoPhoneVerification(credential, isLinking)
            },
            onVerificationFailed = { exception ->
                val errorMsg = exception.localizedMessage ?: "Could not resend verification code."
                _otpError.value = errorMsg
                _uiState.value = AuthUiState.Error(errorMsg)
            },
            onCodeSent = { verificationId, token ->
                activeVerificationId = verificationId
                resendToken = token
                _uiState.value = AuthUiState.Idle
                _otpError.value = null
                startResendCooldown(30)
            }
        )
    }

    fun verifyPhoneOtp(isLinking: Boolean = false) {
        val otp = _otpInput.value.trim()
        if (otp.length < 6) {
            _otpError.value = "Please enter the complete 6-digit verification code."
            return
        }
        val vId = activeVerificationId
        if (vId.isNullOrBlank()) {
            _otpError.value = "Verification session expired. Please request a new code."
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            _otpError.value = null

            val result = authRepo.verifyPhoneOtp(vId, otp, isLinking = isLinking)

            when (result) {
                is AuthResult.Success -> {
                    handleSuccessfulAuth(result.user, isNewUser = result.isNewUser)
                }
                is AuthResult.Error -> {
                    _otpError.value = result.message
                    _uiState.value = AuthUiState.Error(result.message)
                }
                is AuthResult.Cancelled -> {
                    _uiState.value = AuthUiState.Idle
                }
            }
        }
    }

    private fun handleAutoPhoneVerification(credential: PhoneAuthCredential, isLinking: Boolean) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val result = if (isLinking) {
                authRepo.linkPhoneWithCredential(credential)
            } else {
                authRepo.signInWithPhoneCredential(credential)
            }
            when (result) {
                is AuthResult.Success -> {
                    handleSuccessfulAuth(result.user, isNewUser = result.isNewUser)
                }
                is AuthResult.Error -> {
                    _otpError.value = result.message
                    _uiState.value = AuthUiState.Error(result.message)
                }
                is AuthResult.Cancelled -> {
                    _uiState.value = AuthUiState.Idle
                }
            }
        }
    }

    fun signInWithGoogle() {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            when (val result = authRepo.signInWithGoogle()) {
                is AuthResult.Success -> {
                    handleSuccessfulAuth(result.user, isNewUser = result.isNewUser)
                }
                is AuthResult.Error -> {
                    _uiState.value = AuthUiState.Error(result.message)
                }
                is AuthResult.Cancelled -> {
                    _uiState.value = AuthUiState.Idle
                }
            }
        }
    }

    fun signInWithEmail(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState.Error("Please enter your email and password.")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            when (val result = authRepo.signInWithEmail(email, password)) {
                is AuthResult.Success -> {
                    handleSuccessfulAuth(result.user, isNewUser = false)
                }
                is AuthResult.Error -> {
                    _uiState.value = AuthUiState.Error(result.message)
                }
                is AuthResult.Cancelled -> {
                    _uiState.value = AuthUiState.Idle
                }
            }
        }
    }

    fun signUpWithEmail(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState.Error("Please enter your email and password.")
            return
        }
        if (password.length < 6) {
            _uiState.value = AuthUiState.Error("Password must be at least 6 characters.")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            when (val result = authRepo.signUpWithEmail(email, password)) {
                is AuthResult.Success -> {
                    handleSuccessfulAuth(result.user, isNewUser = result.isNewUser)
                }
                is AuthResult.Error -> {
                    _uiState.value = AuthUiState.Error(result.message)
                }
                is AuthResult.Cancelled -> {
                    _uiState.value = AuthUiState.Idle
                }
            }
        }
    }

    fun sendPasswordReset(email: String) {
        if (email.isBlank()) {
            _uiState.value = AuthUiState.Error("Please enter your email address to reset password.")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val res = authRepo.sendPasswordResetEmail(email)
            if (res.isSuccess) {
                _uiState.value = AuthUiState.PasswordResetSent(email)
            } else {
                _uiState.value = AuthUiState.Error(res.exceptionOrNull()?.localizedMessage ?: "Failed to send reset email.")
            }
        }
    }

    private fun startResendCooldown(seconds: Int) {
        cooldownJob?.cancel()
        cooldownJob = viewModelScope.launch {
            for (sec in seconds downTo 1) {
                _resendCooldownSeconds.value = sec
                delay(1000L)
            }
            _resendCooldownSeconds.value = 0
        }
    }

    private suspend fun handleSuccessfulAuth(user: AuthUser, isNewUser: Boolean) {
        val phone = user.phoneNumber ?: activeNormalizedPhone.ifBlank { null }
        val hasVerifiedPhone = authRepo.hasVerifiedPhone() || user.isPhoneVerified || !user.phoneNumber.isNullOrBlank()

        val profileResult = profileRepo.getOrCreateUserProfile(
            uid = user.uid,
            email = user.email,
            displayName = user.displayName,
            photoUrl = user.photoUrl,
            authProvider = if (user.providers.contains("phone")) "phone" else if (user.photoUrl != null) "google.com" else "password",
            phoneNumber = phone,
            phoneVerified = hasVerifiedPhone,
            authProviders = user.providers
        )

        val profile = profileResult.getOrNull() ?: UserProfile(
            uid = user.uid,
            displayName = user.displayName,
            email = user.email,
            photoUrl = user.photoUrl,
            phoneNumber = phone,
            phoneVerified = hasVerifiedPhone,
            authProviders = user.providers
        )

        // Cache locally in DataStore for offline speed
        prefsRepo.updateCachedProfile(
            uid = profile.uid,
            displayName = profile.displayName,
            email = profile.email,
            photoUrl = profile.photoUrl,
            focusAreas = profile.focusAreas,
            wakeTime = profile.wakeTime,
            sleepTime = profile.sleepTime,
            planningTime = profile.planningTime,
            communicationStyle = profile.communicationStyle,
            reminderStyle = profile.reminderStyle,
            preferredLanguage = profile.preferredLanguage,
            personalizationCompleted = profile.personalizationCompleted,
            trialStartedAtMs = profile.trialStartedAtMs,
            trialEndsAtMs = profile.trialEndsAtMs,
            isPremium = profile.isPremium,
            phoneNumber = phone,
            phoneVerified = hasVerifiedPhone,
            authProviders = user.providers
        )

        subRepo.updateTrial(profile.trialStartedAtMs, profile.isPremium)
        _uiState.value = AuthUiState.Idle

        // MANDATORY PHONE VERIFICATION CHECK
        if (!hasVerifiedPhone) {
            _authState.value = AuthState.AuthenticatedPhoneRequired(user)
            _authEvent.emit(AuthEvent.NavigateToPhoneVerification)
            return
        }

        _authState.value = AuthState.Authenticated(user)

        if (!profile.personalizationCompleted) {
            _authEvent.emit(AuthEvent.NavigateToPersonalization)
        } else {
            _authEvent.emit(AuthEvent.NavigateToMainApp)
        }
    }

    override fun onCleared() {
        super.onCleared()
        cooldownJob?.cancel()
    }
}
