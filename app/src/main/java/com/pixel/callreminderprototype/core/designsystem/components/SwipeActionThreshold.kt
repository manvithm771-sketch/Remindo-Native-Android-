package com.pixel.callreminderprototype.core.designsystem.components

/** Pure completion thresholds shared by the swipe control and JVM tests. */
internal object SwipeActionThreshold {
    fun reachedEnd(dragX: Float, maxDragX: Float, edgeTolerance: Float = 4f): Boolean =
        maxDragX > 0f && dragX >= maxDragX - edgeTolerance

    fun reachedReleaseThreshold(
        dragX: Float,
        maxDragX: Float,
        threshold: Float = 0.85f
    ): Boolean = maxDragX > 0f && dragX >= maxDragX * threshold
}
