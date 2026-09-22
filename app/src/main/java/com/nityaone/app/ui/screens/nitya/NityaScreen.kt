package com.nityaone.app.ui.screens.nitya

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.nityaone.app.ai.model.MessageRole
import com.nityaone.app.ai.model.NityaChatMessage
import com.nityaone.app.ui.theme.NityaCyanAccent
import com.nityaone.app.ui.theme.NityaEmeraldAccent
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
import com.nityaone.app.viewmodel.NityaViewModel
import com.nityaone.app.voice.VoiceState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NityaScreen(
    viewModel: NityaViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val messages by viewModel.chatMessages.collectAsState()
    val inputText by viewModel.inputText.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val pendingConfirmation by viewModel.pendingConfirmation.collectAsState()
    val bannerMessage by viewModel.bannerMessage.collectAsState()

    val voiceState by viewModel.voiceState.collectAsState()
    val liveTranscript by viewModel.liveTranscript.collectAsState()
    val voiceErrorMessage by viewModel.voiceErrorMessage.collectAsState()
    val isVoiceModeOpen by viewModel.isVoiceModeOpen.collectAsState()
    val voicePreferences by viewModel.voicePreferences.collectAsState()

    var showPermissionRationale by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.startVoiceInput()
        } else {
            showPermissionRationale = true
        }
    }

    val handleMicTap = {
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        when (voiceState) {
            VoiceState.SPEAKING -> {
                // Tap while speaking: interrupt TTS immediately and listen
                viewModel.startVoiceInput()
            }
            VoiceState.LISTENING -> {
                // Tap while listening: stop listening
                viewModel.stopVoice()
            }
            else -> {
                if (hasPermission) {
                    viewModel.startVoiceInput()
                } else {
                    permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            }
        }
    }

    // Scroll to latest message on update or loading change
    LaunchedEffect(messages.size, isLoading) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "pulse_assistant")
    val pulseAura by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "assistant_pulse"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .imePadding()
            .testTag("nitya_screen")
    ) {
        // Top Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Intelligent Avatar
                Box(
                    modifier = Modifier.size(46.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (voiceState == VoiceState.LISTENING || isLoading || voiceState == VoiceState.SPEAKING) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .scale(pulseAura)
                                .clip(CircleShape)
                                .background(
                                    when (voiceState) {
                                        VoiceState.SPEAKING -> NityaVioletSecondary.copy(alpha = 0.35f)
                                        VoiceState.LISTENING -> NityaCyanAccent.copy(alpha = 0.35f)
                                        else -> NityaIndigoPrimary.copy(alpha = 0.3f)
                                    }
                                )
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(NityaIndigoPrimary, NityaVioletSecondary, NityaCyanAccent)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = "Nitya Avatar",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Nitya",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(NityaEmeraldAccent)
                        )
                    }
                    Text(
                        text = when (voiceState) {
                            VoiceState.LISTENING -> "Listening to your voice..."
                            VoiceState.PROCESSING_SPEECH -> "Processing speech..."
                            VoiceState.THINKING -> "Thinking..."
                            VoiceState.SPEAKING -> "Speaking (tap mic to interrupt)..."
                            VoiceState.ERROR -> "Voice issue"
                            else -> if (isLoading) "Thinking..." else "Spoken Lifestyle Assistant"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = when (voiceState) {
                            VoiceState.LISTENING -> NityaCyanAccent
                            VoiceState.SPEAKING -> NityaVioletSecondary
                            VoiceState.ERROR -> MaterialTheme.colorScheme.error
                            else -> if (isLoading) NityaCyanAccent else MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }

                // Dedicated Spoken Mode Button
                IconButton(
                    onClick = {
                        val hasPermission = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasPermission) {
                            viewModel.openVoiceMode()
                        } else {
                            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(NityaCyanAccent.copy(alpha = 0.12f))
                        .testTag("btn_voice_mode")
                ) {
                    Icon(
                        imageVector = Icons.Filled.GraphicEq,
                        contentDescription = "Open Spoken Voice Mode",
                        tint = NityaCyanAccent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Notification / Feedback Banner
        bannerMessage?.let { banner ->
            Snackbar(
                modifier = Modifier.padding(8.dp),
                action = {
                    TextButton(onClick = { viewModel.dismissBanner() }) {
                        Text("Dismiss", color = MaterialTheme.colorScheme.inversePrimary)
                    }
                }
            ) {
                Text(banner)
            }
        }

        // Voice Error Banner (if error occurred during voice flow)
        voiceErrorMessage?.let { err ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.errorContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = err,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { viewModel.voiceController.dismissError() }) {
                        Text("OK", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        // Chat Message History
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (messages.isEmpty()) {
                item(key = "living_pulse_hero") {
                    LivingCenterPulseHero(
                        userName = "Aman",
                        onSuggestionClick = { viewModel.sendChip(it) }
                    )
                }
            } else {
                items(messages, key = { it.id }) { message ->
                    ChatMessageBubble(
                        message = message,
                        onUndoClicked = { viewModel.undoAction(message.id) },
                        onSpeakClicked = {
                            viewModel.voiceController.speakResponse(message.content, voicePreferences)
                        }
                    )
                }
            }

            if (isLoading || voiceState == VoiceState.THINKING) {
                item {
                    LoadingTypingIndicator()
                }
            }
        }

        // Suggestion Chips
        Column(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(viewModel.suggestionChips) { chipText ->
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { viewModel.sendChip(chipText) }
                            .testTag("chip_${chipText.take(6)}"),
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = chipText,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Live partial transcription preview banner
        AnimatedVisibility(
            visible = voiceState == VoiceState.LISTENING || (voiceState == VoiceState.PROCESSING_SPEECH && liveTranscript.isNotBlank()),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                tonalElevation = 4.dp,
                border = BorderStroke(1.dp, NityaCyanAccent.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("live_transcript_banner")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(NityaCyanAccent)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (liveTranscript.isNotBlank()) "\"$liveTranscript\"" else "Listening for speech...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { viewModel.stopVoice() },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Cancel Voice",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Bottom Composer (Input, Mic, Send)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 96.dp),
            color = SereneSurfaceHigh,
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(1.dp, SereneOutlineVariant.copy(alpha = 0.35f)),
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { viewModel.onInputChanged(it) },
                    placeholder = {
                        Text(
                            text = when (voiceState) {
                                VoiceState.LISTENING -> "Listening to speech..."
                                VoiceState.PROCESSING_SPEECH -> "Processing voice input..."
                                VoiceState.SPEAKING -> "Tap mic to interrupt Nitya..."
                                else -> "Message Nitya or tap mic..."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("nitya_chat_input"),
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent
                    ),
                    maxLines = 3,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { viewModel.sendMessage() })
                )

                Spacer(modifier = Modifier.width(6.dp))

                // Microphone button with active state styling
                IconButton(
                    onClick = handleMicTap,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(
                            when (voiceState) {
                                VoiceState.SPEAKING -> MaterialTheme.colorScheme.errorContainer
                                VoiceState.LISTENING -> SereneTertiary.copy(alpha = 0.35f)
                                VoiceState.PROCESSING_SPEECH -> SerenePrimaryContainer.copy(alpha = 0.3f)
                                else -> SereneSurfaceHighest
                            }
                        )
                        .border(
                            1.dp,
                            if (voiceState == VoiceState.LISTENING) SereneTertiary else SereneOutlineVariant.copy(alpha = 0.3f),
                            CircleShape
                        )
                        .testTag("nitya_mic_button")
                ) {
                    Icon(
                        imageVector = when (voiceState) {
                            VoiceState.SPEAKING -> Icons.Filled.Stop
                            VoiceState.LISTENING -> Icons.Filled.GraphicEq
                            else -> Icons.Filled.Mic
                        },
                        contentDescription = "Voice Input",
                        tint = when (voiceState) {
                            VoiceState.SPEAKING -> MaterialTheme.colorScheme.error
                            VoiceState.LISTENING -> SereneTertiary
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Send Button
                IconButton(
                    onClick = { viewModel.sendMessage() },
                    enabled = inputText.isNotBlank() && !isLoading,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(
                            if (inputText.isNotBlank() && !isLoading)
                                Brush.linearGradient(listOf(SerenePrimaryContainer, SereneSecondaryContainer))
                            else
                                Brush.linearGradient(listOf(SereneSurfaceHighest, SereneSurfaceHighest))
                        )
                        .testTag("nitya_send_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Send,
                        contentDescription = "Send Message",
                        tint = if (inputText.isNotBlank() && !isLoading) Color.White else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }

    // Microphone Permission Rationale Dialog
    if (showPermissionRationale) {
        AlertDialog(
            onDismissRequest = { showPermissionRationale = false },
            title = { Text("Microphone Access") },
            text = {
                Text(
                    "Nitya uses your microphone only while you speak to transcribe your commands. " +
                    "Microphone is never active in the background, and audio recordings are never saved.\n\n" +
                    "You can grant access or continue typing to Nitya anytime."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPermissionRationale = false
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                        context.startActivity(intent)
                    }
                ) {
                    Text("Open Settings")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPermissionRationale = false }) {
                    Text("Type Instead")
                }
            }
        )
    }

    // Pending Confirmation Dialog (Destructive Operations)
    pendingConfirmation?.let { conf ->
        AlertDialog(
            onDismissRequest = { viewModel.dismissPendingConfirmation() },
            title = { Text("Confirmation Required") },
            text = { Text(conf.prompt) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.confirmPendingAction(conf)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissPendingConfirmation() }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Immersive Spoken Voice Mode Dialog
    if (isVoiceModeOpen) {
        VoiceModeOverlay(
            voiceState = voiceState,
            liveTranscript = liveTranscript,
            pendingConfirmation = pendingConfirmation,
            onMicTap = handleMicTap,
            onClose = { viewModel.closeVoiceMode() },
            onConfirmAction = { conf -> viewModel.confirmPendingAction(conf) },
            onCancelAction = { viewModel.dismissPendingConfirmation() }
        )
    }
}

@Composable
private fun VoiceModeOverlay(
    voiceState: VoiceState,
    liveTranscript: String,
    pendingConfirmation: com.nityaone.app.ai.model.PendingConfirmation?,
    onMicTap: () -> Unit,
    onClose: () -> Unit,
    onConfirmAction: (com.nityaone.app.ai.model.PendingConfirmation) -> Unit,
    onCancelAction: () -> Unit
) {
    val pulseTransition = rememberInfiniteTransition(label = "pulse_orb")
    val orbScale by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb_scale"
    )

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .testTag("dialog_voice_mode"),
            color = MaterialTheme.colorScheme.background.copy(alpha = 0.96f)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Top close button
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(20.dp)
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close Spoken Voice Mode",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Pulsing Glowing Intelligent Orb
                    Box(
                        modifier = Modifier.size(160.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (voiceState == VoiceState.LISTENING || voiceState == VoiceState.SPEAKING || voiceState == VoiceState.THINKING) {
                            Box(
                                modifier = Modifier
                                    .size(150.dp)
                                    .scale(orbScale)
                                    .clip(CircleShape)
                                    .background(
                                        when (voiceState) {
                                            VoiceState.LISTENING -> NityaCyanAccent.copy(alpha = 0.25f)
                                            VoiceState.SPEAKING -> NityaVioletSecondary.copy(alpha = 0.25f)
                                            else -> NityaIndigoPrimary.copy(alpha = 0.2f)
                                        }
                                    )
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(110.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(NityaIndigoPrimary, NityaVioletSecondary, NityaCyanAccent)
                                    )
                                )
                                .clickable { onMicTap() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when (voiceState) {
                                    VoiceState.SPEAKING -> Icons.Filled.Stop
                                    VoiceState.LISTENING -> Icons.Filled.GraphicEq
                                    else -> Icons.Filled.Mic
                                },
                                contentDescription = "Voice Action",
                                tint = Color.White,
                                modifier = Modifier.size(50.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    Text(
                        text = when (voiceState) {
                            VoiceState.LISTENING -> "Nitya is listening..."
                            VoiceState.PROCESSING_SPEECH -> "Processing speech..."
                            VoiceState.THINKING -> "Consulting Nitya AI..."
                            VoiceState.SPEAKING -> "Speaking... (tap orb to stop)"
                            VoiceState.ERROR -> "Speech error. Tap to retry."
                            else -> "Tap to speak with Nitya"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = when (voiceState) {
                            VoiceState.LISTENING -> NityaCyanAccent
                            VoiceState.SPEAKING -> NityaVioletSecondary
                            VoiceState.ERROR -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Transcript card
                    if (liveTranscript.isNotBlank()) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Text(
                                text = "\"$liveTranscript\"",
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Destructive Confirmation Actions
                    pendingConfirmation?.let { conf ->
                        Spacer(modifier = Modifier.height(20.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = conf.prompt,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Button(
                                        onClick = { onConfirmAction(conf) },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Confirm (Say 'Yes')")
                                    }
                                    OutlinedButton(
                                        onClick = onCancelAction,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Cancel (Say 'No')")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatMessageBubble(
    message: NityaChatMessage,
    onUndoClicked: () -> Unit,
    onSpeakClicked: () -> Unit
) {
    val isAssistant = message.role == MessageRole.ASSISTANT
    val formattedTime = remember(message.createdAt) {
        SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(message.createdAt))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("chat_bubble_${message.id}"),
        horizontalArrangement = if (isAssistant) Arrangement.Start else Arrangement.End
    ) {
        if (isAssistant) {
            Box(
                modifier = Modifier
                    .size(30.dp)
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
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isAssistant) 4.dp else 18.dp,
                bottomEnd = if (isAssistant) 18.dp else 4.dp
            ),
            color = if (isAssistant) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primary,
            tonalElevation = if (isAssistant) 2.dp else 0.dp,
            modifier = Modifier.widthIn(max = 290.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = message.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isAssistant) MaterialTheme.colorScheme.onSurface else Color.White,
                    lineHeight = 20.sp
                )

                // Action Card Embedded
                message.actionCard?.let { card ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isAssistant)
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                            else
                                Color.White.copy(alpha = 0.15f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("action_card_${card.actionName}")
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = NityaEmeraldAccent,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = card.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isAssistant) MaterialTheme.colorScheme.onSurface else Color.White
                                )
                            }

                            if (card.canUndo && !card.isUndone) {
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedButton(
                                    onClick = onUndoClicked,
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                    modifier = Modifier
                                        .height(28.dp)
                                        .align(Alignment.End)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Undo,
                                        contentDescription = "Undo",
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Undo", fontSize = 11.sp)
                                }
                            } else if (card.isUndone) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Undone",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.align(Alignment.End)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (isAssistant && message.content.isNotBlank()) {
                        IconButton(
                            onClick = onSpeakClicked,
                            modifier = Modifier
                                .size(20.dp)
                                .testTag("btn_speak_${message.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VolumeUp,
                                contentDescription = "Hear Spoken Response",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Text(
                        text = formattedTime,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = if (isAssistant) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}

@Composable
private fun LoadingTypingIndicator() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(NityaIndigoPrimary, NityaVioletSecondary))),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.padding(4.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Nitya is thinking...",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun LivingCenterPulseHero(
    userName: String,
    onSuggestionClick: (String) -> Unit
) {
    val pulseTransition = rememberInfiniteTransition(label = "hero_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hero_scale"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 28.dp, bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Living Center Pulse Orb
        Box(
            modifier = Modifier.size(140.dp),
            contentAlignment = Alignment.Center
        ) {
            // Outer concentric aura ring
            Box(
                modifier = Modifier
                    .size(136.dp)
                    .scale(pulseScale)
                    .clip(CircleShape)
                    .background(SereneTertiary.copy(alpha = 0.12f))
                    .border(1.dp, SereneTertiary.copy(alpha = 0.25f), CircleShape)
            )
            // Mid aura ring
            Box(
                modifier = Modifier
                    .size(108.dp)
                    .scale(pulseScale * 0.95f)
                    .clip(CircleShape)
                    .background(SerenePrimaryContainer.copy(alpha = 0.25f))
                    .border(1.2.dp, SerenePrimaryContainer.copy(alpha = 0.45f), CircleShape)
            )
            // Core living orb
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(SerenePrimaryContainer, SereneSecondaryContainer, SereneTertiary)
                        )
                    )
                    .border(2.dp, Color.White.copy(alpha = 0.6f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Hi $userName.",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "What can I help you organize or optimize today?",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Quick Suggestion Grid
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HeroPromptCard(
                    title = "Plan my day",
                    subtitle = "Review and optimize schedule",
                    icon = Icons.Filled.AutoAwesome,
                    modifier = Modifier.weight(1f),
                    onClick = { onSuggestionClick("Plan my day") }
                )
                HeroPromptCard(
                    title = "What's next?",
                    subtitle = "Upcoming meetings & tasks",
                    icon = Icons.Filled.AutoAwesome,
                    modifier = Modifier.weight(1f),
                    onClick = { onSuggestionClick("What's next?") }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HeroPromptCard(
                    title = "Log +250ml water",
                    subtitle = "Update daily hydration",
                    icon = Icons.Filled.AutoAwesome,
                    modifier = Modifier.weight(1f),
                    onClick = { onSuggestionClick("Log +250ml water") }
                )
                HeroPromptCard(
                    title = "How am I doing?",
                    subtitle = "Progress & wellness summary",
                    icon = Icons.Filled.AutoAwesome,
                    modifier = Modifier.weight(1f),
                    onClick = { onSuggestionClick("How am I doing today?") }
                )
            }
        }
    }
}

@Composable
private fun HeroPromptCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SereneSurfaceHigh),
        border = BorderStroke(1.dp, SereneOutlineVariant.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

