package com.nityaone.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nityaone.app.models.ItemType
import com.nityaone.app.models.TimelineCategory
import com.nityaone.app.models.TimelineItem
import com.nityaone.app.ui.theme.ColorFitness
import com.nityaone.app.ui.theme.ColorMeeting
import com.nityaone.app.ui.theme.ColorNutrition
import com.nityaone.app.ui.theme.ColorSkincare
import com.nityaone.app.ui.theme.ColorSleep
import com.nityaone.app.ui.theme.ColorWater
import com.nityaone.app.ui.theme.NityaCyanAccent
import com.nityaone.app.ui.theme.NityaIndigoLight
import com.nityaone.app.ui.theme.NityaIndigoPrimary
import com.nityaone.app.ui.theme.NityaVioletSecondary

@Composable
fun NityaInsightCard(
    attentionCount: Int,
    onAskNitya: () -> Unit,
    modifier: Modifier = Modifier,
    summaryText: String? = null
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("nitya_insight_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            NityaIndigoPrimary.copy(alpha = 0.08f),
                            NityaVioletSecondary.copy(alpha = 0.05f),
                            Color.Transparent
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            NityaIndigoPrimary.copy(alpha = 0.35f),
                            NityaCyanAccent.copy(alpha = 0.2f),
                            Color.Transparent
                        )
                    ),
                    shape = RoundedCornerShape(22.dp)
                )
                .padding(20.dp)
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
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
                                        listOf(NityaIndigoPrimary, NityaVioletSecondary)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = "Nitya Insight",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = "Nitya",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Surface(
                        color = NityaIndigoPrimary.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Life Intelligence",
                            style = MaterialTheme.typography.labelSmall,
                            color = NityaIndigoPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                val headline = if (attentionCount == 0) {
                    "Your day is clear and focused."
                } else if (attentionCount == 1) {
                    "1 item needs your attention today."
                } else {
                    "$attentionCount items need your attention today."
                }

                Text(
                    text = headline,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(6.dp))

                val body = summaryText ?: if (attentionCount == 0) {
                    "No pending tasks or meetings scheduled. Tap + below or ask Nitya to plan your day."
                } else {
                    "Review your upcoming schedule and priorities below."
                }

                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onAskNitya,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ask_nitya_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Ask Nitya",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun QuickActionsRow(
    onActionClick: (ItemType) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        QuickActionButton(
            title = "Task",
            icon = Icons.Filled.TaskAlt,
            color = NityaIndigoPrimary,
            testTag = "quick_action_task",
            onClick = { onActionClick(ItemType.TASK) },
            modifier = Modifier.weight(1f)
        )
        QuickActionButton(
            title = "Reminder",
            icon = Icons.Filled.Alarm,
            color = ColorMeeting,
            testTag = "quick_action_reminder",
            onClick = { onActionClick(ItemType.REMINDER) },
            modifier = Modifier.weight(1f)
        )
        QuickActionButton(
            title = "Routine",
            icon = Icons.Filled.SelfImprovement,
            color = ColorSkincare,
            testTag = "quick_action_routine",
            onClick = { onActionClick(ItemType.ROUTINE) },
            modifier = Modifier.weight(1f)
        )
        QuickActionButton(
            title = "Water",
            icon = Icons.Filled.WaterDrop,
            color = ColorWater,
            testTag = "quick_action_water",
            onClick = { onActionClick(ItemType.METRIC) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun QuickActionButton(
    title: String,
    icon: ImageVector,
    color: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = color,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun TimelineSectionHeader(
    category: TimelineCategory,
    modifier: Modifier = Modifier
) {
    val categoryColor = when (category) {
        TimelineCategory.MORNING -> NityaCyanAccent
        TimelineCategory.WORK -> NityaIndigoPrimary
        TimelineCategory.HEALTH -> ColorNutrition
        TimelineCategory.EVENING -> ColorFitness
        TimelineCategory.NIGHT -> ColorSkincare
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 16.dp, bottom = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(categoryColor)
        )
        Text(
            text = category.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
fun TimelineItemRow(
    item: TimelineItem,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isMetric = item.type == ItemType.METRIC

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .testTag("timeline_item_${item.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (item.isCompleted)
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            else
                MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (item.isCompleted) 0.dp else 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = !isMetric, onClick = onToggle)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Leading Icon / Status Checkbox
            if (isMetric) {
                val icon = if (item.title.contains("Water", ignoreCase = true)) Icons.Filled.LocalDrink else Icons.Filled.DirectionsWalk
                val color = if (item.title.contains("Water", ignoreCase = true)) ColorWater else ColorNutrition
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(color.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = item.title,
                        tint = color,
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else {
                IconButton(
                    onClick = onToggle,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = if (item.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                        contentDescription = if (item.isCompleted) "Completed" else "Mark complete",
                        tint = if (item.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Main Details
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = if (item.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (item.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                )

                item.subtitle?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // If metric with progress values
                if (isMetric && item.progressValue != null && item.targetValue != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    val progressRatio = (item.progressValue / item.targetValue).coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { progressRatio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = if (item.title.contains("Water")) ColorWater else ColorNutrition,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        strokeCap = StrokeCap.Round
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Time / Metric Status Pill
            Surface(
                color = if (isMetric)
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                else
                    MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = item.timeOrDetail,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = if (isMetric) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickActionBottomSheet(
    type: ItemType?,
    onDismiss: () -> Unit,
    onSaveItem: (title: String, category: TimelineCategory, type: ItemType, time: String) -> Unit,
    onQuickWater: (amountMl: Int) -> Unit,
    onOpenWellnessHub: () -> Unit = {}
) {
    if (type == null) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var titleInput by remember { mutableStateOf("") }
    var timeInput by remember { mutableStateOf("12:00 PM") }
    var selectedCategory by remember { mutableStateOf(TimelineCategory.WORK) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .testTag("quick_action_sheet")
        ) {
            when (type) {
                ItemType.METRIC -> {
                    // Quick Water Log Sheet
                    Text(
                        text = "Quick Hydration Log",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Select an amount to add to your daily water intake.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { onQuickWater(250) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_water_250"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ColorWater)
                        ) {
                            Text("+250 ml")
                        }
                        Button(
                            onClick = { onQuickWater(500) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_water_500"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ColorWater)
                        ) {
                            Text("+500 ml")
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { onQuickWater(750) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("+750 ml (Water Bottle)")
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    androidx.compose.material3.TextButton(
                        onClick = {
                            onDismiss()
                            onOpenWellnessHub()
                        },
                        modifier = Modifier.fillMaxWidth().testTag("btn_open_wellness_hub")
                    ) {
                        Icon(imageVector = Icons.Filled.SelfImprovement, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Open Full Wellness & Vitals Hub", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                    }
                }
                else -> {
                    val label = when (type) {
                        ItemType.TASK -> "New Task"
                        ItemType.REMINDER -> "New Reminder"
                        ItemType.ROUTINE -> "New Routine"
                        else -> "New Schedule Item"
                    }
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        label = { Text("Title / Activity") },
                        placeholder = { Text("e.g. Call dentist, 15m stretch") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_item_title"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = timeInput,
                        onValueChange = { timeInput = it },
                        label = { Text("Scheduled Time") },
                        placeholder = { Text("e.g. 2:30 PM") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_item_time"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            if (titleInput.isNotBlank()) {
                                onSaveItem(titleInput.trim(), selectedCategory, type, timeInput)
                            }
                        },
                        enabled = titleInput.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("btn_save_quick_item"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Add to Schedule")
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
