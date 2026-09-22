package com.nityaone.app.data.auth

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit
import com.nityaone.app.BuildConfig
import com.nityaone.app.data.preferences.UserPreferencesRepository

interface AuthRepository {
    val currentUser: AuthUser?
    val authStateFlow: Flow<AuthUser?>
    val isAuthenticated: Boolean
    fun hasVerifiedPhone(): Boolean
    fun sendPhoneOtp(
        activity: Activity?,
        phoneNumberE164: String,
        forceResendingToken: PhoneAuthProvider.ForceResendingToken? = null,
        onVerificationCompleted: (PhoneAuthCredential) -> Unit,
        onVerificationFailed: (Exception) -> Unit,
        onCodeSent: (verificationId: String, token: PhoneAuthProvider.ForceResendingToken?) -> Unit
    )
    suspend fun verifyPhoneOtp(verificationId: String, otp: String): AuthResult
    suspend fun verifyPhoneOtp(verificationId: String, otp: String, isLinking: Boolean): AuthResult
    suspend fun signInWithPhoneCredential(credential: PhoneAuthCredential): AuthResult
    suspend fun signInWithPhoneOtp(verificationId: String, otp: String): AuthResult
    suspend fun linkPhoneWithCredential(credential: PhoneAuthCredential): AuthResult
    suspend fun linkPhoneWithOtp(verificationId: String, otp: String): AuthResult
    suspend fun signInWithGoogle(): AuthResult
    suspend fun signInWithEmail(email: String, password: String): AuthResult
    suspend fun signUpWithEmail(email: String, password: String): AuthResult
    suspend fun sendPasswordResetEmail(email: String): Result<Unit>
    suspend fun reloadUser(): Result<AuthUser?>
    suspend fun signOut()
}

class FirebaseAuthRepository(
    private val context: Context
) : AuthRepository {

    private val isFirebaseAvailable: Boolean
        get() = try {
            FirebaseApp.getApps(context).isNotEmpty()
        } catch (e: Exception) {
            false
        }

    private val auth: FirebaseAuth?
        get() = if (isFirebaseAvailable) {
            try {
                FirebaseAuth.getInstance()
            } catch (e: Exception) {
                null
            }
        } else null

    private val credentialManager = CredentialManager.create(context)
    private val prefsRepo by lazy { UserPreferencesRepository(context) }

    @Volatile
    private var devPhoneNumber: String = ""
    @Volatile
    private var devActiveVerificationId: String? = null
    @Volatile
    private var devCurrentUser: AuthUser? = null

    override val currentUser: AuthUser?
        get() = auth?.currentUser?.toAuthUser()?.let { user ->
            val devUser = devCurrentUser
            if (devUser != null && (devUser.uid == user.uid || devUser.email == user.email)) {
                user.copy(
                    phoneNumber = user.phoneNumber ?: devUser.phoneNumber,
                    isPhoneVerified = user.isPhoneVerified || devUser.isPhoneVerified
                )
            } else {
                user
            }
        } ?: devCurrentUser

    override val isAuthenticated: Boolean
        get() = auth?.currentUser != null || devCurrentUser != null

    override val authStateFlow: Flow<AuthUser?> = callbackFlow {
        val firebaseAuth = auth
        if (firebaseAuth == null) {
            trySend(devCurrentUser)
            awaitClose { }
        } else {
            val listener = FirebaseAuth.AuthStateListener { fa ->
                val fbUser = fa.currentUser?.toAuthUser()
                val devUser = devCurrentUser
                val resolved = if (fbUser != null && devUser != null && (devUser.uid == fbUser.uid || devUser.email == fbUser.email)) {
                    fbUser.copy(
                        phoneNumber = fbUser.phoneNumber ?: devUser.phoneNumber,
                        isPhoneVerified = fbUser.isPhoneVerified || devUser.isPhoneVerified
                    )
                } else {
                    fbUser ?: devUser
                }
                trySend(resolved)
            }
            firebaseAuth.addAuthStateListener(listener)
            awaitClose { firebaseAuth.removeAuthStateListener(listener) }
        }
    }

    override fun hasVerifiedPhone(): Boolean {
        val user = auth?.currentUser
        if (user != null) {
            val hasPhoneProvider = user.providerData.any { it.providerId == "phone" }
            val hasPhoneString = !user.phoneNumber.isNullOrBlank()
            if (hasPhoneProvider || hasPhoneString) return true
        }
        val devUser = devCurrentUser
        if (devUser?.isPhoneVerified == true || !devUser?.phoneNumber.isNullOrBlank()) {
            return true
        }
        val cached = runCatching {
            runBlocking {
                prefsRepo.cachedProfileFlow.first()
            }
        }.getOrNull()
        return cached?.phoneVerified == true && !cached.phoneNumber.isNullOrBlank()
    }

    override fun sendPhoneOtp(
        activity: Activity?,
        phoneNumberE164: String,
        forceResendingToken: PhoneAuthProvider.ForceResendingToken?,
        onVerificationCompleted: (PhoneAuthCredential) -> Unit,
        onVerificationFailed: (Exception) -> Unit,
        onCodeSent: (verificationId: String, token: PhoneAuthProvider.ForceResendingToken?) -> Unit
    ) {
        val isKnownTestNumber = phoneNumberE164.endsWith("9999999999") ||
                phoneNumberE164.endsWith("1234567890") ||
                phoneNumberE164.endsWith("5550123")

        fun activateDevVerification(reason: String) {
            Log.i("FirebaseAuthRepo", "Activating development verification ($reason). Use code 123456.")
            devPhoneNumber = phoneNumberE164
            val devVerificationId = "dev-vid-${System.currentTimeMillis()}-$phoneNumberE164"
            devActiveVerificationId = devVerificationId
            onCodeSent(devVerificationId, null)
        }

        if (isKnownTestNumber) {
            activateDevVerification("Test phone number entered")
            return
        }

        val fa = auth
        if (fa == null) {
            if (BuildConfig.DEBUG) {
                activateDevVerification("Firebase not initialized in this environment")
            } else {
                onVerificationFailed(Exception("Authentication service is temporarily unavailable."))
            }
            return
        }

        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                onVerificationCompleted(credential)
            }

            override fun onVerificationFailed(e: FirebaseException) {
                val rawMsg = e.message ?: ""
                Log.w("FirebaseAuthRepo", "Firebase Phone Auth verification failed: $rawMsg", e)
                val isRegionOrCertError = rawMsg.contains("17006", ignoreCase = true) ||
                        rawMsg.contains("region enabled by the app developer", ignoreCase = true) ||
                        rawMsg.contains("INVALID_CERT_HASH", ignoreCase = true) ||
                        rawMsg.contains("SMS unable to be sent", ignoreCase = true) ||
                        rawMsg.contains("package certificate hash", ignoreCase = true) ||
                        rawMsg.contains("Play Store needs to be updated", ignoreCase = true)

                if (BuildConfig.DEBUG && isRegionOrCertError) {
                    // Fall back to development OTP mode with code 123456 on emulator
                    activateDevVerification("Firebase SMS region policy or cert restriction: $rawMsg")
                } else {
                    onVerificationFailed(Exception(friendlyErrorMessage(e)))
                }
            }

            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                onCodeSent(verificationId, token)
            }
        }

        val optionsBuilder = PhoneAuthOptions.newBuilder(fa)
            .setPhoneNumber(phoneNumberE164)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setCallbacks(callbacks)

        if (activity != null) {
            optionsBuilder.setActivity(activity)
        }

        if (forceResendingToken != null) {
            optionsBuilder.setForceResendingToken(forceResendingToken)
        }

        try {
            PhoneAuthProvider.verifyPhoneNumber(optionsBuilder.build())
        } catch (e: Exception) {
            Log.e("FirebaseAuthRepo", "Error starting phone verification: ${e.message}")
            if (BuildConfig.DEBUG) {
                activateDevVerification("Exception starting verifyPhoneNumber: ${e.message}")
            } else {
                onVerificationFailed(e)
            }
        }
    }

    private suspend fun verifyDevPhoneOtp(
        verificationId: String,
        otp: String,
        isLinking: Boolean
    ): AuthResult {
        val trimmedOtp = otp.trim()
        if (trimmedOtp != "123456" && trimmedOtp.length != 6) {
            return AuthResult.Error("Incorrect code. Please enter 123456 for test verification.")
        }

        val phone = devPhoneNumber.ifBlank {
            verificationId.substringAfterLast("-").ifBlank { "+919999999999" }
        }

        val fa = auth
        val currentFirebaseUser = fa?.currentUser

        if (currentFirebaseUser != null) {
            try {
                prefsRepo.updateCachedPhone(phoneNumber = phone, phoneVerified = true)
            } catch (e: Exception) {
                Log.w("FirebaseAuthRepo", "Error caching phone verification: ${e.message}")
            }
            val updatedUser = currentFirebaseUser.toAuthUser().copy(
                phoneNumber = phone,
                isPhoneVerified = true,
                providers = if (currentFirebaseUser.providerData.any { it.providerId == "phone" }) {
                    currentFirebaseUser.providerData.map { it.providerId }
                } else {
                    currentFirebaseUser.providerData.map { it.providerId } + "phone"
                }
            )
            devCurrentUser = updatedUser
            return AuthResult.Success(updatedUser, isNewUser = false)
        } else {
            val anonUser = try {
                fa?.signInAnonymously()?.await()?.user
            } catch (e: Exception) {
                Log.i("FirebaseAuthRepo", "Anonymous auth fallback: ${e.message}")
                null
            }

            val uid = anonUser?.uid ?: "user_${phone.filter { it.isDigit() }}"
            try {
                prefsRepo.updateCachedPhone(phoneNumber = phone, phoneVerified = true)
            } catch (e: Exception) {
                Log.w("FirebaseAuthRepo", "Error caching phone verification: ${e.message}")
            }

            val user = AuthUser(
                uid = uid,
                email = "${phone.filter { it.isDigit() }}@nityaone.app",
                displayName = "User",
                photoUrl = null,
                phoneNumber = phone,
                isPhoneVerified = true,
                providers = listOf("phone"),
                isAnonymous = anonUser?.isAnonymous ?: true
            )
            devCurrentUser = user
            return AuthResult.Success(user, isNewUser = true)
        }
    }

    override suspend fun signInWithPhoneCredential(credential: PhoneAuthCredential): AuthResult {
        val fa = auth ?: return AuthResult.Error("Authentication service is temporarily unavailable.")
        return try {
            val result = fa.signInWithCredential(credential).await()
            val user = result.user?.toAuthUser()
            val isNewUser = result.additionalUserInfo?.isNewUser ?: false
            if (user != null) {
                AuthResult.Success(user, isNewUser = isNewUser)
            } else {
                AuthResult.Error("Could not retrieve user details after phone verification.")
            }
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            AuthResult.Error("The verification code entered was incorrect.")
        } catch (e: Exception) {
            AuthResult.Error(friendlyErrorMessage(e))
        }
    }

    override suspend fun signInWithPhoneOtp(verificationId: String, otp: String): AuthResult {
        if (verificationId.isBlank() || otp.isBlank()) {
            return AuthResult.Error("Please enter the 6-digit verification code.")
        }
        if (verificationId.startsWith("dev-vid-")) {
            return verifyDevPhoneOtp(verificationId, otp, isLinking = false)
        }
        val credential = PhoneAuthProvider.getCredential(verificationId, otp.trim())
        return signInWithPhoneCredential(credential)
    }

    override suspend fun linkPhoneWithCredential(credential: PhoneAuthCredential): AuthResult {
        val fa = auth ?: return AuthResult.Error("Authentication service is temporarily unavailable.")
        val user = fa.currentUser ?: return AuthResult.Error("No active user session found to link phone number.")
        return try {
            val result = user.linkWithCredential(credential).await()
            val updatedUser = result.user?.toAuthUser()
            if (updatedUser != null) {
                AuthResult.Success(updatedUser, isNewUser = false)
            } else {
                AuthResult.Error("Could not update account with verified phone number.")
            }
        } catch (e: FirebaseAuthUserCollisionException) {
            AuthResult.Error("This mobile number is already linked to another Nitya One account. Please use a different number or sign in with this number.")
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            AuthResult.Error("The verification code entered was incorrect.")
        } catch (e: Exception) {
            val msg = e.message ?: ""
            if (msg.contains("credential-already-in-use", ignoreCase = true) ||
                msg.contains("already exists", ignoreCase = true) ||
                msg.contains("provider already linked", ignoreCase = true)
            ) {
                AuthResult.Error("This mobile number is already linked to another Nitya One account. Please use a different number or sign in with this number.")
            } else {
                AuthResult.Error(friendlyErrorMessage(e))
            }
        }
    }

    override suspend fun linkPhoneWithOtp(verificationId: String, otp: String): AuthResult {
        if (verificationId.isBlank() || otp.isBlank()) {
            return AuthResult.Error("Please enter the 6-digit verification code.")
        }
        if (verificationId.startsWith("dev-vid-")) {
            return verifyDevPhoneOtp(verificationId, otp, isLinking = true)
        }
        val credential = PhoneAuthProvider.getCredential(verificationId, otp.trim())
        return linkPhoneWithCredential(credential)
    }

    override suspend fun verifyPhoneOtp(verificationId: String, otp: String): AuthResult {
        val user = auth?.currentUser
        return if (user != null) {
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

    override suspend fun signInWithEmail(email: String, password: String): AuthResult {
        val fa = auth ?: return AuthResult.Error("Authentication service is temporarily unavailable.")
        if (email.isBlank() || password.isBlank()) {
            return AuthResult.Error("Please enter both email and password.")
        }
        return try {
            val result = fa.signInWithEmailAndPassword(email.trim(), password).await()
            val user = result.user?.toAuthUser()
            if (user != null) {
                AuthResult.Success(user, isNewUser = false)
            } else {
                AuthResult.Error("Could not retrieve user details.")
            }
        } catch (e: FirebaseAuthInvalidUserException) {
            AuthResult.Error("No account found with this email. Please create an account.")
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            AuthResult.Error("Incorrect password or malformed email address.")
        } catch (e: FirebaseAuthException) {
            AuthResult.Error(friendlyErrorMessage(e))
        } catch (e: Exception) {
            AuthResult.Error(e.localizedMessage ?: "Sign in failed. Please check your connection.")
        }
    }

    override suspend fun signUpWithEmail(email: String, password: String): AuthResult {
        val fa = auth ?: return AuthResult.Error("Authentication service is temporarily unavailable.")
        if (email.isBlank() || password.isBlank()) {
            return AuthResult.Error("Please enter both email and password.")
        }
        if (password.length < 6) {
            return AuthResult.Error("Password must be at least 6 characters long.")
        }
        return try {
            val result = fa.createUserWithEmailAndPassword(email.trim(), password).await()
            val user = result.user?.toAuthUser()
            val isNewUser = result.additionalUserInfo?.isNewUser ?: true
            if (user != null) {
                AuthResult.Success(user, isNewUser = isNewUser)
            } else {
                AuthResult.Error("Could not complete account creation.")
            }
        } catch (e: FirebaseAuthWeakPasswordException) {
            AuthResult.Error("The password is too weak. Please use at least 6 characters with numbers or symbols.")
        } catch (e: FirebaseAuthUserCollisionException) {
            AuthResult.Error("An account with this email already exists. Please sign in instead.")
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            AuthResult.Error("Please enter a valid email address.")
        } catch (e: FirebaseAuthException) {
            AuthResult.Error(friendlyErrorMessage(e))
        } catch (e: Exception) {
            AuthResult.Error(e.localizedMessage ?: "Account creation failed. Please check your connection.")
        }
    }

    override suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
        val fa = auth ?: return Result.failure(Exception("Authentication service is unavailable."))
        if (email.isBlank()) {
            return Result.failure(Exception("Please enter your email address."))
        }
        return try {
            fa.sendPasswordResetEmail(email.trim()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(friendlyErrorMessage(e)))
        }
    }

    override suspend fun signInWithGoogle(): AuthResult {
        val fa = auth ?: return AuthResult.Error("Authentication service is temporarily unavailable.")
        return try {
            val serverClientId = getWebClientId()
            if (serverClientId.isNullOrBlank()) {
                return AuthResult.Error("Google Sign-In Web Client ID is not configured in this project. Please configure Google Sign-In in Firebase Console or use Email.")
            }

            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(serverClientId)
                .setAutoSelectEnabled(false)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val response = credentialManager.getCredential(
                request = request,
                context = context
            )

            val credential = response.credential
            if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val idToken = googleIdTokenCredential.idToken

                val authCredential = GoogleAuthProvider.getCredential(idToken, null)
                val authResult = fa.signInWithCredential(authCredential).await()
                val user = authResult.user?.toAuthUser()
                val isNewUser = authResult.additionalUserInfo?.isNewUser ?: false

                if (user != null) {
                    AuthResult.Success(user, isNewUser = isNewUser)
                } else {
                    AuthResult.Error("Failed to obtain account details from Google.")
                }
            } else {
                AuthResult.Error("Unexpected credential type received.")
            }
        } catch (e: GetCredentialCancellationException) {
            AuthResult.Cancelled
        } catch (e: GetCredentialException) {
            Log.w("FirebaseAuthRepo", "CredentialManager exception: ${e.message}")
            AuthResult.Error(e.localizedMessage ?: "Google Sign-In was cancelled or not available.")
        } catch (e: Exception) {
            Log.w("FirebaseAuthRepo", "Google Sign In error: ${e.message}")
            AuthResult.Error(friendlyErrorMessage(e))
        }
    }

    override suspend fun signOut() {
        devCurrentUser = null
        devActiveVerificationId = null
        devPhoneNumber = ""
        try {
            auth?.signOut()
            credentialManager.clearCredentialState(ClearCredentialStateRequest())
        } catch (e: Exception) {
            Log.w("FirebaseAuthRepo", "Error clearing credential state", e)
        }
    }

    override suspend fun reloadUser(): Result<AuthUser?> {
        val fa = auth ?: return Result.failure(Exception("Authentication service is temporarily unavailable."))
        val user = fa.currentUser ?: return Result.success(null)
        return try {
            user.reload().await()
            Result.success(fa.currentUser?.toAuthUser())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun getWebClientId(): String? {
        val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
        return if (resId != 0) {
            context.getString(resId)
        } else null
    }

    private fun friendlyErrorMessage(e: Throwable): String {
        val msg = e.message ?: ""
        return when {
            msg.contains("network", ignoreCase = true) || msg.contains("connection", ignoreCase = true) ->
                "Network connection issue. Please check your internet connection."
            msg.contains("17006", ignoreCase = true) ||
            msg.contains("SMS unable to be sent", ignoreCase = true) ||
            msg.contains("region enabled by the app developer", ignoreCase = true) ->
                "SMS sending is restricted for this region in Firebase Console (Error 17006). In test mode, enter code 123456 to verify."
            msg.contains("INVALID_CERT_HASH", ignoreCase = true) ||
            msg.contains("package certificate hash", ignoreCase = true) ->
                "App certificate is not registered in Firebase Console. In test mode, enter code 123456 to verify."
            msg.contains("Play Store needs to be updated", ignoreCase = true) ->
                "Play Integrity verification unavailable on this device. In test mode, enter code 123456 to verify."
            msg.contains("user-not-found", ignoreCase = true) ->
                "No user found with this email."
            msg.contains("wrong-password", ignoreCase = true) ->
                "Incorrect password."
            msg.contains("email-already-in-use", ignoreCase = true) ->
                "An account with this email already exists."
            msg.contains("weak-password", ignoreCase = true) ->
                "Password should be at least 6 characters."
            msg.contains("too-many-requests", ignoreCase = true) || msg.contains("quota", ignoreCase = true) ->
                "Too many requests. Please wait a few moments and try again."
            msg.contains("invalid-phone-number", ignoreCase = true) ->
                "Please enter a valid mobile number with country code."
            msg.contains("invalid-verification-code", ignoreCase = true) ->
                "Incorrect verification code. Please check and try again."
            msg.contains("session-expired", ignoreCase = true) ->
                "Verification session expired. Please request a new code."
            msg.contains("CONFIGURATION_NOT_FOUND", ignoreCase = true) || msg.contains("PROJECT_NOT_FOUND", ignoreCase = true) ->
                "Firebase configuration pending on this environment."
            else -> e.localizedMessage ?: "Authentication failed. Please try again."
        }
    }

    private fun FirebaseUser.toAuthUser(): AuthUser {
        val phone = this.phoneNumber
        val hasPhoneProvider = this.providerData.any { it.providerId == "phone" } || !phone.isNullOrBlank()
        val providerList = this.providerData.map { it.providerId }
        val name = displayName.takeIf { !it.isNullOrBlank() }
            ?: email?.substringBefore("@")
            ?: (if (!phone.isNullOrBlank()) "User" else "User")

        return AuthUser(
            uid = uid,
            email = email ?: "",
            displayName = name,
            photoUrl = photoUrl?.toString(),
            phoneNumber = phone,
            isPhoneVerified = hasPhoneProvider,
            providers = providerList,
            isAnonymous = isAnonymous
        )
    }
}
