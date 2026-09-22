package com.nityaone.app.ui.screens.plan

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.VideoCameraFront
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nityaone.app.models.ItemType
import com.nityaone.app.models.PlanItem
import com.nityaone.app.models.PlanPriority
import com.nityaone.app.models.PlanTimeFilter
import com.nityaone.app.ui.theme.ColorFitness
import com.nityaone.app.ui.theme.ColorMeeting
import com.nityaone.app.ui.theme.ColorNutrition
import com.nityaone.app.ui.theme.ColorSkincare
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
import com.nityaone.app.viewmodel.PlanViewModel
import java.util.Calendar

data class DayPickerItem(
    val dayName: String,
    val dayNumber: String,
    val isToday: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanScreen(
    viewModel: PlanViewModel,
    modifier: Modifier = Modifier
) {
    val selectedFilter by viewModel.selectedFilter.collectAsState()
    val selectedDateIndex by viewModel.selectedDateIndex.collectAsState()
    val planItems by viewModel.planItems.collectAsState()
    val showAddSheet by viewModel.showAddSheet.collectAsState()

    // Generate upcoming 7 days for the date selector
    val days = remember {
        val list = mutableListOf<DayPickerItem>()
        val cal = Calendar.getInstance()
        val dayNames = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
        for (i in 0 until 7) {
            val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1
            val dayOfMonth = cal.get(Calendar.DAY_OF_MONTH)
            list.add(
                DayPickerItem(
                    dayName = if (i == 0) "Today" else dayNames[dayOfWeek],
                    dayNumber = dayOfMonth.toString(),
                    isToday = i == 0
                )
            )
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }
        list
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .testTag("plan_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Text(
                    text = "Plan",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Smart timeline & routines",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Horizontal Date Selector
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(days.size) { index ->
                    val day = days[index]
                    val isSelected = selectedDateIndex == index
                    DateSelectorPill(
                        day = day,
                        isSelected = isSelected,
                        onClick = { viewModel.selectDate(index) },
                        modifier = Modifier.testTag("date_pill_$index")
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Time Filter Tabs: Today, Tomorrow, This Week
            TabRow(
                selectedTabIndex = selectedFilter.ordinal,
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = MaterialTheme.colorScheme.primary,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedFilter.ordinal]),
                        color = MaterialTheme.colorScheme.primary,
                        height = 3.dp
                    )
                },
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                PlanTimeFilter.values().forEach { filter ->
                    Tab(
                        selected = selectedFilter == filter,
                        onClick = { viewModel.selectFilter(filter) },
                        text = {
                            Text(
                                text = filter.label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selectedFilter == filter) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("filter_${filter.name}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Timeline Items List
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (planItems.isEmpty()) {
                    item(key = "empty_plan_state") {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp)
                                .testTag("plan_empty_state_card"),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.EventNote,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(44.dp)
                                )
                                Text(
                                    text = "No items scheduled",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Your schedule for this period is open. Tap the '+' button below to schedule a task, meeting, routine, or reminder.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(planItems, key = { it.id }) { item ->
                        PlanItemCard(
                            item = item,
                            onToggle = { viewModel.togglePlanItem(item.id) }
                        )
                    }
                }
            }
        }

        // Floating Action Button + (Add Task, Meeting, Reminder)
        Surface(
            onClick = { viewModel.openAddSheet() },
            shape = CircleShape,
            color = Color.Transparent,
            shadowElevation = 8.dp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 96.dp)
                .testTag("fab_add_plan_item")
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(SerenePrimaryContainer, SereneSecondaryContainer)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Add Item",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        // Add Item Modal Bottom Sheet
        if (showAddSheet) {
            AddPlanItemBottomSheet(
                onDismiss = { viewModel.closeAddSheet() },
                onAdd = { title, time, type, category, priority ->
                    viewModel.createPlanItem(title, time, type, category, priority)
                }
            )
        }
    }
}

@Composable
private fun DateSelectorPill(
    day: DayPickerItem,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .width(54.dp)
            .height(72.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        color = if (isSelected) Color.Transparent else SereneSurfaceHigh,
        shape = RoundedCornerShape(18.dp),
        tonalElevation = if (isSelected) 4.dp else 1.dp,
        border = if (isSelected)
            null
        else
            BorderStroke(
                1.dp,
                if (day.isToday) SerenePrimary.copy(alpha = 0.6f) else SereneOutlineVariant.copy(alpha = 0.35f)
            )
    ) {
        Box(
            modifier = if (isSelected)
                Modifier.background(Brush.verticalGradient(listOf(SerenePrimaryContainer, SereneSecondaryContainer)))
            else
                Modifier,
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = day.dayName,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSelected) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = day.dayNumber,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                )
                if (isSelected) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(SereneTertiary)
                    )
                }
            }
        }
    }
}

@Composable
private fun PlanItemCard(
    item: PlanItem,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val categoryColor = when (item.type) {
        ItemType.MEETING -> ColorMeeting
        ItemType.ROUTINE -> ColorSkincare
        ItemType.REMINDER -> ColorFitness
        else -> SereneTertiary
    }

    val typeIcon: ImageVector = when (item.type) {
        ItemType.MEETING -> Icons.Filled.VideoCameraFront
        ItemType.ROUTINE -> Icons.Filled.SelfImprovement
        ItemType.REMINDER -> Icons.Filled.Alarm
        else -> Icons.Filled.TaskAlt
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("plan_card_${item.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (item.isCompleted)
                SereneSurfaceContainer.copy(alpha = 0.45f)
            else
                SereneSurfaceHigh
        ),
        border = BorderStroke(
            1.dp,
            if (item.isCompleted) Color.Transparent else SereneOutlineVariant.copy(alpha = 0.35f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (item.isCompleted) 0.dp else 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Checkbox
            IconButton(
                onClick = onToggle,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = if (item.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                    contentDescription = if (item.isCompleted) "Completed" else "Incomplete",
                    tint = if (item.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = categoryColor.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = item.categoryLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = categoryColor,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    if (item.priority == PlanPriority.HIGH) {
                        Surface(
                            color = ColorFitness.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "High",
                                style = MaterialTheme.typography.labelSmall,
                                color = ColorFitness,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = if (item.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (item.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                )

                item.locationOrNotes?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Time Indicator
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = item.time,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddPlanItemBottomSheet(
    onDismiss: () -> Unit,
    onAdd: (title: String, time: String, type: ItemType, category: String, priority: PlanPriority) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("2:00 PM") }
    var selectedType by remember { mutableStateOf(ItemType.TASK) }
    var selectedPriority by remember { mutableStateOf(PlanPriority.MEDIUM) }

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
                .testTag("add_plan_item_sheet")
        ) {
            Text(
                text = "New Schedule Item",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                placeholder = { Text("e.g. Design review, Team sync") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_plan_title"),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = time,
                onValueChange = { time = it },
                label = { Text("Time") },
                placeholder = { Text("e.g. 11:30 AM") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_plan_time"),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Type",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    ItemType.TASK to "Task",
                    ItemType.MEETING to "Meeting",
                    ItemType.ROUTINE to "Routine",
                    ItemType.REMINDER to "Reminder"
                ).forEach { (type, label) ->
                    val isSelected = selectedType == type
                    Surface(
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedType = type }
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(vertical = 10.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val category = when (selectedType) {
                            ItemType.MEETING -> "Meeting"
                            ItemType.ROUTINE -> "Routine"
                            ItemType.REMINDER -> "Reminder"
                            else -> "Task"
                        }
                        onAdd(title.trim(), time, selectedType, category, selectedPriority)
                    }
                },
                enabled = title.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_confirm_add_plan"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Add to Plan")
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
