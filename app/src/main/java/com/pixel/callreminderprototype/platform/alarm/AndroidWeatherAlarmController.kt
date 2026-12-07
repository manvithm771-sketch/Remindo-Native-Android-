package com.pixel.callreminderprototype.platform.alarm

import android.content.Context
import com.pixel.callreminderprototype.features.weather.domain.scheduling.WeatherAlarmController

/** Android adapter for the weather feature's daily alarm contract. */
class AndroidWeatherAlarmController(context: Context) : WeatherAlarmController {
    private val appContext = context.applicationContext
    override fun scheduleNext(enabled: Boolean, city: String) {
        WeatherAlarmScheduler.scheduleNext(appContext, enabled, city)
    }
    override fun cancelScheduled() {
        WeatherAlarmScheduler.cancelScheduled(appContext)
    }
}
