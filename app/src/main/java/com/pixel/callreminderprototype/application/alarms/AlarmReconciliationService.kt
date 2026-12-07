package com.pixel.callreminderprototype.application.alarms

import android.content.Context
import com.pixel.callreminderprototype.features.automation.data.repository.AutomationRepositoryImpl
import com.pixel.callreminderprototype.features.reminders.data.repository.ReminderRepositoryImpl
import com.pixel.callreminderprototype.features.weather.data.repository.WeatherRepositoryImpl
import com.pixel.callreminderprototype.platform.alarm.AndroidAutomationAlarmController
import com.pixel.callreminderprototype.platform.alarm.AndroidReminderAlarmController
import com.pixel.callreminderprototype.platform.alarm.AndroidWeatherAlarmController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking

/** Cross-feature alarm restoration workflow owned by the application layer. */
object AlarmReconciliationService {
    fun reconcileAll(context: Context) {
        val appContext = context.applicationContext
        val reminderAlarms = AndroidReminderAlarmController(appContext)
        val automationAlarms = AndroidAutomationAlarmController(appContext)
        val weatherAlarms = AndroidWeatherAlarmController(appContext)

        val reminders = ReminderRepositoryImpl(appContext, reminderAlarms)
        val automations = AutomationRepositoryImpl(appContext, automationAlarms)
        val weather = WeatherRepositoryImpl(appContext, weatherAlarms)

        runBlocking(Dispatchers.IO) {
            reminders.getAll().forEach { item ->
                if (item.enabled) reminderAlarms.schedule(item) else reminderAlarms.cancel(item.id)
            }
            automations.getAll().forEach { item ->
                if (item.enabled) automationAlarms.schedule(item) else automationAlarms.cancel(item.id)
            }
            weather.getSettings().let { settings ->
                weatherAlarms.scheduleNext(settings.enabled, settings.city)
            }
        }
    }
}
