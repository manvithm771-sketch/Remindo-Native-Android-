package com.pixel.callreminderprototype.features.weather.domain.scheduling

/** Feature-facing contract for the platform's daily weather alarm. */
interface WeatherAlarmController {
    fun scheduleNext(enabled: Boolean, city: String)
    fun cancelScheduled()
}
