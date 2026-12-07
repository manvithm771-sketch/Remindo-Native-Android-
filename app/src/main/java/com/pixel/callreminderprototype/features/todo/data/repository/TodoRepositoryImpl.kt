package com.pixel.callreminderprototype.features.todo.data.repository

import com.pixel.callreminderprototype.features.todo.data.local.TodoStore

import android.content.Context
import com.pixel.callreminderprototype.features.todo.data.TodoStore
import com.pixel.callreminderprototype.features.todo.domain.model.TodoItem
import com.pixel.callreminderprototype.features.todo.domain.repository.TodoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Adapter around the established TodoStore.
 *
 * The store and its JSON/legacy SharedPreferences migration remain the
 * persistence source of truth during the Compose migration.
 */
class TodoRepositoryImpl(context: Context) : TodoRepository {
    private val appContext = context.applicationContext

    override suspend fun getAll(): List<TodoItem> = withContext(Dispatchers.IO) {
        TodoStore.all(appContext).toList()
    }

    override suspend fun replaceAll(items: List<TodoItem>) {
        withContext(Dispatchers.IO) {
            val normalized = items.filter { it.id.isNotBlank() && it.title.isNotBlank() }
                .map { it.copy(id = it.id.trim(), title = it.title.trim()) }
            TodoStore.saveAll(appContext, normalized)
        }
    }

    override suspend fun add(title: String, dueAt: Long?) {
        withContext(Dispatchers.IO) {
            TodoStore.add(appContext, title, dueAt)
        }
    }

    override suspend fun markCompleted(id: String) {
        withContext(Dispatchers.IO) {
            TodoStore.markCompleted(appContext, id)
        }
    }

    override suspend fun markMissed(id: String) {
        withContext(Dispatchers.IO) {
            TodoStore.markMissed(appContext, id)
        }
    }

    override suspend fun updateTitle(id: String, title: String) {
        withContext(Dispatchers.IO) {
            TodoStore.updateTitle(appContext, id, title)
        }
    }

    override suspend fun delete(id: String) {
        withContext(Dispatchers.IO) {
            TodoStore.delete(appContext, id)
        }
    }

    override suspend fun clearCompleted() {
        withContext(Dispatchers.IO) {
            TodoStore.clearCompleted(appContext)
        }
    }
}
