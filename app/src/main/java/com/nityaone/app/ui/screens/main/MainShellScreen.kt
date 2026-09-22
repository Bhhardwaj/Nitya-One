package com.nityaone.app.ui.screens.main

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.nityaone.app.navigation.BottomTab
import com.nityaone.app.ui.components.NityaBottomBar
import com.nityaone.app.ui.screens.nitya.NityaScreen
import com.nityaone.app.ui.screens.plan.PlanScreen
import com.nityaone.app.ui.screens.profile.ProfileScreen
import com.nityaone.app.ui.screens.progress.ProgressScreen
import com.nityaone.app.ui.screens.today.TodayScreen
import com.nityaone.app.viewmodel.NityaViewModel
import com.nityaone.app.viewmodel.PlanViewModel
import com.nityaone.app.viewmodel.ProfileViewModel
import com.nityaone.app.viewmodel.ProgressViewModel
import com.nityaone.app.viewmodel.TodayViewModel

@Composable
fun MainShellScreen(
    todayViewModel: TodayViewModel,
    planViewModel: PlanViewModel,
    nityaViewModel: NityaViewModel,
    progressViewModel: ProgressViewModel,
    profileViewModel: ProfileViewModel,
    onNavigateToPremium: () -> Unit,
    onNavigateToWellness: () -> Unit = {},
    onNavigateToLifestyle: () -> Unit = {},
    onSignOut: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var currentTab by remember { mutableStateOf(BottomTab.TODAY) }

    Scaffold(
        modifier = modifier.fillMaxSize().testTag("main_shell_screen"),
        bottomBar = {
            NityaBottomBar(
                currentTab = currentTab,
                onTabSelected = { selectedTab ->
                    currentTab = selectedTab
                }
            )
        }
    ) { _ ->
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            Crossfade(
                targetState = currentTab,
                animationSpec = tween(durationMillis = 200),
                label = "tab_crossfade"
            ) { tab ->
                when (tab) {
                    BottomTab.TODAY -> TodayScreen(
                        viewModel = todayViewModel,
                        onNavigateToNitya = { currentTab = BottomTab.NITYA },
                        onNavigateToWellness = onNavigateToWellness,
                        onNavigateToLifestyle = onNavigateToLifestyle
                    )
                    BottomTab.PLAN -> PlanScreen(
                        viewModel = planViewModel
                    )
                    BottomTab.NITYA -> NityaScreen(
                        viewModel = nityaViewModel
                    )
                    BottomTab.PROGRESS -> ProgressScreen(
                        viewModel = progressViewModel,
                        onNavigateToWellness = onNavigateToWellness,
                        onNavigateToLifestyle = onNavigateToLifestyle
                    )
                    BottomTab.PROFILE -> ProfileScreen(
                        viewModel = profileViewModel,
                        onNavigateToPremium = onNavigateToPremium,
                        onSignOut = onSignOut
                    )
                }
            }
        }
    }
}
