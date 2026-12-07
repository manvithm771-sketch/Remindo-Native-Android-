package com.pixel.callreminderprototype.features.profile.presentation

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.pixel.callreminderprototype.features.profile.data.ProfileRepositoryImpl

/** Creates ProfileViewModel with an application-scoped repository adapter. */
class ProfileViewModelFactory(context: Context) : ViewModelProvider.Factory {
    private val appContext = context.applicationContext

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (!modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
        return ProfileViewModel(ProfileRepositoryImpl(appContext)) as T
    }
}
