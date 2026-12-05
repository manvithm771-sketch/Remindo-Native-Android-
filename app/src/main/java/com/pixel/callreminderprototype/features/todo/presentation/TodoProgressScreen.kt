package com.pixel.callreminderprototype.features.todo.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pixel.callreminderprototype.core.presentation.state.RemindoUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TodoProgressScreen(
    viewModel: TodoViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableIntStateOf(0) }
    val all = (state.todos as? RemindoUiState.Success)?.data.orEmpty()
    val todayStart = todoStartOfDay(System.currentTimeMillis())
    val completed = all.filter { it.completed }
    val pending = all.filter { !it.completed && (it.dueAt ?: it.createdAt) >= todayStart }
    val missed = all.filter { !it.completed && (it.dueAt ?: it.createdAt) < todayStart }
    val groups = listOf(completed, pending, missed)
    val labels = listOf("Completed", "Pending", "Missed")
    val emptyMessages = listOf("No completed tasks yet", "No pending tasks for today", "No missed tasks")

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFFADFB6))) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 4.dp, end = 16.dp, top = 12.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color(0xFF19191D))
            }
            Text("Progress", style = MaterialTheme.typography.headlineSmall, color = Color(0xFF19191D))
        }
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color(0xFFFEEBCC),
            contentColor = Color(0xFF362013)
        ) {
            labels.forEachIndexed { index, label ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(label, style = MaterialTheme.typography.labelMedium)
                            Text(groups[index].size.toString(), style = MaterialTheme.typography.labelSmall, color = Color(0xFFB95B1F))
                        }
                    }
                )
            }
        }
        val current = groups[selectedTab]
        if (current.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(emptyMessages[selectedTab], color = Color(0xFF5B4938), style = MaterialTheme.typography.titleMedium)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                itemsIndexed(current, key = { _, item -> item.id }) { index, item ->
                    val status = when (selectedTab) {
                        0 -> TodoCardStatus.Completed
                        1 -> TodoCardStatus.Pending
                        else -> TodoCardStatus.Missed
                    }
                    TodoTaskCard(item, index, status = status, strikeThrough = status == TodoCardStatus.Completed)
                }
            }
        }
    }
}
