package com.pixel.callreminderprototype.application.weather

import android.content.Context
import com.pixel.callreminderprototype.application.di.RemindoAppContainer
import com.pixel.callreminderprototype.features.weather.domain.model.WeatherSettings
import kotlinx.coroutines.runBlocking

/**
 * Application orchestration for weather alarm events.
 * Weather persistence, network access and alarm scheduling stay behind WeatherRepository.
 */
object WeatherAlarmEventService {
    // Stable legacy preference identifiers retained for compatibility checks.
    const val PREFS = "call_reminder_weather"
    const val KEY_CITY = "weather_city"
    const val KEY_LANGUAGE = "weather_language"
    const val KEY_ENABLED = "weather_enabled"

    private fun repository(context: Context) =
        RemindoAppContainer(context.applicationContext).weatherRepository

    fun readSettings(context: Context): WeatherSettings =
        runBlocking { repository(context).getSettings() }

    fun restoreAlarm(context: Context) {
        runBlocking { repository(context).reconcileScheduledAlarm() }
    }

}
