package com.pixel.callreminderprototype.features.weather.domain.usecase

import com.pixel.callreminderprototype.features.weather.domain.model.DetailedWeather
import com.pixel.callreminderprototype.features.weather.domain.model.SpokenWeatherReportInput
import com.pixel.callreminderprototype.features.weather.domain.model.WeatherSettings
import com.pixel.callreminderprototype.features.weather.domain.repository.WeatherRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CreateSpokenWeatherBriefingTest {
    @Test
    fun usesExactSpokenWeatherInputsAndPreservesTheExistingScript() = runBlocking {
        val repository = FakeWeatherRepository()
        val useCase = CreateSpokenWeatherBriefing(repository)

        val report = useCase("Mysuru")

        assertEquals("Mysuru", repository.requestedCity)
        assertTrue(report.contains("Today in Mysuru"))
        // The existing policy truncates the raw Open-Meteo doubles to Int.
        assertTrue(report.contains("current temperature is 27 degrees Celsius"))
        assertTrue(report.contains("highest temperature today will be around 32 degrees"))
        assertTrue(report.contains("lowest will be 18 degrees"))
        assertTrue(report.contains("Rain is likely today. Carry an umbrella"))
        assertTrue(report.contains("sun will rise at 6:10 AM"))
        assertTrue(report.contains("set at 6:05 PM"))
    }

    private class FakeWeatherRepository : WeatherRepository {
        var requestedCity: String? = null

        override suspend fun getSettings(): WeatherSettings = WeatherSettings()

        override suspend fun reconcileScheduledAlarm() = Unit

        override suspend fun saveSettings(settings: WeatherSettings) = Unit

        override suspend fun getSpokenWeatherReportInput(city: String): SpokenWeatherReportInput {
            requestedCity = city
            return SpokenWeatherReportInput(
                city = city,
                currentTemperatureC = 27.9,
                highTemperatureC = 32.9,
                lowTemperatureC = 18.8,
                rainProbabilityPercent = 60,
                sunriseIso = "2026-12-07T06:10",
                sunsetIso = "2026-12-07T18:05"
            )
        }

        override suspend fun getDetailedWeather(city: String): DetailedWeather =
            error("The spoken briefing must use the exact spoken-report input contract.")
    }
}
