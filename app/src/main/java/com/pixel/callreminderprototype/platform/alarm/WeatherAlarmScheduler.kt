package com.pixel.callreminderprototype.platform.alarm

import com.pixel.callreminderprototype.features.weather.data.WeatherSettingsStore
import com.pixel.callreminderprototype.WeatherAlarmReceiver

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.util.Calendar

/**
 * Owns the daily 08:00 local weather alarm and its PendingIntent identity.
 */
object WeatherAlarmScheduler {
    private const val ACTION_WEATHER = "com.pixel.callreminderprototype.WEATHER_CALL"
    private const val REQUEST_CODE = 8021

    fun cancelScheduled(context: Context) {
        val intent = Intent(context, WeatherAlarmReceiver::class.java).setAction(ACTION_WEATHER)
        val pending = PendingIntent.getBroadcast(
            context, REQUEST_CODE, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        context.getSystemService(AlarmManager::class.java)?.cancel(pending)
        pending.cancel()
    }

    fun scheduleNext(context: Context) {
        val settings = WeatherSettingsStore.read(context)
        if (!settings.enabled || settings.city.isBlank()) {
            cancelScheduled(context)
            return
        }

        val now = Calendar.getInstance()
        val next = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 8)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (!after(now)) add(Calendar.DAY_OF_YEAR, 1)
        }
        val intent = Intent(context, WeatherAlarmReceiver::class.java).setAction(ACTION_WEATHER)
        val pending = PendingIntent.getBroadcast(
            context, REQUEST_CODE, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        context.getSystemService(AlarmManager::class.java)
            .setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.timeInMillis, pending)
    }
}
