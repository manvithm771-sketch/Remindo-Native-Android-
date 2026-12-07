package com.pixel.callreminderprototype.platform.telecom

import com.pixel.callreminderprototype.platform.notification.ReminderNotification
import com.pixel.callreminderprototype.features.weather.data.mapper.SpokenWeatherReportMapper
import com.pixel.callreminderprototype.features.weather.data.remote.OpenMeteoWeatherDataSource
import com.pixel.callreminderprototype.features.weather.domain.policy.WeatherReportPolicy

import android.content.Context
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
                val reportInput = SpokenWeatherReportMapper.map(forecast.city, forecast.forecast)
                val report = WeatherReportPolicy.buildSpokenReport(reportInput)
                ReminderNotification.show(
                    context,
                    "Weather update",
                    "Your weather update is ready. Answer the reminder call to hear it.",
                    "weather:${System.currentTimeMillis()}"
                )
                check(ReminderTelecomGateway.requestIncomingCall(
                    context = context,
                    title = "Weather",
                    callerName = "Weather",
                    speechLanguage = "en",
                    spokenMessage = report
                )) {
                    "Android Telecom did not accept the weather call request"
                }
                Log.i(TAG, "Weather reminder call requested for $city")
            } catch (error: Exception) {
                Log.e(TAG, "Could not fetch or deliver weather for $city", error)
            } finally {
                pendingResult?.finish()
            }
        }.start()
    }
}
