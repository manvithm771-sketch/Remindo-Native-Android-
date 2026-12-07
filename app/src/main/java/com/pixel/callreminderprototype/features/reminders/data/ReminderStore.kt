package com.pixel.callreminderprototype.features.reminders.data

import com.pixel.callreminderprototype.core.data.local.DurableJsonStore
import com.pixel.callreminderprototype.platform.alarm.ReminderAlarmScheduler
import com.pixel.callreminderprototype.features.reminders.domain.model.ReminderItem
import com.pixel.callreminderprototype.features.reminders.domain.ReminderCompletionPolicy

import android.content.Context
import java.util.Calendar

object ReminderStore {
    private const val PREFS = "pixel_call_reminders"
    private const val KEY_ITEMS = "items"
    private const val DATA_FILE = "reminders"

    fun all(context: Context): MutableList<ReminderItem> {
        val raw = DurableJsonStore.readWithLegacyPreferences(
            context = context,
            name = DATA_FILE,
            legacyPreferencesName = PREFS,
            legacyKey = KEY_ITEMS
        )
        return ReminderJsonCodec.decodeArray(raw).toMutableList()
    }

    fun saveAll(context: Context, items: List<ReminderItem>) {
        DurableJsonStore.write(context, DATA_FILE, ReminderJsonCodec.encodeArray(items))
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
        val currentCompletion = items[index].completedOccurrenceAt
        if (!ReminderCompletionPolicy.shouldApply(currentCompletion, occurrenceTimeMillis)) return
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
        all(context).forEach { item ->
            if (item.enabled) schedule(context, item) else cancel(context, item.id)
        }
    }

    fun schedule(context: Context, item: ReminderItem) {
        ReminderAlarmScheduler.schedule(context, item)
    }

    fun cancel(context: Context, id: String) {
        ReminderAlarmScheduler.cancel(context, id)
    }
}
