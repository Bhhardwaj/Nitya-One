package com.nityaone.app.data.auth

import android.app.Activity
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeAuthRepository(
    initialUser: AuthUser? = null
) : AuthRepository {

    private val _currentUserState = MutableStateFlow<AuthUser?>(initialUser)
    override val currentUser: AuthUser?
        get() = _currentUserState.value

    override val isAuthenticated: Boolean
        get() = _currentUserState.value != null

    override val authStateFlow: Flow<AuthUser?> = _currentUserState.asStateFlow()

    // Test simulation controls
    var shouldFailVerification: Boolean = false
    var shouldSimulateCollision: Boolean = false
    var expectedOtp: String = "123456"
    var lastSentVerificationId: String? = null
    var lastSentPhoneNumber: String? = null

    fun setCurrentUser(user: AuthUser?) {
        _currentUserState.value = user
    }

    override fun hasVerifiedPhone(): Boolean {
        val user = _currentUserState.value ?: return false
        return user.isPhoneVerified || !user.phoneNumber.isNullOrBlank() || user.providers.contains("phone")
    }

    override fun sendPhoneOtp(
        activity: Activity?,
        phoneNumberE164: String,
        forceResendingToken: PhoneAuthProvider.ForceResendingToken?,
        onVerificationCompleted: (PhoneAuthCredential) -> Unit,
        onVerificationFailed: (Exception) -> Unit,
        onCodeSent: (verificationId: String, token: PhoneAuthProvider.ForceResendingToken?) -> Unit
    ) {
        lastSentPhoneNumber = phoneNumberE164
        val vId = "fake_verification_id_${System.currentTimeMillis()}"
        lastSentVerificationId = vId
        // In unit test environment, we don't send real SMS. We invoke onCodeSent with dummy token if needed
        // Or if auto-verification is tested, we can trigger callbacks.
    }

    override suspend fun signInWithPhoneCredential(credential: PhoneAuthCredential): AuthResult {
        val phone = lastSentPhoneNumber ?: "+919876543210"
        val user = AuthUser(
            uid = "user_phone_${phone.takeLast(4)}",
            email = "",
            displayName = "User",
            phoneNumber = phone,
            isPhoneVerified = true,
            providers = listOf("phone")
        )
        _currentUserState.value = user
        return AuthResult.Success(user, isNewUser = true)
    }

    override suspend fun signInWithPhoneOtp(verificationId: String, otp: String): AuthResult {
        if (shouldFailVerification || otp != expectedOtp) {
            return AuthResult.Error("Incorrect verification code. Please check and try again.")
        }
        val phone = lastSentPhoneNumber ?: "+919876543210"
        val user = AuthUser(
            uid = "user_phone_${phone.takeLast(4)}",
            email = "",
            displayName = "User",
            phoneNumber = phone,
            isPhoneVerified = true,
            providers = listOf("phone")
        )
        _currentUserState.value = user
        return AuthResult.Success(user, isNewUser = false)
    }

    override suspend fun linkPhoneWithCredential(credential: PhoneAuthCredential): AuthResult {
        val current = _currentUserState.value ?: return AuthResult.Error("No active user session to link phone number.")
        if (shouldSimulateCollision) {
            return AuthResult.Error("This mobile number is already linked to another Nitya One account. Please use a different number or sign in with this number.")
        }
        val phone = lastSentPhoneNumber ?: "+919876543210"
        val updatedProviders = (current.providers + "phone").distinct()
        val updated = current.copy(
            phoneNumber = phone,
            isPhoneVerified = true,
            providers = updatedProviders
        )
        _currentUserState.value = updated
        return AuthResult.Success(updated, isNewUser = false)
    }

    override suspend fun linkPhoneWithOtp(verificationId: String, otp: String): AuthResult {
        if (shouldFailVerification || otp != expectedOtp) {
            return AuthResult.Error("Incorrect verification code. Please check and try again.")
        }
        val current = _currentUserState.value ?: return AuthResult.Error("No active user session to link phone number.")
        if (shouldSimulateCollision) {
            return AuthResult.Error("This mobile number is already linked to another Nitya One account. Please use a different number or sign in with this number.")
        }
        val phone = lastSentPhoneNumber ?: "+919876543210"
        val updatedProviders = (current.providers + "phone").distinct()
        val updated = current.copy(
            phoneNumber = phone,
            isPhoneVerified = true,
            providers = updatedProviders
        )
        _currentUserState.value = updated
        return AuthResult.Success(updated, isNewUser = false)
    }

    override suspend fun verifyPhoneOtp(verificationId: String, otp: String): AuthResult {
        return if (_currentUserState.value != null) {
            linkPhoneWithOtp(verificationId, otp)
        } else {
            signInWithPhoneOtp(verificationId, otp)
        }
    }

    override suspend fun verifyPhoneOtp(verificationId: String, otp: String, isLinking: Boolean): AuthResult {
        return if (isLinking) {
            linkPhoneWithOtp(verificationId, otp)
        } else {
            signInWithPhoneOtp(verificationId, otp)
        }
    }

    override suspend fun signInWithGoogle(): AuthResult {
        val user = AuthUser(
            uid = "google_user_123",
            email = "user@gmail.com",
            displayName = "Google User",
            photoUrl = "https://example.com/photo.jpg",
            phoneNumber = null,
            isPhoneVerified = false,
            providers = listOf("google.com")
        )
        _currentUserState.value = user
        return AuthResult.Success(user, isNewUser = false)
    }

    override suspend fun signInWithEmail(email: String, password: String): AuthResult {
        val user = AuthUser(
            uid = "email_user_456",
            email = email,
            displayName = email.substringBefore("@"),
            phoneNumber = null,
            isPhoneVerified = false,
            providers = listOf("password")
        )
        _currentUserState.value = user
        return AuthResult.Success(user, isNewUser = false)
    }

    override suspend fun signUpWithEmail(email: String, password: String): AuthResult {
        val user = AuthUser(
            uid = "email_user_new",
            email = email,
            displayName = email.substringBefore("@"),
            phoneNumber = null,
            isPhoneVerified = false,
            providers = listOf("password")
        )
        _currentUserState.value = user
        return AuthResult.Success(user, isNewUser = true)
    }

    override suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
        return Result.success(Unit)
    }

    override suspend fun reloadUser(): Result<AuthUser?> {
        return Result.success(_currentUserState.value)
    }

    override suspend fun signOut() {
        _currentUserState.value = null
    }
}
