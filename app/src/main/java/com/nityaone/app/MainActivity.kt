package com.nityaone.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.nityaone.app.data.preferences.UserPreferencesRepository
import com.nityaone.app.navigation.Screen
import com.nityaone.app.ui.screens.auth.AuthScreen
import com.nityaone.app.ui.screens.auth.PhoneVerificationScreen
import com.nityaone.app.ui.screens.legal.LegalScreen
import com.nityaone.app.ui.screens.lifestyle.LifestyleScreen
import com.nityaone.app.ui.screens.main.MainShellScreen
import com.nityaone.app.ui.screens.onboarding.OnboardingScreen
import com.nityaone.app.ui.screens.personalization.PersonalizationScreen
import com.nityaone.app.ui.screens.premium.PremiumScreen
import com.nityaone.app.ui.screens.splash.SplashScreen
import com.nityaone.app.ui.screens.wellness.WellnessScreen
import com.nityaone.app.ui.theme.NityaOneTheme
import com.nityaone.app.viewmodel.AuthViewModel
import com.nityaone.app.viewmodel.LifestyleViewModel
import com.nityaone.app.viewmodel.NityaViewModel
import com.nityaone.app.viewmodel.PersonalizationViewModel
import com.nityaone.app.viewmodel.PlanViewModel
import com.nityaone.app.viewmodel.PremiumViewModel
import com.nityaone.app.viewmodel.ProfileViewModel
import com.nityaone.app.viewmodel.ProgressViewModel
import com.nityaone.app.viewmodel.SplashViewModel
import com.nityaone.app.viewmodel.StartupDestination
import com.nityaone.app.viewmodel.TodayViewModel
import com.nityaone.app.viewmodel.WellnessViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Create local notification channels for reminders and meetings
        com.nityaone.app.notifications.NotificationHelper.createNotificationChannels(this)

        // Initialize Firebase App Check (Debug in debug builds, Play Integrity in production)
        com.nityaone.app.ai.config.AppCheckHelper.initAppCheck(this)

        setContent {
            val profileViewModel: ProfileViewModel = viewModel()
            val darkModePref by profileViewModel.isDarkMode.collectAsState()
            val isDarkTheme = darkModePref ?: isSystemInDarkTheme()

            NityaOneTheme(darkTheme = isDarkTheme) {
                NityaOneApp(profileViewModel = profileViewModel)
            }
        }
    }
}

@Composable
fun NityaOneApp(
    profileViewModel: ProfileViewModel = viewModel()
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val prefsRepo = remember { UserPreferencesRepository(context) }

    val navController = rememberNavController()
    val splashViewModel: SplashViewModel = viewModel()
    val authViewModel: AuthViewModel = viewModel()
    val personalizationViewModel: PersonalizationViewModel = viewModel()
    val premiumViewModel: PremiumViewModel = viewModel()

    val todayViewModel: TodayViewModel = viewModel()
    val planViewModel: PlanViewModel = viewModel()
    val nityaViewModel: NityaViewModel = viewModel()
    val progressViewModel: ProgressViewModel = viewModel()
    val wellnessViewModel: WellnessViewModel = viewModel()
    val lifestyleViewModel: LifestyleViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        modifier = Modifier.fillMaxSize()
    ) {
        // 1. Splash Screen with Session Evaluation
        composable(Screen.Splash.route) {
            val startupDest by splashViewModel.startupDestination.collectAsState()

            SplashScreen(
                onSplashFinished = {
                    splashViewModel.evaluateSession()
                }
            )

            androidx.compose.runtime.LaunchedEffect(startupDest) {
                when (startupDest) {
                    StartupDestination.Loading -> { /* awaiting check */ }
                    StartupDestination.Onboarding -> {
                        navController.navigate(Screen.Onboarding.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                    StartupDestination.Auth -> {
                        navController.navigate(Screen.Auth.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                    StartupDestination.PhoneVerification -> {
                        navController.navigate(Screen.PhoneVerification.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                    StartupDestination.Personalization -> {
                        navController.navigate(Screen.Personalization.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                    StartupDestination.MainApp -> {
                        profileViewModel.loadUserProfile()
                        navController.navigate(Screen.MainShell.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                }
            }
        }

        // 2. Onboarding Screen
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onComplete = {
                    coroutineScope.launch {
                        prefsRepo.setOnboardingCompleted(true)
                    }
                    navController.navigate(Screen.Auth.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        // 3. Auth Screen (Phone Entry & OTP + Google Sign-In + Email/Password)
        composable(Screen.Auth.route) {
            AuthScreen(
                viewModel = authViewModel,
                onNavigateToPhoneVerification = {
                    navController.navigate(Screen.PhoneVerification.route) {
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                },
                onNavigateToPersonalization = {
                    navController.navigate(Screen.Personalization.route) {
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                },
                onNavigateToMainApp = {
                    profileViewModel.loadUserProfile()
                    navController.navigate(Screen.MainShell.route) {
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                },
                onNavigateToTerms = {
                    navController.navigate(Screen.TermsOfService.route)
                },
                onNavigateToPrivacy = {
                    navController.navigate(Screen.PrivacyPolicy.route)
                }
            )
        }

        // 3.5. Mandatory Phone Verification Screen
        composable(Screen.PhoneVerification.route) {
            PhoneVerificationScreen(
                viewModel = authViewModel,
                onNavigateToPersonalization = {
                    navController.navigate(Screen.Personalization.route) {
                        popUpTo(Screen.PhoneVerification.route) { inclusive = true }
                    }
                },
                onNavigateToMainApp = {
                    profileViewModel.loadUserProfile()
                    navController.navigate(Screen.MainShell.route) {
                        popUpTo(Screen.PhoneVerification.route) { inclusive = true }
                    }
                },
                onSignOutAndExit = {
                    profileViewModel.signOut()
                    navController.navigate(Screen.Auth.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // 4. Personalization Setup Flow (5 steps)
        composable(Screen.Personalization.route) {
            PersonalizationScreen(
                viewModel = personalizationViewModel,
                onComplete = {
                    profileViewModel.loadUserProfile()
                    navController.navigate(Screen.MainShell.route) {
                        popUpTo(Screen.Personalization.route) { inclusive = true }
                    }
                }
            )
        }

        // 5. Main App Shell (5 Tabs)
        composable(Screen.MainShell.route) {
            MainShellScreen(
                todayViewModel = todayViewModel,
                planViewModel = planViewModel,
                nityaViewModel = nityaViewModel,
                progressViewModel = progressViewModel,
                profileViewModel = profileViewModel,
                onNavigateToPremium = {
                    premiumViewModel.loadSubscriptionState()
                    navController.navigate(Screen.Premium.route)
                },
                onNavigateToWellness = {
                    navController.navigate(Screen.Wellness.route)
                },
                onNavigateToLifestyle = {
                    navController.navigate(Screen.Lifestyle.route)
                },
                onSignOut = {
                    navController.navigate(Screen.Auth.route) {
                        popUpTo(Screen.MainShell.route) { inclusive = true }
                    }
                }
            )
        }

        // 6. Wellness & Health Engine Hub Screen
        composable(Screen.Wellness.route) {
            WellnessScreen(
                viewModel = wellnessViewModel,
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        // 6.5. Lifestyle Engine (Nutrition, Fitness, Personal Care)
        composable(Screen.Lifestyle.route) {
            LifestyleScreen(
                viewModel = lifestyleViewModel,
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        // 7. Premium & Entitlements Screen
        composable(Screen.Premium.route) {
            PremiumScreen(
                viewModel = premiumViewModel,
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        // 7. Terms of Service Screen
        composable(Screen.TermsOfService.route) {
            LegalScreen(
                title = "Terms of Service",
                content = """
                    Welcome to Nitya One.

                    1. Acceptance of Terms
                    By creating an account or accessing Nitya One, you agree to these Terms of Service. If you do not agree, please do not use the application.

                    2. Service Purpose
                    Nitya One is an everyday life companion designed to assist with personal planning, task coordination, routines, and wellness tracking. All advice and suggestions provided are for personal organization and informational purposes only.

                    3. Account Security
                    You are responsible for safeguarding your login credentials. Notify us immediately of any unauthorized use of your account.

                    4. Starter Trial & Subscriptions
                    Every new registered user receives a complimentary 7-day Starter Trial. During Phase 2, paid purchases and recurring subscription charges are safely disabled. Trial status is authoritatively maintained in cloud services and will not be prematurely reset.

                    5. Acceptable Use
                    You agree not to reverse engineer, abuse, or interfere with the infrastructure or integrity of the service.
                """.trimIndent(),
                onBack = { navController.popBackStack() },
                testTag = "screen_terms_of_service"
            )
        }

        // 8. Privacy Policy Screen
        composable(Screen.PrivacyPolicy.route) {
            LegalScreen(
                title = "Privacy Policy",
                content = """
                    Nitya One Privacy Policy

                    1. Local-First Philosophy
                    We believe your personal schedule, routines, nutrition, and wellness habits belong to you. Nitya One stores and caches all records locally in an encrypted on-device Room database for offline accessibility and speed.

                    2. Nitya AI & Intelligence (Firebase AI Logic)
                    When you interact with Nitya conversational assistant, your message along with minimal, high-signal contextual summaries (such as local time, language preference, and relevant task/nutrition status) are securely processed via Firebase AI Logic and Google Gemini.
                    Chat history, conversation sessions, and action logs remain stored locally on your device. We do not dump your full database into AI prompts.

                    3. Data Stored in the Cloud
                    When you sign in with Google or create an account, your profile metadata and trial timestamps are securely synchronized with Google Cloud Firestore protected by strict user-isolation security rules.

                    4. User Isolation & Zero Data Monetization
                    Your data is never sold, leased, or monetized to third-party advertising networks.

                    5. Health & Lifestyle Disclaimers
                    Hydration benchmarks, sleep calculations, BMI, nutrition metrics, and skincare routines are personal self-care guides and habit tools, not medical advice or diagnoses.
                """.trimIndent(),
                onBack = { navController.popBackStack() },
                testTag = "screen_privacy_policy"
            )
        }
    }
}
