package com.pixel.callreminderprototype.features.todo.presentation

import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TodoDateUtilsTest {
    @Test
    fun startOfDayClearsTimeComponents() {
        val input = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 6, 18, 47, 32)
            set(Calendar.MILLISECOND, 456)
        }.timeInMillis

        val normalized = Calendar.getInstance().apply { timeInMillis = todoStartOfDay(input) }
        assertEquals(0, normalized.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, normalized.get(Calendar.MINUTE))
        assertEquals(0, normalized.get(Calendar.SECOND))
        assertEquals(0, normalized.get(Calendar.MILLISECOND))
        assertEquals(2026, normalized.get(Calendar.YEAR))
        assertEquals(Calendar.DECEMBER, normalized.get(Calendar.MONTH))
        assertEquals(6, normalized.get(Calendar.DAY_OF_MONTH))
    }

    @Test
    fun dateKeyAndDisplayDateUseExpectedCalendarDay() {
        val input = Calendar.getInstance().apply {
            clear()
            set(2026, Calendar.DECEMBER, 6, 12, 0, 0)
        }.timeInMillis

        assertEquals("2026-12-06", todoDateKey(input))
        assertEquals("Sun, 6 Dec 2026", todoDisplayDate(input))
    }

    @Test
    fun utcDatePickerSelectionBecomesLocalNoonOnSameCalendarDate() {
        val utcMillis = todoDatePickerUtcMillis(2026, Calendar.DECEMBER, 6)
        val localNoon = Calendar.getInstance().apply { timeInMillis = todoLocalNoonFromUtcDate(utcMillis) }

        assertEquals(2026, localNoon.get(Calendar.YEAR))
        assertEquals(Calendar.DECEMBER, localNoon.get(Calendar.MONTH))
        assertEquals(6, localNoon.get(Calendar.DAY_OF_MONTH))
        assertEquals(12, localNoon.get(Calendar.HOUR_OF_DAY))
        assertTrue(localNoon.get(Calendar.MINUTE) == 0)
    }
}
