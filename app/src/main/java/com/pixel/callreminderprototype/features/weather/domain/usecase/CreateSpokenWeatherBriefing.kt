package com.pixel.callreminderprototype.features.weather.domain.usecase

import com.pixel.callreminderprototype.features.weather.domain.model.SpokenWeatherReportInput
import com.pixel.callreminderprototype.features.weather.domain.repository.WeatherRepository
import com.pixel.callreminderprototype.features.weather.domain.policy.WeatherReportPolicy

/**
 * Builds the established spoken briefing from the feature's domain repository.
 * Network transport and JSON decoding remain behind WeatherRepository.
 */
class CreateSpokenWeatherBriefing(
    private val weatherRepository: WeatherRepository
) {
    suspend operator fun invoke(city: String): String {
        val weather = weatherRepository.getDetailedWeather(city)
        return WeatherReportPolicy.buildSpokenReport(
            SpokenWeatherReportInput(
                city = weather.city,
                currentTemperatureC = weather.temperatureC.toDouble(),
                highTemperatureC = weather.highC.toDouble(),
                lowTemperatureC = weather.lowC.toDouble(),
                rainProbabilityPercent = weather.rainChancePercent,
                sunriseIso = weather.sunrise,
                sunsetIso = weather.sunset
            )
        )
    }
}
