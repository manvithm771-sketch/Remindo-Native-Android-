package com.pixel.callreminderprototype.features.reminders.presentation

import androidx.lifecycle.viewModelScope
import com.pixel.callreminderprototype.core.presentation.state.RemindoUiState
import com.pixel.callreminderprototype.core.presentation.state.RemindoViewModel
import com.pixel.callreminderprototype.features.reminders.domain.model.ReminderItem
import com.pixel.callreminderprototype.features.reminders.domain.repository.ReminderRepository
import kotlinx.coroutines.launch

/** Owns reminder feature state and delegates persistence/scheduling to its repository. */
class ReminderViewModel(
    private val repository: ReminderRepository
) : RemindoViewModel<ReminderFeatureState, ReminderFeatureEvent>(ReminderFeatureState()) {

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            updateUiState { it.copy(reminders = RemindoUiState.Loading) }
            try {
                val reminders = repository.getAll()
                updateUiState { it.copy(reminders = RemindoUiState.Success(reminders)) }
            } catch (_: Exception) {
                updateUiState { it.copy(reminders = RemindoUiState.Error("Unable to load reminders.")) }
                sendUiEvent(ReminderFeatureEvent.ShowMessage("Unable to load reminders."))
            }
        }
    }

    fun save(item: ReminderItem) {
        if (item.title.isBlank()) {
            emitMessage("Enter a reminder name.")
            return
        }
        if (item.description.isBlank()) {
            emitMessage("Enter what you want to be reminded about.")
            return
        }
        if (item.timeMillis < System.currentTimeMillis() + 60_000L) {
            emitMessage("Choose a time in the next minute or later.")
            return
        }
        mutate("Unable to save reminder.") { repository.save(item) }
    }

    fun setEnabled(id: String, enabled: Boolean) {
        mutate("Unable to update reminder.") { repository.setEnabled(id, enabled) }
    }

    fun delete(id: String) {
        mutate("Unable to delete reminder.") { repository.delete(id) }
    }

    private fun mutate(message: String, operation: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                operation()
                val reminders = repository.getAll()
                updateUiState { it.copy(reminders = RemindoUiState.Success(reminders)) }
                sendUiEvent(ReminderFeatureEvent.ShowMessage("Reminder updated."))
            } catch (_: Exception) {
                sendUiEvent(ReminderFeatureEvent.ShowMessage(message))
                refresh()
            }
        }
    }

    private fun emitMessage(message: String) {
        viewModelScope.launch { sendUiEvent(ReminderFeatureEvent.ShowMessage(message)) }
    }
}
