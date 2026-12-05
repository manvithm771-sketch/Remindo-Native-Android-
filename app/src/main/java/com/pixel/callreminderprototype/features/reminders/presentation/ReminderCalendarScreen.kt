package com.pixel.callreminderprototype.features.reminders.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pixel.callreminderprototype.core.presentation.state.RemindoUiState
import com.pixel.callreminderprototype.features.reminders.domain.model.ReminderItem
import java.text.DateFormat
import java.util.Calendar
import java.util.Date

private val CalendarBlack = Color(0xFF050506)
private val CalendarPanel = Color(0xFF242529)
private val CalendarMint = Color(0xFF83D9CE)

@Composable
internal fun ReminderCalendarScreen(
    viewModel: ReminderViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val today = remember { Calendar.getInstance() }
    var year by remember { mutableIntStateOf(today.get(Calendar.YEAR)) }
    var month by remember { mutableIntStateOf(today.get(Calendar.MONTH)) }
    var selectedKey by remember { mutableStateOf(reminderDateKey(System.currentTimeMillis())) }

    val monthStart = remember(year, month) {
        Calendar.getInstance().apply { set(year, month, 1, 12, 0, 0); set(Calendar.MILLISECOND, 0) }
    }
    val firstWeekday = monthStart.get(Calendar.DAY_OF_WEEK) - 1
    val daysInMonth = monthStart.getActualMaximum(Calendar.DAY_OF_MONTH)
    val reminders = (state.reminders as? RemindoUiState.Success)?.data.orEmpty()
    val selectedReminders = reminders.filter { it.enabled && reminderOccursOn(it, selectedKey) }

    Column(
        modifier = Modifier.fillMaxSize().background(CalendarBlack).padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White) }
            Text("Remindo Calendar", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        Surface(
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
            color = CalendarPanel,
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.15f))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    IconButton(onClick = { if (month == 0) { month = 11; year-- } else month-- }) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = "Previous month", tint = Color.White)
                    }
                    Text(
                        DateFormat.getDateInstance(DateFormat.LONG).format(monthStart.time).substringAfter(", ").let { monthName ->
                            java.text.SimpleDateFormat("MMMM yyyy", java.util.Locale.US).format(monthStart.time)
                        },
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium
                    )
                    IconButton(onClick = { if (month == 11) { month = 0; year++ } else month++ }) {
                        Icon(Icons.Default.ChevronRight, contentDescription = "Next month", tint = Color.White)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    listOf("Su", "Mo", "Tu", "We", "Th", "Fr", "Sa").forEach {
                        Text(it, modifier = Modifier.weight(1f), color = Color.White.copy(alpha = 0.7f), textAlign = TextAlign.Center)
                    }
                }
                val cells = (0 until firstWeekday).map { null } + (1..daysInMonth).map { it }
                cells.chunked(7).forEach { week ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        week.forEach { day ->
                            if (day == null) {
                                Spacer(Modifier.weight(1f).padding(22.dp))
                            } else {
                                val key = reminderDateKey(Calendar.getInstance().apply { set(year, month, day, 12, 0, 0) }.timeInMillis)
                                val count = reminders.count { it.enabled && reminderOccursOn(it, key) }
                                val selected = key == selectedKey
                                Surface(
                                    onClick = { selectedKey = key },
                                    modifier = Modifier.weight(1f).padding(2.dp),
                                    shape = CircleShape,
                                    color = if (selected) CalendarMint else Color(0xFF292A2F)
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 7.dp)) {
                                        Text(day.toString(), color = if (selected) Color(0xFF10201E) else Color.White, fontWeight = FontWeight.SemiBold)
                                        if (count > 0) Text(count.toString(), color = if (selected) Color.White else Color(0xFFB9C4FF), style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Text(
            DateFormat.getDateInstance(DateFormat.FULL).format(Date(reminderMillisForKey(selectedKey))),
            color = Color.White,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 18.dp, bottom = 8.dp)
        )
        if (selectedReminders.isEmpty()) {
            Text("No reminders scheduled for this date.", color = Color.White.copy(alpha = 0.7f))
        } else {
            selectedReminders.sortedBy { it.timeMillis }.forEach { item ->
                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Text(item.title, color = Color.White, style = MaterialTheme.typography.titleMedium)
                    Text(
                        DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(item.timeMillis)) + " • " + item.repeat,
                        color = Color.White.copy(alpha = 0.68f),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

private fun reminderDateKey(millis: Long): String {
    val c = Calendar.getInstance().apply { timeInMillis = millis }
    return "${c.get(Calendar.YEAR)}-${c.get(Calendar.MONTH) + 1}-${c.get(Calendar.DAY_OF_MONTH)}"
}

private fun reminderMillisForKey(key: String): Long {
    val parts = key.split("-").map(String::toInt)
    return Calendar.getInstance().apply { set(parts[0], parts[1] - 1, parts[2], 12, 0, 0); set(Calendar.MILLISECOND, 0) }.timeInMillis
}

private fun reminderOccursOn(item: ReminderItem, key: String): Boolean {
    val selected = Calendar.getInstance().apply { timeInMillis = reminderMillisForKey(key) }
    val start = Calendar.getInstance().apply { timeInMillis = item.startAt ?: item.timeMillis }
    val scheduled = Calendar.getInstance().apply { timeInMillis = item.timeMillis }
    val selectedDay = selected.clone() as Calendar
    val startDay = start.clone() as Calendar
    selectedDay.set(Calendar.HOUR_OF_DAY, 0); selectedDay.set(Calendar.MINUTE, 0); selectedDay.set(Calendar.SECOND, 0); selectedDay.set(Calendar.MILLISECOND, 0)
    startDay.set(Calendar.HOUR_OF_DAY, 0); startDay.set(Calendar.MINUTE, 0); startDay.set(Calendar.SECOND, 0); startDay.set(Calendar.MILLISECOND, 0)
    if (selectedDay.timeInMillis < startDay.timeInMillis) return false
    return when (item.repeat) {
        "Daily" -> true
        "Weekly" -> selected.get(Calendar.DAY_OF_WEEK) == start.get(Calendar.DAY_OF_WEEK)
        else -> reminderDateKey(item.timeMillis) == key
    }
}
