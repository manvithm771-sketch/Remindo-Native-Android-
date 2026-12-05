package com.pixel.callreminderprototype.features.automation.presentation

import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pixel.callreminderprototype.core.presentation.state.RemindoUiState
import com.pixel.callreminderprototype.features.automation.domain.model.AutomationItem
import java.text.DateFormat
import java.util.Calendar
import java.util.UUID

private val AutomationPaper = Color(0xFFFADFB6)
private val AutomationInk = Color(0xFF19191D)
private val AutomationAccent = Color(0xFFB95B1F)
private val AutomationMint = Color(0xFFE4F1E9)
private val AutomationGreen = Color(0xFF438568)

internal data class AutomationCategoryOption(
    val key: String,
    val title: String,
    val description: String
)

internal val automationCategories = listOf(
    AutomationCategoryOption("auto", "Auto Reminder", "Create a daily reminder with a title and note."),
    AutomationCategoryOption("tablets", "Tablets", "Schedule tablet reminders with meal timing."),
    AutomationCategoryOption("hydration", "Hydration", "Set a daily water quantity reminder.")
)

private fun categoryTitle(category: String): String =
    automationCategories.firstOrNull { it.key == category }?.title ?: "Auto Reminder"

private fun formatAutomationTime(hour: Int, minute: Int): String {
    val calendar = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return DateFormat.getTimeInstance(DateFormat.SHORT).format(calendar.time)
}

private fun tabletMealOptions(hour: Int): List<String> = when {
    hour >= 5 && hour < 12 -> listOf("Before Breakfast", "After Breakfast")
    hour >= 12 && hour < 15 -> listOf("Before Lunch", "After Lunch")
    hour >= 18 && hour < 23 -> listOf("Before Dinner", "After Dinner")
    else -> emptyList()
}

private val hydrationQuantities: List<String> =
    (0 until 18).map { "${100 + it * 50} mL" } +
        (0 until 19).map {
            val liters = 1.0 + it * 0.5
            "${if (liters % 1.0 == 0.0) liters.toInt().toString() else liters.toString()} L"
        }

@Composable
internal fun AutomationOverviewScreen(
    viewModel: AutomationViewModel,
    onOpenCategory: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Column(
        modifier = Modifier.fillMaxSize().background(AutomationPaper).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Daily Automation", style = MaterialTheme.typography.headlineMedium, color = AutomationInk, fontWeight = FontWeight.Bold)
        Text("Manage your recurring Auto, Tablets and Hydration reminders.", color = AutomationInk.copy(alpha = 0.72f))
        when (val records = state.automations) {
            RemindoUiState.Loading -> Text("Loading automations…", color = AutomationInk)
            is RemindoUiState.Error -> Text(records.message, color = AutomationInk)
            is RemindoUiState.Success -> {
                Text("${records.data.count { it.enabled }} active · ${records.data.size} total", color = AutomationInk.copy(alpha = 0.72f), style = MaterialTheme.typography.labelLarge)
            }
        }
        automationCategories.forEach { category ->
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onOpenCategory(category.key) },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEBD2AE))
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(category.title, style = MaterialTheme.typography.titleLarge, color = AutomationInk, fontWeight = FontWeight.SemiBold)
                    Text(category.description, color = AutomationInk.copy(alpha = 0.72f), style = MaterialTheme.typography.bodyMedium)
                    val count = (state.automations as? RemindoUiState.Success)?.data
                        ?.count { it.type == "REMINDER" && it.category == category.key } ?: 0
                    Text("$count saved", color = AutomationAccent, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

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

@Composable
internal fun AutomationEditorScreen(
    category: String,
    item: AutomationItem?,
    onBack: () -> Unit,
    onSave: (AutomationItem) -> Unit,
    onDelete: (String) -> Unit
) {
    val context = LocalContext.current
    val isTablets = category == "tablets"
    val isHydration = category == "hydration"
    var title by remember(item?.id, category) { mutableStateOf(item?.title.orEmpty()) }
    var note by remember(item?.id, category) {
        mutableStateOf(if (isHydration) item?.subtitle?.takeIf { it.isNotBlank() } ?: item?.title.orEmpty() else item?.subtitle.orEmpty())
    }
    var hour by remember(item?.id, category) { mutableStateOf(item?.hour ?: 7) }
    var minute by remember(item?.id, category) { mutableStateOf(item?.minute ?: 0) }
    var hasTime by remember(item?.id, category) { mutableStateOf(item != null) }
    var mealTiming by remember(item?.id, category) { mutableStateOf(item?.mealTiming.orEmpty()) }
    var validation by remember(item?.id, category) { mutableStateOf<String?>(null) }
    var quantityMenu by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }

    val mealOptions = if (isTablets) tabletMealOptions(hour) else emptyList()
    val pageTitle = when {
        isTablets && item != null -> "Edit Tablet Reminder"
        isTablets -> "Add Tablet Reminder"
        isHydration && item != null -> "Edit Hydration Reminder"
        isHydration -> "Add Hydration Reminder"
        item != null -> "Edit Auto Reminder"
        else -> "Add Auto Reminder"
    }

    Column(
        modifier = Modifier.fillMaxSize().background(AutomationPaper).padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = AutomationInk) }
            Text(pageTitle, color = AutomationInk, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }

        if (!isHydration) {
            Text(if (isTablets) "Tablet Name" else "Reminder Name", color = AutomationInk, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = title,
                onValueChange = { title = it; validation = null },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text(if (isTablets) "e.g. Tablet name" else "e.g. Morning meditation") }
            )
        }

        if (!isTablets) {
            Text(if (isHydration) "Quantity" else "What reminds you", color = AutomationInk, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            if (isHydration) {
                Box {
                    OutlinedButton(onClick = { quantityMenu = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(note.ifBlank { "Tap to set quantity (100 mL – 10 L)" })
                    }
                    DropdownMenu(expanded = quantityMenu, onDismissRequest = { quantityMenu = false }) {
                        hydrationQuantities.forEach { quantity ->
                            DropdownMenuItem(
                                text = { Text(quantity) },
                                onClick = { note = quantity; quantityMenu = false; validation = null }
                            )
                        }
                    }
                }
            } else {
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it; validation = null },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    placeholder = { Text("Write what you want to be reminded about") }
                )
            }
        }

        Text("Time", color = AutomationInk, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        OutlinedButton(
            onClick = {
                TimePickerDialog(
                    context,
                    { _, selectedHour, selectedMinute ->
                        hour = selectedHour
                        minute = selectedMinute
                        hasTime = true
                        if (isTablets && tabletMealOptions(selectedHour).none { it == mealTiming }) mealTiming = ""
                        validation = null
                    },
                    hour,
                    minute,
                    false
                ).show()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Schedule, contentDescription = null)
            Text(if (hasTime) formatAutomationTime(hour, minute) else "Select time", modifier = Modifier.padding(start = 8.dp))
        }

        if (isTablets && hasTime && mealOptions.isNotEmpty()) {
            Text("Meal Timing", color = AutomationInk, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                mealOptions.forEach { option ->
                    val selected = mealTiming == option
                    OutlinedButton(
                        onClick = { mealTiming = if (selected) "" else option; validation = null },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (selected) AutomationInk else Color.Transparent,
                            contentColor = if (selected) AutomationPaper else AutomationInk
                        )
                    ) { Text(option) }
                }
            }
        }

        validation?.let { Text(it, color = Color(0xFFB3261E), style = MaterialTheme.typography.bodySmall) }

        Button(
            onClick = {
                val cleanTitle = title.trim()
                val cleanNote = note.trim()
                validation = when {
                    isHydration && cleanNote.isBlank() -> "Please set quantity."
                    !hasTime -> "Please select a time."
                    !isHydration && cleanTitle.isBlank() -> if (isTablets) "Enter tablet name." else "Enter reminder name."
                    isTablets && mealOptions.isNotEmpty() && mealTiming !in mealOptions -> "Select the available before or after meal timing."
                    !isTablets && !isHydration && cleanNote.isBlank() -> "Enter what you want to be reminded about."
                    else -> null
                }
                if (validation == null) {
                    onSave(
                        AutomationItem(
                            id = item?.id ?: UUID.randomUUID().toString(),
                            type = "REMINDER",
                            title = if (isHydration) cleanNote else cleanTitle,
                            city = "",
                            hour = hour,
                            minute = minute,
                            language = item?.language ?: "en",
                            enabled = item?.enabled ?: true,
                            category = category,
                            subtitle = if (isTablets || isHydration) "" else cleanNote,
                            mealTiming = if (isTablets && mealTiming in mealOptions) mealTiming else "",
                            days = emptyList(),
                            startAt = item?.startAt
                        )
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = AutomationAccent)
        ) {
            Text(if (item == null) "Add Reminder" else "Save Reminder")
        }

        if (item != null) {
            OutlinedButton(
                onClick = { confirmDelete = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFB3261E))
            ) {
                Icon(Icons.Default.DeleteOutline, contentDescription = null)
                Text("Delete Reminder", modifier = Modifier.padding(start = 8.dp))
            }
        }
    }

    if (confirmDelete && item != null) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete reminder?") },
            text = { Text("${item.title} will be deleted and its daily alarm cancelled.") },
            confirmButton = {
                TextButton(onClick = { onDelete(item.id); confirmDelete = false }) {
                    Text("Delete", color = Color(0xFFB3261E))
                }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } }
        )
    }
}
