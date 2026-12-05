package com.pixel.callreminderprototype.features.reminders.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pixel.callreminderprototype.core.presentation.state.RemindoUiState
import com.pixel.callreminderprototype.features.reminders.domain.model.ReminderItem
import java.text.DateFormat
import java.util.Date

private val ReminderPaper = Color(0xFFFADFB6)
private val ReminderInk = Color(0xFF19191D)
private val ReminderBrown = Color(0xFF362013)
private val ReminderAccent = Color(0xFFB95B1F)

@Composable
internal fun ReminderHomeScreen(
    viewModel: ReminderViewModel,
    onAdd: () -> Unit,
    onCalendar: () -> Unit,
    onEdit: (ReminderItem) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var pendingDelete by remember { mutableStateOf<ReminderItem?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().background(ReminderPaper).padding(horizontal = 18.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "ReminDO",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.headlineMedium,
                color = ReminderInk,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = onCalendar) {
                Icon(Icons.Default.CalendarMonth, contentDescription = "Reminders calendar", tint = ReminderBrown)
            }
            FloatingActionButton(
                onClick = onAdd,
                containerColor = ReminderAccent,
                contentColor = Color.White,
                modifier = Modifier.size(52.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add reminder")
            }
        }

        when (val reminders = state.reminders) {
            RemindoUiState.Loading -> Text("Loading reminders…", modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 40.dp), color = ReminderInk)
            is RemindoUiState.Error -> Text(reminders.message, modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 40.dp), color = ReminderInk)
            is RemindoUiState.Success -> {
                val visible = reminders.data.filterNot { it.hiddenFromHome }.sortedBy { it.timeMillis }
                if (visible.isEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxSize().weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("No Reminders", color = ReminderInk, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Add a reminder to schedule your first call.", color = ReminderInk.copy(alpha = 0.7f), modifier = Modifier.padding(top = 8.dp))
                        OutlinedButton(onClick = onAdd, modifier = Modifier.padding(top = 18.dp)) { Text("Create reminder") }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().weight(1f).padding(top = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(visible, key = { it.id }) { item ->
                            ReminderCard(
                                item = item,
                                onEdit = { onEdit(item) },
                                onToggle = { viewModel.setEnabled(item.id, it) },
                                onDelete = { pendingDelete = item }
                            )
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete reminder?") },
            text = { Text("“${item.title}” will be deleted and its scheduled alarm cancelled.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.delete(item.id)
                    pendingDelete = null
                }) { Text("Delete", color = Color(0xFFB3261E)) }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun ReminderCard(
    item: ReminderItem,
    onEdit: () -> Unit,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onEdit),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFEBD2AE)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.title, color = ReminderInk, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(item.timeMillis)),
                        color = ReminderInk.copy(alpha = 0.72f),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = "Edit reminder", tint = ReminderBrown) }
            }
            if (item.description.isNotBlank()) {
                Text(item.description, color = ReminderInk.copy(alpha = 0.8f), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (item.repeat == "None") "One-time" else item.repeat,
                    modifier = Modifier.weight(1f),
                    color = ReminderInk.copy(alpha = 0.72f),
                    style = MaterialTheme.typography.labelMedium
                )
                Text(if (item.enabled) "Active" else "Paused", color = ReminderInk.copy(alpha = 0.72f), style = MaterialTheme.typography.labelSmall)
                Switch(checked = item.enabled, onCheckedChange = onToggle, modifier = Modifier.padding(start = 4.dp))
                IconButton(onClick = onDelete) { Icon(Icons.Default.DeleteOutline, contentDescription = "Delete reminder", tint = ReminderBrown) }
            }
        }
    }
}
