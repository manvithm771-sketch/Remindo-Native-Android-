package com.pixel.callreminderprototype.features.reminders.data

import android.content.Context
import com.pixel.callreminderprototype.features.reminders.domain.model.ReminderItem
import com.pixel.callreminderprototype.features.reminders.domain.repository.ReminderRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Owns reminder collection persistence and its matching Android alarm lifecycle.
 *
 * Store schema, migration, alarm identity and scheduling policy remain in their
 * existing dedicated owners. Callers use this repository for collection-level
 * state changes so the compatibility bridge does not orchestrate alarms.
 */
class ReminderRepositoryImpl(context: Context) : ReminderRepository {
    private val appContext = context.applicationContext

    override suspend fun getAll(): List<ReminderItem> = withContext(Dispatchers.IO) {
        ReminderStore.all(appContext).toList()
    }

    override suspend fun save(item: ReminderItem) {
        withContext(Dispatchers.IO) { ReminderStore.save(appContext, item) }
    }

    override suspend fun replaceAll(items: List<ReminderItem>) {
        withContext(Dispatchers.IO) {
            val previousItems = ReminderStore.all(appContext)
            ReminderStore.saveAll(appContext, items)

            // Preserve the legacy bridge rule: cancel old alarms when their
            // record disappears or is replaced by a disabled record.
            previousItems
                .filter { previous ->
                    items.none { next -> next.id == previous.id && next.enabled }
                }
                .forEach { previous -> ReminderStore.cancel(appContext, previous.id) }

            // Recreate/update every enabled alarm from the committed collection.
            items.filter { it.enabled }.forEach { item ->
                ReminderStore.schedule(appContext, item)
            }
        }
    }

    override suspend fun setEnabled(id: String, enabled: Boolean) {
        withContext(Dispatchers.IO) { ReminderStore.setEnabled(appContext, id, enabled) }
    }

    override suspend fun delete(id: String) {
        withContext(Dispatchers.IO) { ReminderStore.delete(appContext, id) }
    }
}
