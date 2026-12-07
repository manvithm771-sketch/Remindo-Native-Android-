package com.pixel.callreminderprototype.features.reminders.domain.policy

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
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
        assertEquals(localTime(2026, Calendar.DECEMBER, 4, 9, 15),
            ReminderOccurrencePolicy.advanceOccurrence(start, "Daily", now))
    }

    @Test
    fun weeklyOccurrenceAdvancesInSevenDayCalendarSteps() {
        val start = localTime(2026, Calendar.NOVEMBER, 1, 8, 30)
        val now = localTime(2026, Calendar.NOVEMBER, 20, 12, 0)
        assertEquals(localTime(2026, Calendar.NOVEMBER, 22, 8, 30),
            ReminderOccurrencePolicy.advanceOccurrence(start, "Weekly", now))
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

    @Test
    fun uncompletedDailyReminderSchedulesNextFutureOccurrence() {
        val start = localTime(2026, Calendar.DECEMBER, 1, 9, 15)
        val now = localTime(2026, Calendar.DECEMBER, 3, 10, 0)
        assertEquals(localTime(2026, Calendar.DECEMBER, 4, 9, 15),
            ReminderOccurrencePolicy.nextOccurrence(start, "Daily", null, now))
    }

    @Test
    fun completedDailyOccurrenceAdvancesFromCompletionWatermark() {
        val start = localTime(2026, Calendar.DECEMBER, 1, 9, 15)
        val completed = localTime(2026, Calendar.DECEMBER, 3, 9, 15)
        val now = localTime(2026, Calendar.DECEMBER, 3, 10, 0)
        assertEquals(localTime(2026, Calendar.DECEMBER, 4, 9, 15),
            ReminderOccurrencePolicy.nextOccurrence(start, "Daily", completed, now))
    }

    @Test
    fun completedOccurrenceIsNotRearmedAfterClockMovesBackward() {
        val start = localTime(2026, Calendar.DECEMBER, 1, 9, 15)
        val completed = localTime(2026, Calendar.DECEMBER, 3, 9, 15)
        val clockNow = localTime(2026, Calendar.DECEMBER, 2, 8, 0)
        assertEquals(localTime(2026, Calendar.DECEMBER, 4, 9, 15),
            ReminderOccurrencePolicy.nextOccurrence(start, "Daily", completed, clockNow))
    }

    @Test
    fun completedWeeklyOccurrenceAdvancesBySevenCalendarDays() {
        val start = localTime(2026, Calendar.NOVEMBER, 1, 8, 30)
        val completed = localTime(2026, Calendar.NOVEMBER, 15, 8, 30)
        val now = localTime(2026, Calendar.NOVEMBER, 16, 12, 0)
        assertEquals(localTime(2026, Calendar.NOVEMBER, 22, 8, 30),
            ReminderOccurrencePolicy.nextOccurrence(start, "Weekly", completed, now))
    }

    @Test
    fun completedOneTimeReminderHasNoNextAlarm() {
        val start = localTime(2026, Calendar.DECEMBER, 1, 7, 0)
        assertNull(ReminderOccurrencePolicy.nextOccurrence(start, "None", start, start + 60_000L))
    }

    @Test
    fun futureOneTimeReminderKeepsItsOriginalAlarm() {
        val future = localTime(2026, Calendar.DECEMBER, 7, 7, 0)
        assertEquals(future, ReminderOccurrencePolicy.nextOccurrence(
            future, "None", null, localTime(2026, Calendar.DECEMBER, 6, 23, 0)))
    }

    @Test
    fun overdueOneTimeReminderIsNotRearmed() {
        val past = localTime(2026, Calendar.DECEMBER, 1, 7, 0)
        assertNull(ReminderOccurrencePolicy.nextOccurrence(
            past, "None", null, localTime(2026, Calendar.DECEMBER, 6, 23, 0)))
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
