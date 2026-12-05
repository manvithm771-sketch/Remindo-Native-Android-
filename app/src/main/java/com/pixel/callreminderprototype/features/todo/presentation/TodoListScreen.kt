package com.pixel.callreminderprototype.features.todo.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pixel.callreminderprototype.core.presentation.state.RemindoUiState

private val TodoPaper = Color(0xFFFADFB6)
private val TodoQuotePaper = Color(0xFFEBD2AE)
private val TodoInk = Color(0xFF19191D)
private val TodoDarkBrown = Color(0xFF362013)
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
            "Success is the sum of small efforts, repeated day in and day out." to "Robert Collier",
            "Start where you are. Use what you have. Do what you can." to "Arthur Ashe",
            "Action is the foundational key to all success." to "Pablo Picasso",
            "Focus on being productive instead of busy." to "Tim Ferriss"
        )
    }
    val quote = quotes[quoteIndex % quotes.size]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TodoPaper)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "To Do List",
                modifier = Modifier.weight(1f),
                color = TodoInk,
                fontSize = 28.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.8).sp
            )
            TodoHeaderAction(
                onClick = onOpenCalendar,
                contentDescription = "Task calendar"
            ) {
                Icon(
                    Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = TodoDarkBrown,
                    modifier = Modifier.size(23.dp)
                )
            }
            Spacer(Modifier.size(10.dp))
            TodoHeaderAction(
                onClick = onOpenProgress,
                contentDescription = "Task progress"
            ) {
                Icon(
                    Icons.Default.BarChart,
                    contentDescription = null,
                    tint = TodoDarkBrown,
                    modifier = Modifier.size(23.dp)
                )
            }
            Spacer(Modifier.size(10.dp))
            Surface(
                onClick = onOpenAddTodo,
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = TodoAccent,
                contentColor = Color.White,
                shadowElevation = 1.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Add task",
                        modifier = Modifier.size(32.dp),
                        tint = Color.White
                    )
                }
            }
        }

        TodoBrushDivider(topEdge = true)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(TodoQuotePaper)
                .clickable { quoteIndex = (quoteIndex + 1) % quotes.size }
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Text(
                text = "“${quote.first}”",
                color = Color(0xFF3B1A08),
                fontFamily = FontFamily.Serif,
                fontSize = 20.sp,
                lineHeight = 27.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "— ${quote.second}",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                color = Color(0xFF5B4938),
                fontSize = 13.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.Medium,
                textAlign = androidx.compose.ui.text.style.TextAlign.End
            )
        }
        TodoBrushDivider(topEdge = false)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            when (val todos = state.todos) {
                RemindoUiState.Loading -> {
                    Text(
                        text = "Loading tasks",
                        modifier = Modifier.align(Alignment.Center),
                        color = TodoInk,
                        fontSize = 16.sp
                    )
                }
                is RemindoUiState.Error -> {
                    Text(
                        text = "Unable to load tasks",
                        modifier = Modifier.align(Alignment.Center),
                        color = TodoInk,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                is RemindoUiState.Success -> {
                    val active = todos.data.filter { !it.completed && !it.missed }
                    if (active.isEmpty()) {
                        Text(
                            text = "No tasks yet",
                            modifier = Modifier.align(Alignment.Center),
                            color = TodoInk,
                            fontSize = 18.sp,
                            lineHeight = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 18.dp, vertical = 18.dp),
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
    }
}

@Composable
private fun TodoHeaderAction(
    onClick: () -> Unit,
    contentDescription: String,
    content: @Composable () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.size(48.dp),
        shape = CircleShape,
        color = Color(0xFFFEEBCC),
        contentColor = TodoDarkBrown,
        border = androidx.compose.foundation.BorderStroke(1.dp, TodoDarkBrown.copy(alpha = 0.35f)),
        shadowElevation = 1.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}

@Composable
private fun TodoBrushDivider(topEdge: Boolean) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(12.dp)
            .background(if (topEdge) TodoQuotePaper else TodoPaper)
    ) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            if (topEdge) {
                moveTo(0f, h * 0.36f)
                cubicTo(w * 0.10f, h * 0.34f, w * 0.13f, h * 0.05f, w * 0.25f, h * 0.30f)
                cubicTo(w * 0.39f, h * 0.58f, w * 0.48f, h * 0.10f, w * 0.61f, h * 0.28f)
                cubicTo(w * 0.77f, h * 0.50f, w * 0.87f, h * 0.08f, w, h * 0.32f)
                lineTo(w, h * 0.90f)
                cubicTo(w * 0.82f, h * 0.76f, w * 0.71f, h, w * 0.56f, h * 0.78f)
                cubicTo(w * 0.39f, h * 0.56f, w * 0.23f, h, 0f, h * 0.76f)
            } else {
                moveTo(0f, h * 0.20f)
                cubicTo(w * 0.14f, h * 0.38f, w * 0.22f, h * 0.02f, w * 0.36f, h * 0.24f)
                cubicTo(w * 0.51f, h * 0.48f, w * 0.64f, h * 0.05f, w * 0.76f, h * 0.28f)
                cubicTo(w * 0.87f, h * 0.46f, w * 0.94f, h * 0.12f, w, h * 0.22f)
                lineTo(w, h)
                cubicTo(w * 0.82f, h * 0.84f, w * 0.69f, h, w * 0.55f, h * 0.83f)
                cubicTo(w * 0.36f, h * 0.61f, w * 0.19f, h, 0f, h * 0.80f)
            }
            close()
        }
        drawPath(path, color = TodoDarkBrown)
    }
}
