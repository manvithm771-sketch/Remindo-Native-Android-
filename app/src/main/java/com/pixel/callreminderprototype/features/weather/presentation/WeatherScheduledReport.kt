package com.pixel.callreminderprototype.features.weather.presentation

/**
 * Weather-owned presentation projection of a scheduled weather automation.
 *
 * The navigation/application boundary maps automation records into this type;
 * the Weather UI does not depend on the Automation feature's model or ViewModel.
 */
data class WeatherScheduledReport(
    val id: String,
    val city: String,
    val hour: Int,
    val minute: Int,
    val days: List<Int>,
    val enabled: Boolean
)
