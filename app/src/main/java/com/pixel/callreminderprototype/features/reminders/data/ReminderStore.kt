package com.pixel.callreminderprototype.features.reminders.data

import com.pixel.callreminderprototype.data.local.DurableJsonStore
import com.pixel.callreminderprototype.platform.alarm.ReminderAlarmScheduler
import com.pixel.callreminderprototype.features.reminders.domain.model.ReminderItem

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

object ReminderStore {
    private const val PREFS = "pixel_call_reminders"
    private const val KEY_ITEMS = "items"
    private const val DATA_FILE = "reminders"

    fun all(context: Context): MutableList<ReminderItem> {
        if (!DurableJsonStore.exists(context, DATA_FILE)) {
            val legacy = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(KEY_ITEMS, "[]") ?: "[]"
            if (legacy != "[]") DurableJsonStore.write(context, DATA_FILE, legacy)
        }
        val raw = DurableJsonStore.read(context, DATA_FILE, "[]")
        val result = mutableListOf<ReminderItem>()
        try {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val o = array.getJSONObject(i)
                result.add(ReminderItem(
                    o.optString("id"),
                    o.optString("title"),
                    o.optLong("timeMillis"),
                    o.optString("language", "en"),
                    o.optString("repeat", "None"),
                    o.optBoolean("enabled", true),
                    o.optString("description", ""),
                    if (o.has("completedOccurrenceAt") && !o.isNull("completedOccurrenceAt")) o.optLong("completedOccurrenceAt") else null,
                    o.optBoolean("hiddenFromHome", false),
                    if (o.has("startAt") && !o.isNull("startAt")) o.optLong("startAt") else null
                ))
            }
        } catch (_: Exception) { }
        return result
    }

    fun saveAll(context: Context, items: List<ReminderItem>) {
        val array = JSONArray()
        items.forEach { item ->
            array.put(JSONObject().apply {
                put("id", item.id)
                put("title", item.title)
                put("timeMillis", item.timeMillis)
                put("language", item.language)
                put("repeat", item.repeat)
                put("enabled", item.enabled)
                put("description", item.description)
                if (item.completedOccurrenceAt != null) put("completedOccurrenceAt", item.completedOccurrenceAt)
                put("hiddenFromHome", item.hiddenFromHome)
                if (item.startAt != null) put("startAt", item.startAt)
            })
        }
        DurableJsonStore.write(context, DATA_FILE, array.toString())
    }

    fun save(context: Context, item: ReminderItem) {
        val items = all(context)
        val index = items.indexOfFirst { it.id == item.id }
        if (index >= 0) items[index] = item else items.add(item)
        saveAll(context, items)
        if (item.enabled) schedule(context, item) else cancel(context, item.id)
    }

    fun markOccurrenceCompleted(context: Context, id: String, occurrenceTimeMillis: Long) {
        val items = all(context)
        val index = items.indexOfFirst { it.id == id }
        if (index < 0) return
        items[index] = items[index].copy(completedOccurrenceAt = occurrenceTimeMillis)
        saveAll(context, items)
        android.util.Log.i("ReminderStore", "Marked reminder occurrence completed id=$id")
    }

    fun hideFromHome(context: Context, id: String) {
        val items = all(context)
        val index = items.indexOfFirst { it.id == id }
        if (index < 0) return
        items[index] = items[index].copy(hiddenFromHome = true)
        saveAll(context, items)
    }

    fun delete(context: Context, id: String) {
        saveAll(context, all(context).filterNot { it.id == id })
        cancel(context, id)
    }

    fun setEnabled(context: Context, id: String, enabled: Boolean) {
        val items = all(context)
        val index = items.indexOfFirst { it.id == id }
        if (index < 0) return
        val updated = items[index].copy(enabled = enabled)
        items[index] = updated
        saveAll(context, items)
        if (enabled) schedule(context, updated) else cancel(context, id)
    }

    fun scheduleAll(context: Context) {
        all(context).filter { it.enabled }.forEach {
            schedule(context, it)
        }
    }

    fun schedule(context: Context, item: ReminderItem) {
        ReminderAlarmScheduler.schedule(context, item)
    }

    fun cancel(context: Context, id: String) {
        ReminderAlarmScheduler.cancel(context, id)
    }
}
