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
        ReminderStore.scheduleAll(appContext)
        AutomationStore.scheduleAll(appContext)
        WeatherAlarmScheduler.scheduleNext(appContext)
    }
}
