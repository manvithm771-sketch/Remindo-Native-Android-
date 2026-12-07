package com.pixel.callreminderprototype.platform.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.pixel.callreminderprototype.application.weather.WeatherAlarmEventService
import com.pixel.callreminderprototype.features.weather.domain.model.DetailedWeather
import com.pixel.callreminderprototype.platform.telecom.WeatherCallCoordinator

/** Weather alarm entry point; configuration and data access are delegated to the application layer. */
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
        WeatherAlarmScheduler.scheduleNext(context, enabled = true, city = city)
        val pendingResult = goAsync()
        fetchAndCall(context, city, settings.language, pendingResult)
    }
}
