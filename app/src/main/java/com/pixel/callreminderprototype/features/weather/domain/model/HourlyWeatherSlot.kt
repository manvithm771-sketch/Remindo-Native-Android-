package com.pixel.callreminderprototype.features.weather.domain.model

/**
 * One item on the weather timeline. This model contains presentation-ready
 * values only; it has no Android or network dependencies.
 */
data class HourlyWeatherSlot(
    val timeLabel: String,
    val kind: String, // "weather", "sunrise", "sunset"
    val weatherCode: Int,
    val temperatureC: Int?,
    val isNight: Boolean
)
