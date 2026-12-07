package com.pixel.callreminderprototype.features.weather.domain.model

/**
 * User-owned weather configuration.
 *
 * Defaults match the existing SharedPreferences contract: no city selected,
 * English speech language and scheduled weather calls disabled.
 */
data class WeatherSettings(
    val city: String = "",
    val language: String = "en",
    val enabled: Boolean = false
)
