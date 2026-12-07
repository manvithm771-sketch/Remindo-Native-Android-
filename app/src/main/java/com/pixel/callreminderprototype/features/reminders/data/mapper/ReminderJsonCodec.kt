package com.pixel.callreminderprototype.features.reminders.data.mapper

import com.pixel.callreminderprototype.features.reminders.domain.model.ReminderItem
import org.json.JSONArray
import org.json.JSONObject

/** Maps reminder records between the domain model and their durable JSON representation. */
internal object ReminderJsonCodec {
    fun decodeArray(raw: String): List<ReminderItem> = try {
        decodeArrayStrict(raw)
    } catch (_: Exception) {
        // Preserve the existing store contract: malformed documents read as an empty list.
        emptyList()
    }

    /** Strict variant for callers that need malformed JSON to be surfaced as an error. */
    fun decodeArrayStrict(raw: String): List<ReminderItem> {
        val array = JSONArray(raw)
        return buildList {
            for (index in 0 until array.length()) add(decode(array.getJSONObject(index)))
        }
    }

    fun decode(json: JSONObject): ReminderItem = ReminderItem(
        id = json.optString("id"),
        title = json.optString("title"),
        timeMillis = json.optLong("timeMillis"),
        language = json.optString("language", "en"),
        repeat = json.optString("repeat", "None"),
        enabled = json.optBoolean("enabled", true),
        description = json.optString("description", ""),
        completedOccurrenceAt = json.optionalLong("completedOccurrenceAt"),
        hiddenFromHome = json.optBoolean("hiddenFromHome", false),
        startAt = json.optionalLong("startAt")
    )

    fun encode(item: ReminderItem): JSONObject = JSONObject().apply {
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
    }

    fun encodeArray(items: List<ReminderItem>): String =
        JSONArray().also { array -> items.forEach { array.put(encode(it)) } }.toString()

    private fun JSONObject.optionalLong(key: String): Long? =
        if (has(key) && !isNull(key)) optLong(key) else null
}
