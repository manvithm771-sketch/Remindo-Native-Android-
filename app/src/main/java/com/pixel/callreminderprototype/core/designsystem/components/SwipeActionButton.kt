package com.pixel.callreminderprototype.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalDensity
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private enum class SwipeActionStatus { Idle, Waiting, Done }

/**
 * Native Compose equivalent of the legacy React SwipeRightButton /
 * SwipeDeleteButton. Completion occurs only after the knob is dragged to
 * at least 85% of the track; releasing early resets the control.
 */
@Composable
internal fun SwipeActionButton(
    label: String,
    activeLabel: String,
    doneLabel: String,
    trackColor: Color,
    knobContentColor: Color,
    delayMillis: Long,
    modifier: Modifier = Modifier,
    onBegin: () -> Boolean = { true },
    onComplete: () -> Unit
) {
    val density = LocalDensity.current
    val knobSizePx = with(density) { 48.dp.toPx() }
    val trackPaddingPx = with(density) { 10.dp.toPx() }
    var trackWidthPx by remember { mutableFloatStateOf(0f) }
    val maxDragX = (trackWidthPx - knobSizePx - trackPaddingPx).coerceAtLeast(0f)
    var dragX by remember { mutableFloatStateOf(0f) }
    var status by remember { mutableStateOf(SwipeActionStatus.Idle) }
    val latestOnBegin by rememberUpdatedState(onBegin)
    val latestOnComplete by rememberUpdatedState(onComplete)

    LaunchedEffect(status) {
        if (status == SwipeActionStatus.Waiting) {
            delay(delayMillis.coerceAtLeast(0L))
            status = SwipeActionStatus.Done
            latestOnComplete()
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp)
            .clip(RoundedCornerShape(29.dp))
            .background(trackColor)
            .onSizeChanged { trackWidthPx = it.width.toFloat() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = when (status) {
                SwipeActionStatus.Idle -> label
                SwipeActionStatus.Waiting -> activeLabel
                SwipeActionStatus.Done -> doneLabel
            },
            color = Color.White,
            fontSize = 15.sp
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(5.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .offset { IntOffset((if (status == SwipeActionStatus.Idle) dragX else maxDragX).roundToInt(), 0) }
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .pointerInput(status, maxDragX) {
                        if (status == SwipeActionStatus.Idle) {
                            detectHorizontalDragGestures(
                                onHorizontalDrag = { change, dragAmount ->
                                    change.consume()
                                    if (maxDragX > 0f) {
                                        dragX = (dragX + dragAmount).coerceIn(0f, maxDragX)
                                        if (SwipeActionThreshold.reachedEnd(dragX, maxDragX)) {
                                            if (latestOnBegin()) { WheelTickPlayer.play("up"); status = SwipeActionStatus.Waiting } else dragX = 0f
                                        }
                                    }
                                },
                                onDragEnd = {
                                    if (status == SwipeActionStatus.Idle) {
                                        if (SwipeActionThreshold.reachedReleaseThreshold(dragX, maxDragX)) {
                                            if (latestOnBegin()) { WheelTickPlayer.play("up"); status = SwipeActionStatus.Waiting } else dragX = 0f
                                        } else {
                                            dragX = 0f
                                        }
                                    }
                                },
                                onDragCancel = {
                                    if (status == SwipeActionStatus.Idle) dragX = 0f
                                }
                            )
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (status == SwipeActionStatus.Idle) Icons.Default.ArrowForward else Icons.Default.Check,
                    contentDescription = null,
                    tint = knobContentColor
                )
            }
        }
    }
}
