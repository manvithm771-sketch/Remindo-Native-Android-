package com.pixel.callreminderprototype.features.reminders.data.repository

import android.content.Context
import com.pixel.callreminderprototype.features.reminders.data.local.ReminderLocalDataSource
import com.pixel.callreminderprototype.features.reminders.domain.model.ReminderItem
import com.pixel.callreminderprototype.features.reminders.domain.repository.ReminderRepository
import com.pixel.callreminderprototype.features.reminders.domain.scheduling.ReminderAlarmController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Owns reminder collection persistence and its matching Android alarm lifecycle.
 *
 * Store schema, migration, alarm identity and scheduling policy remain in their
 * existing dedicated owners. Callers use this repository for collection-level
 * state changes so the compatibility bridge does not orchestrate alarms.
 */
class ReminderRepositoryImpl(
    context: Context,
    private val alarmController: ReminderAlarmController
) : ReminderRepository {
    private val appContext = context.applicationContext

    override suspend fun getAll(): List<ReminderItem> = withContext(Dispatchers.IO) {
        ReminderLocalDataSource.all(appContext).toList()
    }

    override suspend fun save(item: ReminderItem) {
        withContext(Dispatchers.IO) {
            ReminderLocalDataSource.save(appContext, item)
            if (item.enabled) alarmController.schedule(item) else alarmController.cancel(item.id)
        }
    }

    override suspend fun replaceAll(items: List<ReminderItem>) {
        withContext(Dispatchers.IO) {
            val previousItems = ReminderLocalDataSource.all(appContext)
            ReminderLocalDataSource.saveAll(appContext, items)

            // Preserve the legacy bridge rule: cancel old alarms when their
            // record disappears or is replaced by a disabled record.
            previousItems
                .filter { previous ->
                    items.none { next -> next.id == previous.id && next.enabled }
                }
                .forEach { previous -> alarmController.cancel(previous.id) }

            // Recreate/update every enabled alarm from the committed collection.
            items.filter { it.enabled }.forEach { item ->
                alarmController.schedule(item)
            }
        }
    }

    override suspend fun setEnabled(id: String, enabled: Boolean) {
        withContext(Dispatchers.IO) {
            val existing = ReminderLocalDataSource.all(appContext).firstOrNull { it.id == id } ?: return@withContext
            ReminderLocalDataSource.setEnabled(appContext, id, enabled)
            if (enabled) alarmController.schedule(existing.copy(enabled = true)) else alarmController.cancel(id)
        }
    }

    override suspend fun hideOneTimeReminderFromHome(id: String) {
        withContext(Dispatchers.IO) {
            ReminderLocalDataSource.hideFromHome(appContext, id)
        }
    }

    override suspend fun rescheduleRecurringReminder(id: String) {
        withContext(Dispatchers.IO) {
            ReminderLocalDataSource.all(appContext).firstOrNull { it.id == id }
                ?.let { alarmController.schedule(it) }
        }
    }

    override suspend fun markOccurrenceCompleted(id: String, occurrenceTimeMillis: Long) {
        withContext(Dispatchers.IO) {
            ReminderLocalDataSource.markOccurrenceCompleted(appContext, id, occurrenceTimeMillis)
        }
    }

    override suspend fun reconcileAlarms() {
        withContext(Dispatchers.IO) {
            ReminderLocalDataSource.all(appContext).forEach { item ->
                if (item.enabled) alarmController.schedule(item) else alarmController.cancel(item.id)
            }
        }
    }

    override suspend fun delete(id: String) {
        withContext(Dispatchers.IO) {
            ReminderLocalDataSource.delete(appContext, id)
            alarmController.cancel(id)
        }
    }
}
