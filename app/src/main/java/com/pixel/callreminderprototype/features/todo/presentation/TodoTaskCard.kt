package com.pixel.callreminderprototype.features.todo.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.pixel.callreminderprototype.features.todo.domain.model.TodoItem
import kotlin.math.abs
import kotlin.math.roundToInt

internal enum class TodoCardStatus(val label: String, val tint: Color) {
    Completed("Completed", Color(0xFF22C55E)),
    Pending("Pending", Color(0xFFF97316)),
    Missed("Missed", Color(0xFFEF4444))
}

@Composable
internal fun TodoTaskCard(
    item: TodoItem,
    index: Int,
    modifier: Modifier = Modifier,
    status: TodoCardStatus? = null,
    strikeThrough: Boolean = false,
    enableSwipe: Boolean = false,
    onCompleteTodo: ((String) -> Unit)? = null,
    onMarkMissed: ((String) -> Unit)? = null
) {
    val todayStart = remember(item.dueAt, item.createdAt) {
        todoStartOfDay(System.currentTimeMillis())
    }
    val taskDay = todoStartOfDay(item.dueAt ?: item.createdAt)
    val isFuture = taskDay > todayStart
    var dragOffset by remember(item.id) { mutableFloatStateOf(0f) }
    val baseColor = when (status) {
        TodoCardStatus.Completed -> Color(0xFF22C55E)
        TodoCardStatus.Pending -> Color(0xFFF97316)
        TodoCardStatus.Missed -> Color(0xFFEF4444)
        null -> Color(0xFFFEEBCC)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .offset { IntOffset(dragOffset.roundToInt(), 0) }
            .then(
                if (enableSwipe && !isFuture) {
                    Modifier.pointerInput(item.id, isFuture) {
                        detectHorizontalDragGestures(
                            onHorizontalDrag = { change, amount ->
                                change.consume()
                                dragOffset = (dragOffset + amount).coerceIn(-size.width.toFloat(), size.width.toFloat())
                            },
                            onDragEnd = {
                                if (abs(dragOffset) >= 84.dp.toPx()) {
                                    if (dragOffset > 0) onCompleteTodo?.invoke(item.id)
                                    else onMarkMissed?.invoke(item.id)
                                }
                                dragOffset = 0f
                            },
                            onDragCancel = { dragOffset = 0f }
                        )
                    }
                } else Modifier
            ),
        shape = RoundedCornerShape(20.dp),
        color = baseColor,
        border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFF471700))
    ) {
        Row(
            modifier = Modifier
                .background(Color.Transparent)
                .padding(horizontal = 18.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF1E1916),
                    textDecoration = if (strikeThrough) androidx.compose.ui.text.style.TextDecoration.LineThrough else androidx.compose.ui.text.style.TextDecoration.None
                )
                if (item.dueAt != null) {
                    Text(
                        text = todoDisplayDate(item.dueAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF1E1916).copy(alpha = 0.78f)
                    )
                }
            }
            if (status != null) {
                Text(
                    text = status.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF1E1916)
                )
            } else if (enableSwipe && isFuture) {
                Text(
                    text = todoDisplayDate(item.dueAt ?: item.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF1E1916)
                )
            }
        }
    }
}
