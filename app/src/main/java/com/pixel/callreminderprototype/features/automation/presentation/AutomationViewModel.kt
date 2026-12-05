package com.pixel.callreminderprototype.features.automation.presentation

import androidx.lifecycle.viewModelScope
import com.pixel.callreminderprototype.core.presentation.state.RemindoUiState
import com.pixel.callreminderprototype.core.presentation.state.RemindoViewModel
import com.pixel.callreminderprototype.features.automation.domain.model.AutomationItem
import com.pixel.callreminderprototype.features.automation.domain.repository.AutomationRepository
import kotlinx.coroutines.launch

/**
 * Owns transient Automation screen state and delegates all persistence and
 * alarm scheduling to AutomationRepository.
 *
 * Android Context, JSON, SharedPreferences and AlarmManager are deliberately
 * absent from this class.
 */
class AutomationViewModel(
    private val repository: AutomationRepository
) : RemindoViewModel<AutomationFeatureState, AutomationFeatureEvent>(AutomationFeatureState()) {

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            updateUiState { it.copy(automations = RemindoUiState.Loading) }
            try {
                val items = repository.getAll()
                updateUiState { it.copy(automations = RemindoUiState.Success(items)) }
            } catch (_: Exception) {
                updateUiState {
                    it.copy(automations = RemindoUiState.Error("Unable to load automations."))
                }
                sendUiEvent(AutomationFeatureEvent.ShowMessage("Unable to load automations."))
            }
        }
    }

    fun save(item: AutomationItem) {
        val validationMessage = validate(item)
        if (validationMessage != null) {
            emitMessage(validationMessage)
            return
        }
        mutate(
            successMessage = "Automation saved.",
            errorMessage = "Unable to save automation."
        ) {
            repository.save(item.copy(days = emptyList()))
        }
    }

    fun setEnabled(id: String, enabled: Boolean) {
        if (id.isBlank()) {
            emitMessage("Unable to identify this automation.")
            return
        }
        mutate(
            successMessage = if (enabled) "Automation enabled." else "Automation paused.",
            errorMessage = "Unable to update automation."
        ) {
            repository.setEnabled(id, enabled)
        }
    }

    fun delete(id: String) {
        if (id.isBlank()) {
            emitMessage("Unable to identify this automation.")
            return
        }
        mutate(
            successMessage = "Automation deleted.",
            errorMessage = "Unable to delete automation."
        ) {
            repository.delete(id)
        }
    }

    private fun validate(item: AutomationItem): String? {
        if (item.id.isBlank()) return "Unable to identify this automation."
        if (item.type != "REMINDER" && item.type != "WEATHER") {
            return "Choose a supported automation type."
        }
        if (item.hour !in 0..23 || item.minute !in 0..59) {
            return "Choose a valid daily time."
        }
        if (item.type == "WEATHER" && item.city.isBlank()) {
            return "Enter a city for the weather automation."
        }
        if (item.type == "REMINDER" && item.title.isBlank()) {
            return "Enter an automation title."
        }
        return null
    }

    private fun mutate(
        successMessage: String,
        errorMessage: String,
        operation: suspend () -> Unit
    ) {
        viewModelScope.launch {
            try {
                operation()
                val items = repository.getAll()
                updateUiState { it.copy(automations = RemindoUiState.Success(items)) }
                sendUiEvent(AutomationFeatureEvent.ShowMessage(successMessage))
            } catch (_: Exception) {
                sendUiEvent(AutomationFeatureEvent.ShowMessage(errorMessage))
                refresh()
            }
        }
    }

    private fun emitMessage(message: String) {
        viewModelScope.launch {
            sendUiEvent(AutomationFeatureEvent.ShowMessage(message))
        }
    }
}
