package com.pixel.callreminderprototype.features.automation.data

import android.content.Context
import com.pixel.callreminderprototype.features.automation.domain.model.AutomationItem
import com.pixel.callreminderprototype.features.automation.domain.repository.AutomationRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * IO-backed adapter around the established AutomationStore.
 *
 * AutomationStore remains the single owner of JSON compatibility, legacy
 * SharedPreferences migration, validation and alarm scheduling. This adapter
 * deliberately does not duplicate those rules or alter alarm identities.
 */
class AutomationRepositoryImpl(context: Context) : AutomationRepository {
    private val appContext = context.applicationContext

    override suspend fun getAll(): List<AutomationItem> = withContext(Dispatchers.IO) {
        AutomationStore.all(appContext).toList()
    }

    /** Reconciles the full collection while preserving store-owned alarm side effects. */
    override suspend fun replaceAll(items: List<AutomationItem>) {
        withContext(Dispatchers.IO) {
            val previous = AutomationStore.all(appContext)
            val nextIds = items.mapTo(mutableSetOf()) { it.id }
            previous.forEach { existing ->
                if (existing.id !in nextIds) AutomationStore.delete(appContext, existing.id)
            }
            items.forEach { item -> AutomationStore.save(appContext, item) }
        }
    }

    override suspend fun save(item: AutomationItem) {
        withContext(Dispatchers.IO) {
            AutomationStore.save(appContext, item)
        }
    }

    override suspend fun setEnabled(id: String, enabled: Boolean) {
        withContext(Dispatchers.IO) {
            AutomationStore.setEnabled(appContext, id, enabled)
        }
    }

    override suspend fun delete(id: String) {
        withContext(Dispatchers.IO) {
            AutomationStore.delete(appContext, id)
        }
    }
}
