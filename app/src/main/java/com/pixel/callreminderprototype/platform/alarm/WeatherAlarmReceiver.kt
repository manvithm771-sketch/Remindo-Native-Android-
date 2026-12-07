package com.pixel.callreminderprototype.platform.alarm

import com.pixel.callreminderprototype.platform.alarm.WeatherAlarmScheduler
import com.pixel.callreminderprototype.platform.telecom.WeatherCallCoordinator
import com.pixel.callreminderprototype.features.weather.data.local.WeatherSettingsStore
import com.pixel.callreminderprototype.features.weather.domain.model.DetailedWeather
import com.pixel.callreminderprototype.features.weather.data.remote.OpenMeteoWeatherDataSource

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Fetches a forecast for the city explicitly entered by the user.
 * No device location is read. The report is delivered only through the
 * app's existing Android Telecom reminder-call connection.
 */
class WeatherAlarmReceiver : BroadcastReceiver() {
    companion object {
        const val PREFS = WeatherSettingsStore.PREFS
        const val KEY_CITY = WeatherSettingsStore.KEY_CITY
        const val KEY_LANGUAGE = WeatherSettingsStore.KEY_LANGUAGE
        const val KEY_ENABLED = WeatherSettingsStore.KEY_ENABLED
        fun fetchAndCall(context: Context, city: String, language: String, pendingResult: PendingResult? = null) {
            WeatherCallCoordinator.fetchAndCall(context, city, language, pendingResult)
        }

        fun fetchDetailedWeather(city: String): DetailedWeather =
            OpenMeteoWeatherDataSource.fetchDetailedWeather(city)
    }

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED -> {
                val settings = WeatherSettingsStore.read(context)
                WeatherAlarmScheduler.scheduleNext(context, settings.enabled, settings.city)
                return
            }
        }

        val settings = WeatherSettingsStore.read(context)
        if (!settings.enabled) return
        val city = settings.city.takeIf { it.isNotBlank() } ?: return
        val language = settings.language

        // Schedule tomorrow first, so a network failure does not stop future reports.
        WeatherAlarmScheduler.scheduleNext(context, enabled = true, city = city)
        val pendingResult = goAsync()
        fetchAndCall(context, city, language, pendingResult)
    }
}