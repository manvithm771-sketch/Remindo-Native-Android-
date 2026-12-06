package com.pixel.callreminderprototype.core.session

import com.pixel.callreminderprototype.features.profile.domain.repository.ProfileRepository
import com.pixel.callreminderprototype.features.weather.domain.repository.WeatherRepository

/**
 * Coordinates cross-feature state that was previously owned by the React App
 * root. Feature repositories remain the owners of their own persistence.
 */
class AppSessionCoordinator(
    private val profileRepository: ProfileRepository,
    private val weatherRepository: WeatherRepository
) {
    /**
     * The legacy account-creation flow copied the saved account city into
     * Weather settings while preserving its language and enabled preference.
     * Keep that behavior in the native application coordinator.
     */
    suspend fun synchronizeWeatherCityFromProfile() {
        val profile = profileRepository.getProfile() ?: return
        val city = profile.city.trim()
        if (city.isBlank()) return

        val current = weatherRepository.getSettings()
        if (current.city == city) return

        weatherRepository.saveSettings(current.copy(city = city))
    }
}
