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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.CreatorProjectEntity
import com.example.data.model.CreatorFormat
import com.example.data.model.UserProfileState
import com.example.ui.components.HudGlassCard
import com.example.ui.components.HudSectionHeader
import com.example.ui.components.LocalAiNoticeBanner
import com.example.ui.theme.CrimsonBorder
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.LaserCrimson
import com.example.ui.theme.ScarletAlert
import com.example.ui.theme.TelemetryAmber
import com.example.ui.theme.TitaniumWhite

@Composable
fun YouTubeStudioScreen(
    profile: UserProfileState,
    projects: List<CreatorProjectEntity>,
    isGenerating: Boolean,
    aiNotice: String,
    isCloudAiAvailable: Boolean,
    onUpdateConfig: (enabled: Boolean, niche: String, format: CreatorFormat, dailyTarget: Int, schedule: String, budget: Double) -> Unit,
    onGenerateBlueprint: (topic: String) -> Unit,
    onDeleteProject: (Long) -> Unit,
    onOpenYouTube: () -> Unit,
    onOpenYouTubeStudio: () -> Unit
) {
    var autonomousOn by remember(profile.autonomousYouTubeEnabled) { mutableStateOf(profile.autonomousYouTubeEnabled) }
    var niche by remember(profile.youtubeNiche) { mutableStateOf(profile.youtubeNiche) }
    var format by remember(profile.youtubeFormat) { mutableStateOf(profile.youtubeFormat) }
    var dailyTarget by remember(profile.youtubeDailyTarget) { mutableIntStateOf(profile.youtubeDailyTarget) }
    var scheduleTime by remember(profile.youtubeScheduleTime) { mutableStateOf(profile.youtubeScheduleTime) }
    var topicInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        HudSectionHeader(
            title = "YouTube Creator Studio",
            subtitle = "Blueprint planner & channel shortcuts"
        )

        if (!isCloudAiAvailable) {
            LocalAiNoticeBanner(text = aiNotice)
        }

        // Quick launch real YouTube & Studio apps
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = onOpenYouTube,
                modifier = Modifier.weight(1f).height(48.dp),
                border = BorderStroke(1.dp, CrimsonBorder)
            ) {
                Icon(Icons.Rounded.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("YOUTUBE", style = MaterialTheme.typography.labelLarge)
            }
            OutlinedButton(
                onClick = onOpenYouTubeStudio,
                modifier = Modifier.weight(1f).height(48.dp),
                border = BorderStroke(1.dp, CrimsonBorder)
            ) {
                Icon(Icons.Rounded.SmartDisplay, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("YT STUDIO", style = MaterialTheme.typography.labelLarge)
            }
        }

        // Autonomous Publishing Policy & Setup Card
        HudGlassCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("AUTONOMOUS SCHEDULE PREFERENCE", style = MaterialTheme.typography.labelLarge, color = LaserCrimson)
                    Text(
                        "Requires YouTube Data API v3 OAuth & external video render pipeline for unattended uploads.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = autonomousOn,
                    onCheckedChange = {
                        autonomousOn = it
                        onUpdateConfig(it, niche, format, dailyTarget, scheduleTime, profile.youtubeBudgetUsd)
                    },
                    colors = SwitchDefaults.colors(checkedThumbColor = TitaniumWhite, checkedTrackColor = LaserCrimson)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CreatorFormat.entries.forEach { f ->
                    FilterChip(
                        selected = format == f,
                        onClick = { format = f },
                        label = { Text(f.label, style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.height(48.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = LaserCrimson.copy(alpha = 0.22f),
                            selectedLabelColor = TitaniumWhite
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = niche,
                onValueChange = { niche = it },
                label = { Text("Channel Niche") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = LaserCrimson,
                    unfocusedBorderColor = CrimsonBorder,
                    focusedTextColor = TitaniumWhite,
                    unfocusedTextColor = TitaniumWhite
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = scheduleTime,
                    onValueChange = { scheduleTime = it },
                    label = { Text("Publish Time") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = dailyTarget.toString(),
                    onValueChange = { dailyTarget = it.toIntOrNull()?.coerceIn(1, 10) ?: 1 },
                    label = { Text("Daily Target") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = { onUpdateConfig(autonomousOn, niche, format, dailyTarget, scheduleTime, profile.youtubeBudgetUsd) },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                border = BorderStroke(1.dp, LaserCrimson.copy(alpha = 0.6f))
            ) {
                Text("SAVE CREATOR CONFIG", style = MaterialTheme.typography.labelLarge, color = TitaniumWhite)
            }
        }

        // Video Blueprint Generator
        HudGlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("VIDEO BLUEPRINT GENERATOR", style = MaterialTheme.typography.labelLarge, color = CyberCyan)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = topicInput,
                onValueChange = { topicInput = it },
                label = { Text("Video Topic / Trend Idea") },
                placeholder = { Text("e.g. Top 5 AI Android Assistants") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("youtube_topic_input")
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    onGenerateBlueprint(topicInput)
                    topicInput = ""
                },
                enabled = !isGenerating,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("generate_blueprint_button"),
                colors = ButtonDefaults.buttonColors(containerColor = LaserCrimson)
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = TitaniumWhite, strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    if (isCloudAiAvailable) "GENERATE SCRIPT & SEO" else "GENERATE SAMPLE BLUEPRINT",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        // Saved Blueprints History
        HudSectionHeader(title = "Production History", subtitle = "${projects.size} saved drafts")
        if (projects.isEmpty()) {
            HudGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "No video blueprints generated yet. Enter a topic above to draft your hook, script, scenes, thumbnail prompt, title, description, and tags.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            projects.forEach { proj ->
                HudGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = if (proj.isPlaceholder) TelemetryAmber.copy(alpha = 0.45f) else CrimsonBorder
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${proj.format} • ${proj.status} • ${proj.scheduledTime}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (proj.isPlaceholder) TelemetryAmber else CyberCyan
                            )
                            Text(proj.title, style = MaterialTheme.typography.titleMedium, color = TitaniumWhite)
                        }
                        IconButton(onClick = { onDeleteProject(proj.id) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete blueprint", tint = ScarletAlert, modifier = Modifier.size(18.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Hook: ${proj.hook}", style = MaterialTheme.typography.bodyMedium, color = TitaniumWhite)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(proj.script, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Thumbnail: ${proj.thumbnailPrompt}", style = MaterialTheme.typography.labelSmall, color = CyberCyan)
                    Text("Tags: ${proj.tags}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}
