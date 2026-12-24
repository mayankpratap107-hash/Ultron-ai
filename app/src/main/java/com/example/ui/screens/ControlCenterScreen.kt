package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.CommandLogEntity
import com.example.data.model.AccessibilitySnapshot
import com.example.ui.components.HudGlassCard
import com.example.ui.components.HudSectionHeader
import com.example.ui.theme.CrimsonBorder
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.LaserCrimson
import com.example.ui.theme.SignalGreen
import com.example.ui.theme.TelemetryAmber
import com.example.ui.theme.TitaniumWhite

@Composable
fun ControlCenterScreen(
    snapshot: AccessibilitySnapshot,
    recentCommands: List<CommandLogEntity>,
    flashlightOn: Boolean,
    onOpenAccessibilitySettings: () -> Unit,
    onRefreshScreen: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onScrollDown: () -> Unit,
    onScrollUp: () -> Unit,
    onOpenYouTube: () -> Unit,
    onOpenYouTubeStudio: () -> Unit,
    onOpenWhatsApp: () -> Unit,
    onOpenChrome: () -> Unit,
    onOpenSettings: () -> Unit,
    onSubmitDialConfirm: () -> Unit,
    onSubmitWhatsAppDraft: () -> Unit,
    onClickNode: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        HudSectionHeader(
            title = "Accessibility Engine",
            subtitle = "On-device authorized automation",
            trailing = {
                OutlinedButton(
                    onClick = onRefreshScreen,
                    modifier = Modifier.height(48.dp),
                    border = BorderStroke(1.dp, CrimsonBorder)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh screen", modifier = Modifier.size(16.dp))
                }
            }
        )

        // Setup & Live Status Card
        HudGlassCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = if (snapshot.isServiceConnected) SignalGreen.copy(alpha = 0.5f) else TelemetryAmber.copy(alpha = 0.5f)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AccessibilityNew,
                    contentDescription = null,
                    tint = if (snapshot.isServiceConnected) SignalGreen else TelemetryAmber,
                    modifier = Modifier.size(28.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (snapshot.isServiceConnected) "SERVICE AUTHORIZED & ACTIVE" else "MANUAL ENABLE REQUIRED",
                        style = MaterialTheme.typography.titleMedium,
                        color = TitaniumWhite
                    )
                    Text(
                        text = "Settings → Accessibility → Installed Apps → ULTRON → ON",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onOpenAccessibilitySettings,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("open_accessibility_settings_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (snapshot.isServiceConnected) MaterialTheme.colorScheme.surfaceVariant else LaserCrimson
                )
            ) {
                Text(
                    text = if (snapshot.isServiceConnected) "MANAGE ACCESSIBILITY SETTINGS" else "OPEN ACCESSIBILITY SETTINGS",
                    style = MaterialTheme.typography.labelLarge
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            InfoRow("Active App", snapshot.activeAppName)
            InfoRow("Current Task", snapshot.currentTask)
            InfoRow("Last Action", snapshot.lastActionResult)
            InfoRow("Detected Nodes", "${snapshot.screenTextCount} text · ${snapshot.clickableCount} buttons · ${snapshot.editableCount} inputs")
        }

        // Direct Navigation & Gesture Actions
        HudGlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("ACCESSIBILITY ACTIONS", style = MaterialTheme.typography.labelLarge, color = LaserCrimson)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ActionButton("Back", Icons.AutoMirrored.Rounded.ArrowBack, onBack, Modifier.weight(1f))
                ActionButton("Home", Icons.Rounded.Home, onHome, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ActionButton("Scroll Up", Icons.Rounded.ArrowUpward, onScrollUp, Modifier.weight(1f))
                ActionButton("Scroll Down", Icons.Rounded.ArrowDownward, onScrollDown, Modifier.weight(1f))
            }
        }

        // Phone Controls & Confirmed App Actions
        HudGlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("PHONE & APP CONTROLS", style = MaterialTheme.typography.labelLarge, color = LaserCrimson)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ActionButton(
                    if (flashlightOn) "Torch OFF" else "Torch ON",
                    if (flashlightOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                    onToggleFlashlight,
                    Modifier.weight(1f),
                    highlight = flashlightOn
                )
                ActionButton("Dialer*", Icons.Rounded.Call, onSubmitDialConfirm, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ActionButton("YouTube", Icons.Rounded.PlayCircle, onOpenYouTube, Modifier.weight(1f))
                ActionButton("YT Studio", Icons.Rounded.SmartDisplay, onOpenYouTubeStudio, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ActionButton("WhatsApp", Icons.Rounded.Chat, onOpenWhatsApp, Modifier.weight(1f))
                ActionButton("Draft Msg*", Icons.Rounded.Chat, onSubmitWhatsAppDraft, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ActionButton("Chrome", Icons.Rounded.Language, onOpenChrome, Modifier.weight(1f))
                ActionButton("Settings", Icons.Rounded.Settings, onOpenSettings, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "*Actions marked with * always trigger the Confirmation Policy dialog first.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Local Parsed Node Inspector
        HudGlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("LOCAL SCREEN INSPECTOR (NEVER UPLOADED)", style = MaterialTheme.typography.labelLarge, color = CyberCyan)
            Spacer(modifier = Modifier.height(6.dp))
            if (snapshot.visibleNodes.isEmpty()) {
                Text(
                    text = if (snapshot.isServiceConnected) "Switch apps and tap Refresh to inspect accessible controls locally." else "Enable Accessibility Service to read active UI elements locally.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    snapshot.visibleNodes.take(12).forEach { node ->
                        Surface(
                            onClick = { if (node.clickable) onClickNode(node.label) },
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, CrimsonBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = node.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TitaniumWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = when {
                                        node.editable -> "INPUT"
                                        node.clickable -> "TAP"
                                        else -> "TEXT"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (node.clickable) SignalGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recent Commands Trace
        if (recentCommands.isNotEmpty()) {
            HudGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("RECENT TASK EXECUTION LOG", style = MaterialTheme.typography.labelLarge, color = LaserCrimson)
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    recentCommands.take(6).forEach { log ->
                        Column {
                            Text(
                                text = "[${log.status}] ${log.rawCommand}",
                                style = MaterialTheme.typography.labelMedium,
                                color = TitaniumWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${log.actionType} • ${log.resultSummary}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            value,
            style = MaterialTheme.typography.labelMedium,
            color = TitaniumWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ActionButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlight: Boolean = false
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, if (highlight) SignalGreen else CrimsonBorder)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (highlight) SignalGreen else TitaniumWhite,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = TitaniumWhite, maxLines = 1)
    }
}
