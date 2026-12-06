package com.pixel.callreminderprototype.features.reminders.presentation

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.pixel.callreminderprototype.core.designsystem.components.SwipeActionButton
import com.pixel.callreminderprototype.features.reminders.domain.model.ReminderItem
import java.text.DateFormat
import java.util.Calendar
import java.util.Date
import java.util.UUID

private val EditorPaper = Color(0xFFFADFB6)
private val EditorInk = Color(0xFF19191D)
private val EditorAccent = Color(0xFFB95B1F)

@Composable
internal fun ReminderEditorScreen(
    item: ReminderItem?,
    onBack: () -> Unit,
    onSave: (ReminderItem) -> Unit
) {
    val context = LocalContext.current
    var title by remember(item?.id) { mutableStateOf(item?.title.orEmpty()) }
    var description by remember(item?.id) { mutableStateOf(item?.description.orEmpty()) }
    var dateMillis by remember(item?.id) { mutableStateOf(item?.timeMillis) }
    var hour by remember(item?.id) { mutableIntStateOf(item?.let { Calendar.getInstance().apply { timeInMillis = it.timeMillis }.get(Calendar.HOUR_OF_DAY) } ?: 8) }
    var minute by remember(item?.id) { mutableIntStateOf(item?.let { Calendar.getInstance().apply { timeInMillis = it.timeMillis }.get(Calendar.MINUTE) } ?: 0) }
    var hasTime by remember(item?.id) { mutableStateOf(item != null) }
    var repeat by remember(item?.id) { mutableStateOf(item?.repeat ?: "None") }
    var validationMessage by remember { mutableStateOf<String?>(null) }
    var pendingSave by remember(item?.id) { mutableStateOf<ReminderItem?>(null) }

    val dateLabel = dateMillis?.let { DateFormat.getDateInstance(DateFormat.FULL).format(Date(it)) } ?: "Select date"
    val timeLabel = if (hasTime) String.format("%02d:%02d", hour, minute) else "Select time"

    Column(
        modifier = Modifier.fillMaxSize().background(EditorPaper).padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = EditorInk) }
            Text(if (item == null) "Add Reminder" else "Edit Reminder", style = MaterialTheme.typography.headlineSmall, color = EditorInk)
        }

        Text("Reminder Name", color = EditorInk, style = MaterialTheme.typography.labelLarge)
        OutlinedTextField(
            value = title,
            onValueChange = { title = it; validationMessage = null },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("e.g. Electricity bill") },
            singleLine = true
        )

        Text("What reminds you?", color = EditorInk, style = MaterialTheme.typography.labelLarge)
        OutlinedTextField(
            value = description,
            onValueChange = { description = it; validationMessage = null },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Write what you want to be reminded about") },
            minLines = 3
        )

        Text("Date and time", color = EditorInk, style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = {
                    val cal = Calendar.getInstance().apply { timeInMillis = dateMillis ?: System.currentTimeMillis() }
                    DatePickerDialog(context, { _, y, m, d ->
                        val selected = Calendar.getInstance().apply {
                            set(Calendar.YEAR, y); set(Calendar.MONTH, m); set(Calendar.DAY_OF_MONTH, d)
                            set(Calendar.HOUR_OF_DAY, hour); set(Calendar.MINUTE, minute); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                        }
                        dateMillis = selected.timeInMillis
                        validationMessage = null
                    }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
                },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.CalendarMonth, contentDescription = null)
                Text(dateLabel, modifier = Modifier.padding(start = 6.dp), maxLines = 1)
            }
            OutlinedButton(
                onClick = {
                    TimePickerDialog(context, { _, h, m ->
                        hour = h; minute = m; hasTime = true; validationMessage = null
                    }, hour, minute, false).show()
                },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Schedule, contentDescription = null)
                Text(timeLabel, modifier = Modifier.padding(start = 6.dp))
            }
        }

        Text("Repeat", color = EditorInk, style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("None", "Daily", "Weekly").forEach { option ->
                FilterChip(
                    selected = repeat == option,
                    onClick = { repeat = option },
                    label = { Text(if (option == "None") "Never" else option) }
                )
            }
        }

        validationMessage?.let { Text(it, color = Color(0xFFB3261E), style = MaterialTheme.typography.bodySmall) }

        SwipeActionButton(
            label = if (item == null) "Add Reminder" else "Edit Reminder",
            activeLabel = if (item == null) "Adding..." else "Updating...",
            doneLabel = if (item == null) "Reminder added" else "Reminder updated",
            trackColor = Color(0xFFF97316),
            knobContentColor = Color(0xFFF97316),
            delayMillis = 1_000L,
            onBegin = {
                val trimmedTitle = title.trim()
                val trimmedDescription = description.trim()
                validationMessage = when {
                    trimmedTitle.isBlank() -> "Enter a reminder name."
                    trimmedDescription.isBlank() -> "Enter what reminds you."
                    dateMillis == null || !hasTime -> "Please select both date and time."
                    else -> null
                }
                val scheduled = dateMillis?.let { selectedDate ->
                    Calendar.getInstance().apply {
                        timeInMillis = selectedDate
                        set(Calendar.HOUR_OF_DAY, hour)
                        set(Calendar.MINUTE, minute)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }.timeInMillis
                }
                if (validationMessage == null && scheduled != null &&
                    scheduled < System.currentTimeMillis() + 60_000L
                ) {
                    validationMessage = "Choose a time in the next minute or later."
                }
                if (validationMessage == null && scheduled != null) {
                    pendingSave = ReminderItem(
                        id = item?.id ?: UUID.randomUUID().toString(),
                        title = trimmedTitle,
                        timeMillis = scheduled,
                        language = item?.language ?: "en",
                        repeat = repeat,
                        enabled = true,
                        description = trimmedDescription,
                        completedOccurrenceAt = item?.completedOccurrenceAt,
                        hiddenFromHome = item?.hiddenFromHome ?: false,
                        startAt = item?.startAt ?: scheduled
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
    }
}
