package com.pixel.callreminderprototype.features.weather.presentation

import androidx.lifecycle.viewModelScope
import com.pixel.callreminderprototype.core.presentation.state.RemindoUiState
import com.pixel.callreminderprototype.core.presentation.state.RemindoViewModel
import com.pixel.callreminderprototype.features.weather.domain.model.WeatherSettings
import com.pixel.callreminderprototype.features.weather.domain.repository.WeatherRepository
import kotlinx.coroutines.launch

/**
 * Owns Weather screen state and delegates settings, forecast and alarm updates
 * to WeatherRepository. No Android or transport APIs cross this boundary.
 */
class WeatherViewModel(
    private val repository: WeatherRepository
) : RemindoViewModel<WeatherFeatureState, WeatherFeatureEvent>(WeatherFeatureState()) {

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            updateUiState {
                it.copy(
                    settings = if (it.settings is RemindoUiState.Success) it.settings else RemindoUiState.Loading,
                    forecast = if (it.forecast is RemindoUiState.Success) it.forecast else RemindoUiState.Loading
                )
            }
            try {
                val settings = repository.getSettings()
                updateUiState { it.copy(settings = RemindoUiState.Success(settings)) }
                loadForecast(settings.city)
            } catch (_: Exception) {
                updateUiState {
                    it.copy(
                        settings = RemindoUiState.Error("Unable to load weather settings."),
                        forecast = RemindoUiState.Error("Weather settings are unavailable.")
                    )
                }
                sendUiEvent(WeatherFeatureEvent.ShowMessage("Unable to load weather settings."))
            }
        }
    }

    fun saveSettings(city: String, language: String, enabled: Boolean) {
        val normalizedCity = city.trim()
        val normalizedLanguage = language.trim().ifBlank { "en" }
        if (enabled && normalizedCity.isBlank()) {
            emitMessage("Enter a city before enabling weather reminders.")
            return
        }

        viewModelScope.launch {
            updateUiState { it.copy(isSaving = true) }
            try {
                val settings = WeatherSettings(
                    city = normalizedCity,
                    language = normalizedLanguage,
                    enabled = enabled
                )
                repository.saveSettings(settings)
                updateUiState {
                    it.copy(
                        settings = RemindoUiState.Success(settings),
                        isSaving = false
                    )
                }
                loadForecast(settings.city)
                sendUiEvent(WeatherFeatureEvent.ShowMessage("Weather settings saved."))
            } catch (_: Exception) {
                updateUiState { it.copy(isSaving = false) }
                sendUiEvent(WeatherFeatureEvent.ShowMessage("Unable to save weather settings."))
            }
        }
    }

    fun retryForecast() {
        val settings = (uiState.value.settings as? RemindoUiState.Success)?.data
        if (settings == null || settings.city.isBlank()) {
            refresh()
        } else {
            viewModelScope.launch {
                loadForecast(settings.city)
            }
        }
    }

    private suspend fun loadForecast(city: String) {
        if (city.isBlank()) {
            updateUiState { it.copy(forecast = RemindoUiState.Error("Add a city to view its forecast.")) }
            return
        }
        updateUiState { it.copy(forecast = RemindoUiState.Loading) }
        try {
            val weather = repository.getDetailedWeather(city)
            updateUiState { it.copy(forecast = RemindoUiState.Success(weather)) }
        } catch (_: Exception) {
            updateUiState {
                it.copy(forecast = RemindoUiState.Error("Unable to load the forecast. Check the city and connection, then retry."))
            }
            sendUiEvent(WeatherFeatureEvent.ShowMessage("Unable to load the weather forecast."))
        }
    }

    private fun emitMessage(message: String) {
        viewModelScope.launch {
            sendUiEvent(WeatherFeatureEvent.ShowMessage(message))
        }
    }
}
