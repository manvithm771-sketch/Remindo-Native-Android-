package com.pixel.callreminderprototype.features.automation.domain.repository

import com.pixel.callreminderprototype.features.automation.domain.model.AutomationItem

/**
 * Domain-facing contract for daily automation records and lifecycle operations.
 *
 * Implementations own the storage adapter boundary. Callers must not depend on
 * Android Context, JSON storage, SharedPreferences or AlarmManager.
 */
interface AutomationRepository {
    suspend fun getAll(): List<AutomationItem>
    suspend fun reconcileAlarms()
    suspend fun replaceAll(items: List<AutomationItem>)
    suspend fun save(item: AutomationItem)
    suspend fun setEnabled(id: String, enabled: Boolean)
    suspend fun delete(id: String)
}
