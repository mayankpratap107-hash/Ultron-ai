package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.EmotionMode
import com.example.data.model.UserProfileState
import com.example.data.model.VoiceOption
import com.example.ui.components.HudGlassCard
import com.example.ui.components.HudSectionHeader
import com.example.ui.theme.CrimsonBorder
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.LaserCrimson
import com.example.ui.theme.TitaniumWhite

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VoiceStudioScreen(
    profile: UserProfileState,
    voices: List<VoiceOption>,
    isSpeaking: Boolean,
    isTtsReady: Boolean,
    onSelectEmotion: (EmotionMode) -> Unit,
    onSaveVoiceSettings: (rate: Float, pitch: Float, volume: Float, voiceName: String) -> Unit,
    onPreviewVoice: () -> Unit,
    onStopSpeaking: () -> Unit
) {
    var rate by remember(profile.voiceRate) { mutableFloatStateOf(profile.voiceRate) }
    var pitch by remember(profile.voicePitch) { mutableFloatStateOf(profile.voicePitch) }
    var volume by remember(profile.voiceVolume) { mutableFloatStateOf(profile.voiceVolume) }
    var langFilter by remember { mutableStateOf("ALL") }

    val filteredVoices = remember(voices, langFilter) {
        when (langFilter) {
            "HI" -> voices.filter { it.localeTag.startsWith("hi", ignoreCase = true) }
            "EN" -> voices.filter { it.localeTag.startsWith("en", ignoreCase = true) }
            "OFFLINE" -> voices.filter { !it.isNetworkRequired }
            else -> voices
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        HudSectionHeader(
            title = "Voice Studio",
            subtitle = if (isTtsReady) "${voices.size} device voices indexed" else "Initializing Android TTS..."
        )

        // 15 Clickable Emotion Matrix
        HudGlassCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "EMOTION & DELIVERY MATRIX",
                style = MaterialTheme.typography.labelLarge,
                color = LaserCrimson
            )
            Text(
                text = "Active: ${profile.activeEmotion.displayName} — ${profile.activeEmotion.styleHint}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp, bottom = 10.dp)
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EmotionMode.entries.forEach { emotion ->
                    val selected = emotion == profile.activeEmotion
                    val moodColor = Color(emotion.glowHex)
                    Surface(
                        modifier = Modifier
                            .height(48.dp)
                            .clickable { onSelectEmotion(emotion) }
                            .testTag("emotion_${emotion.name.lowercase()}"),
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) moodColor.copy(alpha = 0.24f) else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) moodColor else CrimsonBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = emotion.displayName,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) TitaniumWhite else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Calibration Sliders
        HudGlassCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "SYNTHESIS CALIBRATION",
                style = MaterialTheme.typography.labelLarge,
                color = LaserCrimson
            )
            Spacer(modifier = Modifier.height(10.dp))

            LabeledSlider(
                label = "SPEECH SPEED",
                value = rate,
                range = 0.5f..1.8f,
                display = "${"%.2f".format(rate)}x",
                onChange = { rate = it },
                onDone = { onSaveVoiceSettings(rate, pitch, volume, profile.voiceName) }
            )
            LabeledSlider(
                label = "VOICE PITCH",
                value = pitch,
                range = 0.5f..1.8f,
                display = "${"%.2f".format(pitch)}x",
                onChange = { pitch = it },
                onDone = { onSaveVoiceSettings(rate, pitch, volume, profile.voiceName) }
            )
            LabeledSlider(
                label = "OUTPUT VOLUME",
                value = volume,
                range = 0.1f..1.0f,
                display = "${(volume * 100).toInt()}%",
                onChange = { volume = it },
                onDone = { onSaveVoiceSettings(rate, pitch, volume, profile.voiceName) }
            )

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        onSaveVoiceSettings(rate, pitch, volume, profile.voiceName)
                        onPreviewVoice()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("voice_preview_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = LaserCrimson)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("PREVIEW", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onStopSpeaking,
                    enabled = isSpeaking,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    border = BorderStroke(1.dp, CrimsonBorder)
                ) {
                    Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("MUTE", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // Installed Voices Browser
        HudGlassCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "INSTALLED VOICES (ON-DEVICE & CLOUD)",
                style = MaterialTheme.typography.labelLarge,
                color = LaserCrimson
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("ALL" to "All", "HI" to "Hindi", "EN" to "English", "OFFLINE" to "Offline").forEach { (key, label) ->
                    FilterChip(
                        selected = langFilter == key,
                        onClick = { langFilter = key },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.height(48.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = LaserCrimson.copy(alpha = 0.22f),
                            selectedLabelColor = TitaniumWhite
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (filteredVoices.isEmpty()) {
                Text(
                    text = "No matching voices reported by this device's TTS engine. Default system voice will be used.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    filteredVoices.take(16).forEach { voice ->
                        val active = profile.voiceName == voice.name
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSaveVoiceSettings(rate, pitch, volume, voice.name)
                                    onPreviewVoice()
                                },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) LaserCrimson.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, if (active) LaserCrimson else CrimsonBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.RecordVoiceOver,
                                    contentDescription = null,
                                    tint = if (active) LaserCrimson else CyberCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = voice.languageLabel,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TitaniumWhite
                                    )
                                    Text(
                                        text = "${voice.styleTag} • ${voice.name.take(28)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    display: String,
    onChange: (Float) -> Unit,
    onDone: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(display, style = MaterialTheme.typography.labelMedium, color = TitaniumWhite)
        }
        Slider(
            value = value,
            onValueChange = onChange,
            onValueChangeFinished = onDone,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = LaserCrimson,
                activeTrackColor = LaserCrimson,
                inactiveTrackColor = CrimsonBorder
            )
        )
    }
}
