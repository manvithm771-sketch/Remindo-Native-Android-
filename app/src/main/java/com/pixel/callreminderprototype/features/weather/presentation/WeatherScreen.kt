package com.pixel.callreminderprototype.features.weather.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pixel.callreminderprototype.core.designsystem.components.NativeBrushStrokeRow
import com.pixel.callreminderprototype.core.designsystem.components.RemindoButton
import com.pixel.callreminderprototype.core.designsystem.components.RemindoButtonStyle
import com.pixel.callreminderprototype.core.presentation.state.RemindoUiState
import com.pixel.callreminderprototype.features.weather.domain.model.DetailedWeather
import com.pixel.callreminderprototype.features.weather.domain.model.WeatherSettings
import com.pixel.callreminderprototype.features.automation.presentation.AutomationViewModel
import com.pixel.callreminderprototype.features.automation.domain.model.AutomationItem
import java.text.DateFormat
import java.util.Calendar

/** Native Weather settings and forecast screen. */
@Composable
fun WeatherScreen(
    viewModel: WeatherViewModel,
    automationViewModel: AutomationViewModel,
    onAddWeatherReport: () -> Unit,
    onEditWeatherReport: (AutomationItem) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val automationState by automationViewModel.uiState.collectAsStateWithLifecycle()
    val weatherAutomations = (automationState.automations as? RemindoUiState.Success)?.data
        ?.filter { it.type == "WEATHER" }
        ?.sortedWith(compareBy<com.pixel.callreminderprototype.features.automation.domain.model.AutomationItem> { it.hour }.thenBy { it.minute })
        .orEmpty()
    val settings = (state.settings as? RemindoUiState.Success)?.data
    var city by remember(settings) { mutableStateOf(settings?.city.orEmpty()) }
    var language by remember(settings) { mutableStateOf(settings?.language ?: "en") }
    var enabled by remember(settings) { mutableStateOf(settings?.enabled ?: false) }
    var cityDialogOpen by remember { mutableStateOf(false) }
    var cityDialogInput by remember(settings) { mutableStateOf(settings?.city.orEmpty()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Weather", style = MaterialTheme.typography.headlineMedium)
            TextButton(onClick = viewModel::retryForecast) { Text("Refresh") }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Current city: ${settings?.city?.takeIf { it.isNotBlank() } ?: "Bengaluru"}",
                style = MaterialTheme.typography.titleMedium
            )
            TextButton(onClick = {
                cityDialogInput = settings?.city.orEmpty()
                cityDialogOpen = true
            }) { Text("Change city") }
        }
        Text(
            "Set your city and weather reminder preferences.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Weather settings", style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("City") },
                    placeholder = { Text("Enter city name") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = language,
                    onValueChange = { language = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Speech language code") },
                    placeholder = { Text("en") },
                    supportingText = { Text("Keep the language code used by your existing weather voice settings.") },
                    singleLine = true
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Daily weather reminder", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Schedule the existing daily weather call.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Switch(checked = enabled, onCheckedChange = { enabled = it })
                }
                RemindoButton(
                    label = if (state.isSaving) "Saving…" else "Save settings",
                    onClick = { viewModel.saveSettings(city, language, enabled) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.isSaving
                )
                if (state.isSaving) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                }
            }
        }

        RemindoButton(
            label = "Add Weather Report",
            onClick = onAddWeatherReport,
            modifier = Modifier.fillMaxWidth()
        )

        if (weatherAutomations.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            Text("Scheduled Weather Reports", style = MaterialTheme.typography.titleLarge)
            weatherAutomations.forEachIndexed { index, item ->
                val time = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, item.hour)
                    set(Calendar.MINUTE, item.minute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.time
                val timeLabel = DateFormat.getTimeInstance(DateFormat.SHORT).format(time)
                val dayLabel = item.days.takeIf { it.isNotEmpty() }?.joinToString(", ") ?: "Every day"
                NativeBrushStrokeRow(
                    index = index,
                    title = "Weather Report ${item.city}",
                    subtitle = "$dayLabel\n$timeLabel",
                    showSerialNumber = false,
                    topRightLabel = if (item.enabled) null else "Paused",
                    onClick = { onEditWeatherReport(item) }
                )
            }
        }
        when (val forecast = state.forecast) {
            RemindoUiState.Loading -> {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator()
                        Spacer(Modifier.width(14.dp))
                        Text("Loading weather forecast…")
                    }
                }
            }
            is RemindoUiState.Error -> {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Forecast unavailable", style = MaterialTheme.typography.titleMedium)
                        Text(forecast.message, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        RemindoButton(
                            label = "Retry",
                            onClick = viewModel::retryForecast,
                            style = RemindoButtonStyle.Secondary
                        )
                    }
                }
            }
            is RemindoUiState.Success -> WeatherForecastCard(forecast.data)
        }
    }

    if (cityDialogOpen) {
        AlertDialog(
            onDismissRequest = { cityDialogOpen = false },
            title = { Text("Change city") },
            text = {
                OutlinedTextField(
                    value = cityDialogInput,
                    onValueChange = { cityDialogInput = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("City") },
                    placeholder = { Text("Enter city (e.g. Bengaluru)") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    enabled = cityDialogInput.trim().isNotEmpty() && !state.isSaving,
                    onClick = {
                        val nextCity = cityDialogInput.trim()
                        city = nextCity
                        viewModel.saveSettings(
                            city = nextCity,
                            language = settings?.language ?: language,
                            enabled = settings?.enabled ?: enabled
                        )
                        cityDialogOpen = false
                    }
                ) { Text("Save city") }
            },
            dismissButton = {
                TextButton(onClick = { cityDialogOpen = false }) { Text("Cancel") }
            }
        )
    }

}

@Composable
private fun WeatherForecastCard(weather: DetailedWeather) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = listOf(weather.city, weather.country).filter { it.isNotBlank() }.joinToString(", "),
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = "${weather.temperatureC}°C",
                style = MaterialTheme.typography.displayMedium
            )
            Text(weather.condition.replaceFirstChar { it.uppercase() })
            Text(
                "Feels like ${weather.feelsLikeC}°C",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                WeatherMetric("High", "${weather.highC}°C")
                WeatherMetric("Low", "${weather.lowC}°C")
                WeatherMetric("Rain", "${weather.rainChancePercent}%")
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                WeatherMetric("Humidity", "${weather.humidityPercent}%")
                WeatherMetric("Wind", "${weather.windKmh} km/h")
            }
            Text("Sunrise  ${weather.sunrise}     Sunset  ${weather.sunset}")
            if (weather.hourlySummary.isNotBlank()) {
                Text(weather.hourlySummary, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (weather.hourlySlots.isNotEmpty()) {
                Text("Hourly forecast", style = MaterialTheme.typography.titleMedium)
                weather.hourlySlots.forEach { slot ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(slot.timeLabel)
                        Text(
                            when (slot.kind) {
                                "sunrise" -> "Sunrise"
                                "sunset" -> "Sunset"
                                else -> slot.temperatureC?.let { "${it}°C" } ?: "—"
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherMetric(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleMedium)
    }
}
