package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.model.AccessibilitySnapshot
import com.example.data.model.BatteryStatus
import com.example.data.model.CommandUiState
import com.example.data.model.NetworkStatus
import com.example.data.model.ReactorState
import com.example.data.model.UserProfileState
import com.example.ui.components.HologramCore
import com.example.ui.components.HudGlassCard
import com.example.ui.components.HudSectionHeader
import com.example.ui.components.LocalAiNoticeBanner
import com.example.ui.components.TelemetryPill
import com.example.ui.theme.CrimsonBorder
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.LaserCrimson
import com.example.ui.theme.MoltenEmber
import com.example.ui.theme.ScarletAlert
import com.example.ui.theme.SignalGreen
import com.example.ui.theme.TelemetryAmber
import com.example.ui.theme.TitaniumWhite

@Composable
fun CoreHudScreen(
    profile: UserProfileState,
    reactorState: ReactorState,
    commandState: CommandUiState,
    networkStatus: NetworkStatus,
    batteryStatus: BatteryStatus,
    accessibility: AccessibilitySnapshot,
    wakeWordRunning: Boolean,
    overlayVisible: Boolean,
    micRmsLevel: Float,
    lastHeard: String,
    aiNotice: String,
    isCloudAiAvailable: Boolean,
    onSubmitCommand: (String) -> Unit,
    onStartWakeWord: () -> Unit,
    onStopWakeWord: () -> Unit,
    onToggleOverlay: () -> Unit,
    onEmergencyStop: () -> Unit,
    onOpenControl: () -> Unit,
    onOpenVoice: () -> Unit,
    onOpenMemory: () -> Unit,
    onOpenYouTube: () -> Unit,
    onOpenApiVault: () -> Unit
) {
    val context = LocalContext.current
    var commandInput by remember { mutableStateOf("") }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val spoken = result.data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
        if (!spoken.isNullOrBlank()) {
            commandInput = spoken
            onSubmitCommand(spoken)
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val audioOk = grants[Manifest.permission.RECORD_AUDIO] == true
        if (audioOk) onStartWakeWord()
    }

    fun launchSingleShotVoice() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, profile.language.localeTag)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to ULTRON (Hindi / English / Hinglish)")
        }
        runCatching { speechLauncher.launch(intent) }
    }

    fun requestAndStartWakeWord() {
        val audioGranted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (audioGranted) {
            onStartWakeWord()
        } else {
            val perms = buildList {
                add(Manifest.permission.RECORD_AUDIO)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    add(Manifest.permission.POST_NOTIFICATIONS)
                }
            }.toTypedArray()
            micPermLauncher.launch(perms)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top HUD Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "ULTRON CORE",
                    style = MaterialTheme.typography.headlineLarge,
                    color = TitaniumWhite
                )
                Text(
                    text = "ONLINE FOR ${profile.displayName.uppercase()} • ${profile.activeEmotion.displayName.uppercase()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = LaserCrimson
                )
            }
            Surface(
                onClick = onEmergencyStop,
                shape = RoundedCornerShape(10.dp),
                color = ScarletAlert.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, ScarletAlert),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("emergency_stop_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PowerSettingsNew,
                        contentDescription = "Emergency STOP",
                        tint = ScarletAlert,
                        modifier = Modifier.size(18.dp)
                    )
                    Text("STOP", style = MaterialTheme.typography.labelLarge, color = ScarletAlert)
                }
            }
        }

        if (!isCloudAiAvailable) {
            LocalAiNoticeBanner(text = aiNotice)
        }

        // Hero Holographic Reactor Section
        HudGlassCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = LaserCrimson.copy(alpha = 0.45f)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HologramCore(
                    state = reactorState,
                    emotion = profile.activeEmotion,
                    micLevel = micRmsLevel,
                    modifier = Modifier.size(214.dp),
                    onTapCore = { launchSingleShotVoice() }
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (lastHeard.isNotBlank()) "HEARD: \"$lastHeard\"" else "Tap core to speak or say \"HEY ULTRON\"",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Start / Stop Wake Engine + Floating Overlay
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            if (wakeWordRunning) onStopWakeWord() else requestAndStartWakeWord()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("wake_toggle_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (wakeWordRunning) ScarletAlert else LaserCrimson
                        )
                    ) {
                        Icon(
                            imageVector = if (wakeWordRunning) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (wakeWordRunning) "STOP WAKE" else "START WAKE",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    OutlinedButton(
                        onClick = onToggleOverlay,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("overlay_toggle_button"),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            1.dp,
                            if (overlayVisible) CyberCyan else CrimsonBorder
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Layers,
                            contentDescription = null,
                            tint = if (overlayVisible) CyberCyan else TitaniumWhite,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (overlayVisible) "HIDE HOLO" else "FLOAT HOLO",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (overlayVisible) CyberCyan else TitaniumWhite
                        )
                    }
                }
            }
        }

        // Command Input Bar (Hindi / English / Hinglish)
        HudGlassCard(modifier = Modifier.fillMaxWidth()) {
            HudSectionHeader(title = "Command Interface", subtitle = "Hindi · English · Hinglish")
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = commandInput,
                    onValueChange = { commandInput = it },
                    placeholder = { Text("YouTube खोलो / Flashlight on...") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("command_input_field"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LaserCrimson,
                        unfocusedBorderColor = CrimsonBorder,
                        cursorColor = LaserCrimson,
                        focusedTextColor = TitaniumWhite,
                        unfocusedTextColor = TitaniumWhite
                    )
                )
                FilledTonalIconButton(
                    onClick = { launchSingleShotVoice() },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("voice_input_button"),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = CyberCyan.copy(alpha = 0.16f),
                        contentColor = CyberCyan
                    )
                ) {
                    Icon(Icons.Rounded.Mic, contentDescription = "Speak command")
                }
                FilledTonalIconButton(
                    onClick = {
                        if (commandInput.isNotBlank()) {
                            onSubmitCommand(commandInput)
                            commandInput = ""
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("send_command_button"),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = LaserCrimson,
                        contentColor = TitaniumWhite
                    )
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Run command")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            // Quick Command Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val quickCommands = listOf(
                    "YouTube खोलो",
                    "Flashlight on",
                    "Battery status",
                    "Angry mode",
                    "WhatsApp Rahul ko message bhejo",
                    "Scroll down",
                    "Remember my channel is TechHUD"
                )
                quickCommands.forEach { sample ->
                    AssistChip(
                        onClick = { onSubmitCommand(sample) },
                        label = { Text(sample, style = MaterialTheme.typography.labelSmall) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            labelColor = TitaniumWhite
                        ),
                        border = BorderStroke(1.dp, CrimsonBorder),
                        modifier = Modifier.height(48.dp)
                    )
                }
            }

            // Live Command Execution Trace
            AnimatedVisibility(visible = commandState !is CommandUiState.Idle) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    when (commandState) {
                        is CommandUiState.Processing -> Text(
                            text = ">> Analyzing intent...",
                            style = MaterialTheme.typography.labelMedium,
                            color = MoltenEmber
                        )
                        is CommandUiState.AwaitingConfirmation -> Text(
                            text = ">> Awaiting confirmation: ${commandState.plan.confirmationPrompt}",
                            style = MaterialTheme.typography.labelMedium,
                            color = TelemetryAmber
                        )
                        is CommandUiState.Completed -> {
                            Text(
                                text = ">> [${commandState.plan.source}] ${commandState.plan.actionType.name} (${commandState.plan.detectedLanguage})",
                                style = MaterialTheme.typography.labelSmall,
                                color = SignalGreen
                            )
                            Text(
                                text = commandState.resultMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TitaniumWhite
                            )
                        }
                        is CommandUiState.Error -> Text(
                            text = ">> ERROR: ${commandState.message}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ScarletAlert
                        )
                        CommandUiState.Idle -> Unit
                    }
                }
            }
        }

        // Live Telemetry Grid
        HudSectionHeader(title = "System Telemetry")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TelemetryPill(
                label = "Accessibility",
                value = if (accessibility.isServiceConnected) "ACTIVE" else "OFF",
                icon = Icons.Rounded.AccessibilityNew,
                accent = if (accessibility.isServiceConnected) SignalGreen else TelemetryAmber,
                modifier = Modifier.weight(1f),
                onClick = onOpenControl
            )
            TelemetryPill(
                label = "Network",
                value = if (networkStatus.isOnline) networkStatus.transportLabel else "OFFLINE",
                icon = if (networkStatus.isOnline) Icons.Rounded.Wifi else Icons.Rounded.CloudOff,
                accent = if (networkStatus.isOnline) CyberCyan else TelemetryAmber,
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TelemetryPill(
                label = "AI Engine",
                value = if (isCloudAiAvailable) "GEMINI LIVE" else "LOCAL MODE",
                icon = Icons.Rounded.Bolt,
                accent = if (isCloudAiAvailable) SignalGreen else TelemetryAmber,
                modifier = Modifier.weight(1f),
                onClick = onOpenApiVault
            )
            TelemetryPill(
                label = "Mic / Wake",
                value = if (wakeWordRunning) "LISTENING" else "STANDBY",
                icon = Icons.Rounded.Mic,
                accent = if (wakeWordRunning) CyberCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TelemetryPill(
                label = "Battery",
                value = "${batteryStatus.levelPercent}%${if (batteryStatus.isCharging) " ⚡" else ""}",
                icon = Icons.Rounded.BatteryChargingFull,
                accent = if (batteryStatus.levelPercent > 20) SignalGreen else ScarletAlert,
                modifier = Modifier.weight(1f)
            )
            TelemetryPill(
                label = "Active App",
                value = accessibility.activeAppName,
                icon = Icons.Rounded.Layers,
                accent = LaserCrimson,
                modifier = Modifier.weight(1f),
                onClick = onOpenControl
            )
        }

        // Quick Module Launch Cards
        HudSectionHeader(title = "Modules")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ModuleShortcutCard(
                title = "Voice Studio",
                subtitle = "15 Emotions",
                icon = Icons.Rounded.GraphicEq,
                onClick = onOpenVoice,
                modifier = Modifier.weight(1f)
            )
            ModuleShortcutCard(
                title = "Memory Vault",
                subtitle = "Local DB",
                icon = Icons.Rounded.Memory,
                onClick = onOpenMemory,
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ModuleShortcutCard(
                title = "Creator Studio",
                subtitle = "YouTube Hub",
                icon = Icons.Rounded.SmartDisplay,
                onClick = onOpenYouTube,
                modifier = Modifier.weight(1f)
            )
            ModuleShortcutCard(
                title = "API Vault",
                subtitle = "Keystore AES",
                icon = Icons.Rounded.VpnKey,
                onClick = onOpenApiVault,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun ModuleShortcutCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    HudGlassCard(
        modifier = modifier,
        onClick = onClick
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = LaserCrimson,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = TitaniumWhite,
            maxLines = 1
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}
