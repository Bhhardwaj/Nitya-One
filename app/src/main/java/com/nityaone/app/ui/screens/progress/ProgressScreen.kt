package com.nityaone.app.ui.screens.progress

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nityaone.app.models.DayActivity
import com.nityaone.app.models.HabitItem
import com.nityaone.app.ui.theme.ColorFitness
import com.nityaone.app.ui.theme.ColorHabit
import com.nityaone.app.ui.theme.ColorNutrition
import com.nityaone.app.ui.theme.ColorSkincare
import com.nityaone.app.ui.theme.ColorSleep
import com.nityaone.app.ui.theme.ColorWater
import com.nityaone.app.ui.theme.NityaCyanAccent
import com.nityaone.app.ui.theme.NityaIndigoPrimary
import com.nityaone.app.ui.theme.NityaVioletSecondary
import com.nityaone.app.ui.theme.SereneOutlineVariant
import com.nityaone.app.ui.theme.SerenePrimary
import com.nityaone.app.ui.theme.SerenePrimaryContainer
import com.nityaone.app.ui.theme.SereneSecondaryContainer
import com.nityaone.app.ui.theme.SereneSurface
import com.nityaone.app.ui.theme.SereneSurfaceContainer
import com.nityaone.app.ui.theme.SereneSurfaceHigh
import com.nityaone.app.ui.theme.SereneSurfaceHighest
import com.nityaone.app.ui.theme.SereneTertiary
import com.nityaone.app.ui.theme.SereneTertiaryContainer
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.Brush
import com.nityaone.app.viewmodel.ProgressViewModel

@Composable
fun ProgressScreen(
    viewModel: ProgressViewModel,
    onNavigateToWellness: () -> Unit = {},
    onNavigateToLifestyle: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val water by viewModel.waterMetric.collectAsState()
    val sleep by viewModel.sleepMetric.collectAsState()
    val nutrition by viewModel.nutritionMetric.collectAsState()
    val activity by viewModel.activityMetric.collectAsState()
    val habits by viewModel.habits.collectAsState()
    val weeklyProgress by viewModel.weeklyProgress.collectAsState()

    val completedHabitsCount = habits.count { it.isCompleted }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .testTag("progress_screen")
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            item(key = "header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Progress",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Bio-circadian sync & daily health",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SereneTertiaryContainer.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, SereneTertiary.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(SereneTertiary)
                            )
                            Text(
                                text = "Health 88%",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = SereneTertiary
                            )
                        }
                    }
                }
            }

            // Weekly Summary Native Chart Card
            item(key = "weekly_chart") {
                WeeklyProgressChartCard(weeklyDays = weeklyProgress)
            }

            // Dedicated Wellness Engine Hub Card
            item(key = "wellness_engine_hub_card") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onNavigateToWellness)
                        .testTag("progress_wellness_hub_card"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = SereneSurfaceHigh
                    ),
                    border = BorderStroke(1.dp, SereneOutlineVariant.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.Transparent,
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Brush.linearGradient(listOf(SerenePrimaryContainer, SereneSecondaryContainer))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.SelfImprovement,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = "Personal Wellness Hub",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Track water, sleep sessions & daily check-ins",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Filled.ChevronRight,
                            contentDescription = "Open Wellness Hub",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Metrics Grid (Water, Sleep, Nutrition, Activity)
            item(key = "metrics_header") {
                Text(
                    text = "Daily Vitals",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            // Water & Sleep Row
            item(key = "vitals_row_1") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val waterPct = if (water.targetLiters > 0f) ((water.currentLiters / water.targetLiters) * 100).toInt() else 0
                    MetricCard(
                        title = "Water",
                        currentDisplay = "${water.currentLiters}L",
                        targetDisplay = "/ ${water.targetLiters}L",
                        progress = (water.currentLiters / water.targetLiters).coerceIn(0f, 1f),
                        icon = Icons.Filled.LocalDrink,
                        accentColor = ColorWater,
                        subtitle = "$waterPct% of daily target",
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onNavigateToWellness)
                            .testTag("metric_water")
                    )
                    MetricCard(
                        title = "Sleep",
                        currentDisplay = "${sleep.hours}h ${sleep.minutes}m",
                        targetDisplay = "/ ${sleep.targetHours}h",
                        progress = ((sleep.hours * 60 + sleep.minutes) / (sleep.targetHours * 60f)).coerceIn(0f, 1f),
                        icon = Icons.Filled.Bedtime,
                        accentColor = ColorSleep,
                        subtitle = "Optimal deep sleep",
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onNavigateToWellness)
                            .testTag("metric_sleep")
                    )
                }
            }

            // Nutrition & Activity Row
            item(key = "vitals_row_2") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricCard(
                        title = "Nutrition",
                        currentDisplay = "${nutrition.consumedKcal}",
                        targetDisplay = "/ ${nutrition.targetKcal} kcal",
                        progress = (nutrition.consumedKcal / nutrition.targetKcal.toFloat()).coerceIn(0f, 1f),
                        icon = Icons.Filled.Restaurant,
                        accentColor = ColorNutrition,
                        subtitle = "P: 75g • C: 140g • F: 42g",
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onNavigateToLifestyle)
                            .testTag("metric_nutrition")
                    )
                    MetricCard(
                        title = "Activity",
                        currentDisplay = "${activity.currentSteps}",
                        targetDisplay = "/ ${activity.targetSteps}",
                        progress = (activity.currentSteps / activity.targetSteps.toFloat()).coerceIn(0f, 1f),
                        icon = Icons.Filled.DirectionsWalk,
                        accentColor = ColorFitness,
                        subtitle = "${activity.activeMinutes}m active • 340 kcal",
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onNavigateToLifestyle)
                            .testTag("metric_activity")
                    )
                }
            }

            // Habits Section
            item(key = "habits_header") {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Habits",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    if (habits.isNotEmpty()) {
                        Surface(
                            color = ColorHabit.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "$completedHabitsCount / ${habits.size} completed",
                                style = MaterialTheme.typography.labelSmall,
                                color = ColorHabit,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            if (habits.isEmpty()) {
                item(key = "empty_habits_state") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                            .testTag("habits_empty_state_card"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SelfImprovement,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "No habits tracked yet",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Build routines and positive daily habits. When habits are configured, your streaks and completion history will appear here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(habits, key = { it.id }) { habit ->
                    HabitRowItem(
                        habit = habit,
                        onToggle = { viewModel.toggleHabit(habit.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricCard(
    title: String,
    currentDisplay: String,
    targetDisplay: String,
    progress: Float,
    icon: ImageVector,
    accentColor: Color,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = SereneSurfaceHigh
        ),
        border = BorderStroke(1.dp, SereneOutlineVariant.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = currentDisplay,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = targetDisplay,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = accentColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun WeeklyProgressChartCard(
    weeklyDays: List<DayActivity>
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("weekly_progress_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = SereneSurfaceHigh
        ),
        border = BorderStroke(1.dp, SereneOutlineVariant.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Weekly Consistency",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "84% average completion this week",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    color = ColorNutrition.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "+12% vs last week",
                        style = MaterialTheme.typography.labelSmall,
                        color = ColorNutrition,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Lightweight Native Canvas Bar Chart
            val barActiveColor = SerenePrimaryContainer
            val barTodayColor = SereneTertiary
            val barTrackColor = SereneSurfaceHighest

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val count = weeklyDays.size
                    val spacing = size.width / count
                    val barWidth = 18.dp.toPx()
                    val maxHeight = size.height - 24.dp.toPx()

                    weeklyDays.forEachIndexed { index, day ->
                        val centerX = spacing * index + spacing / 2f
                        val barHeight = maxHeight * day.scorePercentage
                        val topY = maxHeight - barHeight

                        // Background track bar
                        drawRoundRect(
                            color = barTrackColor,
                            topLeft = Offset(centerX - barWidth / 2f, 0f),
                            size = Size(barWidth, maxHeight),
                            cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                        )

                        // Filled active bar
                        drawRoundRect(
                            color = if (day.isToday) barTodayColor else barActiveColor,
                            topLeft = Offset(centerX - barWidth / 2f, topY),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Day Labels Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                weeklyDays.forEach { day ->
                    Text(
                        text = day.dayOfWeek,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Normal,
                        color = if (day.isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun HabitRowItem(
    habit: HabitItem,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("habit_card_${habit.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (habit.isCompleted)
                SereneSurfaceContainer.copy(alpha = 0.45f)
            else
                SereneSurfaceHigh
        ),
        border = BorderStroke(
            1.dp,
            if (habit.isCompleted) Color.Transparent else SereneOutlineVariant.copy(alpha = 0.35f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (habit.isCompleted) 0.dp else 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onToggle,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = if (habit.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                    contentDescription = if (habit.isCompleted) "Completed" else "Incomplete",
                    tint = if (habit.isCompleted) ColorHabit else MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = habit.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = if (habit.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${habit.streakDays} day streak 🔥",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                color = ColorHabit.copy(alpha = 0.1f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = if (habit.isCompleted) "Done" else "Pending",
                    style = MaterialTheme.typography.labelSmall,
                    color = ColorHabit,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}
