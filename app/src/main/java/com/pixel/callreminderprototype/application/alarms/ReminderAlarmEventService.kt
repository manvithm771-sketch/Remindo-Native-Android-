package com.pixel.callreminderprototype.application.alarms

import android.content.Context
import com.pixel.callreminderprototype.features.reminders.data.local.ReminderLocalDataSource
import com.pixel.callreminderprototype.platform.alarm.ReminderAlarmScheduler

/** Application-owned persistence coordination requested by reminder platform events. */
object ReminderAlarmEventService {
    fun restoreAlarms(context: Context) {
        val appContext = context.applicationContext
        ReminderLocalDataSource.all(appContext).forEach { reminder ->
            if (reminder.enabled) ReminderAlarmScheduler.schedule(appContext, reminder)
            else ReminderAlarmScheduler.cancel(appContext, reminder.id)
        }
    }

    fun hideOneTimeReminderFromHome(context: Context, reminderId: String) {
        ReminderLocalDataSource.hideFromHome(context.applicationContext, reminderId)
    }

    fun rescheduleRecurringReminder(context: Context, reminderId: String) {
        val appContext = context.applicationContext
        ReminderLocalDataSource.all(appContext)
            .firstOrNull { it.id == reminderId }
            ?.let { ReminderAlarmScheduler.schedule(appContext, it) }
    }

    fun markOccurrenceCompleted(
        context: Context,
        reminderId: String,
        occurrenceTimeMillis: Long
    ) {
        ReminderLocalDataSource.markOccurrenceCompleted(
            context.applicationContext,
            reminderId,
            occurrenceTimeMillis
        )
    }
}
