package com.pixel.callreminderprototype.features.todo.presentation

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
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.pixel.callreminderprototype.core.designsystem.components.RemindoButton
import com.pixel.callreminderprototype.core.designsystem.components.RemindoTextField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TodoEditorScreen(
    onBack: () -> Unit,
    onSave: (String, Long) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedDateUtc by remember { mutableLongStateOf(0L) }
    var showDatePicker by remember { mutableStateOf(false) }
    var dateError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFFFADFB6)).padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color(0xFF19191D))
            }
            Text("Add Task", style = MaterialTheme.typography.headlineSmall, color = Color(0xFF19191D))
        }
        Text("Task", style = MaterialTheme.typography.labelLarge, color = Color(0xFF19191D))
        RemindoTextField(
            value = title,
            onValueChange = { title = it },
            placeholder = "e.g. Buy groceries",
            singleLine = false,
            maxLines = 4,
            modifier = Modifier.fillMaxWidth()
        )
        Text("Date", style = MaterialTheme.typography.labelLarge, color = Color(0xFF19191D))
        RemindoButton(
            label = if (selectedDateUtc == 0L) "Select date" else todoDisplayDate(todoLocalNoonFromUtcDate(selectedDateUtc)),
            onClick = { showDatePicker = true },
            style = com.pixel.callreminderprototype.core.designsystem.components.RemindoButtonStyle.Secondary,
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null) }
        )
        if (dateError) {
            Text("Please select a date.", color = Color(0xFFB91C1C), style = MaterialTheme.typography.bodySmall)
        }
        RemindoButton(
            label = "Add Task",
            onClick = {
                if (title.isBlank()) {
                    onSave(title, 0L)
                    return@RemindoButton
                }
                if (selectedDateUtc == 0L) {
                    dateError = true
                    return@RemindoButton
                }
                onSave(title.trim(), todoLocalNoonFromUtcDate(selectedDateUtc))
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = true
        )
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    selectedDateUtc = datePickerState.selectedDateMillis ?: 0L
                    dateError = selectedDateUtc == 0L
                    showDatePicker = false
                }) { Text("Select") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
