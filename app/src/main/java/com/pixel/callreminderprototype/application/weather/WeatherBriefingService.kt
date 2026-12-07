package com.pixel.callreminderprototype.application.weather

import android.content.Context
import com.pixel.callreminderprototype.features.weather.data.repository.WeatherRepositoryImpl
import com.pixel.callreminderprototype.features.weather.domain.usecase.CreateSpokenWeatherBriefing
import com.pixel.callreminderprototype.platform.alarm.AndroidWeatherAlarmController

/**
 * Application-level entry point for weather briefings requested by Android
 * platform events. Concrete feature and platform implementations are assembled
 * here so Telecom adapters never reach into weather data internals.
 */
class WeatherBriefingService private constructor(
    private val createSpokenWeatherBriefing: CreateSpokenWeatherBriefing
) {
    suspend fun createSpokenReport(city: String): String =
        createSpokenWeatherBriefing(city)

    companion object {
        fun create(context: Context): WeatherBriefingService {
            val appContext = context.applicationContext
            val repository = WeatherRepositoryImpl(
                appContext,
                AndroidWeatherAlarmController(appContext)
            )
            return WeatherBriefingService(CreateSpokenWeatherBriefing(repository))
        }
    }
}
