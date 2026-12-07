package com.pixel.callreminderprototype.features.reminders.domain.scheduling

import com.pixel.callreminderprototype.features.reminders.domain.model.ReminderItem

/** Feature-facing contract for scheduling a reminder with the host platform. */
interface ReminderAlarmController {
    fun schedule(item: ReminderItem)
    fun cancel(id: String)
}
