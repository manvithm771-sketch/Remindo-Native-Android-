package com.pixel.callreminderprototype.features.reminders.domain

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class ReminderOccurrencePolicyTest {
    private lateinit var originalTimeZone: TimeZone

    @Before
    fun useUtcForDeterministicCalendarArithmetic() {
        originalTimeZone = TimeZone.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
    }

    @After
    fun restoreDefaultTimeZone() {
        TimeZone.setDefault(originalTimeZone)
    }

    @Test
    fun dailyOccurrenceAdvancesUntilStrictlyAfterNow() {
        val start = localTime(2026, Calendar.DECEMBER, 1, 9, 15)
        val now = localTime(2026, Calendar.DECEMBER, 3, 10, 0)

        val next = ReminderOccurrencePolicy.advanceOccurrence(start, "Daily", now)

        assertEquals(localTime(2026, Calendar.DECEMBER, 4, 9, 15), next)
    }

    @Test
    fun weeklyOccurrenceAdvancesInSevenDayCalendarSteps() {
        val start = localTime(2026, Calendar.NOVEMBER, 1, 8, 30)
        val now = localTime(2026, Calendar.NOVEMBER, 20, 12, 0)

        val next = ReminderOccurrencePolicy.advanceOccurrence(start, "Weekly", now)

        assertEquals(localTime(2026, Calendar.NOVEMBER, 22, 8, 30), next)
    }

    @Test
    fun futureRecurringOccurrenceIsNotChanged() {
        val future = localTime(2026, Calendar.DECEMBER, 7, 7, 0)
        val now = localTime(2026, Calendar.DECEMBER, 6, 23, 0)

        assertEquals(future, ReminderOccurrencePolicy.advanceOccurrence(future, "Daily", now))
    }

    @Test
    fun oneTimeReminderIsNeverAdvanced() {
        val past = localTime(2026, Calendar.DECEMBER, 1, 7, 0)
        val now = localTime(2026, Calendar.DECEMBER, 6, 23, 0)

        assertEquals(past, ReminderOccurrencePolicy.advanceOccurrence(past, "None", now))
    }

    @Test
    fun unsupportedRepeatModeIsNotAdvanced() {
        val past = localTime(2026, Calendar.DECEMBER, 1, 7, 0)
        val now = localTime(2026, Calendar.DECEMBER, 6, 23, 0)

        assertEquals(past, ReminderOccurrencePolicy.advanceOccurrence(past, "Monthly", now))
    }

    private fun localTime(
        year: Int,
        month: Int,
        day: Int,
        hour: Int,
        minute: Int
    ): Long = Calendar.getInstance().apply {
        clear()
        set(year, month, day, hour, minute, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}
