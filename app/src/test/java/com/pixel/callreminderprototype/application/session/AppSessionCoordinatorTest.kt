package com.pixel.callreminderprototype.application.session

import com.pixel.callreminderprototype.features.profile.domain.model.UserProfile
import com.pixel.callreminderprototype.features.profile.domain.repository.ProfileRepository
import com.pixel.callreminderprototype.features.weather.domain.model.DetailedWeather
import com.pixel.callreminderprototype.features.weather.domain.model.SpokenWeatherReportInput
import com.pixel.callreminderprototype.features.weather.domain.model.WeatherSettings
import com.pixel.callreminderprototype.features.weather.domain.repository.WeatherRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class AppSessionCoordinatorTest {

    @Test
    fun profileCityIsCopiedToWeatherSettingsWithoutChangingLanguageOrEnabledState() = runBlocking {
        val weather = FakeWeatherRepository(
            WeatherSettings(city = "Old City", language = "hi", enabled = true)
        )
        val coordinator = AppSessionCoordinator(
            profileRepository = FakeProfileRepository(
                UserProfile("Manvith", "9876543210", "m@example.com", "Mysuru", 123L)
            ),
            weatherRepository = weather
        )

        coordinator.synchronizeWeatherCityFromProfile()

        assertEquals(WeatherSettings(city = "Mysuru", language = "hi", enabled = true), weather.settings)
    }

    @Test
    fun blankLegacyProfileCityDoesNotOverwriteWeatherSettings() = runBlocking {
        val original = WeatherSettings(city = "Bengaluru", language = "en", enabled = false)
        val weather = FakeWeatherRepository(original)
        val coordinator = AppSessionCoordinator(
            profileRepository = FakeProfileRepository(
                UserProfile("Manvith", "9876543210", "m@example.com", "  ", 123L)
            ),
            weatherRepository = weather
        )

        coordinator.synchronizeWeatherCityFromProfile()

        assertEquals(original, weather.settings)
    }

    private class FakeProfileRepository(
        private val profile: UserProfile?
    ) : ProfileRepository {
        override suspend fun getProfile(): UserProfile? = profile
        override suspend fun saveProfile(profile: UserProfile) = Unit
    }

    private class FakeWeatherRepository(
        var settings: WeatherSettings
    ) : WeatherRepository {
        override suspend fun getSettings(): WeatherSettings = settings
        override suspend fun reconcileScheduledAlarm() = Unit
        override suspend fun saveSettings(settings: WeatherSettings) {
            this.settings = settings
        }
        override suspend fun getSpokenWeatherReportInput(city: String): SpokenWeatherReportInput {
            error("Spoken report retrieval is not used by this coordinator")
        }
        override suspend fun getDetailedWeather(city: String): DetailedWeather {
            error("Forecast retrieval is not used by this coordinator")
        }
    }
}
