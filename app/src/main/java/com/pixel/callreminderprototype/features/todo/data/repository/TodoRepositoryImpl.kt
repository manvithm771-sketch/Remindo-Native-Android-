package com.pixel.callreminderprototype.features.todo.data.repository

import com.pixel.callreminderprototype.features.todo.data.local.TodoLocalDataSource

import android.content.Context
import com.pixel.callreminderprototype.features.todo.domain.model.TodoItem
import com.pixel.callreminderprototype.features.todo.domain.repository.TodoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Adapter around the established TodoLocalDataSource.
 *
 * The store and its JSON/legacy SharedPreferences migration remain the
 * persistence source of truth during the Compose migration.
 */
class TodoRepositoryImpl(context: Context) : TodoRepository {
    private val appContext = context.applicationContext

    override suspend fun getAll(): List<TodoItem> = withContext(Dispatchers.IO) {
        TodoLocalDataSource.all(appContext).toList()
    }

    override suspend fun replaceAll(items: List<TodoItem>) {
        withContext(Dispatchers.IO) {
            val normalized = items.filter { it.id.isNotBlank() && it.title.isNotBlank() }
                .map { it.copy(id = it.id.trim(), title = it.title.trim()) }
            TodoLocalDataSource.saveAll(appContext, normalized)
        }
    }

    override suspend fun add(title: String, dueAt: Long?) {
        withContext(Dispatchers.IO) {
            TodoLocalDataSource.add(appContext, title, dueAt)
        }
    }

    override suspend fun markCompleted(id: String) {
        withContext(Dispatchers.IO) {
            TodoLocalDataSource.markCompleted(appContext, id)
        }
    }

    override suspend fun markMissed(id: String) {
        withContext(Dispatchers.IO) {
            TodoLocalDataSource.markMissed(appContext, id)
        }
    }

    override suspend fun updateTitle(id: String, title: String) {
        withContext(Dispatchers.IO) {
            TodoLocalDataSource.updateTitle(appContext, id, title)
        }
    }

    override suspend fun delete(id: String) {
        withContext(Dispatchers.IO) {
            TodoLocalDataSource.delete(appContext, id)
        }
    }

    override suspend fun clearCompleted() {
        withContext(Dispatchers.IO) {
            TodoLocalDataSource.clearCompleted(appContext)
        }
    }
}
