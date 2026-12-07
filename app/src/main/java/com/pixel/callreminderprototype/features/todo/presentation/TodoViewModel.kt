package com.pixel.callreminderprototype.features.todo.presentation

import androidx.lifecycle.viewModelScope
import com.pixel.callreminderprototype.core.presentation.state.RemindoUiState
import com.pixel.callreminderprototype.core.presentation.state.RemindoViewModel
import com.pixel.callreminderprototype.features.todo.domain.model.TodoItem
import com.pixel.callreminderprototype.features.todo.domain.repository.TodoRepository
import kotlinx.coroutines.launch

/**
 * Owns transient To-do screen state and coordinates repository operations.
 * It does not access Context, JSON, alarms, or Android platform services.
 */
class TodoViewModel(
    private val repository: TodoRepository
) : RemindoViewModel<TodoFeatureState, TodoFeatureEvent>(TodoFeatureState()) {

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            updateUiState { it.copy(todos = RemindoUiState.Loading) }
            try {
                val items = repository.getAll()
                updateUiState { it.copy(todos = RemindoUiState.Success(items)) }
            } catch (_: Exception) {
                updateUiState {
                    it.copy(todos = RemindoUiState.Error("Unable to load tasks."))
                }
                sendUiEvent(TodoFeatureEvent.ShowMessage("Unable to load tasks."))
            }
        }
    }

    fun addTask(title: String, dueAt: Long?) {
        val trimmed = title.trim()
        if (trimmed.isBlank()) {
            emitMessage("Enter a task first.")
            return
        }
        mutate("Unable to add task.") { repository.add(trimmed, dueAt) }
    }

    fun markCompleted(id: String) {
        if (!isTaskEligibleForOutcome(id)) return
        mutate("Unable to update task.") { repository.markCompleted(id) }
    }

    fun markMissed(id: String) {
        if (!isTaskEligibleForOutcome(id)) return
        mutate("Unable to update task.") { repository.markMissed(id) }
    }

    fun updateTitle(id: String, title: String) {
        val trimmed = title.trim()
        if (trimmed.isBlank()) {
            emitMessage("Enter a task first.")
            return
        }
        mutate("Unable to update task.") { repository.updateTitle(id, trimmed) }
    }

    fun deleteTask(id: String) {
        mutate("Unable to delete task.") { repository.delete(id) }
    }

    fun clearCompleted() {
        mutate("Unable to clear completed tasks.") { repository.clearCompleted() }
    }

    private fun isTaskEligibleForOutcome(id: String): Boolean {
        val items = (uiState.value.todos as? RemindoUiState.Success)?.data.orEmpty()
        val item: TodoItem = items.firstOrNull { it.id == id } ?: return false
        val taskDay = todoStartOfDay(item.dueAt ?: item.createdAt)
        val today = todoStartOfDay(System.currentTimeMillis())
        if (taskDay > today) {
            emitMessage("This task is not due yet.")
            return false
        }
        return true
    }

    private fun mutate(
        errorMessage: String,
        operation: suspend () -> Unit
    ) {
        viewModelScope.launch {
            try {
                operation()
                val items = repository.getAll()
                updateUiState { it.copy(todos = RemindoUiState.Success(items)) }
            } catch (_: Exception) {
                sendUiEvent(TodoFeatureEvent.ShowMessage(errorMessage))
                refresh()
            }
        }
    }

    private fun emitMessage(message: String) {
        viewModelScope.launch {
            sendUiEvent(TodoFeatureEvent.ShowMessage(message))
        }
    }
}
