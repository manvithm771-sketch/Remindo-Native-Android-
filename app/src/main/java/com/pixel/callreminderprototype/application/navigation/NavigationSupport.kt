package com.pixel.callreminderprototype.application.navigation

import com.pixel.callreminderprototype.core.navigation.RemindoDestination

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.pixel.callreminderprototype.core.designsystem.components.RemindoCard
import com.pixel.callreminderprototype.core.presentation.events.NativeUiEventBus
import com.pixel.callreminderprototype.features.automation.presentation.AutomationFeatureEvent
import com.pixel.callreminderprototype.features.automation.presentation.AutomationViewModel
import com.pixel.callreminderprototype.features.reminders.presentation.ReminderFeatureEvent
import com.pixel.callreminderprototype.features.reminders.presentation.ReminderViewModel
import com.pixel.callreminderprototype.features.todo.presentation.TodoFeatureEvent
import com.pixel.callreminderprototype.features.todo.presentation.TodoViewModel
import com.pixel.callreminderprototype.features.weather.presentation.WeatherFeatureEvent
import com.pixel.callreminderprototype.features.weather.presentation.WeatherViewModel

@Composable
internal fun ReminderEventEffect(viewModel: ReminderViewModel) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // App.tsx refreshed reminder persistence whenever the WebView regained focus.
    // Native Telecom can complete a reminder while this Activity is backgrounded,
    // so refresh the repository when the Compose host returns to the foreground.
    androidx.compose.runtime.DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.refresh()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(viewModel) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                is ReminderFeatureEvent.ShowMessage ->
                    NativeUiEventBus.showMessage(event.message)
            }
        }
    }
}

@Composable
internal fun TodoEventEffect(viewModel: TodoViewModel) {
    val context = LocalContext.current
    LaunchedEffect(viewModel) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                is TodoFeatureEvent.ShowMessage ->
                    NativeUiEventBus.showMessage(event.message)
            }
        }
    }
}

@Composable
internal fun AutomationEventEffect(viewModel: AutomationViewModel) {
    val context = LocalContext.current
    LaunchedEffect(viewModel) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                is AutomationFeatureEvent.ShowMessage ->
                    NativeUiEventBus.showMessage(event.message)
            }
        }
    }
}

@Composable
internal fun WeatherEventEffect(viewModel: WeatherViewModel) {
    val context = LocalContext.current
    LaunchedEffect(viewModel) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                is WeatherFeatureEvent.ShowMessage ->
                    NativeUiEventBus.showMessage(event.message)
            }
        }
    }
}

@Composable
private fun DestinationPlaceholder(destination: RemindoDestination) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        RemindoCard {
            Column(
                modifier = Modifier.padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(destination.title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    "Native " + destination.title + " screen is reserved for its feature migration phase.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/** Registers fallback destinations that have not yet received a native feature screen. */
fun NavGraphBuilder.registerPlaceholderDestinations() {
    RemindoDestination.all
        .filterNot {
            it == RemindoDestination.Home ||
                it == RemindoDestination.Reminders ||
                it == RemindoDestination.ReminderDetail ||
                it == RemindoDestination.ReminderEditor ||
                it == RemindoDestination.ReminderCalendar ||
                it == RemindoDestination.Todo ||
                it == RemindoDestination.TodoEditor ||
                it == RemindoDestination.TodoCalendar ||
                it == RemindoDestination.TodoProgress ||
                it == RemindoDestination.Weather ||
                it == RemindoDestination.Automation ||
                it == RemindoDestination.AutomationEditor ||
                it == RemindoDestination.Tablets ||
                it == RemindoDestination.AutoReminder ||
                it == RemindoDestination.Hydration ||
                it == RemindoDestination.Profile ||
                it == RemindoDestination.AccountSetup ||
                it == RemindoDestination.OnboardingGate ||
                it == RemindoDestination.OnboardingAccountSetup ||
                it == RemindoDestination.OnboardingPermissions
        }
        .forEach { destination ->
            composable(route = destination.route) { DestinationPlaceholder(destination) }
        }
}
