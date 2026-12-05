package com.pixel.callreminderprototype.platform.telecom

import com.pixel.callreminderprototype.ReminderConnectionService
import com.pixel.callreminderprototype.ReminderCallContract
import com.pixel.callreminderprototype.ReminderNotification
import com.pixel.callreminderprototype.features.weather.data.remote.OpenMeteoWeatherDataSource
import com.pixel.callreminderprototype.features.weather.domain.WeatherReportPolicy

import android.content.ComponentName
import android.content.Context
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import android.util.Log

/**
 * Coordinates weather retrieval and delivery through the existing incoming-call
 * integration. The BroadcastReceiver itself remains an Android entry-point adapter.
 */
object WeatherCallCoordinator {
    private const val TAG = "WeatherBriefing"

    fun fetchAndCall(context: Context, city: String, language: String, pendingResult: android.content.BroadcastReceiver.PendingResult? = null) {
        Thread {
            try {
                val forecast = OpenMeteoWeatherDataSource.fetchForecast(city, forecastDays = 1, includeHourly = false)
                val report = WeatherReportPolicy.buildSpokenReport(forecast.city, forecast.forecast)
                val handle = PhoneAccountHandle(
                    ComponentName(context, ReminderConnectionService::class.java),
                    "call_reminder_managed_account"
                )
                val extras = ReminderCallContract.createExtras(
                    title = "Weather",
                    callerName = "Weather",
                    speechLanguage = "en",
                    spokenMessage = report
                )
                ReminderNotification.show(
                    context,
                    "Weather update",
                    "Your weather update is ready. Answer the reminder call to hear it.",
                    "weather:${System.currentTimeMillis()}"
                )
                context.getSystemService(TelecomManager::class.java)
                    .addNewIncomingCall(handle, extras)
                Log.i(TAG, "Weather reminder call requested for $city")
            } catch (error: Exception) {
                Log.e(TAG, "Could not fetch or deliver weather for $city", error)
            } finally {
                pendingResult?.finish()
            }
        }.start()
    }
}
