package com.nityaone.app.models

data class UserProfile(
    val uid: String = "",
    val displayName: String = "User",
    val email: String = "",
    val photoUrl: String? = null,
    val phoneNumber: String? = null,
    val phoneVerified: Boolean = false,
    val authProviders: List<String> = emptyList(),
    val authProvider: String = "phone",
    val focusAreas: List<String> = emptyList(),
    val wakeTime: String = "06:30",
    val sleepTime: String = "23:00",
    val planningTime: String = "08:00",
    val communicationStyle: String = "Balanced", // Short & Direct, Balanced, Detailed
    val reminderStyle: String = "Normal", // Gentle, Normal, Persistent
    val preferredLanguage: String = "English", // English, Hindi, Hinglish
    val personalizationCompleted: Boolean = false,
    val onboardingCompleted: Boolean = false,
    val plan: String = "starter",
    val trialStatus: String = "active",
    val trialDurationDays: Int = 7,
    val trialStartedAtMs: Long = 0L,
    val trialEndsAtMs: Long = 0L,
    val isPremium: Boolean = false,
    val createdAtMs: Long = 0L,
    val updatedAtMs: Long = 0L,
    // Health baseline targets
    val dailyStepGoal: Int = 8000,
    val waterGoalLiters: Float = 3.0f,
    val sleepGoalHours: Float = 8.0f
)
