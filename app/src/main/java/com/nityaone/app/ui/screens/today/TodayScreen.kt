package com.nityaone.app.ui.screens.today

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddTask
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalDining
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.nityaone.app.models.ItemType
import com.nityaone.app.ui.components.QuickActionBottomSheet
import com.nityaone.app.ui.theme.SereneOutlineVariant
import com.nityaone.app.ui.theme.SerenePrimary
import com.nityaone.app.ui.theme.SerenePrimaryContainer
import com.nityaone.app.ui.theme.SereneSecondary
import com.nityaone.app.ui.theme.SereneSecondaryContainer
import com.nityaone.app.ui.theme.SereneSurface
import com.nityaone.app.ui.theme.SereneSurfaceContainer
import com.nityaone.app.ui.theme.SereneSurfaceHigh
import com.nityaone.app.ui.theme.SereneSurfaceHighest
import com.nityaone.app.ui.theme.SereneTertiary
import com.nityaone.app.ui.theme.SereneTertiaryContainer
import com.nityaone.app.viewmodel.TodayViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TodayScreen(
    viewModel: TodayViewModel,
    onNavigateToNitya: () -> Unit,
    onNavigateToWellness: () -> Unit = {},
    onNavigateToLifestyle: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val quickActionType by viewModel.showQuickActionSheet.collectAsState()
    var showMindfulDialog by remember { mutableStateOf(false) }

    val currentDateFormatted = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date())

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SereneSurface)
            .statusBarsPadding()
            .testTag("today_screen")
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Top Brand Bar: NITYA ONE • Today
            item(key = "top_brand_bar") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(SereneTertiary)
                        )
                        Text(
                            text = "NITYA ONE",
                            color = SereneTertiary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        )
                        Text(
                            text = "•",
                            color = SereneOutlineVariant,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "Today",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Notifications button
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(SereneSurfaceHigh)
                                .border(1.dp, SereneOutlineVariant.copy(alpha = 0.35f), CircleShape)
                                .clickable { },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Notifications,
                                contentDescription = "Notifications",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .align(Alignment.TopEnd)
                                    .padding(top = 8.dp, end = 8.dp)
                                    .clip(CircleShape)
                                    .background(SereneTertiary)
                            )
                        }

                        // User Avatar
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .border(
                                    width = 1.5.dp,
                                    brush = Brush.linearGradient(
                                        listOf(SerenePrimaryContainer, SereneTertiary)
                                    ),
                                    shape = CircleShape
                                )
                                .background(SereneSurfaceHighest),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "A",
                                color = SerenePrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }

            // 2. Circadian Sync & Greeting Section
            item(key = "circadian_greeting") {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "< BIO-CIRCADIAN SYNC ACTIVE",
                        color = SereneTertiary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Good morning, Aman",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = currentDateFormatted,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Mindful trigger button
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(SereneSurfaceHigh)
                                .border(
                                    width = 1.5.dp,
                                    brush = Brush.linearGradient(
                                        listOf(SereneTertiary, SereneSecondaryContainer)
                                    ),
                                    shape = CircleShape
                                )
                                .clickable { showMindfulDialog = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SelfImprovement,
                                contentDescription = "Mindful Focus",
                                tint = SereneTertiary,
                                modifier = Modifier.size(24.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .align(Alignment.TopEnd)
                                    .clip(CircleShape)
                                    .background(SereneTertiary)
                            )
                        }
                    }
                }
            }

            // 3. Nitya Attention Card (Proactive Items)
            item(key = "nitya_attention_card") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(12.dp, RoundedCornerShape(24.dp), ambientColor = SerenePrimaryContainer.copy(alpha = 0.25f))
                        .testTag("nitya_attention_card"),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = SereneSurfaceHigh),
                    border = BorderStroke(1.dp, SereneOutlineVariant.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                listOf(SerenePrimaryContainer, SereneTertiary)
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = "Nitya",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = SerenePrimary
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SereneTertiaryContainer.copy(alpha = 0.25f)
                            ) {
                                Text(
                                    text = "3 proactive items",
                                    color = SereneTertiary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "3 things need your attention today:",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Item 1: Meeting with CA
                        AttentionItemRow(
                            dotColor = SereneTertiary,
                            title = "Meeting with CA at 11:30 AM",
                            subtitle = "Tax planning & Q3 filings review",
                            tag = "11:30 AM",
                            tagColor = SereneSecondaryContainer
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Item 2: Hydration check
                        AttentionItemRow(
                            dotColor = SerenePrimary,
                            title = "Hydration check: 1.8 / 3.0 L",
                            subtitle = "60% completed • Next glass due in 25m",
                            tag = "+250ml",
                            tagColor = SereneTertiaryContainer,
                            onTagClick = { viewModel.quickLogWater(250) }
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Item 3: Push workout
                        AttentionItemRow(
                            dotColor = SereneSecondary,
                            title = "Push workout planned for 7:00 PM",
                            subtitle = "Chest & Triceps • Pre-workout meal at 5:30",
                            tag = "Scheduled",
                            tagColor = SereneSurfaceHighest
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Button(
                                onClick = onNavigateToNitya,
                                shape = RoundedCornerShape(20.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .background(
                                        brush = Brush.horizontalGradient(
                                            listOf(SerenePrimaryContainer, SereneSecondaryContainer)
                                        ),
                                        shape = RoundedCornerShape(20.dp)
                                    )
                                    .testTag("ask_nitya_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Ask Nitya",
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White,
                                        fontSize = 13.sp
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Today's Progress Card (6 of 9 rituals completed, 67%, 9 segmented pills)
            item(key = "todays_progress_card") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SereneSurfaceHigh),
                    border = BorderStroke(1.dp, SereneOutlineVariant.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = SereneTertiary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Today's Progress",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = SereneSurfaceContainer
                            ) {
                                Text(
                                    text = "• On track • Focused",
                                    color = SereneTertiary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = "6 of 9 rituals completed",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "67%",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = SereneTertiary
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // 9 Segmented Progress Pills
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for (i in 0 until 9) {
                                val pillColor = when {
                                    i < 3 -> SereneTertiary
                                    i < 6 -> SerenePrimaryContainer
                                    else -> SereneSurfaceHighest
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(pillColor)
                                )
                            }
                        }
                    }
                }
            }

            // 5. Quick Add Horizontal Row (+ Task, + Reminder, + Water, + Food, More)
            item(key = "quick_add_row") {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        QuickAddPill(
                            icon = Icons.Filled.AddTask,
                            label = "+ Task",
                            onClick = { viewModel.openQuickAction(ItemType.TASK) }
                        )
                    }
                    item {
                        QuickAddPill(
                            icon = Icons.Filled.NotificationsActive,
                            label = "+ Reminder",
                            onClick = { viewModel.openQuickAction(ItemType.REMINDER) }
                        )
                    }
                    item {
                        QuickAddPill(
                            icon = Icons.Filled.WaterDrop,
                            label = "+ Water",
                            onClick = { viewModel.quickLogWater(250) }
                        )
                    }
                    item {
                        QuickAddPill(
                            icon = Icons.Filled.LocalDining,
                            label = "+ Food",
                            onClick = { onNavigateToLifestyle() }
                        )
                    }
                    item {
                        QuickAddPill(
                            icon = Icons.Filled.MoreHoriz,
                            label = "More",
                            onClick = { viewModel.openQuickAction(ItemType.TASK) }
                        )
                    }
                }
            }

            // 6. "Your Day" (Vertical Connected Timeline)
            item(key = "your_day_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Your Day",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SerenePrimaryContainer.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "4 upcoming",
                                color = SerenePrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Text(
                        text = "Detailed view >",
                        color = SereneTertiary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.clickable { onNavigateToNitya() }
                    )
                }
            }

            // Timeline Node 1: Completed Morning Routine
            item(key = "timeline_node_1") {
                ConnectedTimelineNode(
                    time = "9:00 AM",
                    title = "Morning Routine",
                    subtitle = "4 of 5 complete (Sunlight, hydration, journaling)",
                    isCompleted = true,
                    isFirst = true
                )
            }

            // Timeline Node 2: Active CA Meeting
            item(key = "timeline_node_2") {
                ActiveTimelineCard(
                    time = "11:30 AM",
                    title = "CA Meeting • Business",
                    subtitle = "Google Meet with Rajesh • FY25 advance tax forecast",
                    badge = "Starts in 45m",
                    onJoinCall = { },
                    onBriefing = { onNavigateToNitya() }
                )
            }

            // Timeline Node 3: Lunch
            item(key = "timeline_node_3") {
                ConnectedTimelineNode(
                    time = "1:00 PM",
                    title = "Lunch • High Protein Bowl",
                    subtitle = "520 kcal logged • Quinoa, grilled paneer & greens",
                    tag = "Planned meal"
                )
            }

            // Timeline Node 4: Call Rahul
            item(key = "timeline_node_4") {
                ConnectedTimelineNode(
                    time = "4:00 PM",
                    title = "Call Rahul • Strategy Sync",
                    subtitle = "Review app metrics & design sprints",
                    tag = "30m"
                )
            }

            // Timeline Node 5: Push Day Workout
            item(key = "timeline_node_5") {
                ConnectedTimelineNode(
                    time = "7:00 PM",
                    title = "Push Day Workout • 6 exercises",
                    subtitle = "Incline dumbbell bench, lateral raises, triceps dip",
                    tag = "Strength"
                )
            }

            // Timeline Node 6: Night Routine
            item(key = "timeline_node_6") {
                ConnectedTimelineNode(
                    time = "9:30 PM",
                    title = "Night Routine • Skincare & Reading",
                    subtitle = "Digital detox starts at 10:15 PM",
                    tag = "Wind down",
                    isLast = true
                )
            }

            // 7. Wellness Hub Glance Card (3 Columns: Water, Sleep, Mood)
            item(key = "wellness_glance") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToWellness() },
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = SereneSurfaceHigh),
                    border = BorderStroke(1.dp, SereneOutlineVariant.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SelfImprovement,
                                    contentDescription = null,
                                    tint = SereneTertiary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Wellness",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = "View Hub ->",
                                color = SereneTertiary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Mini 1: Water
                            WellnessMiniModule(
                                icon = Icons.Filled.WaterDrop,
                                iconColor = SereneTertiary,
                                label = "Water",
                                value = "1.8 / 3L",
                                subValue = "60%",
                                modifier = Modifier.weight(1f)
                            )

                            // Mini 2: Sleep
                            WellnessMiniModule(
                                icon = Icons.Filled.Bedtime,
                                iconColor = SereneSecondary,
                                label = "Sleep",
                                value = "7h 14m",
                                subValue = "Good",
                                modifier = Modifier.weight(1f)
                            )

                            // Mini 3: Check-in
                            WellnessMiniModule(
                                icon = Icons.Filled.Mood,
                                iconColor = SerenePrimary,
                                label = "Check-in",
                                value = "Pending",
                                subValue = "Log Mood",
                                isAction = true,
                                onAction = { onNavigateToWellness() },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 8. Lifestyle Engine Glance Card (Nutrition, Fitness, Self Care)
            item(key = "lifestyle_glance") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToLifestyle() },
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = SereneSurfaceHigh),
                    border = BorderStroke(1.dp, SereneOutlineVariant.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Tune,
                                    contentDescription = null,
                                    tint = SereneTertiary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Lifestyle",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = "View Hub ->",
                                color = SereneTertiary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Nutrition Summary Box
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SereneSurfaceContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Nutrition Summary",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "1,420 / 2,100 kcal",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    MacroPill("P", "82g", SereneTertiary)
                                    MacroPill("C", "140g", SerenePrimary)
                                    MacroPill("F", "48g", SereneSecondary)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = SereneSurfaceContainer,
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.FitnessCenter,
                                        contentDescription = null,
                                        tint = SereneSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column {
                                        Text("Push Day", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                        Text("7:00 PM tonight", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = SereneSurfaceContainer,
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Spa,
                                        contentDescription = null,
                                        tint = SerenePrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column {
                                        Text("Night Routine", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                        Text("Pending (9:30P)", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Mindful Breathing Dialog
        if (showMindfulDialog) {
            MindfulCenteringDialog(onDismiss = { showMindfulDialog = false })
        }

        // Quick Action Bottom Sheet
        QuickActionBottomSheet(
            type = quickActionType,
            onDismiss = { viewModel.closeQuickAction() },
            onSaveItem = { title, category, type, time ->
                viewModel.addQuickItem(title, category, type, time)
            },
            onQuickWater = { ml ->
                viewModel.quickLogWater(ml)
            },
            onOpenWellnessHub = onNavigateToWellness
        )
    }
}

@Composable
private fun AttentionItemRow(
    dotColor: Color,
    title: String,
    subtitle: String,
    tag: String,
    tagColor: Color,
    onTagClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Column {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(10.dp),
            color = tagColor.copy(alpha = 0.35f),
            modifier = Modifier.clickable(enabled = onTagClick != null) { onTagClick?.invoke() }
        ) {
            Text(
                text = tag,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun QuickAddPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = SereneSurfaceHigh,
        border = BorderStroke(1.dp, SereneOutlineVariant.copy(alpha = 0.3f)),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = SereneTertiary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ConnectedTimelineNode(
    time: String,
    title: String,
    subtitle: String,
    tag: String? = null,
    isCompleted: Boolean = false,
    isFirst: Boolean = false,
    isLast: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Timeline Track
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(24.dp)
        ) {
            if (!isFirst) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(10.dp)
                        .background(SereneOutlineVariant.copy(alpha = 0.35f))
                )
            }
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(if (isCompleted) SereneTertiary.copy(alpha = 0.2f) else SereneSurfaceHighest)
                    .border(
                        1.5.dp,
                        if (isCompleted) SereneTertiary else SereneOutlineVariant.copy(alpha = 0.5f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isCompleted) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = SereneTertiary,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(54.dp)
                        .background(SereneOutlineVariant.copy(alpha = 0.35f))
                )
            }
        }

        // Content
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = SereneSurfaceHigh,
            border = BorderStroke(1.dp, SereneOutlineVariant.copy(alpha = 0.2f)),
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 6.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = time,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = SereneTertiary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = title,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = if (isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                        color = if (isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (tag != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = SereneSurfaceContainer
                    ) {
                        Text(
                            text = tag,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveTimelineCard(
    time: String,
    title: String,
    subtitle: String,
    badge: String,
    onJoinCall: () -> Unit,
    onBriefing: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Track
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(10.dp)
                    .background(SereneOutlineVariant.copy(alpha = 0.35f))
            )
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(SereneTertiary)
                    .border(2.dp, Color.White, CircleShape)
            )
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(84.dp)
                    .background(SereneOutlineVariant.copy(alpha = 0.35f))
            )
        }

        // Glowing Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SereneSurfaceContainer),
            border = BorderStroke(1.5.dp, SereneTertiary.copy(alpha = 0.6f)),
            modifier = Modifier
                .weight(1f)
                .shadow(12.dp, RoundedCornerShape(20.dp), ambientColor = SereneTertiary.copy(alpha = 0.3f))
                .padding(bottom = 6.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = time,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = SereneTertiary
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SereneTertiaryContainer.copy(alpha = 0.4f)
                    ) {
                        Text(
                            text = badge,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = SereneTertiary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onJoinCall,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SerenePrimaryContainer),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Filled.VideoCall, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Text("Join Call", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SereneSurfaceHigh,
                        border = BorderStroke(1.dp, SereneOutlineVariant.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .height(34.dp)
                            .clickable(onClick = onBriefing)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Filled.Description, contentDescription = null, tint = SereneTertiary, modifier = Modifier.size(14.dp))
                            Text("Briefing", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WellnessMiniModule(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    label: String,
    value: String,
    subValue: String,
    isAction: Boolean = false,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SereneSurfaceContainer,
        modifier = modifier.clickable(enabled = isAction) { onAction?.invoke() }
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subValue,
                fontSize = 10.sp,
                fontWeight = if (isAction) FontWeight.Bold else FontWeight.Normal,
                color = if (isAction) SereneTertiary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MacroPill(name: String, value: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.2f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(text = name, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = color)
            Text(text = value, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun MindfulCenteringDialog(onDismiss: () -> Unit) {
    val transition = rememberInfiniteTransition(label = "breathe_pulse")
    val breathScale by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath_scale"
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = SereneSurfaceHigh),
            border = BorderStroke(1.dp, SereneTertiary.copy(alpha = 0.3f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "1-Minute Centering",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                Box(
                    modifier = Modifier
                        .size(130.dp)
                        .scale(breathScale)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    SereneTertiary.copy(alpha = 0.45f),
                                    SerenePrimaryContainer.copy(alpha = 0.25f),
                                    Color.Transparent
                                )
                            )
                        )
                        .border(1.5.dp, SereneTertiary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.SelfImprovement,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(48.dp)
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    text = "Breathe in slowly... Release tension.",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Restoring neuro-circadian balance.",
                    fontSize = 12.sp,
                    color = SereneTertiary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SerenePrimaryContainer)
                ) {
                    Text("Complete", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
