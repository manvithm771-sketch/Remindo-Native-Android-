package com.pixel.callreminderprototype.features.weather.domain.model

/**
 * Weather data consumed by the native weather feature.
 * Values retain the existing Open-Meteo-derived meanings and units.
 */
data class DetailedWeather(
    val city: String,
    val country: String,
    val temperatureC: Int,
    val feelsLikeC: Int,
    val condition: String,
    val highC: Int,
    val lowC: Int,
    val humidityPercent: Int,
    val windKmh: Int,
    val rainChancePercent: Int,
    val sunrise: String,
    val sunset: String,
    val hourlySummary: String,
    val hourlySlots: List<HourlyWeatherSlot>
)
