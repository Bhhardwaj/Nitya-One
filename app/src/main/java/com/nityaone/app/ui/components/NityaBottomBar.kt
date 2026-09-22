package com.nityaone.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nityaone.app.navigation.BottomTab
import com.nityaone.app.ui.theme.SereneOutlineVariant
import com.nityaone.app.ui.theme.SerenePrimaryContainer
import com.nityaone.app.ui.theme.SereneSecondaryContainer
import com.nityaone.app.ui.theme.SereneSurfaceLow
import com.nityaone.app.ui.theme.SereneTertiary

@Composable
fun NityaBottomBar(
    currentTab: BottomTab,
    onTabSelected: (BottomTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.94f),
            shadowElevation = 16.dp,
            shape = RoundedCornerShape(34.dp),
            border = androidx.compose.foundation.BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Tab 1: Today
                NavigationTabItem(
                    tab = BottomTab.TODAY,
                    isSelected = currentTab == BottomTab.TODAY,
                    selectedIcon = Icons.Filled.WbSunny,
                    unselectedIcon = Icons.Outlined.WbSunny,
                    onSelect = { onTabSelected(BottomTab.TODAY) },
                    modifier = Modifier.weight(1f)
                )

                // Tab 2: Plan
                NavigationTabItem(
                    tab = BottomTab.PLAN,
                    isSelected = currentTab == BottomTab.PLAN,
                    selectedIcon = Icons.Filled.CalendarMonth,
                    unselectedIcon = Icons.Outlined.CalendarMonth,
                    onSelect = { onTabSelected(BottomTab.PLAN) },
                    modifier = Modifier.weight(1f)
                )

                // Tab 3: Central Nitya Orb
                Box(
                    modifier = Modifier.weight(1.2f),
                    contentAlignment = Alignment.Center
                ) {
                    NityaHeroCenterButton(
                        isSelected = currentTab == BottomTab.NITYA,
                        onClick = { onTabSelected(BottomTab.NITYA) }
                    )
                }

                // Tab 4: Progress
                NavigationTabItem(
                    tab = BottomTab.PROGRESS,
                    isSelected = currentTab == BottomTab.PROGRESS,
                    selectedIcon = Icons.Filled.Insights,
                    unselectedIcon = Icons.Outlined.Insights,
                    onSelect = { onTabSelected(BottomTab.PROGRESS) },
                    modifier = Modifier.weight(1f)
                )

                // Tab 5: Profile
                NavigationTabItem(
                    tab = BottomTab.PROFILE,
                    isSelected = currentTab == BottomTab.PROFILE,
                    selectedIcon = Icons.Filled.AccountCircle,
                    unselectedIcon = Icons.Outlined.AccountCircle,
                    onSelect = { onTabSelected(BottomTab.PROFILE) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun NavigationTabItem(
    tab: BottomTab,
    isSelected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
        label = "tab_color"
    )

    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.05f else 1f,
        animationSpec = spring(),
        label = "tab_scale"
    )

    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(tab.testTag)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, radius = 24.dp),
                onClick = onSelect
            )
            .padding(vertical = 4.dp)
            .scale(scale),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (isSelected) selectedIcon else unselectedIcon,
            contentDescription = tab.title,
            tint = contentColor,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = tab.title,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun NityaHeroCenterButton(
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.08f else 1.0f,
        animationSpec = spring(),
        label = "hero_scale"
    )

    val gradient = Brush.linearGradient(
        colors = listOf(
            SerenePrimaryContainer,
            SereneSecondaryContainer,
            SereneTertiary
        )
    )

    Box(
        modifier = Modifier
            .offset(y = (-14).dp)
            .scale(scale)
            .testTag(BottomTab.NITYA.testTag)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = false, radius = 32.dp),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .shadow(
                    elevation = if (isSelected) 18.dp else 12.dp,
                    shape = CircleShape,
                    ambientColor = SerenePrimaryContainer,
                    spotColor = SereneTertiary
                )
                .clip(CircleShape)
                .background(gradient)
                .border(
                    width = if (isSelected) 2.dp else 1.5.dp,
                    color = Color.White.copy(alpha = 0.85f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = "Nitya AI Assistant",
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}
