package com.pixel.callreminderprototype.features.automation.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pixel.callreminderprototype.core.designsystem.components.NativeTimeWheelField
import com.pixel.callreminderprototype.core.designsystem.components.SwipeActionButton
import com.pixel.callreminderprototype.core.presentation.state.RemindoUiState
import com.pixel.callreminderprototype.features.automation.domain.model.AutomationItem
import java.text.DateFormat
import java.util.Calendar
import java.util.UUID

@Composable
internal fun AutomationCategoryScreen(
    category: String,
    viewModel: AutomationViewModel,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (AutomationItem) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val title = categoryTitle(category)
    val records = (state.automations as? RemindoUiState.Success)?.data
        ?.filter { it.type == "REMINDER" && it.category == category }
        ?.sortedWith(compareBy<AutomationItem> { it.hour }.thenBy { it.minute })
        .orEmpty()

    Column(
        modifier = Modifier.fillMaxSize().background(AutomationMint).padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = AutomationInk)
            }
            Text(title, modifier = Modifier.weight(1f), color = AutomationInk, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            FloatingActionButton(
                onClick = onAdd,
                containerColor = AutomationGreen,
                contentColor = Color.White
            ) { Icon(Icons.Default.Add, contentDescription = "Add $title") }
        }
        when (val data = state.automations) {
            RemindoUiState.Loading -> Text("Loading reminders…", color = AutomationInk, modifier = Modifier.padding(top = 24.dp))
            is RemindoUiState.Error -> Text(data.message, color = AutomationInk, modifier = Modifier.padding(top = 24.dp))
            is RemindoUiState.Success -> {
                if (records.isEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxSize().weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("No reminders yet", color = AutomationInk, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Add your first daily reminder.", color = AutomationInk.copy(alpha = 0.7f), modifier = Modifier.padding(top = 6.dp))
                        OutlinedButton(onClick = onAdd, modifier = Modifier.padding(top = 14.dp)) { Text("Add reminder") }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().weight(1f).padding(top = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(records, key = { it.id }) { item ->
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable { onEdit(item) },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF7FBF9))
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 15.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(item.title, color = AutomationInk, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                        val detail = when {
                                            category == "tablets" && item.mealTiming.isNotBlank() -> item.mealTiming
                                            category == "auto" && item.subtitle.isNotBlank() -> item.subtitle
                                            else -> "Every day"
                                        }
                                        Text(detail, color = AutomationInk.copy(alpha = 0.68f), style = MaterialTheme.typography.bodySmall)
                                    }
                                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(formatAutomationTime(item.hour, item.minute), color = AutomationInk, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                        Text(if (item.enabled) "Active" else "Paused", color = AutomationInk.copy(alpha = 0.65f), style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

