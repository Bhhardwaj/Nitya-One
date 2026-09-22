package com.nityaone.app.data.auth

data class AuthUser(
    val uid: String,
    val email: String,
    val displayName: String,
    val photoUrl: String? = null,
    val phoneNumber: String? = null,
    val isPhoneVerified: Boolean = false,
    val providers: List<String> = emptyList(),
    val isAnonymous: Boolean = false
)

sealed class AuthResult {
    data class Success(val user: AuthUser, val isNewUser: Boolean = false) : AuthResult()
    data class Error(val message: String) : AuthResult()
    object Cancelled : AuthResult()
}

/**
 * Structured AuthState model representing the authentication cycle.
 */
sealed class AuthState {
    object CheckingSession : AuthState()
    object SignedOut : AuthState()
    data class PhoneEntry(
        val countryCode: String = "+91",
        val rawNumber: String = "",
        val error: String? = null,
        val isLoading: Boolean = false
    ) : AuthState()
    data class OtpSent(
        val phoneNumber: String,
        val maskedPhone: String,
        val verificationId: String,
        val resendCooldownSeconds: Int = 30,
        val canResend: Boolean = false,
        val isLinking: Boolean = false,
        val error: String? = null,
        val isVerifying: Boolean = false
    ) : AuthState()
    object VerifyingOtp : AuthState()
    data class AuthenticatedPhoneRequired(
        val currentUser: AuthUser,
        val message: String = "Please verify your mobile number to continue."
    ) : AuthState()
    data class Authenticated(val user: AuthUser) : AuthState()
    data class Error(val message: String) : AuthState()
}
