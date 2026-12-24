package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.EmotionMode
import com.example.data.model.ReactorState
import com.example.ui.components.HologramCore
import com.example.ui.components.HudGlassCard
import com.example.ui.components.LocalAiNoticeBanner
import com.example.ui.theme.CrimsonBorder
import com.example.ui.theme.LaserCrimson
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ScarletAlert
import com.example.ui.theme.TitaniumWhite

@Composable
fun AuthScreen(
    hasLocalAccount: Boolean,
    authError: String?,
    aiNotice: String,
    onRegister: (name: String, email: String, passcode: String, remember: Boolean) -> Unit,
    onLogin: (email: String, passcode: String, remember: Boolean) -> Unit,
    onQuickEnter: (name: String) -> Unit,
    onClearError: () -> Unit
) {
    var isSignUpMode by remember(hasLocalAccount) { mutableStateOf(!hasLocalAccount) }
    var displayName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var passcode by remember { mutableStateOf("") }
    var rememberSession by remember { mutableStateOf(true) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_core_backdrop_1798036318244),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alpha = 0.7f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HologramCore(
                state = ReactorState.IDLE,
                emotion = EmotionMode.NORMAL,
                micLevel = 0.1f,
                modifier = Modifier.size(144.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "ULTRON",
                style = MaterialTheme.typography.displayLarge,
                color = TitaniumWhite
            )
            Text(
                text = "PERSONAL AI OPERATING INTERFACE",
                style = MaterialTheme.typography.labelSmall,
                color = LaserCrimson
            )
            Spacer(modifier = Modifier.height(16.dp))

            LocalAiNoticeBanner(
                text = aiNotice,
                modifier = Modifier.widthIn(max = 520.dp)
            )
            Spacer(modifier = Modifier.height(14.dp))

            HudGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                borderColor = CrimsonBorder
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !isSignUpMode,
                        onClick = {
                            isSignUpMode = false
                            onClearError()
                        },
                        label = { Text("LOGIN", style = MaterialTheme.typography.labelLarge) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("auth_mode_login"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = LaserCrimson.copy(alpha = 0.22f),
                            selectedLabelColor = TitaniumWhite
                        )
                    )
                    FilterChip(
                        selected = isSignUpMode,
                        onClick = {
                            isSignUpMode = true
                            onClearError()
                        },
                        label = { Text("SIGN UP", style = MaterialTheme.typography.labelLarge) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("auth_mode_signup"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = LaserCrimson.copy(alpha = 0.22f),
                            selectedLabelColor = TitaniumWhite
                        )
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                val fieldColors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = LaserCrimson,
                    unfocusedBorderColor = CrimsonBorder,
                    focusedLabelColor = LaserCrimson,
                    cursorColor = LaserCrimson,
                    focusedTextColor = TitaniumWhite,
                    unfocusedTextColor = TitaniumWhite
                )

                if (isSignUpMode) {
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it },
                        label = { Text("Preferred Name") },
                        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_name_input"),
                        colors = fieldColors
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address") },
                    leadingIcon = { Icon(Icons.Rounded.Mail, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_email_input"),
                    colors = fieldColors
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = passcode,
                    onValueChange = { passcode = it },
                    label = { Text("Local Passcode (4+ chars)") },
                    leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_passcode_input"),
                    colors = fieldColors
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = rememberSession,
                        onCheckedChange = { rememberSession = it },
                        colors = CheckboxDefaults.colors(checkedColor = LaserCrimson)
                    )
                    Text(
                        text = "Remember session on this device",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TitaniumWhite
                    )
                }

                if (!authError.isNullOrBlank()) {
                    Text(
                        text = authError,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ScarletAlert,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        if (isSignUpMode) {
                            onRegister(displayName, email, passcode, rememberSession)
                        } else {
                            onLogin(email, passcode, rememberSession)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("auth_submit_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LaserCrimson)
                ) {
                    Text(
                        text = if (isSignUpMode) "CREATE LOCAL PROFILE" else "AUTHENTICATE",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = { onQuickEnter(displayName.ifBlank { "Commander" }) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("auth_quick_enter_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, LaserCrimson.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "ENTER LOCAL SANDBOX",
                        style = MaterialTheme.typography.labelLarge,
                        color = TitaniumWhite
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Passcodes are salted & SHA-256 hashed locally in device storage.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
