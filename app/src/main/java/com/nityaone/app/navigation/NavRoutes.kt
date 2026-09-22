package com.nityaone.app.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object Auth : Screen("auth")
    object PhoneVerification : Screen("phone_verification")
    object Personalization : Screen("personalization")
    object MainShell : Screen("main_shell")
    object Premium : Screen("premium")
    object Wellness : Screen("wellness")
    object Lifestyle : Screen("lifestyle")
    object TermsOfService : Screen("terms_of_service")
    object PrivacyPolicy : Screen("privacy_policy")
}

enum class BottomTab(val route: String, val title: String, val testTag: String) {
    TODAY("tab_today", "Today", "nav_tab_today"),
    PLAN("tab_plan", "Plan", "nav_tab_plan"),
    NITYA("tab_nitya", "Nitya", "nav_tab_nitya"),
    PROGRESS("tab_progress", "Progress", "nav_tab_progress"),
    PROFILE("tab_profile", "Profile", "nav_tab_profile")
}
