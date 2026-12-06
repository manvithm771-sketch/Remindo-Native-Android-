package com.pixel.callreminderprototype.features.automation.data

import com.pixel.callreminderprototype.features.automation.domain.model.AutomationItem
import org.json.JSONArray
import org.json.JSONObject

/** Single JSON contract for automation records shared by persistence and the legacy bridge. */
internal object AutomationJsonCodec {
    fun decodeArray(raw: String): List<AutomationItem> = try {
        decodeArrayStrict(raw)
    } catch (_: Exception) {
        // Preserve the existing store contract: malformed documents read as an empty list.
        emptyList()
    }

    /** Strict variant for bridge calls, where malformed input must return an error. */
    fun decodeArrayStrict(raw: String): List<AutomationItem> {
        val array = JSONArray(raw)
        return buildList {
            for (index in 0 until array.length()) add(decode(array.getJSONObject(index)))
        }
    }

    fun decode(json: JSONObject): AutomationItem {
        val days = mutableListOf<Int>()
        val dayArray = json.optJSONArray("days")
        if (dayArray != null) {
            for (index in 0 until dayArray.length()) {
                val day = dayArray.optInt(index, -1)
                if (day in 0..6 && day !in days) days.add(day)
            }
        }
        return AutomationItem(
            id = json.optString("id"),
            type = json.optString("type", AutomationStore.TYPE_REMINDER),
            title = json.optString("title"),
            city = json.optString("city"),
            hour = json.optInt("hour", 8).coerceIn(0, 23),
            minute = json.optInt("minute", 0).coerceIn(0, 59),
            language = json.optString("language", "en"),
            enabled = json.optBoolean("enabled", true),
            category = json.optString("category", "auto"),
            subtitle = json.optString("subtitle", ""),
            mealTiming = json.optString("mealTiming", ""),
            days = days,
            startAt = json.optionalLong("startAt")
        )
    }

    fun encode(item: AutomationItem): JSONObject = JSONObject().apply {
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
        put("mealTiming", item.mealTiming)
        put("days", JSONArray(item.days))
        if (item.startAt != null) put("startAt", item.startAt)
    }

    fun encodeArray(items: List<AutomationItem>): String =
        JSONArray().also { array -> items.forEach { array.put(encode(it)) } }.toString()

    /** Preserves the historical durable-file shape (no days key; blank mealTiming omitted). */
    fun encodeStoredArray(items: List<AutomationItem>): String =
        JSONArray().also { array ->
            items.forEach { item ->
                array.put(encode(item).apply {
                    remove("days")
                    if (item.mealTiming.isBlank()) remove("mealTiming")
                })
            }
        }.toString()

    private fun JSONObject.optionalLong(key: String): Long? =
        if (has(key) && !isNull(key)) optLong(key) else null
}
