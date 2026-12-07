package com.pixel.callreminderprototype.features.reminders.domain.repository

import com.pixel.callreminderprototype.features.reminders.domain.model.ReminderItem

/** Domain contract for reminder records and their lifecycle operations. */
interface ReminderRepository {
    suspend fun getAll(): List<ReminderItem>
    suspend fun save(item: ReminderItem)
    suspend fun replaceAll(items: List<ReminderItem>)
    suspend fun setEnabled(id: String, enabled: Boolean)
    suspend fun delete(id: String)
    suspend fun hideOneTimeReminderFromHome(id: String)
    suspend fun rescheduleRecurringReminder(id: String)
    suspend fun markOccurrenceCompleted(id: String, occurrenceTimeMillis: Long)
    suspend fun reconcileAlarms()
}
