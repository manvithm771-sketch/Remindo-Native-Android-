package com.pixel.callreminderprototype.features.weather.presentation

import com.pixel.callreminderprototype.core.presentation.state.RemindoUiState
import com.pixel.callreminderprototype.features.weather.domain.model.DetailedWeather
import com.pixel.callreminderprototype.features.weather.domain.model.WeatherSettings

/** Immutable state for Weather settings and forecast presentation. */
data class WeatherFeatureState(
    val settings: RemindoUiState<WeatherSettings> = RemindoUiState.Loading,
    val forecast: RemindoUiState<DetailedWeather> = RemindoUiState.Loading,
    val isSaving: Boolean = false
)

/** One-time effects emitted by WeatherViewModel. */
sealed interface WeatherFeatureEvent {
    data class ShowMessage(val message: String) : WeatherFeatureEvent
}
