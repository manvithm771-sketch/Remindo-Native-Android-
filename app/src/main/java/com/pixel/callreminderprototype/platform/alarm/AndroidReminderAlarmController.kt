package com.pixel.callreminderprototype.platform.alarm

import android.content.Context
import com.pixel.callreminderprototype.features.reminders.domain.model.ReminderItem
import com.pixel.callreminderprototype.features.reminders.domain.scheduling.ReminderAlarmController

/** Android adapter that translates the reminder feature contract to AlarmManager operations. */
class AndroidReminderAlarmController(context: Context) : ReminderAlarmController {
    private val appContext = context.applicationContext
    override fun schedule(item: ReminderItem) = ReminderAlarmScheduler.schedule(appContext, item)
    override fun cancel(id: String) = ReminderAlarmScheduler.cancel(appContext, id)
}
