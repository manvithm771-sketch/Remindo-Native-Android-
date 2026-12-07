package com.pixel.callreminderprototype.features.weather.domain.repository

import com.pixel.callreminderprototype.features.weather.domain.model.DetailedWeather
import com.pixel.callreminderprototype.features.weather.domain.model.WeatherSettings
import com.pixel.callreminderprototype.features.weather.domain.model.SpokenWeatherReportInput

/**
 * Domain-facing boundary for weather configuration and forecast retrieval.
 *
 * Implementations own persistence, network dispatching and the existing
 * Android weather-alarm update. Callers do not depend on Context, JSON,
 * SharedPreferences, HTTP clients or AlarmManager.
 */
interface WeatherRepository {
    suspend fun getSettings(): WeatherSettings
    suspend fun reconcileScheduledAlarm()

    /**
     * Persists settings and applies the established daily weather alarm rule:
     * schedule only when enabled and a non-blank city is configured.
     */
    suspend fun saveSettings(settings: WeatherSettings)

    /** Fetches the exact typed values used by the established spoken weather script. */
    suspend fun getSpokenWeatherReportInput(city: String): SpokenWeatherReportInput

    /** Fetches the existing detailed Open-Meteo forecast for the requested city. */
    suspend fun getDetailedWeather(city: String): DetailedWeather
}
