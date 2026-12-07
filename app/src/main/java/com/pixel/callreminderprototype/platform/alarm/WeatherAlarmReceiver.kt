package com.pixel.callreminderprototype.platform.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.pixel.callreminderprototype.application.weather.WeatherAlarmEventService
import com.pixel.callreminderprototype.platform.telecom.WeatherCallCoordinator
import com.pixel.callreminderprototype.features.weather.domain.model.DetailedWeather

/**
 * Fetches a forecast for the city explicitly entered by the user.
 * No device location is read. Delivery remains on the existing Telecom path.
 */
class WeatherAlarmReceiver : BroadcastReceiver() {
    companion object {
        const val PREFS = WeatherAlarmEventService.PREFS
        const val KEY_CITY = WeatherAlarmEventService.KEY_CITY
        const val KEY_LANGUAGE = WeatherAlarmEventService.KEY_LANGUAGE
        const val KEY_ENABLED = WeatherAlarmEventService.KEY_ENABLED

        fun fetchAndCall(
            context: Context,
            city: String,
            language: String,
            pendingResult: PendingResult? = null
        ) {
            WeatherCallCoordinator.fetchAndCall(context, city, language, pendingResult)
        }

        fun fetchDetailedWeather(city: String): DetailedWeather =
            WeatherAlarmEventService.fetchDetailedWeather(city)
    }

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED -> {
                WeatherAlarmEventService.restoreAlarm(context)
                return
            }
        }

        val settings = WeatherAlarmEventService.readSettings(context)
        if (!settings.enabled) return
        val city = settings.city.takeIf { it.isNotBlank() } ?: return
        val language = settings.language

        // Schedule tomorrow first, so a network failure does not stop future reports.
        WeatherAlarmScheduler.scheduleNext(context, enabled = true, city = city)
        val pendingResult = goAsync()
        fetchAndCall(context, city, language, pendingResult)
    }
}
