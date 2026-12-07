package com.pixel.callreminderprototype.features.weather.data.repository

import com.pixel.callreminderprototype.features.weather.data.local.WeatherSettingsLocalDataSource
import com.pixel.callreminderprototype.features.weather.data.mapper.SpokenWeatherReportMapper

import android.content.Context
import com.pixel.callreminderprototype.features.weather.data.remote.OpenMeteoWeatherDataSource
import com.pixel.callreminderprototype.features.weather.domain.model.DetailedWeather
import com.pixel.callreminderprototype.features.weather.domain.model.WeatherSettings
import com.pixel.callreminderprototype.features.weather.domain.model.SpokenWeatherReportInput
import com.pixel.callreminderprototype.features.weather.domain.repository.WeatherRepository
import com.pixel.callreminderprototype.features.weather.domain.scheduling.WeatherAlarmController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Android data adapter for the established weather settings, forecast source
 * and daily alarm scheduler.
 *
 * Existing SharedPreferences keys, Open-Meteo mapping and alarm PendingIntent
 * identity remain owned by their existing implementations.
 */
class WeatherRepositoryImpl(
    context: Context,
    private val alarmController: WeatherAlarmController
) : WeatherRepository {
    private val appContext = context.applicationContext

    override suspend fun getSettings(): WeatherSettings = withContext(Dispatchers.IO) {
        WeatherSettingsLocalDataSource.read(appContext).let { stored ->
            WeatherSettings(
                city = stored.city,
                language = stored.language,
                enabled = stored.enabled
            )
        }
    }

    override suspend fun reconcileScheduledAlarm() {
        withContext(Dispatchers.IO) {
            val settings = WeatherSettingsLocalDataSource.read(appContext)
            val city = settings.city.trim()
            if (settings.enabled && city.isNotBlank()) {
                alarmController.scheduleNext(enabled = true, city = city)
            } else {
                alarmController.cancelScheduled()
            }
        }
    }

    override suspend fun saveSettings(settings: WeatherSettings) {
        withContext(Dispatchers.IO) {
            val city = settings.city.trim()
            WeatherSettingsLocalDataSource.save(
                context = appContext,
                city = city,
                language = settings.language,
                enabled = settings.enabled
            )

            // Match the existing WebView bridge rule exactly.
            if (settings.enabled && city.isNotBlank()) {
                alarmController.scheduleNext(enabled = true, city = city)
            } else {
                alarmController.cancelScheduled()
            }
        }
    }

    override suspend fun getSpokenWeatherReportInput(city: String): SpokenWeatherReportInput =
        withContext(Dispatchers.IO) {
            val forecast = OpenMeteoWeatherDataSource.fetchForecast(
                city,
                forecastDays = 1,
                includeHourly = false
            )
            SpokenWeatherReportMapper.map(forecast.city, forecast.forecast)
        }

    override suspend fun getDetailedWeather(city: String): DetailedWeather =
        withContext(Dispatchers.IO) {
            OpenMeteoWeatherDataSource.fetchDetailedWeather(city)
        }
}
