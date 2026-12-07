package com.pixel.callreminderprototype.features.automation.data.local

import com.pixel.callreminderprototype.features.automation.data.mapper.AutomationJsonCodec

import com.pixel.callreminderprototype.core.data.local.DurableJsonStore
import com.pixel.callreminderprototype.features.automation.domain.model.AutomationItem
import com.pixel.callreminderprototype.features.automation.domain.model.AutomationType

import android.content.Context

/**
 * Stores the four user-configured daily automations.
 *
 * Weather, Tablets, Auto and Hydration all repeat every day at their saved
 * local device time until the user deletes them. The legacy days field is
 * intentionally ignored so older weekday-only records become daily too.
 */
object AutomationLocalDataSource {
    private const val PREFS = "pixel_daily_automations"
    private const val KEY_ITEMS = "items"
    private const val DATA_FILE = "automations"

    const val TYPE_REMINDER = AutomationType.REMINDER
    const val TYPE_WEATHER = AutomationType.WEATHER

    fun all(context: Context): MutableList<AutomationItem> {
        val raw = DurableJsonStore.readWithLegacyPreferences(
            context = context,
            name = DATA_FILE,
            legacyPreferencesName = PREFS,
            legacyKey = KEY_ITEMS
        )
        // All four automation templates are daily. Ignore weekday restrictions
        // from old versions after decoding the shared bridge/storage contract.
        return AutomationJsonCodec.decodeArray(raw).map { it.copy(days = emptyList()) }.toMutableList()
    }

    fun save(context: Context, item: AutomationItem) {
        require(item.type == TYPE_REMINDER || item.type == TYPE_WEATHER) {
            "Unsupported automation type"
        }
        require(item.hour in 0..23 && item.minute in 0..59) {
            "Invalid daily automation time"
        }
        require(item.type != TYPE_WEATHER || item.city.isNotBlank()) {
            "A city is required for a weather automation"
        }
        require(item.type != TYPE_REMINDER || item.title.isNotBlank()) {
            "A reminder title is required"
        }

        val dailyItem = item.copy(days = emptyList())
        val items = all(context)
        val index = items.indexOfFirst { it.id == dailyItem.id }
        if (index >= 0) items[index] = dailyItem else items.add(dailyItem)
        persist(context, items)
    }

    fun delete(context: Context, id: String) {
        persist(context, all(context).filterNot { it.id == id })
    }

    fun setEnabled(context: Context, id: String, enabled: Boolean) {
        val items = all(context)
        val index = items.indexOfFirst { it.id == id }
        if (index < 0) return
        val updated = items[index].copy(enabled = enabled, days = emptyList())
        items[index] = updated
        persist(context, items)
    }

    fun formatDaysLabel(days: List<Int>): String = "Every day"

    private fun persist(context: Context, items: List<AutomationItem>) {
        DurableJsonStore.write(
            context,
            DATA_FILE,
            AutomationJsonCodec.encodeStoredArray(items.map { it.copy(days = emptyList()) })
        )
    }
}
