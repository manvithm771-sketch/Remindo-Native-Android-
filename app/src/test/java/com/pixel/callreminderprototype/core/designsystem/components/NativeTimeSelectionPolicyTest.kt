package com.pixel.callreminderprototype.core.designsystem.components

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class NativeTimeSelectionPolicyTest {
    private fun at(year: Int, monthZeroBased: Int, day: Int, hour: Int, minute: Int, second: Int = 0): Long =
        Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, second)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    @Test
    fun disablesPastAndCurrentMinuteOnSelectedToday() {
        val now = at(2026, 11, 6, 10, 30, 30)
        val today = at(2026, 11, 6, 0, 0)
        assertFalse(NativeTimeSelectionPolicy.isSelectable(10, 29, today, false, now))
        assertFalse(NativeTimeSelectionPolicy.isSelectable(10, 30, today, false, now))
        assertTrue(NativeTimeSelectionPolicy.isSelectable(10, 31, today, false, now))
    }

    @Test
    fun allowsEveryTimeOnAFutureSelectedDate() {
        val now = at(2026, 11, 6, 10, 30, 30)
        val tomorrow = at(2026, 11, 7, 0, 0)
        assertTrue(NativeTimeSelectionPolicy.isSelectable(1, 0, tomorrow, false, now))
    }

    @Test
    fun disablesAllTimesOnAPastSelectedDateWhenPastTimesAreNotAllowed() {
        val now = at(2026, 11, 6, 10, 30, 30)
        val yesterday = at(2026, 11, 5, 0, 0)
        assertFalse(NativeTimeSelectionPolicy.isSelectable(23, 59, yesterday, false, now))
    }

    @Test
    fun allowPastTimePreservesLegacyAutomationBehavior() {
        val now = at(2026, 11, 6, 10, 30, 30)
        assertTrue(NativeTimeSelectionPolicy.isSelectable(8, 0, null, true, now))
    }
}
