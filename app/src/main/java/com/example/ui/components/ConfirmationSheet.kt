package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.unit.dp
import com.example.data.model.ActionPlan
import com.example.ui.theme.CarbonGlassElevated
import com.example.ui.theme.LaserCrimson
import com.example.ui.theme.TelemetryAmber
import com.example.ui.theme.TitaniumWhite

@Composable
fun ActionConfirmationDialog(
    plan: ActionPlan,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancel,
        containerColor = CarbonGlassElevated,
        shape = RoundedCornerShape(18.dp),
        icon = {
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = "Confirmation required",
                tint = TelemetryAmber,
                modifier = Modifier.size(30.dp)
            )
        },
        title = {
            Text(
                text = "CONFIRM ACTION",
                style = MaterialTheme.typography.headlineMedium,
                color = TitaniumWhite
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = plan.confirmationPrompt ?: "Proceed with ${plan.actionType.name}?",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TitaniumWhite
                )
                if (!plan.targetApp.isNullOrBlank()) {
                    Surface(
                        color = TelemetryAmber.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, TelemetryAmber.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "TARGET: ${plan.targetApp}",
                                style = MaterialTheme.typography.labelMedium,
                                color = TelemetryAmber
                            )
                        }
                    }
                }
                if (plan.steps.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "PLANNED STEPS:",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        plan.steps.forEachIndexed { idx, step ->
                            Text(
                                text = "${idx + 1}. $step",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TitaniumWhite.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("confirm_action_button"),
                colors = ButtonDefaults.buttonColors(containerColor = LaserCrimson)
            ) {
                Text("CONFIRM", style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("cancel_action_button"),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Text("CANCEL", style = MaterialTheme.typography.labelLarge, color = TitaniumWhite)
            }
        }
    )
}
