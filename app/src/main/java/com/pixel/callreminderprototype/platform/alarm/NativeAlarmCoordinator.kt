package com.pixel.callreminderprototype.platform.alarm

import android.content.Context
import com.pixel.callreminderprototype.features.automation.data.local.AutomationStore
import com.pixel.callreminderprototype.features.reminders.data.local.ReminderLocalDataSource
import com.pixel.callreminderprototype.features.weather.data.local.WeatherSettingsStore

/**
 * Reconciles every persisted alarm family for the native Remindo application.
 *
 * Feature stores remain the source of truth for their own records and scheduling
 * rules. This coordinator only ensures all families are restored together when
 * the host returns to the foreground.
 */
object NativeAlarmCoordinator {

    fun reconcileAll(context: Context) {
        val appContext = context.applicationContext
        ReminderLocalDataSource.all(appContext).forEach { item ->
            if (item.enabled) ReminderAlarmScheduler.schedule(appContext, item)
            else ReminderAlarmScheduler.cancel(appContext, item.id)
        }
        AutomationStore.all(appContext).forEach { item ->
            if (item.enabled) AutomationAlarmScheduler.schedule(appContext, item)
            else AutomationAlarmScheduler.cancel(appContext, item.id)
        }
        WeatherSettingsStore.read(appContext).let { settings ->
            WeatherAlarmScheduler.scheduleNext(appContext, settings.enabled, settings.city)
        }
    }
}
