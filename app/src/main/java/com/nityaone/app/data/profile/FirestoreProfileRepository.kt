package com.nityaone.app.data.profile

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.nityaone.app.models.SubscriptionTier
import com.nityaone.app.models.TrialInfo
import com.nityaone.app.models.UserProfile
import kotlinx.coroutines.tasks.await

class FirestoreProfileRepository(
    private val context: Context
) {
    private val isFirebaseAvailable: Boolean
        get() = try {
            FirebaseApp.getApps(context).isNotEmpty()
        } catch (e: Exception) {
            false
        }

    private val firestore: FirebaseFirestore?
        get() = if (isFirebaseAvailable) {
            try {
                FirebaseFirestore.getInstance()
            } catch (e: Exception) {
                null
            }
        } else null

    suspend fun getOrCreateUserProfile(
        uid: String,
        email: String,
        displayName: String,
        photoUrl: String?,
        authProvider: String,
        phoneNumber: String? = null,
        phoneVerified: Boolean = false,
        authProviders: List<String> = emptyList()
    ): Result<UserProfile> {
        val db = firestore ?: return Result.failure(Exception("Firestore service is unavailable."))
        val userDocRef = db.collection("users").document(uid)

        return try {
            val snapshot = userDocRef.get().await()

            if (snapshot.exists()) {
                val data = snapshot.data ?: emptyMap()
                val profile = parseUserProfile(uid, data)
                // If phone details are provided now and not saved, merge them safely without touching trial
                if (!phoneNumber.isNullOrBlank() && (profile.phoneNumber.isNullOrBlank() || !profile.phoneVerified)) {
                    val phoneUpdates = hashMapOf<String, Any>(
                        "phoneNumber" to phoneNumber,
                        "phoneVerified" to phoneVerified,
                        "updatedAt" to FieldValue.serverTimestamp(),
                        "updatedAtMs" to System.currentTimeMillis()
                    )
                    if (authProviders.isNotEmpty()) {
                        phoneUpdates["authProviders"] = authProviders
                    }
                    userDocRef.set(phoneUpdates, SetOptions.merge()).await()
                }
                // Note: Keep original trialStartedAtMs and do NOT overwrite!
                Result.success(profile.copy(
                    phoneNumber = phoneNumber ?: profile.phoneNumber,
                    phoneVerified = if (phoneVerified) true else profile.phoneVerified
                ))
            } else {
                // First account creation for new user
                val currentTimeMs = System.currentTimeMillis()
                val trialDurationDays = 7
                val trialEndsAtMs = currentTimeMs + (trialDurationDays * 24L * 60 * 60 * 1000L)

                val newUserData = hashMapOf(
                    "uid" to uid,
                    "displayName" to displayName,
                    "email" to email,
                    "photoUrl" to (photoUrl ?: ""),
                    "phoneNumber" to (phoneNumber ?: ""),
                    "phoneVerified" to phoneVerified,
                    "authProviders" to authProviders,
                    "authProvider" to authProvider,
                    "plan" to "starter",
                    "trialStatus" to "active",
                    "trialDurationDays" to trialDurationDays,
                    "trialStartedAt" to FieldValue.serverTimestamp(),
                    "trialStartedAtMs" to currentTimeMs,
                    "trialEndsAtMs" to trialEndsAtMs,
                    "personalizationCompleted" to false,
                    "onboardingCompleted" to true,
                    "isPremium" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "createdAtMs" to currentTimeMs,
                    "updatedAt" to FieldValue.serverTimestamp(),
                    "updatedAtMs" to currentTimeMs,
                    "wakeTime" to "06:30",
                    "sleepTime" to "23:00",
                    "planningTime" to "08:00",
                    "communicationStyle" to "Balanced",
                    "reminderStyle" to "Normal",
                    "preferredLanguage" to "English",
                    "focusAreas" to emptyList<String>()
                )

                userDocRef.set(newUserData).await()

                val createdProfile = UserProfile(
                    uid = uid,
                    displayName = displayName,
                    email = email,
                    photoUrl = photoUrl,
                    phoneNumber = phoneNumber,
                    phoneVerified = phoneVerified,
                    authProviders = authProviders,
                    authProvider = authProvider,
                    plan = "starter",
                    trialStatus = "active",
                    trialDurationDays = trialDurationDays,
                    trialStartedAtMs = currentTimeMs,
                    trialEndsAtMs = trialEndsAtMs,
                    personalizationCompleted = false,
                    onboardingCompleted = true,
                    isPremium = false,
                    createdAtMs = currentTimeMs,
                    updatedAtMs = currentTimeMs
                )
                Result.success(createdProfile)
            }
        } catch (e: Exception) {
            Log.w("FirestoreProfileRepo", "Error getting or creating profile for $uid: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun updateUserPhone(
        uid: String,
        phoneNumber: String,
        phoneVerified: Boolean,
        authProviders: List<String> = emptyList()
    ): Result<Unit> {
        val db = firestore ?: return Result.failure(Exception("Firestore service is unavailable."))
        return try {
            val updates = hashMapOf<String, Any>(
                "phoneNumber" to phoneNumber,
                "phoneVerified" to phoneVerified,
                "updatedAt" to FieldValue.serverTimestamp(),
                "updatedAtMs" to System.currentTimeMillis()
            )
            if (authProviders.isNotEmpty()) {
                updates["authProviders"] = authProviders
            }
            db.collection("users").document(uid).set(updates, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.w("FirestoreProfileRepo", "Error updating phone in firestore: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun getUserProfile(uid: String): Result<UserProfile> {
        val db = firestore ?: return Result.failure(Exception("Firestore service is unavailable."))
        return try {
            val snapshot = db.collection("users").document(uid).get().await()
            if (snapshot.exists()) {
                val profile = parseUserProfile(uid, snapshot.data ?: emptyMap())
                Result.success(profile)
            } else {
                Result.failure(Exception("User profile not found in cloud."))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun savePersonalization(
        uid: String,
        displayName: String,
        focusAreas: List<String>,
        wakeTime: String,
        sleepTime: String,
        planningTime: String,
        communicationStyle: String,
        reminderStyle: String,
        preferredLanguage: String
    ): Result<Unit> {
        val db = firestore ?: return Result.failure(Exception("Firestore service is unavailable."))
        return try {
            val updates = hashMapOf(
                "displayName" to displayName,
                "focusAreas" to focusAreas,
                "wakeTime" to wakeTime,
                "sleepTime" to sleepTime,
                "planningTime" to planningTime,
                "communicationStyle" to communicationStyle,
                "reminderStyle" to reminderStyle,
                "preferredLanguage" to preferredLanguage,
                "personalizationCompleted" to true,
                "updatedAt" to FieldValue.serverTimestamp(),
                "updatedAtMs" to System.currentTimeMillis()
            )
            db.collection("users").document(uid).set(updates, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.w("FirestoreProfileRepo", "Error saving personalization: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun updatePreferences(
        uid: String,
        communicationStyle: String,
        reminderStyle: String,
        preferredLanguage: String
    ): Result<Unit> {
        val db = firestore ?: return Result.failure(Exception("Firestore service is unavailable."))
        return try {
            val updates = hashMapOf(
                "communicationStyle" to communicationStyle,
                "reminderStyle" to reminderStyle,
                "preferredLanguage" to preferredLanguage,
                "updatedAt" to FieldValue.serverTimestamp(),
                "updatedAtMs" to System.currentTimeMillis()
            )
            db.collection("users").document(uid).set(updates, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun parseUserProfile(uid: String, data: Map<String, Any>): UserProfile {
        val rawStartedAtMs = when (val started = data["trialStartedAtMs"]) {
            is Number -> started.toLong()
            else -> 0L
        }

        // Cloud Firestore timestamp conversion if numeric wasn't saved
        val trialStartedAtMs = if (rawStartedAtMs > 0L) rawStartedAtMs else {
            val ts = data["trialStartedAt"] as? com.google.firebase.Timestamp
            ts?.toDate()?.time ?: System.currentTimeMillis()
        }

        val rawEndsAtMs = when (val ends = data["trialEndsAtMs"]) {
            is Number -> ends.toLong()
            else -> 0L
        }
        val trialDurationDays = (data["trialDurationDays"] as? Number)?.toInt() ?: 7
        val trialEndsAtMs = if (rawEndsAtMs > 0L) rawEndsAtMs else trialStartedAtMs + (trialDurationDays * 24L * 60 * 60 * 1000L)

        val isPremium = data["isPremium"] as? Boolean ?: false
        val trialInfo = TrialInfo.calculate(trialStartedAtMs, System.currentTimeMillis(), isPremium)

        return UserProfile(
            uid = uid,
            displayName = (data["displayName"] as? String)?.takeIf { it.isNotBlank() } ?: "Nitya User",
            email = (data["email"] as? String) ?: "",
            photoUrl = (data["photoUrl"] as? String)?.takeIf { it.isNotBlank() },
            phoneNumber = (data["phoneNumber"] as? String)?.takeIf { it.isNotBlank() },
            phoneVerified = (data["phoneVerified"] as? Boolean) ?: false,
            authProviders = (data["authProviders"] as? List<String>) ?: emptyList(),
            authProvider = (data["authProvider"] as? String) ?: "phone",
            focusAreas = (data["focusAreas"] as? List<String>) ?: emptyList(),
            wakeTime = (data["wakeTime"] as? String) ?: "06:30",
            sleepTime = (data["sleepTime"] as? String) ?: "23:00",
            planningTime = (data["planningTime"] as? String) ?: "08:00",
            communicationStyle = (data["communicationStyle"] as? String) ?: "Balanced",
            reminderStyle = (data["reminderStyle"] as? String) ?: "Normal",
            preferredLanguage = (data["preferredLanguage"] as? String) ?: "English",
            personalizationCompleted = (data["personalizationCompleted"] as? Boolean) ?: false,
            onboardingCompleted = (data["onboardingCompleted"] as? Boolean) ?: true,
            plan = if (trialInfo.currentTier == SubscriptionTier.FREE_LITE) "free_lite" else if (isPremium) "premium" else "starter",
            trialStatus = if (trialInfo.isTrialActive) "active" else "expired",
            trialDurationDays = trialDurationDays,
            trialStartedAtMs = trialStartedAtMs,
            trialEndsAtMs = trialEndsAtMs,
            isPremium = isPremium,
            createdAtMs = (data["createdAtMs"] as? Number)?.toLong() ?: 0L,
            updatedAtMs = (data["updatedAtMs"] as? Number)?.toLong() ?: 0L
        )
    }
}
