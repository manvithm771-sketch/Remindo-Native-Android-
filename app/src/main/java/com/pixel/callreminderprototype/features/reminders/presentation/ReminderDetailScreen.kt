package com.pixel.callreminderprototype.features.reminders.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pixel.callreminderprototype.features.reminders.domain.model.ReminderItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val DetailPaper = Color(0xFFFADFB6)
private val DetailInk = Color(0xFF19191D)
private val DetailMuted = Color(0xFF7E7E86)
private val DetailCard = Color(0xFFF3E9D9)
private val DetailBorder = Color(0xFFE5E4EA)
private val DetailDanger = Color(0xFFDC2626)

@Composable
internal fun ReminderDetailScreen(
    item: ReminderItem,
    index: Int,
    onBack: () -> Unit,
    onEdit: (ReminderItem) -> Unit,
    onDelete: (String) -> Unit
) {
    var showDeleteConfirmation by remember(item.id) { mutableStateOf(false) }
    val dateLabel = remember(item.timeMillis) {
        SimpleDateFormat("EEE, MMM d yyyy", Locale.US).format(Date(item.timeMillis))
    }
    val timeLabel = remember(item.timeMillis) {
        SimpleDateFormat("h:mm a", Locale.US).format(Date(item.timeMillis))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DetailPaper)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = DetailInk)
            }
            Text(
                text = "Reminder details",
                color = DetailInk,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFEBD2AE), RoundedCornerShape(16.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "REMINDER ${index + 1}",
                color = DetailMuted,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = item.title,
                color = DetailInk,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(text = timeLabel, color = DetailInk, style = MaterialTheme.typography.titleMedium)
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = DetailCard),
            border = androidx.compose.foundation.BorderStroke(1.dp, DetailBorder)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        text = "REMIND",
                        color = DetailMuted,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = item.description.ifBlank { "No description added." },
                        color = DetailInk,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(DetailBorder)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DetailValue(
                        label = "DATE",
                        value = dateLabel,
                        modifier = Modifier.weight(1f)
                    )
                    DetailValue(
                        label = "TIME",
                        value = timeLabel,
                        modifier = Modifier.weight(1f)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "REPEAT",
                        color = DetailMuted,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = when (item.repeat) {
                            "Daily" -> "Daily"
                            "Weekly" -> "Weekly"
                            else -> "Never"
                        },
                        color = DetailInk,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "STATUS",
                        color = DetailMuted,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (item.enabled) "Enabled" else "Disabled",
                        color = DetailInk,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }

        OutlinedButton(
            onClick = { onEdit(item) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Edit Reminder")
        }

        Button(
            onClick = { showDeleteConfirmation = true },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = DetailDanger,
                contentColor = Color.White
            )
        ) {
            Text("Delete Reminder")
        }
    }

    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            title = { Text("Delete reminder?") },
            text = { Text("“${item.title}” will be deleted and its scheduled alarm cancelled.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirmation = false
                        onDelete(item.id)
                    }
                ) {
                    Text("Delete", color = DetailDanger)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmation = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun DetailValue(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            color = DetailMuted,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = value,
            color = DetailInk,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}
