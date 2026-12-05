package com.pixel.callreminderprototype.features.reminders.data

import android.content.Context
import com.pixel.callreminderprototype.features.reminders.domain.model.ReminderItem
import com.pixel.callreminderprototype.features.reminders.domain.repository.ReminderRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Adapter around the established ReminderStore.
 * Alarm identity, scheduling policy and the durable JSON schema stay in their
 * existing owners; this adapter only moves blocking store work off the UI thread.
 */
class ReminderRepositoryImpl(context: Context) : ReminderRepository {
    private val appContext = context.applicationContext

    override suspend fun getAll(): List<ReminderItem> = withContext(Dispatchers.IO) {
        ReminderStore.all(appContext).toList()
    }

    override suspend fun save(item: ReminderItem) {
        withContext(Dispatchers.IO) { ReminderStore.save(appContext, item) }
    }

    override suspend fun setEnabled(id: String, enabled: Boolean) {
        withContext(Dispatchers.IO) { ReminderStore.setEnabled(appContext, id, enabled) }
    }

    override suspend fun delete(id: String) {
        withContext(Dispatchers.IO) { ReminderStore.delete(appContext, id) }
    }
}
