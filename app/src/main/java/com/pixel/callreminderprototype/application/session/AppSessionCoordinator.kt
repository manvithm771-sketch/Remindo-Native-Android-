package com.pixel.callreminderprototype.application.session

import com.pixel.callreminderprototype.features.profile.domain.repository.ProfileRepository
import com.pixel.callreminderprototype.features.weather.domain.repository.WeatherRepository

/**
 * Coordinates cross-feature application state.
 *
 * This belongs to the application layer rather than core: it deliberately
 * composes profile and weather contracts while each feature retains ownership
 * of its own persistence and domain rules.
 */
class AppSessionCoordinator(
    private val profileRepository: ProfileRepository,
    private val weatherRepository: WeatherRepository
) {
    /**
     * Preserve the account-creation behavior that synchronizes the saved
     * profile city into Weather settings without changing other preferences.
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
