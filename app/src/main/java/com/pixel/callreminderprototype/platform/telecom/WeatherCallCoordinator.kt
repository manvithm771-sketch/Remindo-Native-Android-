package com.pixel.callreminderprototype.platform.telecom

import android.content.BroadcastReceiver
import android.content.Context
import android.util.Log
import com.pixel.callreminderprototype.application.weather.WeatherBriefingService
import com.pixel.callreminderprototype.platform.notification.ReminderNotification
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking

/**
 * Delivers a weather briefing through the existing incoming-call integration.
 * The platform adapter delegates weather retrieval and interpretation to the
 * application service rather than accessing feature data implementations.
 */
object WeatherCallCoordinator {
    private const val TAG = "WeatherBriefing"

    fun fetchAndCall(
        context: Context,
        city: String,
        language: String,
        pendingResult: BroadcastReceiver.PendingResult? = null
    ) {
        Thread {
            try {
                val report = runBlocking(Dispatchers.IO) {
                    WeatherBriefingService.create(context).createSpokenReport(city)
                }
                ReminderNotification.show(
                    context,
                    "Weather update",
                    "Your weather update is ready. Answer the reminder call to hear it.",
                    "weather:${System.currentTimeMillis()}"
                )
                check(
                    ReminderTelecomGateway.requestIncomingCall(
                        context = context,
                        title = "Weather",
                        callerName = "Weather",
                        speechLanguage = "en",
                        spokenMessage = report
                    )
                ) {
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
