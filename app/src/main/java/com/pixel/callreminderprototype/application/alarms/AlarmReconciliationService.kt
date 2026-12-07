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

/**
 * Reconciles every persisted alarm family when the native host resumes.
 *
 * This is an application workflow because it coordinates three feature-owned
 * repositories. Platform lifecycle code delegates here instead of reading
 * feature persistence implementations directly.
 */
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
            reminders.getAll().forEach { reminder ->
                if (reminder.enabled) reminderAlarms.schedule(reminder)
                else reminderAlarms.cancel(reminder.id)
            }

            automations.getAll().forEach { automation ->
                if (automation.enabled) automationAlarms.schedule(automation)
                else automationAlarms.cancel(automation.id)
            }

            weather.getSettings().let { settings ->
                weatherAlarms.scheduleNext(settings.enabled, settings.city)
            }
        }
    }
}
