package com.pixel.callreminderprototype.features.reminders.presentation

import com.pixel.callreminderprototype.core.presentation.state.RemindoUiState
import com.pixel.callreminderprototype.features.reminders.domain.model.ReminderItem

data class ReminderFeatureState(
    val reminders: RemindoUiState<List<ReminderItem>> = RemindoUiState.Loading
)

sealed interface ReminderFeatureEvent {
    data class ShowMessage(val message: String) : ReminderFeatureEvent
}
