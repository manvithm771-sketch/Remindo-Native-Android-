package com.pixel.callreminderprototype.features.weather.domain.usecase

import com.pixel.callreminderprototype.features.weather.domain.model.DetailedWeather
import com.pixel.callreminderprototype.features.weather.domain.model.WeatherSettings
import com.pixel.callreminderprototype.features.weather.domain.repository.WeatherRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CreateSpokenWeatherBriefingTest {
    @Test
    fun loadsDetailedWeatherAndBuildsTheExistingSpokenBriefing() = runBlocking {
        val repository = FakeWeatherRepository()
        val useCase = CreateSpokenWeatherBriefing(repository)

        val report = useCase("Mysuru")

        assertEquals("Mysuru", repository.requestedCity)
        assertTrue(report.contains("Today in Mysuru"))
        assertTrue(report.contains("current temperature is 27 degrees Celsius"))
        assertTrue(report.contains("Rain is likely today. Carry an umbrella"))
        assertTrue(report.contains("sun will rise at 6:10 AM"))
    }

    private class FakeWeatherRepository : WeatherRepository {
        var requestedCity: String? = null

        override suspend fun getSettings(): WeatherSettings = WeatherSettings()

        override suspend fun saveSettings(settings: WeatherSettings) = Unit

        override suspend fun getDetailedWeather(city: String): DetailedWeather {
            requestedCity = city
            return DetailedWeather(
                city = city,
                country = "India",
                temperatureC = 27,
                feelsLikeC = 28,
                condition = "partly cloudy",
                highC = 32,
                lowC = 18,
                humidityPercent = 55,
                windKmh = 8,
                rainChancePercent = 60,
                sunrise = "2026-12-07T06:10",
                sunset = "2026-12-07T18:05",
                hourlySummary = "Partly cloudy skies. Low 18C.",
                hourlySlots = emptyList()
            )
        }
    }
}
