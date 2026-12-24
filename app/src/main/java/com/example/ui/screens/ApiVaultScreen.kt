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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.model.ApiProviderCategory
import com.example.data.model.ApiVaultEntry
import com.example.ui.components.HudGlassCard
import com.example.ui.components.HudSectionHeader
import com.example.ui.components.LocalAiNoticeBanner
import com.example.ui.theme.CarbonGlassElevated
import com.example.ui.theme.CrimsonBorder
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.LaserCrimson
import com.example.ui.theme.ScarletAlert
import com.example.ui.theme.SignalGreen
import com.example.ui.theme.TitaniumWhite

@Composable
fun ApiVaultScreen(
    entries: List<ApiVaultEntry>,
    aiNotice: String,
    onSaveKey: (entryId: String, secret: String, modelId: String) -> Unit,
    onRemoveKey: (entryId: String) -> Unit,
    onVerifyKey: (entryId: String) -> Unit,
    onAddProvider: (name: String, category: ApiProviderCategory, modelId: String) -> Unit
) {
    var editingEntry by remember { mutableStateOf<ApiVaultEntry?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        HudSectionHeader(
            title = "API Key Vault",
            subtitle = "Android Keystore AES-GCM encrypted",
            trailing = {
                OutlinedButton(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.height(48.dp),
                    border = BorderStroke(1.dp, CrimsonBorder)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("NEW", style = MaterialTheme.typography.labelLarge)
                }
            }
        )

        LocalAiNoticeBanner(text = aiNotice)

        entries.forEach { entry ->
            HudGlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (entry.hasKeyStored) SignalGreen.copy(alpha = 0.45f) else CrimsonBorder
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (entry.hasKeyStored) Icons.Rounded.Security else Icons.Rounded.Key,
                        contentDescription = null,
                        tint = if (entry.hasKeyStored) SignalGreen else LaserCrimson,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(entry.category.label.uppercase(), style = MaterialTheme.typography.labelSmall, color = CyberCyan)
                        Text(entry.providerName, style = MaterialTheme.typography.titleMedium, color = TitaniumWhite)
                        Text(
                            text = "Model: ${entry.modelId} • ${entry.maskedPreview}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Status: ${entry.status} • Calls: ${entry.usageCount}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (entry.hasKeyStored) SignalGreen else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (entry.hasKeyStored) {
                        IconButton(onClick = { onRemoveKey(entry.id) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Remove key", tint = ScarletAlert, modifier = Modifier.size(18.dp))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { editingEntry = entry },
                        modifier = Modifier.weight(1f).height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = LaserCrimson)
                    ) {
                        Text(if (entry.hasKeyStored) "UPDATE KEY" else "CONFIGURE", style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = { onVerifyKey(entry.id) },
                        modifier = Modifier.weight(1f).height(48.dp),
                        border = BorderStroke(1.dp, CrimsonBorder)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("VERIFY", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }

    editingEntry?.let { entry ->
        var keyInput by remember { mutableStateOf("") }
        var modelInput by remember { mutableStateOf(entry.modelId) }
        AlertDialog(
            onDismissRequest = { editingEntry = null },
            containerColor = CarbonGlassElevated,
            title = { Text(entry.providerName.uppercase(), style = MaterialTheme.typography.headlineMedium, color = TitaniumWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = modelInput,
                        onValueChange = { modelInput = it },
                        label = { Text("Model / Endpoint Label") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = keyInput,
                        onValueChange = { keyInput = it },
                        label = { Text("API Key (Encrypted locally via Keystore)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveKey(entry.id, keyInput, modelInput)
                        editingEntry = null
                    },
                    modifier = Modifier.height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LaserCrimson)
                ) {
                    Text("ENCRYPT & SAVE")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { editingEntry = null }, modifier = Modifier.height(48.dp)) {
                    Text("CANCEL")
                }
            }
        )
    }

    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var model by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = CarbonGlassElevated,
            title = { Text("ADD PROVIDER", style = MaterialTheme.typography.headlineMedium, color = TitaniumWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Provider Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = model,
                        onValueChange = { model = it },
                        label = { Text("Model ID / Label") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddProvider(name, ApiProviderCategory.AI_LLM, model)
                        showAddDialog = false
                    },
                    modifier = Modifier.height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LaserCrimson)
                ) {
                    Text("ADD")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showAddDialog = false }, modifier = Modifier.height(48.dp)) {
                    Text("CANCEL")
                }
            }
        )
    }
}
