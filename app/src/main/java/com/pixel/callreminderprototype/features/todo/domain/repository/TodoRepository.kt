package com.pixel.callreminderprototype.features.todo.domain.repository

import com.pixel.callreminderprototype.features.todo.domain.model.TodoItem

/**
 * Domain-facing contract for To-do persistence and mutations.
 *
 * Callers depend on this interface rather than Android Context or TodoStore.
 */
interface TodoRepository {
    suspend fun getAll(): List<TodoItem>
    suspend fun replaceAll(items: List<TodoItem>)
    suspend fun add(title: String, dueAt: Long? = null)
    suspend fun markCompleted(id: String)
    suspend fun markMissed(id: String)
    suspend fun updateTitle(id: String, title: String)
    suspend fun delete(id: String)
    suspend fun clearCompleted()
}
