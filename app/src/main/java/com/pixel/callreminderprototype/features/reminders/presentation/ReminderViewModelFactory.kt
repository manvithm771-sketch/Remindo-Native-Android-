package com.pixel.callreminderprototype.features.reminders.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.pixel.callreminderprototype.features.reminders.domain.repository.ReminderRepository

/** Creates the reminder presentation model from its domain repository contract. */
class ReminderViewModelFactory(
    private val repository: ReminderRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (!modelClass.isAssignableFrom(ReminderViewModel::class.java)) {
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
        return ReminderViewModel(repository) as T
    }
}
