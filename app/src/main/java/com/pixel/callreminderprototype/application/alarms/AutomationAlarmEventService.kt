package com.pixel.callreminderprototype.application.alarms

import android.content.Context
import com.pixel.callreminderprototype.features.automation.data.local.AutomationStore
import com.pixel.callreminderprototype.features.automation.domain.model.AutomationItem
import com.pixel.callreminderprototype.platform.alarm.AutomationAlarmScheduler

/** Application-owned persistence coordination requested by automation alarms. */
object AutomationAlarmEventService {
    const val TYPE_REMINDER = AutomationStore.TYPE_REMINDER
    const val TYPE_WEATHER = AutomationStore.TYPE_WEATHER

    fun restoreAlarms(context: Context) {
        val appContext = context.applicationContext
        AutomationStore.all(appContext).forEach { item ->
            if (item.enabled) AutomationAlarmScheduler.schedule(appContext, item)
            else AutomationAlarmScheduler.cancel(appContext, item.id)
        }
    }

    fun findById(context: Context, id: String): AutomationItem? =
        AutomationStore.all(context.applicationContext).firstOrNull { it.id == id }
}
