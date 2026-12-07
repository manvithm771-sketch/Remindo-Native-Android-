package com.pixel.callreminderprototype.features.automation.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.pixel.callreminderprototype.features.automation.domain.repository.AutomationRepository

/** Creates the Automation presentation model from its domain repository contract. */
class AutomationViewModelFactory(
    private val repository: AutomationRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (!modelClass.isAssignableFrom(AutomationViewModel::class.java)) {
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
        return AutomationViewModel(repository) as T
    }
}
