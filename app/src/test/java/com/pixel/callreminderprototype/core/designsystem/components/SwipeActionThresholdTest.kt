package com.pixel.callreminderprototype.core.designsystem.components

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SwipeActionThresholdTest {
    @Test
    fun reachingTheEndCompletesTheGesture() {
        assertTrue(SwipeActionThreshold.reachedEnd(dragX = 96f, maxDragX = 100f))
    }

    @Test
    fun releaseAtEightyFivePercentCompletesTheGesture() {
        assertTrue(SwipeActionThreshold.reachedReleaseThreshold(dragX = 85f, maxDragX = 100f))
    }

    @Test
    fun releaseBelowEightyFivePercentDoesNotComplete() {
        assertFalse(SwipeActionThreshold.reachedReleaseThreshold(dragX = 84f, maxDragX = 100f))
    }

    @Test
    fun zeroWidthTrackCannotComplete() {
        assertFalse(SwipeActionThreshold.reachedEnd(dragX = 0f, maxDragX = 0f))
        assertFalse(SwipeActionThreshold.reachedReleaseThreshold(dragX = 0f, maxDragX = 0f))
    }
}
