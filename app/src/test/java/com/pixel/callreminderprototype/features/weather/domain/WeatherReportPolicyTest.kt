package com.pixel.callreminderprototype.features.weather.domain

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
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
            "Partly cloudy skies. Low 20C.",
            WeatherReportPolicy.buildHourlySummary(listOf(0, 1, 2, 0, 0, 0, 95), 20)
        )
    }
    @Test
    fun spokenReportUsesTheLegacySixtyPercentRainThreshold() {
        val likely = buildReport(high = 28, rain = 60)
        val notLikely = buildReport(high = 28, rain = 59)

        assertTrue(likely.contains("Rain is likely today. Carry an umbrella"))
        assertTrue(notLikely.contains("No significant rain is expected today."))
    }

    @Test
    fun spokenReportPreservesTheConfiguredTemperatureAdviceBandsAndGaps() {
        assertTrue(buildReport(high = 22, rain = 0).contains("Today’s weather is cool"))
        assertTrue(buildReport(high = 24, rain = 0).contains("between 24 and 30 degrees Celsius"))
        assertTrue(buildReport(high = 30, rain = 0).contains("between 24 and 30 degrees Celsius"))
        assertTrue(buildReport(high = 32, rain = 0).contains("between 32 and 35 degrees Celsius"))
        assertTrue(buildReport(high = 35, rain = 0).contains("between 32 and 35 degrees Celsius"))

        assertFalse(buildReport(high = 23, rain = 0).contains("Today’s weather is cool"))
        assertFalse(buildReport(high = 31, rain = 0).contains("Today’s temperature is between"))
        assertFalse(buildReport(high = 36, rain = 0).contains("Today’s temperature is between"))
    }

    @Test
    fun spokenReportKeepsCurrentAndDailyTemperatureValuesAndSunTimes() {
        val report = buildReport(high = 32, rain = 60)
        assertTrue(report.contains("current temperature is 27 degrees Celsius"))
        assertTrue(report.contains("highest temperature today will be around 32 degrees"))
        assertTrue(report.contains("lowest will be 18 degrees"))
        assertTrue(report.contains("sun will rise at 6:15 AM and set at 6:05 PM"))
    }

    private fun buildReport(high: Int, rain: Int): String {
        val current = JSONObject()
            .put("temperature_2m", 27.9)
        val daily = JSONObject()
            .put("temperature_2m_max", JSONArray().put(high))
            .put("temperature_2m_min", JSONArray().put(18))
            .put("precipitation_probability_max", JSONArray().put(rain))
            .put("sunrise", JSONArray().put("2026-12-07T06:15"))
            .put("sunset", JSONArray().put("2026-12-07T18:05"))
        return WeatherReportPolicy.buildSpokenReport(
            "Bengaluru",
            JSONObject().put("current", current).put("daily", daily)
        )
    }

}
