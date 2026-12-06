package com.pixel.callreminderprototype.features.automation.presentation

import org.junit.Assert.assertEquals
import org.junit.Test

class AutomationTimeWheelTest {
    @Test
    fun convertsMidnightToTwelveAmAndBack() {
        val parts = AutomationTimeWheel.toParts(0, 0)
        assertEquals(TimeWheelParts(hourIndex = 11, minuteIndex = 0, periodIndex = 0), parts)
        assertEquals(0 to 0, AutomationTimeWheel.fromParts(parts.hourIndex, parts.minuteIndex, parts.periodIndex))
    }

    @Test
    fun convertsNoonToTwelvePmAndBack() {
        val parts = AutomationTimeWheel.toParts(12, 0)
        assertEquals(TimeWheelParts(hourIndex = 11, minuteIndex = 0, periodIndex = 1), parts)
        assertEquals(12 to 0, AutomationTimeWheel.fromParts(parts.hourIndex, parts.minuteIndex, parts.periodIndex))
    }

    @Test
    fun convertsAfternoonAndLateNightTimes() {
        assertEquals(13 to 5, AutomationTimeWheel.fromParts(0, 5, 1))
        assertEquals(23 to 59, AutomationTimeWheel.fromParts(10, 59, 1))
    }

    @Test
    fun clampsMinutesToValidRange() {
        assertEquals(0, AutomationTimeWheel.toParts(8, -1).minuteIndex)
        assertEquals(59, AutomationTimeWheel.toParts(8, 60).minuteIndex)
        assertEquals(59, AutomationTimeWheel.fromParts(7, 99, 0).second)
    }
}
