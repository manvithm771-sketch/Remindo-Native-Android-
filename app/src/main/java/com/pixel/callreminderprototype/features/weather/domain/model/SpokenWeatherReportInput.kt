package com.pixel.callreminderprototype.features.weather.domain.model

/** Typed values required to build the established spoken weather briefing. */
data class SpokenWeatherReportInput(
    val city: String,
    val currentTemperatureC: Double,
    val highTemperatureC: Double,
    val lowTemperatureC: Double,
    val rainProbabilityPercent: Int,
    val sunriseIso: String,
    val sunsetIso: String
)
