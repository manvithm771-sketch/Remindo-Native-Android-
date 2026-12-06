package com.pixel.callreminderprototype.features.todo.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.pixel.callreminderprototype.features.todo.domain.model.TodoItem
import kotlin.math.roundToInt

internal enum class TodoCardStatus(val label: String, val tint: Color) {
    Completed("Completed", Color(0xFF22C55E)),
    Pending("Pending", Color(0xFFF97316)),
    Missed("Missed", Color(0xFFEF4444))
}

private enum class FutureSwipeDirection { Left, Right }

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
    var isSwiping by remember(item.id) { mutableStateOf(false) }
    var futureSwipeDirection by remember(item.id) { mutableStateOf<FutureSwipeDirection?>(null) }
    val baseColor = when (status) {
        TodoCardStatus.Completed -> Color(0xFF22C55E)
        TodoCardStatus.Pending -> Color(0xFFF97316)
        TodoCardStatus.Missed -> Color(0xFFEF4444)
        null -> Color(0xFFFEEBCC)
    }
    val density = LocalDensity.current
    val futureRevealOffset = when (futureSwipeDirection) {
        FutureSwipeDirection.Right -> 148.dp
        FutureSwipeDirection.Left -> -148.dp
        null -> 0.dp
    }
    val cardOffsetPx = if (isFuture && !isSwiping) with(density) { futureRevealOffset.toPx() } else dragOffset
    val revealThresholdPx = with(density) { 4.dp.toPx() }
    val showLeftReveal = enableSwipe && if (isFuture) futureSwipeDirection == FutureSwipeDirection.Right else isSwiping && dragOffset > revealThresholdPx
    val showRightReveal = enableSwipe && if (isFuture) futureSwipeDirection == FutureSwipeDirection.Left else isSwiping && dragOffset < -revealThresholdPx
    val revealColor = when {
        isFuture && futureSwipeDirection != null -> Color(0xFF4A2B16)
        showLeftReveal -> Color(0xFF053B29)
        showRightReveal -> Color(0xFF5C0B0B)
        else -> Color.Transparent
    }
    val futureMessage = run {
        val days = TodoSwipePolicy.daysUntilTask(taskDay, todayStart)
        "$days ${if (days == 1) "day" else "days"} after you complete this task"
    }
    val cardShape = RoundedCornerShape(20.dp)

    Box(modifier = modifier.fillMaxWidth().clip(cardShape)) {
        Row(
            modifier = Modifier.matchParentSize().background(revealColor).padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (isFuture) futureMessage else "Completed",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                maxLines = 2,
                softWrap = true,
                color = Color.White.copy(alpha = if (showLeftReveal) 1f else 0f)
            )
            Text(
                text = if (isFuture) futureMessage else "Missed",
                color = Color.White.copy(alpha = if (showRightReveal) 1f else 0f),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(cardOffsetPx.roundToInt(), 0) }
                .then(
                    if (enableSwipe) {
                        Modifier.pointerInput(item.id, isFuture, futureSwipeDirection) {
                            detectHorizontalDragGestures(
                                onDragStart = {
                                    isSwiping = true
                                    dragOffset = 0f
                                },
                                onHorizontalDrag = { change, amount ->
                                    change.consume()
                                    dragOffset = (dragOffset + amount).coerceIn(-size.width.toFloat(), size.width.toFloat())
                                },
                                onDragEnd = {
                                    if (isFuture) {
                                        if (TodoSwipePolicy.shouldRevealFutureTask(dragOffset, 55.dp.toPx())) {
                                            futureSwipeDirection = if (dragOffset > 0f) FutureSwipeDirection.Right else FutureSwipeDirection.Left
                                        } else if (futureSwipeDirection != null) {
                                            futureSwipeDirection = null
                                        }
                                    } else {
                                        val commitThreshold = TodoSwipePolicy.completionThresholdPx(
                                            widthPx = size.width.toFloat(),
                                            minimumPx = 64.dp.toPx(),
                                            maximumPx = 120.dp.toPx()
                                        )
                                        if (dragOffset >= commitThreshold) onCompleteTodo?.invoke(item.id)
                                        else if (dragOffset <= -commitThreshold) onMarkMissed?.invoke(item.id)
                                    }
                                    dragOffset = 0f
                                    isSwiping = false
                                },
                                onDragCancel = {
                                    dragOffset = 0f
                                    isSwiping = false
                                }
                            )
                        }
                    } else Modifier
                ),
            shape = cardShape,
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
}
