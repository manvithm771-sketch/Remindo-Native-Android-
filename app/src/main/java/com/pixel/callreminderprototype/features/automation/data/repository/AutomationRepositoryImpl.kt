package com.pixel.callreminderprototype.features.automation.data.repository

import com.pixel.callreminderprototype.features.automation.data.local.AutomationStore

import android.content.Context
import com.pixel.callreminderprototype.features.automation.domain.model.AutomationItem
import com.pixel.callreminderprototype.features.automation.domain.repository.AutomationRepository
import com.pixel.callreminderprototype.features.automation.domain.scheduling.AutomationAlarmController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * IO-backed adapter around the established AutomationStore.
 *
 * AutomationStore remains the single owner of JSON compatibility, legacy
 * SharedPreferences migration and validation. Alarm side effects are delegated
 * through the feature-owned controller contract.
 */
class AutomationRepositoryImpl(
    context: Context,
    private val alarmController: AutomationAlarmController
) : AutomationRepository {
    private val appContext = context.applicationContext

    override suspend fun getAll(): List<AutomationItem> = withContext(Dispatchers.IO) {
        AutomationStore.all(appContext).toList()
    }

    override suspend fun reconcileAlarms() {
        withContext(Dispatchers.IO) {
            AutomationStore.all(appContext).forEach { item ->
                if (item.enabled) alarmController.schedule(item) else alarmController.cancel(item.id)
            }
        }
    }

    /** Reconciles persisted automation records and their corresponding alarms. */
    override suspend fun replaceAll(items: List<AutomationItem>) {
        withContext(Dispatchers.IO) {
            val previous = AutomationStore.all(appContext)
            val nextIds = items.mapTo(mutableSetOf()) { it.id }
            previous.forEach { existing ->
                if (existing.id !in nextIds) {
                    AutomationStore.delete(appContext, existing.id)
                    alarmController.cancel(existing.id)
                }
            }
            items.forEach { item ->
                AutomationStore.save(appContext, item)
                if (item.enabled) alarmController.schedule(item) else alarmController.cancel(item.id)
            }
        }
    }

    override suspend fun save(item: AutomationItem) {
        withContext(Dispatchers.IO) {
            AutomationStore.save(appContext, item)
            if (item.enabled) alarmController.schedule(item) else alarmController.cancel(item.id)
        }
    }

    override suspend fun setEnabled(id: String, enabled: Boolean) {
        withContext(Dispatchers.IO) {
            val existing = AutomationStore.all(appContext).firstOrNull { it.id == id } ?: return@withContext
            AutomationStore.setEnabled(appContext, id, enabled)
            if (enabled) alarmController.schedule(existing.copy(enabled = true, days = emptyList())) else alarmController.cancel(id)
        }
    }

    override suspend fun delete(id: String) {
        withContext(Dispatchers.IO) {
            AutomationStore.delete(appContext, id)
            alarmController.cancel(id)
        }
    }
}
