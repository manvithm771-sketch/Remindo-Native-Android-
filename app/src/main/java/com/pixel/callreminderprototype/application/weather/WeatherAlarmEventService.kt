package com.pixel.callreminderprototype.application.weather

import android.content.Context
import com.pixel.callreminderprototype.features.weather.data.local.WeatherSettingsStore
import com.pixel.callreminderprototype.features.weather.data.remote.OpenMeteoWeatherDataSource
import com.pixel.callreminderprototype.features.weather.domain.model.DetailedWeather
import com.pixel.callreminderprototype.features.weather.domain.model.WeatherSettings
import com.pixel.callreminderprototype.platform.alarm.WeatherAlarmScheduler

/** Application-owned access to persisted weather alarm configuration and forecast retrieval. */
object WeatherAlarmEventService {
    const val PREFS = WeatherSettingsStore.PREFS
    const val KEY_CITY = WeatherSettingsStore.KEY_CITY
    const val KEY_LANGUAGE = WeatherSettingsStore.KEY_LANGUAGE
    const val KEY_ENABLED = WeatherSettingsStore.KEY_ENABLED

    fun readSettings(context: Context): WeatherSettings =
        WeatherSettingsStore.read(context.applicationContext).let { stored ->
            WeatherSettings(
                city = stored.city,
                language = stored.language,
                enabled = stored.enabled
            )
        }

    fun restoreAlarm(context: Context) {
        val settings = readSettings(context)
        WeatherAlarmScheduler.scheduleNext(
            context.applicationContext,
            settings.enabled,
            settings.city
        )
    }

    fun fetchDetailedWeather(city: String): DetailedWeather =
        OpenMeteoWeatherDataSource.fetchDetailedWeather(city)
}
