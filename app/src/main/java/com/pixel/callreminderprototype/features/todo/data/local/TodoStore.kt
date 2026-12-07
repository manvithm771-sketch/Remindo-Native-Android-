package com.pixel.callreminderprototype.features.todo.data.local

import com.pixel.callreminderprototype.features.todo.data.mapper.TodoJsonCodec

import com.pixel.callreminderprototype.core.data.local.DurableJsonStore
import com.pixel.callreminderprototype.features.todo.domain.model.TodoItem

import android.content.Context
import java.util.UUID

object TodoLocalDataSource {
    private const val PREFS = "pixel_call_todos"
    private const val KEY_ITEMS = "items"
    private const val DATA_FILE = "todos"

    fun all(context: Context): MutableList<TodoItem> {
        // One-time migration from the previous SharedPreferences store.
        val raw = DurableJsonStore.readWithLegacyPreferences(
            context = context,
            name = DATA_FILE,
            legacyPreferencesName = PREFS,
            legacyKey = KEY_ITEMS
        )
        return TodoJsonCodec.decodeArray(raw).toMutableList()
    }

    fun saveAll(context: Context, items: List<TodoItem>) {
        DurableJsonStore.write(context, DATA_FILE, TodoJsonCodec.encodeArray(items))
    }

    fun add(context: Context, title: String, dueAt: Long? = null) {
        val trimmed = title.trim()
        if (trimmed.isBlank()) return
        val items = all(context)
        val now = System.currentTimeMillis()
        items.add(
            0,
            TodoItem(
                id = UUID.randomUUID().toString(),
                title = trimmed,
                completed = false,
                createdAt = now,
                dueAt = dueAt
            )
        )
        saveAll(context, items)
    }

    fun toggle(context: Context, id: String) {
        val items = all(context).map {
            if (it.id == id) it.copy(completed = !it.completed) else it
        }
        saveAll(context, items)
    }

    fun updateTitle(context: Context, id: String, title: String) {
        val trimmed = title.trim()
        if (trimmed.isBlank()) return
        val items = all(context).map {
            if (it.id == id) it.copy(title = trimmed) else it
        }
        saveAll(context, items)
    }

    fun delete(context: Context, id: String) {
        saveAll(context, all(context).filterNot { it.id == id })
    }

    fun clearCompleted(context: Context) {
        saveAll(context, all(context).filterNot { it.completed })
    }

    fun markCompleted(context: Context, id: String) {
        val items = all(context).map {
            if (it.id == id) it.copy(completed = true) else it
        }
        saveAll(context, items)
    }

    fun markMissed(context: Context, id: String) {
        val missedTime = System.currentTimeMillis() - 36 * 3600 * 1000L
        val items = all(context).map {
            if (it.id == id) {
                it.copy(
                    completed = false,
                    missed = true,
                    createdAt = missedTime,
                    dueAt = if (it.dueAt != null) missedTime else null
                )
            } else {
                it
            }
        }
        saveAll(context, items)
    }
}
