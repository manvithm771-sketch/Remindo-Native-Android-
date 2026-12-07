package com.pixel.callreminderprototype.features.todo.data.mapper

import com.pixel.callreminderprototype.features.todo.domain.model.TodoItem
import org.json.JSONArray
import org.json.JSONObject

/** Single JSON contract for to-do records shared by persistence and the legacy bridge. */
internal object TodoJsonCodec {
    fun decodeArray(raw: String): List<TodoItem> = try {
        decodeArrayStrict(raw)
    } catch (_: Exception) {
        // Preserve the existing store contract: malformed documents read as an empty list.
        emptyList()
    }

    /** Strict variant for bridge calls, where malformed input must return an error. */
    fun decodeArrayStrict(raw: String): List<TodoItem> {
        val array = JSONArray(raw)
        return buildList {
            for (index in 0 until array.length()) add(decode(array.getJSONObject(index)))
        }
    }

    fun decode(json: JSONObject, defaultCreatedAt: Long = System.currentTimeMillis()): TodoItem = TodoItem(
        id = json.optString("id"),
        title = json.optString("title"),
        completed = json.optBoolean("completed", false),
        createdAt = json.optLong("createdAt", defaultCreatedAt),
        dueAt = json.optionalLong("dueAt"),
        missed = json.optBoolean("missed", false)
    )

    fun encode(item: TodoItem): JSONObject = JSONObject().apply {
        put("id", item.id)
        put("title", item.title)
        put("completed", item.completed)
        put("createdAt", item.createdAt)
        if (item.dueAt != null) put("dueAt", item.dueAt)
        put("missed", item.missed)
    }

    fun encodeArray(items: List<TodoItem>): String =
        JSONArray().also { array -> items.forEach { array.put(encode(it)) } }.toString()

    private fun JSONObject.optionalLong(key: String): Long? =
        if (has(key) && !isNull(key)) optLong(key) else null
}
