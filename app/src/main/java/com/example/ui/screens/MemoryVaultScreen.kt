package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.MemoryEntity
import com.example.data.model.MemoryCategory
import com.example.ui.components.HudGlassCard
import com.example.ui.components.HudSectionHeader
import com.example.ui.theme.CarbonGlassElevated
import com.example.ui.theme.CrimsonBorder
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.LaserCrimson
import com.example.ui.theme.ScarletAlert
import com.example.ui.theme.TelemetryAmber
import com.example.ui.theme.TitaniumWhite

@Composable
fun MemoryVaultScreen(
    memories: List<MemoryEntity>,
    exportedJson: String?,
    onAddMemory: (title: String, content: String, category: MemoryCategory, pinned: Boolean) -> Unit,
    onUpdateMemory: (entity: MemoryEntity, title: String, content: String, category: MemoryCategory, pinned: Boolean) -> Unit,
    onTogglePin: (MemoryEntity) -> Unit,
    onDeleteMemory: (Long) -> Unit,
    onExportJson: () -> Unit,
    onClearExportedJson: () -> Unit,
    onRestoreJson: (String) -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<MemoryCategory?>(null) }
    var showEditorDialog by remember { mutableStateOf(false) }
    var editingEntity by remember { mutableStateOf<MemoryEntity?>(null) }
    var showRestoreDialog by remember { mutableStateOf(false) }

    val filtered = remember(memories, searchQuery, selectedCategory) {
        memories.filter { m ->
            val catOk = selectedCategory == null || m.category == selectedCategory!!.name
            val q = searchQuery.trim()
            val qOk = q.isBlank() ||
                m.title.contains(q, ignoreCase = true) ||
                m.content.contains(q, ignoreCase = true) ||
                m.category.contains(q, ignoreCase = true)
            catOk && qOk
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        HudSectionHeader(
            title = "Memory Vault",
            subtitle = "${memories.size} memories stored locally (Room DB)",
            trailing = {
                Button(
                    onClick = {
                        editingEntity = null
                        showEditorDialog = true
                    },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("add_memory_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = LaserCrimson)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("ADD", style = MaterialTheme.typography.labelLarge)
                }
            }
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search name, apps, projects, notes...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("memory_search_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = LaserCrimson,
                unfocusedBorderColor = CrimsonBorder,
                cursorColor = LaserCrimson,
                focusedTextColor = TitaniumWhite,
                unfocusedTextColor = TitaniumWhite
            )
        )

        // Category Filter Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedCategory == null,
                onClick = { selectedCategory = null },
                label = { Text("All", style = MaterialTheme.typography.labelSmall) },
                modifier = Modifier.height(48.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = LaserCrimson.copy(alpha = 0.22f),
                    selectedLabelColor = TitaniumWhite
                )
            )
            MemoryCategory.entries.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                    label = { Text(cat.label, style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.height(48.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = LaserCrimson.copy(alpha = 0.22f),
                        selectedLabelColor = TitaniumWhite
                    )
                )
            }
        }

        // Backup / Export / Restore Row
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = onExportJson,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                border = BorderStroke(1.dp, CrimsonBorder)
            ) {
                Icon(Icons.Rounded.FileUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("BACKUP JSON", style = MaterialTheme.typography.labelSmall)
            }
            OutlinedButton(
                onClick = { showRestoreDialog = true },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                border = BorderStroke(1.dp, CrimsonBorder)
            ) {
                Icon(Icons.Rounded.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("RESTORE JSON", style = MaterialTheme.typography.labelSmall)
            }
        }

        if (filtered.isEmpty()) {
            HudGlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Memory, contentDescription = null, tint = LaserCrimson, modifier = Modifier.size(34.dp))
                    Text("No memories yet", style = MaterialTheme.typography.titleMedium, color = TitaniumWhite)
                    Text(
                        "Tap ADD or say \"Remember that...\" to store personal preferences, projects, or app habits.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered, key = { it.id }) { item ->
                    HudGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = if (item.pinned) TelemetryAmber.copy(alpha = 0.55f) else CrimsonBorder
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${MemoryCategory.fromName(item.category).label.uppercase()} • ${item.source}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (item.pinned) TelemetryAmber else CyberCyan
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(item.title, style = MaterialTheme.typography.titleMedium, color = TitaniumWhite)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(item.content, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            IconButton(onClick = { onTogglePin(item) }) {
                                Icon(
                                    Icons.Rounded.PushPin,
                                    contentDescription = "Pin memory",
                                    tint = if (item.pinned) TelemetryAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(onClick = {
                                editingEntity = item
                                showEditorDialog = true
                            }) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Edit memory", tint = TitaniumWhite, modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { onDeleteMemory(item.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete memory", tint = ScarletAlert, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditorDialog) {
        MemoryEditorDialog(
            initial = editingEntity,
            onDismiss = { showEditorDialog = false },
            onSave = { title, content, cat, pinned ->
                val current = editingEntity
                if (current == null) {
                    onAddMemory(title, content, cat, pinned)
                } else {
                    onUpdateMemory(current, title, content, cat, pinned)
                }
                showEditorDialog = false
            }
        )
    }

    if (!exportedJson.isNullOrBlank()) {
        AlertDialog(
            onDismissRequest = onClearExportedJson,
            containerColor = CarbonGlassElevated,
            title = { Text("MEMORY BACKUP JSON", style = MaterialTheme.typography.headlineMedium, color = TitaniumWhite) },
            text = {
                OutlinedTextField(
                    value = exportedJson,
                    onValueChange = {},
                    readOnly = true,
                    maxLines = 10,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cb.setPrimaryClip(ClipData.newPlainText("ULTRON Memory Backup", exportedJson))
                            onClearExportedJson()
                        },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("COPY")
                    }
                    Button(
                        onClick = {
                            val share = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "ULTRON Memory Backup")
                                putExtra(Intent.EXTRA_TEXT, exportedJson)
                            }
                            context.startActivity(Intent.createChooser(share, "Export Memory Backup"))
                            onClearExportedJson()
                        },
                        modifier = Modifier.height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = LaserCrimson)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("SHARE")
                    }
                }
            }
        )
    }

    if (showRestoreDialog) {
        var jsonInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showRestoreDialog = false },
            containerColor = CarbonGlassElevated,
            title = { Text("RESTORE MEMORY JSON", style = MaterialTheme.typography.headlineMedium, color = TitaniumWhite) },
            text = {
                OutlinedTextField(
                    value = jsonInput,
                    onValueChange = { jsonInput = it },
                    label = { Text("Paste exported JSON backup") },
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRestoreJson(jsonInput)
                        showRestoreDialog = false
                    },
                    modifier = Modifier.height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LaserCrimson)
                ) {
                    Text("RESTORE")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showRestoreDialog = false }, modifier = Modifier.height(48.dp)) {
                    Text("CANCEL")
                }
            }
        )
    }
}

@Composable
private fun MemoryEditorDialog(
    initial: MemoryEntity?,
    onDismiss: () -> Unit,
    onSave: (title: String, content: String, category: MemoryCategory, pinned: Boolean) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var content by remember { mutableStateOf(initial?.content.orEmpty()) }
    var category by remember { mutableStateOf(MemoryCategory.fromName(initial?.category)) }
    var pinned by remember { mutableStateOf(initial?.pinned ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonGlassElevated,
        shape = RoundedCornerShape(16.dp),
        title = {
            Text(
                if (initial == null) "NEW MEMORY" else "EDIT MEMORY",
                style = MaterialTheme.typography.headlineMedium,
                color = TitaniumWhite
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Details to remember") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MemoryCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.label, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = pinned,
                        onCheckedChange = { pinned = it },
                        colors = CheckboxDefaults.colors(checkedColor = TelemetryAmber)
                    )
                    Text("Pin to top", color = TitaniumWhite, style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, content, category, pinned) },
                modifier = Modifier.height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = LaserCrimson)
            ) {
                Text("SAVE")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss, modifier = Modifier.height(48.dp)) {
                Text("CANCEL")
            }
        }
    )
}
