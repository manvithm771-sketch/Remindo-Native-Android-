package com.pixel.callreminderprototype.features.todo.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pixel.callreminderprototype.features.todo.domain.model.TodoItem
import java.util.Calendar

@Composable
internal fun TodoCalendarScreen(
    viewModel: TodoViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val today = remember { Calendar.getInstance() }
    var year by remember { mutableIntStateOf(today.get(Calendar.YEAR)) }
    var month by remember { mutableIntStateOf(today.get(Calendar.MONTH)) }
    var selectedKey by remember { mutableStateOf(todoDateKey(System.currentTimeMillis())) }
    val monthCalendar = remember(year, month) {
        Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
        }
    }
    val firstWeekday = monthCalendar.get(Calendar.DAY_OF_WEEK) - 1
    val daysInMonth = monthCalendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    val tasks = (state.todos as? com.pixel.callreminderprototype.core.presentation.state.RemindoUiState.Success)?.data.orEmpty()
    val tasksByDate = tasks.filter { it.dueAt != null }.groupBy { todoDateKey(it.dueAt!!) }
    val selectedTasks = tasksByDate[selectedKey].orEmpty()
    val todayStart = todoStartOfDay(System.currentTimeMillis())

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF050506)).padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text("To do list Calendar", style = MaterialTheme.typography.titleLarge, color = Color.White)
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
            color = Color(0xFF242529),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.15f))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    IconButton(onClick = {
                        if (month == 0) { month = 11; year-- } else month--
                    }) { Icon(Icons.Default.ChevronLeft, contentDescription = "Previous month", tint = Color.White) }
                    Text(
                        todoMonthLabel(year, month),
                        modifier = Modifier.padding(horizontal = 18.dp),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    IconButton(onClick = {
                        if (month == 11) { month = 0; year++ } else month++
                    }) { Icon(Icons.Default.ChevronRight, contentDescription = "Next month", tint = Color.White) }
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    listOf("Su", "Mo", "Tu", "We", "Th", "Fr", "Sa").forEach { day ->
                        Text(day, modifier = Modifier.weight(1f).padding(vertical = 8.dp), color = Color.White.copy(alpha = 0.7f), textAlign = androidx.compose.ui.text.style.TextAlign.Center, style = MaterialTheme.typography.labelSmall)
                    }
                }
                val cells = (0 until firstWeekday).map { null } + (1..daysInMonth).map { it }
                cells.chunked(7).forEach { week ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        week.forEach { day ->
                            if (day == null) {
                                Spacer(Modifier.weight(1f).padding(22.dp))
                            } else {
                                val keyCalendar = Calendar.getInstance().apply { set(year, month, day, 12, 0, 0) }
                                val key = todoDateKey(keyCalendar.timeInMillis)
                                val count = tasksByDate[key]?.size ?: 0
                                val selected = key == selectedKey
                                Surface(
                                    onClick = { selectedKey = key },
                                    modifier = Modifier.weight(1f).padding(2.dp),
                                    shape = CircleShape,
                                    color = if (selected) Color(0xFF83D9CE) else Color(0xFF292A2F),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) Color(0xFF9CE9DF) else Color.White.copy(alpha = 0.05f))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 7.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(day.toString(), color = if (selected) Color(0xFF10201E) else Color.White)
                                        if (count > 0) Text(count.toString(), color = if (selected) Color.White else Color(0xFF0A84FF), style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                        repeat(7 - week.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
        Spacer(Modifier.padding(8.dp))
        if (selectedTasks.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("No tasks on this day", color = Color.White, style = MaterialTheme.typography.titleMedium)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f).padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(selectedTasks, key = { _, item -> item.id }) { index, item ->
                    val status = when {
                        item.completed -> TodoCardStatus.Completed
                        todoStartOfDay(item.dueAt ?: item.createdAt) < todayStart -> TodoCardStatus.Missed
                        else -> TodoCardStatus.Pending
                    }
                    TodoTaskCard(item = item, index = index, status = status, strikeThrough = item.completed)
                }
            }
        }
    }
}
