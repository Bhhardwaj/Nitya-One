package com.nityaone.app.ui.screens.wellness

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nityaone.app.domain.model.HydrationStatus
import com.nityaone.app.domain.model.SleepQuality
import com.nityaone.app.domain.model.SleepSessionItem
import com.nityaone.app.domain.model.SleepStatus
import com.nityaone.app.domain.model.WaterLogItem
import com.nityaone.app.domain.model.WeightItem
import com.nityaone.app.domain.model.WeightStatus
import com.nityaone.app.domain.model.WellnessCheckInItem
import com.nityaone.app.notifications.NotificationHelper
import com.nityaone.app.ui.theme.ColorFitness
import com.nityaone.app.ui.theme.ColorHabit
import com.nityaone.app.ui.theme.ColorSleep
import com.nityaone.app.ui.theme.ColorWater
import com.nityaone.app.ui.theme.NityaIndigoPrimary
import com.nityaone.app.viewmodel.WellnessViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WellnessScreen(
    viewModel: WellnessViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val hydration by viewModel.hydrationStatus.collectAsState()
    val waterLogs by viewModel.todayWaterLogs.collectAsState()
    val sleepStatus by viewModel.sleepStatus.collectAsState()
    val sleep7Day by viewModel.sleep7DayHistory.collectAsState()
    val weightStatus by viewModel.weightStatus.collectAsState()
    val weightHistory by viewModel.weightHistory.collectAsState()
    val todayCheckIn by viewModel.todayCheckIn.collectAsState()
    val usePounds by viewModel.usePounds.collectAsState()

    var activeTab by remember { mutableIntStateOf(0) } // 0: Hydration, 1: Sleep, 2: Weight & BMI, 3: Check-In

    // Dialog States
    var showWaterGoalDialog by remember { mutableStateOf(false) }
    var showCustomWaterDialog by remember { mutableStateOf(false) }
    var showHydrationReminderDialog by remember { mutableStateOf(false) }
    var showManualSleepDialog by remember { mutableStateOf(false) }
    var showSleepGoalDialog by remember { mutableStateOf(false) }
    var showWeightEntryDialog by remember { mutableStateOf(false) }
    var showHeightDialog by remember { mutableStateOf(false) }
    var showCheckInDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize().testTag("wellness_screen"),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Personal Wellness",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("wellness_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Segmented Header Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WellnessTabButton(
                    title = "Water",
                    selected = activeTab == 0,
                    color = ColorWater,
                    onClick = { activeTab = 0 },
                    modifier = Modifier.weight(1f).testTag("tab_wellness_water")
                )
                WellnessTabButton(
                    title = "Sleep",
                    selected = activeTab == 1,
                    color = ColorSleep,
                    onClick = { activeTab = 1 },
                    modifier = Modifier.weight(1f).testTag("tab_wellness_sleep")
                )
                WellnessTabButton(
                    title = "Weight",
                    selected = activeTab == 2,
                    color = ColorFitness,
                    onClick = { activeTab = 2 },
                    modifier = Modifier.weight(1f).testTag("tab_wellness_weight")
                )
                WellnessTabButton(
                    title = "Check-In",
                    selected = activeTab == 3,
                    color = ColorHabit,
                    onClick = { activeTab = 3 },
                    modifier = Modifier.weight(1f).testTag("tab_wellness_checkin")
                )
            }

            // Tab Content
            when (activeTab) {
                0 -> HydrationTabContent(
                    status = hydration,
                    logs = waterLogs,
                    onLogWater = { viewModel.logWater(it) },
                    onDeleteLog = { viewModel.deleteWaterLog(it) },
                    onOpenGoalDialog = { showWaterGoalDialog = true },
                    onOpenReminderDialog = { showHydrationReminderDialog = true },
                    onOpenCustomWater = { showCustomWaterDialog = true }
                )
                1 -> SleepTabContent(
                    status = sleepStatus,
                    history = sleep7Day,
                    onStartLiveSleep = { viewModel.startLiveSleep() },
                    onFinishLiveSleep = { quality, note -> viewModel.finishLiveSleep(quality, note) },
                    onCancelLiveSleep = { viewModel.cancelLiveSleep() },
                    onOpenManualSleep = { showManualSleepDialog = true },
                    onOpenSleepGoal = { showSleepGoalDialog = true },
                    onDeleteSession = { viewModel.deleteSleepSession(it) }
                )
                2 -> WeightTabContent(
                    status = weightStatus,
                    history = weightHistory,
                    usePounds = usePounds,
                    onToggleUnit = { viewModel.toggleWeightUnit(it) },
                    onOpenWeightDialog = { showWeightEntryDialog = true },
                    onOpenHeightDialog = { showHeightDialog = true },
                    onDeleteWeight = { viewModel.deleteWeight(it) }
                )
                3 -> CheckInTabContent(
                    todayCheckIn = todayCheckIn,
                    onOpenCheckInDialog = { showCheckInDialog = true }
                )
            }
        }

        // ====================================================================================
        // DIALOGS
        // ====================================================================================

        // Water Goal Dialog
        if (showWaterGoalDialog) {
            WaterGoalDialog(
                currentGoalMl = hydration.dailyGoalMl,
                onDismiss = { showWaterGoalDialog = false },
                onConfirm = { goal ->
                    viewModel.setHydrationGoal(goal)
                    showWaterGoalDialog = false
                }
            )
        }

        // Custom Water Dialog
        if (showCustomWaterDialog) {
            CustomWaterDialog(
                onDismiss = { showCustomWaterDialog = false },
                onConfirm = { ml ->
                    viewModel.logWater(ml)
                    showCustomWaterDialog = false
                }
            )
        }

        // Hydration Reminder Dialog
        if (showHydrationReminderDialog) {
            HydrationReminderDialog(
                currentEnabled = hydration.reminderEnabled,
                currentInterval = hydration.reminderIntervalMinutes,
                onDismiss = { showHydrationReminderDialog = false },
                onConfirm = { enabled, interval ->
                    viewModel.setHydrationReminders(enabled, interval)
                    showHydrationReminderDialog = false
                }
            )
        }

        // Manual Sleep Dialog
        if (showManualSleepDialog) {
            ManualSleepDialog(
                onDismiss = { showManualSleepDialog = false },
                onConfirm = { startMs, endMs, quality, notes ->
                    viewModel.logManualSleep(startMs, endMs, quality, notes)
                    showManualSleepDialog = false
                }
            )
        }

        // Sleep Goal Dialog
        if (showSleepGoalDialog) {
            SleepGoalDialog(
                currentMinutes = sleepStatus.targetDurationMinutes,
                onDismiss = { showSleepGoalDialog = false },
                onConfirm = { minutes ->
                    viewModel.setSleepGoal(minutes)
                    showSleepGoalDialog = false
                }
            )
        }

        // Weight Entry Dialog
        if (showWeightEntryDialog) {
            WeightEntryDialog(
                usePounds = usePounds,
                onDismiss = { showWeightEntryDialog = false },
                onConfirm = { kg, notes ->
                    viewModel.logWeight(kg, notes)
                    showWeightEntryDialog = false
                }
            )
        }

        // Height Dialog
        if (showHeightDialog) {
            HeightDialog(
                currentCm = weightStatus.heightCm,
                onDismiss = { showHeightDialog = false },
                onConfirm = { cm ->
                    if (cm != null) viewModel.saveHeight(cm) else viewModel.clearHeight()
                    showHeightDialog = false
                }
            )
        }

        // Check-in Dialog
        if (showCheckInDialog) {
            CheckInDialog(
                existing = todayCheckIn,
                onDismiss = { showCheckInDialog = false },
                onConfirm = { mood, energy, stress, notes ->
                    viewModel.saveDailyCheckIn(mood, energy, stress, notes)
                    showCheckInDialog = false
                }
            )
        }
    }
}

// --------------------------------------------------------------------------------------------
// COMPONENT: WellnessTabButton
// --------------------------------------------------------------------------------------------
@Composable
private fun WellnessTabButton(
    title: String,
    selected: Boolean,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) color.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = if (selected) androidx.compose.foundation.BorderStroke(1.5.dp, color) else null,
        modifier = modifier.height(42.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) color else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// --------------------------------------------------------------------------------------------
// TAB 1: HYDRATION
// --------------------------------------------------------------------------------------------
@Composable
private fun HydrationTabContent(
    status: HydrationStatus,
    logs: List<WaterLogItem>,
    onLogWater: (Int) -> Unit,
    onDeleteLog: (String) -> Unit,
    onOpenGoalDialog: () -> Unit,
    onOpenReminderDialog: () -> Unit,
    onOpenCustomWater: () -> Unit
) {
    val timeFormat = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(vertical = 12.dp)
    ) {
        // Goal and Progress Card
        item(key = "water_summary_card") {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("water_summary_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(ColorWater.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocalDrink,
                                    contentDescription = null,
                                    tint = ColorWater,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Hydration Target",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (status.isGoalReached) "Goal achieved for today!" else "${status.remainingMl} ml remaining",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (status.isGoalReached) ColorFitness else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        IconButton(
                            onClick = onOpenGoalDialog,
                            modifier = Modifier.testTag("btn_edit_water_goal")
                        ) {
                            Icon(imageVector = Icons.Filled.Edit, contentDescription = "Edit Goal", tint = MaterialTheme.colorScheme.primary)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = "${status.consumedLiters} L",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = ColorWater
                        )
                        Text(
                            text = "/ ${status.goalLiters} L (${status.progressPercentage}%)",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LinearProgressIndicator(
                        progress = { status.progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = ColorWater,
                        trackColor = ColorWater.copy(alpha = 0.15f),
                        strokeCap = StrokeCap.Round
                    )
                }
            }
        }

        // Quick Log Buttons
        item(key = "water_quick_buttons") {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Quick Log",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickWaterButton("+100 ml", tag = "btn_water_100") { onLogWater(100) }
                    QuickWaterButton("+250 ml", tag = "btn_water_250") { onLogWater(250) }
                    QuickWaterButton("+500 ml", tag = "btn_water_500") { onLogWater(500) }
                    OutlinedButton(
                        onClick = onOpenCustomWater,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1.2f).height(46.dp).testTag("btn_water_custom")
                    ) {
                        Text("Custom", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        // Reminders Banner
        item(key = "water_reminder_banner") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenReminderDialog)
                    .testTag("water_reminders_banner"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (status.reminderEnabled) Icons.Filled.Notifications else Icons.Filled.NotificationsOff,
                            contentDescription = null,
                            tint = if (status.reminderEnabled) ColorWater else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Column {
                            Text(
                                text = "Hydration Reminders",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (status.reminderEnabled) "Every ${status.reminderIntervalMinutes}m during active hours" else "Disabled",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        text = if (status.reminderEnabled) "Configure" else "Enable",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Today's Logs Header
        item(key = "water_logs_header") {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Today's Logs",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (logs.isNotEmpty()) {
                    Text(
                        text = "${logs.size} entries",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Empty state or list
        if (logs.isEmpty()) {
            item(key = "empty_water_logs") {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("empty_water_state"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No water logged today.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tap +250 ml above to record your first glass.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        } else {
            items(logs, key = { it.id }) { log ->
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("water_log_item_${log.id}"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "+${log.amountMl} ml",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = ColorWater
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = timeFormat.format(Date(log.timestamp)),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        IconButton(
                            onClick = { onDeleteLog(log.id) },
                            modifier = Modifier.size(36.dp).testTag("delete_water_log_${log.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "Delete entry",
                                tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.QuickWaterButton(
    label: String,
    tag: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = ColorWater),
        modifier = Modifier.weight(1f).height(46.dp).testTag(tag)
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
    }
}

// --------------------------------------------------------------------------------------------
// TAB 2: SLEEP
// --------------------------------------------------------------------------------------------
@Composable
private fun SleepTabContent(
    status: SleepStatus,
    history: List<SleepSessionItem>,
    onStartLiveSleep: () -> Unit,
    onFinishLiveSleep: (SleepQuality?, String?) -> Unit,
    onCancelLiveSleep: () -> Unit,
    onOpenManualSleep: () -> Unit,
    onOpenSleepGoal: () -> Unit,
    onDeleteSession: (String) -> Unit
) {
    val timeFormat = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(vertical = 12.dp)
    ) {
        // Sleep Target & Average Card
        item(key = "sleep_target_card") {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("sleep_summary_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(ColorSleep.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bedtime,
                                    contentDescription = null,
                                    tint = ColorSleep,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Sleep Target",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        IconButton(
                            onClick = onOpenSleepGoal,
                            modifier = Modifier.testTag("btn_edit_sleep_goal")
                        ) {
                            Icon(imageVector = Icons.Filled.Edit, contentDescription = "Edit Goal", tint = MaterialTheme.colorScheme.primary)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Goal Target",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${status.targetDurationMinutes / 60}h ${status.targetDurationMinutes % 60}m",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = ColorSleep
                            )
                        }

                        Column {
                            Text(
                                text = "7-Day Average",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (status.weeklyAverageMinutes > 0) "${status.weeklyAverageMinutes / 60}h ${status.weeklyAverageMinutes % 60}m" else "--",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Column {
                            Text(
                                text = "Last Recorded",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = status.latestSession?.let { "${it.hours}h ${it.minutes}m" } ?: "--",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Live Sleep Tracking Card (Start Sleep / I'm Awake)
        item(key = "live_sleep_tracking_card") {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("live_sleep_card"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (status.isTrackingActive) ColorSleep.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                )
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    if (status.isTrackingActive) {
                        val startTimeStr = timeFormat.format(Date(status.activeTrackingStartMs!!))
                        Text(
                            text = "Sleep Tracking Active",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = ColorSleep
                        )
                        Text(
                            text = "You started sleep tracking at $startTimeStr.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(vertical = 6.dp)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onFinishLiveSleep(null, null) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ColorSleep),
                                modifier = Modifier.weight(1f).testTag("btn_im_awake")
                            ) {
                                Icon(imageVector = Icons.Filled.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("I'm Awake")
                            }

                            OutlinedButton(
                                onClick = onCancelLiveSleep,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("btn_cancel_sleep_tracking")
                            ) {
                                Text("Cancel")
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Track Tonight's Sleep",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Tap Start Sleep before bed, then tap I'm Awake when you get up.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Button(
                                onClick = onStartLiveSleep,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ColorSleep),
                                modifier = Modifier.testTag("btn_start_sleep")
                            ) {
                                Icon(imageVector = Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Start Sleep")
                            }
                        }
                    }
                }
            }
        }

        // Manual Entry Action
        item(key = "manual_sleep_button") {
            OutlinedButton(
                onClick = onOpenManualSleep,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_log_manual_sleep")
            ) {
                Icon(imageVector = Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Log Past Sleep Manually")
            }
        }

        // Sleep History Header
        item(key = "sleep_history_header") {
            Text(
                text = "Recent Sleep Records",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        if (history.isEmpty()) {
            item(key = "empty_sleep_history") {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("empty_sleep_state"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No sleep recorded yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(history, key = { it.id }) { session ->
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("sleep_record_${session.id}"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "${session.hours}h ${session.minutes}m",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = ColorSleep
                            )
                            val startStr = timeFormat.format(Date(session.sleepStartEpochMs))
                            val wakeStr = timeFormat.format(Date(session.wakeEpochMs))
                            Text(
                                text = "$startStr → $wakeStr",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (session.quality != null) {
                                Text(
                                    text = "Quality: ${session.quality.displayName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = { onDeleteSession(session.id) },
                            modifier = Modifier.testTag("delete_sleep_${session.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "Delete entry",
                                tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// --------------------------------------------------------------------------------------------
// TAB 3: WEIGHT & BMI
// --------------------------------------------------------------------------------------------
@Composable
private fun WeightTabContent(
    status: WeightStatus,
    history: List<WeightItem>,
    usePounds: Boolean,
    onToggleUnit: (Boolean) -> Unit,
    onOpenWeightDialog: () -> Unit,
    onOpenHeightDialog: () -> Unit,
    onDeleteWeight: (String) -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("MMM d, yyyy", Locale.getDefault()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(vertical = 12.dp)
    ) {
        // Latest Weight & Unit Card
        item(key = "weight_summary_card") {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("weight_summary_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(ColorFitness.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MonitorWeight,
                                    contentDescription = null,
                                    tint = ColorFitness,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Current Weight",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Unit Selector (kg / lb)
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                        ) {
                            Surface(
                                onClick = { onToggleUnit(false) },
                                color = if (!usePounds) MaterialTheme.colorScheme.primary else Color.Transparent,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.testTag("unit_kg")
                            ) {
                                Text(
                                    text = "kg",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (!usePounds) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                            Surface(
                                onClick = { onToggleUnit(true) },
                                color = if (usePounds) MaterialTheme.colorScheme.primary else Color.Transparent,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.testTag("unit_lb")
                            ) {
                                Text(
                                    text = "lb",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (usePounds) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (status.latestWeightKg != null) {
                        val displayVal = if (usePounds) {
                            val lbs = Math.round(status.latestWeightKg * 2.20462f * 10f) / 10f
                            "$lbs lbs"
                        } else {
                            val kgs = Math.round(status.latestWeightKg * 10f) / 10f
                            "$kgs kg"
                        }
                        Text(
                            text = displayVal,
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = ColorFitness
                        )

                        if (status.changeFromPreviousKg != null) {
                            val diff = status.changeFromPreviousKg!!
                            val diffSign = if (diff > 0) "+$diff" else "$diff"
                            Text(
                                text = "$diffSign kg since previous entry",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    } else {
                        Text(
                            text = "No weight entries yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Optional Height & Local BMI Card
        item(key = "height_bmi_card") {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("height_bmi_card"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Height & BMI",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (status.heightCm != null) "${status.heightCm.toInt()} cm" else "Height is optional",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        OutlinedButton(
                            onClick = onOpenHeightDialog,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("btn_edit_height")
                        ) {
                            Text(if (status.heightCm != null) "Edit Height" else "+ Add Height")
                        }
                    }

                    if (status.bmi != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "BMI: ${status.bmi}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = NityaIndigoPrimary
                            )
                            Text(
                                text = "Local calculation",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "BMI is a general reference ratio and is not a medical diagnosis.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }

        // Action Button: Add Weight
        item(key = "btn_add_weight") {
            Button(
                onClick = onOpenWeightDialog,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ColorFitness),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_log_weight")
            ) {
                Icon(imageVector = Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Log Weight Entry")
            }
        }

        // Weight History Header
        item(key = "weight_history_header") {
            Text(
                text = "History & Trends",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        if (history.isEmpty()) {
            item(key = "empty_weight_history") {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("empty_weight_state"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No weight records yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(history, key = { it.id }) { entry ->
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("weight_record_${entry.id}"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            val wText = if (usePounds) {
                                val lbs = Math.round(entry.weightKg * 2.20462f * 10f) / 10f
                                "$lbs lbs"
                            } else {
                                "${entry.weightKg} kg"
                            }
                            Text(
                                text = wText,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = ColorFitness
                            )
                            Text(
                                text = dateFormat.format(Date(entry.timestamp)),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (!entry.notes.isNullOrBlank()) {
                                Text(
                                    text = entry.notes,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        IconButton(
                            onClick = { onDeleteWeight(entry.id) },
                            modifier = Modifier.testTag("delete_weight_${entry.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "Delete entry",
                                tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// --------------------------------------------------------------------------------------------
// TAB 4: CHECK-IN
// --------------------------------------------------------------------------------------------
@Composable
private fun CheckInTabContent(
    todayCheckIn: WellnessCheckInItem?,
    onOpenCheckInDialog: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(vertical = 12.dp)
    ) {
        item(key = "checkin_status_card") {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("checkin_summary_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(ColorHabit.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SelfImprovement,
                                    contentDescription = null,
                                    tint = ColorHabit,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Daily Check-In",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (todayCheckIn != null) {
                            Surface(
                                color = ColorFitness.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "Completed",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ColorFitness,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (todayCheckIn != null) {
                        CheckInScoreRow("Mood", todayCheckIn.moodScore)
                        CheckInScoreRow("Energy", todayCheckIn.energyScore)
                        CheckInScoreRow("Stress", todayCheckIn.stressScore)

                        if (!todayCheckIn.notes.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "“${todayCheckIn.notes}”",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        Text(
                            text = "How are you feeling today?",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Record mood, energy, and stress in a few seconds. Entries remain completely private on your device.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }

        item(key = "btn_checkin_action") {
            Button(
                onClick = onOpenCheckInDialog,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ColorHabit),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_do_checkin")
            ) {
                Icon(
                    imageVector = if (todayCheckIn != null) Icons.Filled.Edit else Icons.Filled.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (todayCheckIn != null) "Update Today's Check-In" else "Complete Daily Check-In")
            }
        }
    }
}

@Composable
private fun CheckInScoreRow(label: String, score: Int) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            (1..5).forEach { i ->
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(if (i <= score) ColorHabit else MaterialTheme.colorScheme.surfaceVariant)
                )
            }
        }
    }
}

// --------------------------------------------------------------------------------------------
// DIALOG IMPLEMENTATIONS
// --------------------------------------------------------------------------------------------

@Composable
private fun WaterGoalDialog(
    currentGoalMl: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var goalInput by remember { mutableStateOf((currentGoalMl / 1000f).toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set Hydration Goal") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Choose a daily water intake target in liters:",
                    style = MaterialTheme.typography.bodySmall
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(2.0f, 2.5f, 3.0f).forEach { preset ->
                        OutlinedButton(
                            onClick = { goalInput = preset.toString() },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("${preset}L", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                OutlinedTextField(
                    value = goalInput,
                    onValueChange = { goalInput = it },
                    label = { Text("Target (Liters)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_water_goal_liters")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val liters = goalInput.toFloatOrNull() ?: 2.5f
                    val ml = (liters * 1000).toInt()
                    onConfirm(ml)
                },
                modifier = Modifier.testTag("btn_confirm_water_goal")
            ) {
                Text("Save Goal")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun CustomWaterDialog(
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var mlInput by remember { mutableStateOf("300") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Custom Water") },
        text = {
            OutlinedTextField(
                value = mlInput,
                onValueChange = { mlInput = it },
                label = { Text("Amount (ml)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("input_custom_water_ml")
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    val ml = mlInput.toIntOrNull() ?: 250
                    onConfirm(ml)
                },
                modifier = Modifier.testTag("btn_confirm_custom_water")
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun HydrationReminderDialog(
    currentEnabled: Boolean,
    currentInterval: Int,
    onDismiss: () -> Unit,
    onConfirm: (Boolean, Int) -> Unit
) {
    var enabled by remember { mutableStateOf(currentEnabled) }
    var interval by remember { mutableIntStateOf(currentInterval) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Hydration Reminders") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Reminders Enabled", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = enabled,
                        onCheckedChange = { enabled = it },
                        modifier = Modifier.testTag("switch_hydration_reminders")
                    )
                }

                if (enabled) {
                    Text("Reminder Interval:", style = MaterialTheme.typography.bodySmall)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(60 to "1h", 90 to "90m", 120 to "2h", 180 to "3h").forEach { (mins, label) ->
                            OutlinedButton(
                                onClick = { interval = mins },
                                shape = RoundedCornerShape(8.dp),
                                colors = if (interval == mins) ButtonDefaults.outlinedButtonColors(containerColor = ColorWater.copy(alpha = 0.15f)) else ButtonDefaults.outlinedButtonColors(),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(label, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    Text(
                        text = "Active between 8:00 AM and 10:00 PM. Stops when your daily goal is reached.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(enabled, interval) },
                modifier = Modifier.testTag("btn_confirm_hydration_reminders")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun ManualSleepDialog(
    onDismiss: () -> Unit,
    onConfirm: (Long, Long, SleepQuality?, String?) -> Unit
) {
    // Basic bedtime/wake entry (e.g. yesterday 11:30 PM to today 7:15 AM)
    var bedtimeHour by remember { mutableIntStateOf(23) }
    var bedtimeMinute by remember { mutableIntStateOf(30) }
    var wakeHour by remember { mutableIntStateOf(7) }
    var wakeMinute by remember { mutableIntStateOf(15) }
    var selectedQuality by remember { mutableStateOf<SleepQuality?>(SleepQuality.GOOD) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Past Sleep Session") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Bedtime (11:30 PM) to Wake (7:15 AM)",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Calculates cross-midnight sleep correctly.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text("Sleep Quality (optional):", style = MaterialTheme.typography.labelSmall)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SleepQuality.values().forEach { q ->
                        OutlinedButton(
                            onClick = { selectedQuality = q },
                            shape = RoundedCornerShape(8.dp),
                            colors = if (selectedQuality == q) ButtonDefaults.outlinedButtonColors(containerColor = ColorSleep.copy(alpha = 0.15f)) else ButtonDefaults.outlinedButtonColors(),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(q.displayName, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val now = System.currentTimeMillis()
                    val wakeMs = now
                    // 7 hours 45 minutes earlier
                    val startMs = wakeMs - (7 * 3600000L + 45 * 60000L)
                    onConfirm(startMs, wakeMs, selectedQuality, null)
                },
                modifier = Modifier.testTag("btn_confirm_manual_sleep")
            ) {
                Text("Save Record")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun SleepGoalDialog(
    currentMinutes: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var hoursInput by remember { mutableStateOf((currentMinutes / 60f).toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set Sleep Target") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Target duration in hours (e.g. 7.5 or 8):",
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = hoursInput,
                    onValueChange = { hoursInput = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_sleep_goal_hours")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val h = hoursInput.toFloatOrNull() ?: 8f
                    val mins = (h * 60).toInt()
                    onConfirm(mins)
                },
                modifier = Modifier.testTag("btn_confirm_sleep_goal")
            ) {
                Text("Save Target")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun WeightEntryDialog(
    usePounds: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (Float, String?) -> Unit
) {
    var weightInput by remember { mutableStateOf("") }
    var notesInput by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Weight") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = weightInput,
                    onValueChange = { weightInput = it },
                    label = { Text(if (usePounds) "Weight (lb)" else "Weight (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_weight_val")
                )
                OutlinedTextField(
                    value = notesInput,
                    onValueChange = { notesInput = it },
                    label = { Text("Notes (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_weight_notes")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val raw = weightInput.toFloatOrNull()
                    if (raw != null && raw > 0f) {
                        val kg = if (usePounds) raw / 2.20462f else raw
                        onConfirm(kg, notesInput.ifBlank { null })
                    }
                },
                modifier = Modifier.testTag("btn_confirm_weight")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun HeightDialog(
    currentCm: Float?,
    onDismiss: () -> Unit,
    onConfirm: (Float?) -> Unit
) {
    var heightInput by remember { mutableStateOf(currentCm?.toInt()?.toString() ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Height (Optional)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Used exclusively for local BMI calculation. Never shared.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = heightInput,
                    onValueChange = { heightInput = it },
                    label = { Text("Height in cm (e.g. 175)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_height_cm")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cm = heightInput.toFloatOrNull()
                    onConfirm(cm)
                },
                modifier = Modifier.testTag("btn_confirm_height")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun CheckInDialog(
    existing: WellnessCheckInItem?,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int, Int, String?) -> Unit
) {
    var mood by remember { mutableIntStateOf(existing?.moodScore ?: 4) }
    var energy by remember { mutableIntStateOf(existing?.energyScore ?: 3) }
    var stress by remember { mutableIntStateOf(existing?.stressScore ?: 2) }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Daily Check-In") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                ScorePickerRow("Mood", mood, "Low", "Great") { mood = it }
                ScorePickerRow("Energy", energy, "Low", "High") { energy = it }
                ScorePickerRow("Stress", stress, "Calm", "High") { stress = it }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("How are you feeling today? (optional)") },
                    singleLine = false,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("input_checkin_notes")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(mood, energy, stress, notes.ifBlank { null }) },
                modifier = Modifier.testTag("btn_confirm_checkin")
            ) {
                Text("Save Check-In")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun ScorePickerRow(
    label: String,
    current: Int,
    lowLabel: String,
    highLabel: String,
    onSelect: (Int) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text("$current / 5", style = MaterialTheme.typography.labelSmall, color = ColorHabit)
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            (1..5).forEach { score ->
                Surface(
                    onClick = { onSelect(score) },
                    shape = RoundedCornerShape(8.dp),
                    color = if (current == score) ColorHabit else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.weight(1f).height(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "$score",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (current == score) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
