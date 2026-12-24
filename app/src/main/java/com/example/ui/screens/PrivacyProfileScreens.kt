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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.model.AccessibilitySnapshot
import com.example.data.model.AppLanguage
import com.example.data.model.UserProfileState
import com.example.ui.components.HudGlassCard
import com.example.ui.components.HudSectionHeader
import com.example.ui.theme.CrimsonBorder
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.LaserCrimson
import com.example.ui.theme.ScarletAlert
import com.example.ui.theme.SignalGreen
import com.example.ui.theme.TelemetryAmber
import com.example.ui.theme.TitaniumWhite

@Composable
fun MoreHubScreen(
    onOpenYouTube: () -> Unit,
    onOpenApiVault: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenProfile: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        HudSectionHeader(title = "Systems Hub", subtitle = "Creator, security & personal settings")
        HubLinkCard("YouTube Creator Studio", "Autonomous schedule config & script blueprints", Icons.Rounded.SmartDisplay, onOpenYouTube)
        HubLinkCard("API Key Vault", "Hardware-backed Android Keystore encryption", Icons.Rounded.VpnKey, onOpenApiVault)
        HubLinkCard("Privacy & Control", "Permissions, screen-text guard & Emergency STOP", Icons.Rounded.Security, onOpenPrivacy)
        HubLinkCard("Profile & Preferences", "Name, language, overlay auto-hide & session", Icons.Rounded.Person, onOpenProfile)
    }
}

@Composable
private fun HubLinkCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    HudGlassCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = title, tint = LaserCrimson, modifier = Modifier.size(26.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = TitaniumWhite)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun PrivacyDashboardScreen(
    profile: UserProfileState,
    accessibility: AccessibilitySnapshot,
    wakeWordRunning: Boolean,
    canDrawOverlays: Boolean,
    memoryCount: Int,
    commandCount: Int,
    onToggleExternalScreenText: (Boolean) -> Unit,
    onToggleConfirmSensitive: (Boolean) -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onOpenOverlaySettings: () -> Unit,
    onOpenAppDetails: () -> Unit,
    onClearCommandLogs: () -> Unit,
    onEmergencyStop: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        HudSectionHeader(title = "Privacy & Control", subtitle = "Zero-trust local-first safeguards")

        Button(
            onClick = onEmergencyStop,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ScarletAlert)
        ) {
            Icon(Icons.Rounded.PowerSettingsNew, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("EMERGENCY STOP ALL SYSTEMS", style = MaterialTheme.typography.labelLarge)
        }

        HudGlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("PERMISSION STATUS", style = MaterialTheme.typography.labelLarge, color = LaserCrimson)
            Spacer(modifier = Modifier.height(8.dp))
            PermissionRow("Accessibility Service", if (accessibility.isServiceConnected) "ACTIVE" else "OFF", Icons.Rounded.AccessibilityNew, accessibility.isServiceConnected, onOpenAccessibilitySettings)
            PermissionRow("Floating Overlay", if (canDrawOverlays) "GRANTED" else "OFF", Icons.Rounded.Layers, canDrawOverlays, onOpenOverlaySettings)
            PermissionRow("Microphone Wake Engine", if (wakeWordRunning) "RUNNING" else "STANDBY", Icons.Rounded.Mic, wakeWordRunning, onOpenAppDetails)
        }

        HudGlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("DATA & SAFETY POLICY", style = MaterialTheme.typography.labelLarge, color = CyberCyan)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Confirm sensitive actions", style = MaterialTheme.typography.titleMedium, color = TitaniumWhite)
                    Text("Require approval for calls, WhatsApp messages & comments.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(
                    checked = profile.confirmSensitiveActions,
                    onCheckedChange = onToggleConfirmSensitive,
                    colors = SwitchDefaults.colors(checkedThumbColor = TitaniumWhite, checkedTrackColor = SignalGreen)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("External screen-content processing", style = MaterialTheme.typography.titleMedium, color = TitaniumWhite)
                    Text("Disabled by default. Keep OFF for local-only processing.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(
                    checked = profile.allowExternalScreenText,
                    onCheckedChange = onToggleExternalScreenText,
                    colors = SwitchDefaults.colors(checkedThumbColor = TitaniumWhite, checkedTrackColor = TelemetryAmber)
                )
            }
        }

        HudGlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("LOCAL STORAGE FOOTPRINT", style = MaterialTheme.typography.labelLarge, color = LaserCrimson)
            Spacer(modifier = Modifier.height(6.dp))
            Text("Memories stored: $memoryCount", style = MaterialTheme.typography.bodyMedium, color = TitaniumWhite)
            Text("Command logs stored: $commandCount", style = MaterialTheme.typography.bodyMedium, color = TitaniumWhite)
            Text("Account mode: Local device profile (${profile.email.ifBlank { "Sandbox" }})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onClearCommandLogs,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                border = BorderStroke(1.dp, CrimsonBorder)
            ) {
                Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("CLEAR COMMAND LOGS", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun PermissionRow(
    label: String,
    status: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    ok: Boolean,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(icon, contentDescription = null, tint = if (ok) SignalGreen else TelemetryAmber, modifier = Modifier.size(20.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyLarge, color = TitaniumWhite)
            Text(status, style = MaterialTheme.typography.labelSmall, color = if (ok) SignalGreen else TelemetryAmber)
        }
        OutlinedButton(
            onClick = onAction,
            modifier = Modifier.height(48.dp),
            border = BorderStroke(1.dp, CrimsonBorder)
        ) {
            Text("MANAGE", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun ProfileScreen(
    profile: UserProfileState,
    onSaveName: (String) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onUpdateAutoHideSec: (Int) -> Unit,
    onSignOut: () -> Unit
) {
    var nameInput by remember(profile.displayName) { mutableStateOf(profile.displayName) }
    var autoHide by remember(profile.autoHideOverlaySec) { mutableIntStateOf(profile.autoHideOverlaySec) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        HudSectionHeader(title = "Profile & Preferences", subtitle = "Personalize ULTRON")

        HudGlassCard(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = nameInput,
                onValueChange = { nameInput = it },
                label = { Text("Preferred Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = { onSaveName(nameInput) },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = LaserCrimson)
            ) {
                Text("SAVE NAME", style = MaterialTheme.typography.labelLarge)
            }
        }

        HudGlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("PRIMARY LANGUAGE", style = MaterialTheme.typography.labelLarge, color = LaserCrimson)
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                AppLanguage.entries.chunked(2).forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pair.forEach { lang ->
                            FilterChip(
                                selected = profile.language == lang,
                                onClick = { onSelectLanguage(lang) },
                                label = { Text(lang.label, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.weight(1f).height(48.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = LaserCrimson.copy(alpha = 0.22f),
                                    selectedLabelColor = TitaniumWhite
                                )
                            )
                        }
                    }
                }
            }
        }

        HudGlassCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("OVERLAY AUTO-HIDE DELAY", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${autoHide}s", style = MaterialTheme.typography.labelMedium, color = TitaniumWhite)
            }
            Slider(
                value = autoHide.toFloat(),
                onValueChange = { autoHide = it.toInt() },
                onValueChangeFinished = { onUpdateAutoHideSec(autoHide) },
                valueRange = 2f..20f,
                colors = SliderDefaults.colors(thumbColor = LaserCrimson, activeTrackColor = LaserCrimson)
            )
        }

        OutlinedButton(
            onClick = onSignOut,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            border = BorderStroke(1.dp, ScarletAlert)
        ) {
            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = ScarletAlert, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("LOCK & SIGN OUT", style = MaterialTheme.typography.labelLarge, color = ScarletAlert)
        }
    }
}
