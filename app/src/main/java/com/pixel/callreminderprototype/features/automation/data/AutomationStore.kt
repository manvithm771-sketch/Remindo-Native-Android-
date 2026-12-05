package com.pixel.callreminderprototype.features.automation.data

import com.pixel.callreminderprototype.data.local.DurableJsonStore
import com.pixel.callreminderprototype.platform.alarm.AutomationAlarmScheduler
import com.pixel.callreminderprototype.features.automation.domain.model.AutomationItem

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

/**
 * Stores the four user-configured daily automations.
 *
 * Weather, Tablets, Auto and Hydration all repeat every day at their saved
 * local device time until the user deletes them. The legacy days field is
 * intentionally ignored so older weekday-only records become daily too.
 */
object AutomationStore {
    private const val PREFS = "pixel_daily_automations"
    private const val KEY_ITEMS = "items"
    private const val DATA_FILE = "automations"

    const val TYPE_REMINDER = "REMINDER"
    const val TYPE_WEATHER = "WEATHER"

    fun all(context: Context): MutableList<AutomationItem> {
        if (!DurableJsonStore.exists(context, DATA_FILE)) {
            val legacy = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(KEY_ITEMS, "[]") ?: "[]"
            if (legacy != "[]") DurableJsonStore.write(context, DATA_FILE, legacy)
        }
        val raw = DurableJsonStore.read(context, DATA_FILE, "[]")
        val result = mutableListOf<AutomationItem>()
        try {
            val array = JSONArray(raw)
            for (index in 0 until array.length()) {
                val item = array.getJSONObject(index)
                result.add(
                    AutomationItem(
                        id = item.optString("id"),
                        type = item.optString("type", TYPE_REMINDER),
                        title = item.optString("title"),
                        city = item.optString("city"),
                        hour = item.optInt("hour", 8).coerceIn(0, 23),
                        minute = item.optInt("minute", 0).coerceIn(0, 59),
                        language = item.optString("language", "en"),
                        enabled = item.optBoolean("enabled", true),
                        category = item.optString("category", "auto"),
                        subtitle = item.optString("subtitle", ""),
                        mealTiming = item.optString("mealTiming", ""),
                        startAt = if (item.has("startAt") && !item.isNull("startAt")) item.optLong("startAt") else null,
                        // All four automation templates are daily. Ignore
                        // any weekday restrictions saved by older versions.
                        days = emptyList()
                    )
                )
            }
        } catch (_: Exception) {
        }
        return result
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
        if (dailyItem.enabled) schedule(context, dailyItem) else cancel(context, dailyItem.id)
    }

    fun delete(context: Context, id: String) {
        persist(context, all(context).filterNot { it.id == id })
        cancel(context, id)
    }

    fun setEnabled(context: Context, id: String, enabled: Boolean) {
        val items = all(context)
        val index = items.indexOfFirst { it.id == id }
        if (index < 0) return
        val updated = items[index].copy(enabled = enabled, days = emptyList())
        items[index] = updated
        persist(context, items)
        if (enabled) schedule(context, updated) else cancel(context, id)
    }

    fun scheduleAll(context: Context) {
        all(context).forEach { item ->
            if (item.enabled) schedule(context, item) else cancel(context, item.id)
        }
    }

    fun schedule(context: Context, item: AutomationItem) {
        AutomationAlarmScheduler.schedule(context, item)
    }


    fun formatDaysLabel(days: List<Int>): String = "Every day"

    fun cancel(context: Context, id: String) {
        AutomationAlarmScheduler.cancel(context, id)
    }

    private fun persist(context: Context, items: List<AutomationItem>) {
        val array = JSONArray()
        items.forEach { item ->
            array.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("type", item.type)
                    put("title", item.title)
                    put("city", item.city)
                    put("hour", item.hour)
                    put("minute", item.minute)
                    put("language", item.language)
                    put("enabled", item.enabled)
                    put("category", item.category)
                    put("subtitle", item.subtitle)
                    if (item.mealTiming.isNotBlank()) {
                        put("mealTiming", item.mealTiming)
                    }
                    if (item.startAt != null) put("startAt", item.startAt)
                }
            )
        }
        DurableJsonStore.write(context, DATA_FILE, array.toString())
    }
}
