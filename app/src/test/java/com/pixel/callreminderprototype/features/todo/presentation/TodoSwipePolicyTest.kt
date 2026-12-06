package com.pixel.callreminderprototype.features.todo.presentation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TodoSwipePolicyTest {
    @Test
    fun completionThresholdUsesTwentyEightPercentForNormalWidth() {
        assertEquals(84f, TodoSwipePolicy.completionThresholdPx(300f, 64f, 120f), 0.001f)
    }

    @Test
    fun completionThresholdHasSixtyFourPixelMinimum() {
        assertEquals(64f, TodoSwipePolicy.completionThresholdPx(100f, 64f, 120f), 0.001f)
    }

    @Test
    fun completionThresholdHasOneHundredTwentyPixelMaximum() {
        assertEquals(120f, TodoSwipePolicy.completionThresholdPx(600f, 64f, 120f), 0.001f)
    }

    @Test
    fun futureTaskRevealRequiresFiftyFivePixelsInEitherDirection() {
        assertFalse(TodoSwipePolicy.shouldRevealFutureTask(54f, 55f))
        assertTrue(TodoSwipePolicy.shouldRevealFutureTask(55f, 55f))
        assertTrue(TodoSwipePolicy.shouldRevealFutureTask(-55f, 55f))
    }

    @Test
    fun futureTaskDaysAreRoundedAndNeverNegative() {
        assertEquals(2, TodoSwipePolicy.daysUntilTask(172_800_000L, 0L))
        assertEquals(0, TodoSwipePolicy.daysUntilTask(0L, 172_800_000L))
    }
}
