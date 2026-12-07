package com.pixel.callreminderprototype.features.automation.data.repository

import com.pixel.callreminderprototype.features.automation.data.local.AutomationLocalDataSource

import android.content.Context
import com.pixel.callreminderprototype.features.automation.domain.model.AutomationItem
import com.pixel.callreminderprototype.features.automation.domain.repository.AutomationRepository
import com.pixel.callreminderprototype.features.automation.domain.scheduling.AutomationAlarmController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * IO-backed adapter around the established AutomationLocalDataSource.
 *
 * AutomationLocalDataSource remains the single owner of JSON compatibility, legacy
 * SharedPreferences migration and validation. Alarm side effects are delegated
 * through the feature-owned controller contract.
 */
class AutomationRepositoryImpl(
    context: Context,
    private val alarmController: AutomationAlarmController
) : AutomationRepository {
    private val appContext = context.applicationContext

    override suspend fun getAll(): List<AutomationItem> = withContext(Dispatchers.IO) {
        AutomationLocalDataSource.all(appContext).toList()
    }

    override suspend fun reconcileAlarms() {
        withContext(Dispatchers.IO) {
            AutomationLocalDataSource.all(appContext).forEach { item ->
                if (item.enabled) alarmController.schedule(item) else alarmController.cancel(item.id)
            }
        }
    }

    /** Reconciles persisted automation records and their corresponding alarms. */
    override suspend fun replaceAll(items: List<AutomationItem>) {
        withContext(Dispatchers.IO) {
            val previous = AutomationLocalDataSource.all(appContext)
            val nextIds = items.mapTo(mutableSetOf()) { it.id }
            previous.forEach { existing ->
                if (existing.id !in nextIds) {
                    AutomationLocalDataSource.delete(appContext, existing.id)
                    alarmController.cancel(existing.id)
                }
            }
            items.forEach { item ->
                AutomationLocalDataSource.save(appContext, item)
                if (item.enabled) alarmController.schedule(item) else alarmController.cancel(item.id)
            }
        }
    }

    override suspend fun save(item: AutomationItem) {
        withContext(Dispatchers.IO) {
            AutomationLocalDataSource.save(appContext, item)
            if (item.enabled) alarmController.schedule(item) else alarmController.cancel(item.id)
        }
    }

    override suspend fun setEnabled(id: String, enabled: Boolean) {
        withContext(Dispatchers.IO) {
            val existing = AutomationLocalDataSource.all(appContext).firstOrNull { it.id == id } ?: return@withContext
            AutomationLocalDataSource.setEnabled(appContext, id, enabled)
            if (enabled) alarmController.schedule(existing.copy(enabled = true, days = emptyList())) else alarmController.cancel(id)
        }
    }

    override suspend fun delete(id: String) {
        withContext(Dispatchers.IO) {
            AutomationLocalDataSource.delete(appContext, id)
            alarmController.cancel(id)
        }
    }
}
