package com.pixel.callreminderprototype.features.reminders.presentation

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.pixel.callreminderprototype.features.reminders.data.ReminderRepositoryImpl

class ReminderViewModelFactory(context: Context) : ViewModelProvider.Factory {
    private val appContext = context.applicationContext

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (!modelClass.isAssignableFrom(ReminderViewModel::class.java)) {
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
        return ReminderViewModel(ReminderRepositoryImpl(appContext)) as T
    }
}
