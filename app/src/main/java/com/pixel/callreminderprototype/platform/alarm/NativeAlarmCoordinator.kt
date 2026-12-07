package com.pixel.callreminderprototype.platform.alarm

import android.content.Context
import com.pixel.callreminderprototype.features.automation.data.AutomationStore
import com.pixel.callreminderprototype.features.reminders.data.ReminderStore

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
        ReminderStore.all(appContext).forEach { item ->
            if (item.enabled) ReminderAlarmScheduler.schedule(appContext, item)
            else ReminderAlarmScheduler.cancel(appContext, item.id)
        }
        AutomationStore.all(appContext).forEach { item ->
            if (item.enabled) AutomationAlarmScheduler.schedule(appContext, item)
            else AutomationAlarmScheduler.cancel(appContext, item.id)
        }
        WeatherAlarmScheduler.scheduleNext(appContext)
    }
}
