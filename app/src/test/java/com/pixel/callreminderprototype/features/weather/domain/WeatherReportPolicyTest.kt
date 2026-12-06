package com.pixel.callreminderprototype.features.weather.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class WeatherReportPolicyTest {
    @Test
    fun formatsTwelveHourTimesIncludingMidnightAndNoon() {
        assertEquals("12:00 AM", WeatherReportPolicy.format12Hour("2026-12-06T00:00"))
        assertEquals("12:05 PM", WeatherReportPolicy.format12Hour("2026-12-06T12:05"))
        assertEquals("4:30 PM", WeatherReportPolicy.format12Hour("2026-12-06T16:30"))
    }

    @Test
    fun conditionCodesMapToExpectedDescriptions() {
        assertEquals("clear skies", WeatherReportPolicy.conditionText(0))
        assertEquals("partly cloudy", WeatherReportPolicy.conditionText(2))
        assertEquals("foggy", WeatherReportPolicy.conditionText(45))
        assertEquals("drizzle or rain", WeatherReportPolicy.conditionText(61))
        assertEquals("rain showers", WeatherReportPolicy.conditionText(80))
        assertEquals("thunderstorms", WeatherReportPolicy.conditionText(95))
        assertEquals("variable conditions", WeatherReportPolicy.conditionText(999))
    }

    @Test
    fun hourlySummaryPrioritizesSevereConditionsInUpcomingSixSlots() {
        assertEquals(
            "Thunderstorms likely early. Low 18C.",
            WeatherReportPolicy.buildHourlySummary(listOf(2, 61, 95, 0, 0, 0, 95), 18)
        )
        assertEquals(
            "Clear skies expected. Low 20C.",
            WeatherReportPolicy.buildHourlySummary(listOf(0, 1, 2, 0, 0, 0, 95), 20)
        )
    }
}
