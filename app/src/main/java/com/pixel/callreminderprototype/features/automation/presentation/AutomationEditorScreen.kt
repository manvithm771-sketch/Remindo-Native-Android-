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
import com.pixel.callreminderprototype.features.automation.domain.policy.tablets.TabletMealTimingPolicy
import java.text.DateFormat
import java.util.Calendar
import java.util.UUID

@Composable
internal fun AutomationEditorScreen(
    category: String,
    item: AutomationItem?,
    defaultCity: String = "",
    onBack: () -> Unit,
    onSave: (AutomationItem) -> Unit,
    onDelete: (String) -> Unit
) {
    val isTablets = category == "tablets"
    val isHydration = category == "hydration"
    val isWeather = category == "weather"
    var city by remember(item?.id, category, defaultCity) { mutableStateOf(item?.city?.takeIf { it.isNotBlank() } ?: defaultCity) }
    var title by remember(item?.id, category) { mutableStateOf(item?.title.orEmpty()) }
    var note by remember(item?.id, category) {
        mutableStateOf(if (isHydration) item?.subtitle?.takeIf { it.isNotBlank() } ?: item?.title.orEmpty() else item?.subtitle.orEmpty())
    }
    var hour by remember(item?.id, category) { mutableStateOf(item?.hour ?: 7) }
    var minute by remember(item?.id, category) { mutableStateOf(item?.minute ?: 0) }
    var hasTime by remember(item?.id, category) { mutableStateOf(item != null) }
    var mealTiming by remember(item?.id, category) { mutableStateOf(item?.mealTiming.orEmpty()) }
    var validation by remember(item?.id, category) { mutableStateOf<String?>(null) }
    var pendingSave by remember(item?.id, category) { mutableStateOf<AutomationItem?>(null) }

    val mealOptions = if (isTablets) TabletMealTimingPolicy.availableOptions(hour) else emptyList()
    val pageTitle = when {
        isTablets && item != null -> "Edit Tablet Reminder"
        isTablets -> "Add Tablet Reminder"
        isHydration && item != null -> "Edit Hydration Reminder"
        isHydration -> "Add Hydration Reminder"
        isWeather && item != null -> "Edit Weather Report"
        isWeather -> "Add Weather Report"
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

        if (isWeather) {
            Text("City", color = AutomationInk, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = city,
                onValueChange = { city = it; validation = null },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("Enter city (e.g. Bengaluru)") }
            )
        }

        if (!isHydration && !isWeather) {
            Text(if (isTablets) "Tablet Name" else "Reminder Name", color = AutomationInk, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = title,
                onValueChange = { title = it; validation = null },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text(if (isTablets) "e.g. Tablet name" else "e.g. Morning meditation") }
            )
        }

        if (!isTablets && !isWeather) {
            Text(if (isHydration) "Quantity" else "What reminds you", color = AutomationInk, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            if (isHydration) {
                HydrationQuantityField(
                    value = note,
                    onChange = { note = it; validation = null }
                )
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
        NativeTimeWheelField(
            hour24 = hour,
            minute = minute,
            isEmpty = !hasTime,
            onChange = { selectedHour, selectedMinute ->
                hour = selectedHour
                minute = selectedMinute
                hasTime = true
                if (isTablets && TabletMealTimingPolicy.availableOptions(selectedHour).none { it == mealTiming }) mealTiming = ""
                validation = null
            }
        )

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

        SwipeActionButton(
            label = if (item == null) "Add Reminder" else "Save Reminder",
            activeLabel = if (item == null) "Adding..." else "Updating...",
            doneLabel = if (item == null) "Reminder added" else "Reminder updated",
            trackColor = Color(0xFFF97316),
            knobContentColor = Color(0xFFF97316),
            delayMillis = 1_000L,
            onBegin = {
                val cleanTitle = title.trim()
                val cleanNote = note.trim()
                val now = Calendar.getInstance()
                val currentMinute = (now.clone() as Calendar).apply {
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val chosenTime = (now.clone() as Calendar).apply {
                    set(Calendar.HOUR_OF_DAY, hour)
                    set(Calendar.MINUTE, minute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val isCurrentMinute = chosenTime.timeInMillis >= currentMinute.timeInMillis &&
                    chosenTime.timeInMillis < currentMinute.timeInMillis + 60_000L
                validation = when {
                    isWeather && city.trim().isBlank() -> "Enter a city for the weather report."
                    isHydration && cleanNote.isBlank() -> "Please set quantity."
                    !hasTime -> "Please select a time."
                    isCurrentMinute -> "Choose a time in the next minute or later."
                    !isHydration && !isWeather && cleanTitle.isBlank() -> if (isTablets) "Enter tablet name." else "Enter reminder name."
                    isTablets && mealOptions.isNotEmpty() && mealTiming !in mealOptions -> "Select the available before or after meal timing."
                    !isTablets && !isHydration && !isWeather && cleanNote.isBlank() -> "Enter what you want to be reminded about."
                    else -> null
                }
                if (validation == null) {
                    pendingSave = AutomationItem(
                        id = item?.id ?: UUID.randomUUID().toString(),
                        type = if (isWeather) "WEATHER" else "REMINDER",
                        title = if (isWeather) "Weather - ${city.trim()}" else if (isHydration) cleanNote else cleanTitle,
                        city = if (isWeather) city.trim() else "",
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
                    true
                } else {
                    pendingSave = null
                    false
                }
            },
            onComplete = {
                pendingSave?.let(onSave)
            }
        )

        if (item != null) {
            SwipeActionButton(
                label = if (isWeather) "Delete Weather Report" else "Delete Reminder",
                activeLabel = "Deleting...",
                doneLabel = "Deleted",
                trackColor = Color(0xFFDC2626),
                knobContentColor = Color(0xFFDC2626),
                delayMillis = 2_000L,
                onComplete = { onDelete(item.id) }
            )
        }
    }
}
