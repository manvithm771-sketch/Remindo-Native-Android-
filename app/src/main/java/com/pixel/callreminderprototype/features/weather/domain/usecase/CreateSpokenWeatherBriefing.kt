package com.pixel.callreminderprototype.features.weather.domain.usecase

import com.pixel.callreminderprototype.features.weather.domain.repository.WeatherRepository
import com.pixel.callreminderprototype.features.weather.domain.policy.WeatherReportPolicy

/**
 * Builds the established spoken briefing from typed weather repository data.
 * The repository preserves the exact values and ISO timestamps used by the
 * existing spoken-weather flow; the policy remains pure Kotlin.
 */
class CreateSpokenWeatherBriefing(
    private val weatherRepository: WeatherRepository
) {
    suspend operator fun invoke(city: String): String {
        val input = weatherRepository.getSpokenWeatherReportInput(city)
        return WeatherReportPolicy.buildSpokenReport(input)
    }
}
