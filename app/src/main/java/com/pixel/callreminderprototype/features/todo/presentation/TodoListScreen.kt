package com.pixel.callreminderprototype.features.todo.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pixel.callreminderprototype.core.designsystem.components.RemindoEmptyState
import com.pixel.callreminderprototype.core.designsystem.components.RemindoLoadingState
import com.pixel.callreminderprototype.core.presentation.state.RemindoUiState

private val TodoPaper = Color(0xFFFADFB6)
private val TodoInk = Color(0xFF19191D)
private val TodoAccent = Color(0xFFB95B1F)

@Composable
internal fun TodoListScreen(
    viewModel: TodoViewModel,
    onOpenAddTodo: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenProgress: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var quoteIndex by remember { mutableIntStateOf(0) }
    val quotes = remember {
        listOf(
            "Start with one task. Build momentum one step at a time.",
            "Small, consistent actions make meaningful progress.",
            "Choose the next useful action and begin.",
            "Make today count, one task at a time."
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().background(TodoPaper)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, top = 22.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "To Do List",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.headlineMedium,
                color = TodoInk,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = onOpenCalendar) {
                Icon(Icons.Default.CalendarMonth, contentDescription = "Task calendar", tint = Color(0xFF362013))
            }
            IconButton(onClick = onOpenProgress) {
                Icon(Icons.Default.BarChart, contentDescription = "Task progress", tint = Color(0xFF362013))
            }
            FloatingActionButton(
                onClick = onOpenAddTodo,
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                containerColor = TodoAccent,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add task")
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth().background(Color(0xFFEBD2AE)).padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Text(
                text = "“${quotes[quoteIndex % quotes.size]}”",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF3B1A08),
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Text(
                    text = "Remindo",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF5B4938)
                )
            }
            Spacer(Modifier.size(4.dp))
            Text(
                text = "Tap for another thought",
                modifier = Modifier.align(Alignment.End),
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF5B4938)
            )
        }
        Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
            when (val todos = state.todos) {
                RemindoUiState.Loading -> RemindoLoadingState(
                    modifier = Modifier.align(Alignment.Center),
                    message = "Loading tasks"
                )
                is RemindoUiState.Error -> RemindoEmptyState(
                    title = "Unable to load tasks",
                    description = todos.message,
                    modifier = Modifier.align(Alignment.Center)
                )
                is RemindoUiState.Success -> {
                    val active = todos.data.filter { !it.completed && !it.missed }
                    if (active.isEmpty()) {
                        RemindoEmptyState(
                            title = "No tasks yet",
                            description = "Add a task to start organising your day.",
                            modifier = Modifier.align(Alignment.Center)
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            itemsIndexed(active, key = { _, item -> item.id }) { index, item ->
                                TodoTaskCard(
                                    item = item,
                                    index = index,
                                    enableSwipe = true,
                                    onCompleteTodo = viewModel::markCompleted,
                                    onMarkMissed = viewModel::markMissed
                                )
                            }
                        }
                    }
                }
            }
        }
        // The quote is intentionally a low-profile tap target so it does not
        // compete with task actions or alter the list's existing hierarchy.
        androidx.compose.foundation.clickable
    }
}
