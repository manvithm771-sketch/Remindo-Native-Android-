package com.pixel.callreminderprototype.features.weather.presentation

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.pixel.callreminderprototype.features.weather.data.WeatherRepositoryImpl

/** Creates the Weather ViewModel with the Android data-layer repository. */
class WeatherViewModelFactory(context: Context) : ViewModelProvider.Factory {
    private val appContext = context.applicationContext

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (!modelClass.isAssignableFrom(WeatherViewModel::class.java)) {
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
        return WeatherViewModel(WeatherRepositoryImpl(appContext)) as T
    }
}
