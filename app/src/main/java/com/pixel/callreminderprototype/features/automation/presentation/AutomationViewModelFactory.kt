package com.pixel.callreminderprototype.features.automation.presentation

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.pixel.callreminderprototype.features.automation.data.AutomationRepositoryImpl

/** Creates the Automation ViewModel with its data-layer repository adapter. */
class AutomationViewModelFactory(context: Context) : ViewModelProvider.Factory {
    private val appContext = context.applicationContext

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (!modelClass.isAssignableFrom(AutomationViewModel::class.java)) {
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
        return AutomationViewModel(AutomationRepositoryImpl(appContext)) as T
    }
}
