package com.pixel.callreminderprototype.features.todo.presentation

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** Pure gesture thresholds matching the legacy TodoTaskCard interaction. */
internal object TodoSwipePolicy {
    fun completionThresholdPx(widthPx: Float, minimumPx: Float, maximumPx: Float): Float =
        max(minimumPx, min(maximumPx, widthPx * 0.28f))

    fun shouldRevealFutureTask(deltaPx: Float, thresholdPx: Float): Boolean =
        abs(deltaPx) >= thresholdPx

    fun daysUntilTask(taskDayStart: Long, todayStart: Long): Int =
        max(0, ((taskDayStart - todayStart).toDouble() / 86_400_000.0).roundToInt())
}
