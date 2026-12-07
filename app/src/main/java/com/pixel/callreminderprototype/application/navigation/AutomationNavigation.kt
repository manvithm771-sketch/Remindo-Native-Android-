package com.pixel.callreminderprototype.application.navigation

import com.pixel.callreminderprototype.core.navigation.RemindoDestination

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.composable
import com.pixel.callreminderprototype.application.di.RemindoAppContainer
import com.pixel.callreminderprototype.core.presentation.state.RemindoUiState
import com.pixel.callreminderprototype.features.automation.presentation.AutomationCategoryScreen
import com.pixel.callreminderprototype.features.automation.presentation.AutomationEditorScreen
import com.pixel.callreminderprototype.features.automation.presentation.AutomationOverviewScreen
import com.pixel.callreminderprototype.features.automation.presentation.AutomationViewModel
import com.pixel.callreminderprototype.features.weather.presentation.WeatherScreen
import com.pixel.callreminderprototype.features.weather.presentation.WeatherViewModel

/** Registers weather and automation destinations, including their shared editor route. */
fun NavGraphBuilder.registerAutomationDestinations(
    navController: NavHostController,
    appContainer: RemindoAppContainer
) {
        composable(RemindoDestination.Weather.route) {
            val weatherViewModel: WeatherViewModel = viewModel(factory = appContainer.weatherViewModelFactory)
            val automationViewModel: AutomationViewModel = viewModel(factory = appContainer.automationViewModelFactory)
            val automationState by automationViewModel.uiState.collectAsStateWithLifecycle()
            val scheduledWeatherReports = (automationState.automations as? RemindoUiState.Success)
                ?.data
                ?.filter { it.type == "WEATHER" }
                ?.sortedWith(compareBy({ it.hour }, { it.minute }))
                ?.map { item ->
                    com.pixel.callreminderprototype.features.weather.presentation.WeatherScheduledReport(
                        id = item.id,
                        city = item.city,
                        hour = item.hour,
                        minute = item.minute,
                        days = item.days,
                        enabled = item.enabled
                    )
                }
                .orEmpty()
            WeatherEventEffect(weatherViewModel)
            AutomationEventEffect(automationViewModel)
            WeatherScreen(
                viewModel = weatherViewModel,
                scheduledReports = scheduledWeatherReports,
                onAddWeatherReport = {
                    navController.navigate(RemindoDestination.AutomationEditor.route + "?category=weather&city=" + Uri.encode((weatherViewModel.uiState.value.settings as? RemindoUiState.Success)?.data?.city.orEmpty()))
                },
                onEditWeatherReport = { reportId ->
                    navController.navigate(
                        RemindoDestination.AutomationEditor.route + "?category=weather&id=" + Uri.encode(reportId)
                    )
                }
            )
        }

        composable(RemindoDestination.Automation.route) {
            val automationViewModel: AutomationViewModel = viewModel(factory = appContainer.automationViewModelFactory)
            AutomationEventEffect(automationViewModel)
            AutomationOverviewScreen(automationViewModel) { category ->
                val destination = when (category) {
                    "tablets" -> RemindoDestination.Tablets
                    "hydration" -> RemindoDestination.Hydration
                    else -> RemindoDestination.AutoReminder
                }
                navController.navigate(destination.route)
            }
        }

        composable(RemindoDestination.Tablets.route) {
            val parentEntry = remember(navController) {
                navController.getBackStackEntry(RemindoDestination.Automation.route)
            }
            val automationViewModel: AutomationViewModel = viewModel(parentEntry, factory = appContainer.automationViewModelFactory)
            AutomationEventEffect(automationViewModel)
            AutomationCategoryScreen(
                category = "tablets",
                viewModel = automationViewModel,
                onBack = { navController.popBackStack() },
                onAdd = { navController.navigate(RemindoDestination.AutomationEditor.route + "?category=tablets") },
                onEdit = { item ->
                    navController.navigate(RemindoDestination.AutomationEditor.route + "?category=tablets&id=" + Uri.encode(item.id))
                }
            )
        }

        composable(RemindoDestination.AutoReminder.route) {
            val parentEntry = remember(navController) {
                navController.getBackStackEntry(RemindoDestination.Automation.route)
            }
            val automationViewModel: AutomationViewModel = viewModel(parentEntry, factory = appContainer.automationViewModelFactory)
            AutomationEventEffect(automationViewModel)
            AutomationCategoryScreen(
                category = "auto",
                viewModel = automationViewModel,
                onBack = { navController.popBackStack() },
                onAdd = { navController.navigate(RemindoDestination.AutomationEditor.route + "?category=auto") },
                onEdit = { item ->
                    navController.navigate(RemindoDestination.AutomationEditor.route + "?category=auto&id=" + Uri.encode(item.id))
                }
            )
        }

        composable(RemindoDestination.Hydration.route) {
            val parentEntry = remember(navController) {
                navController.getBackStackEntry(RemindoDestination.Automation.route)
            }
            val automationViewModel: AutomationViewModel = viewModel(parentEntry, factory = appContainer.automationViewModelFactory)
            AutomationEventEffect(automationViewModel)
            AutomationCategoryScreen(
                category = "hydration",
                viewModel = automationViewModel,
                onBack = { navController.popBackStack() },
                onAdd = { navController.navigate(RemindoDestination.AutomationEditor.route + "?category=hydration") },
                onEdit = { item ->
                    navController.navigate(RemindoDestination.AutomationEditor.route + "?category=hydration&id=" + Uri.encode(item.id))
                }
            )
        }

        composable(
            route = RemindoDestination.AutomationEditor.route + "?category={category}&id={id}&city={city}",
            arguments = listOf(
                navArgument("category") { type = NavType.StringType; defaultValue = "auto" },
                navArgument("id") { type = NavType.StringType; nullable = true; defaultValue = null },
                navArgument("city") { type = NavType.StringType; defaultValue = "" }
            )
        ) { entry ->
            val category = entry.arguments?.getString("category") ?: "auto"
            val parentEntry = remember(navController, category) {
                navController.getBackStackEntry(
                    if (category == "weather") RemindoDestination.Weather.route else RemindoDestination.Automation.route
                )
            }
            val automationViewModel: AutomationViewModel = viewModel(parentEntry, factory = appContainer.automationViewModelFactory)
            AutomationEventEffect(automationViewModel)
            val state by automationViewModel.uiState.collectAsStateWithLifecycle()
            val id = entry.arguments?.getString("id")
            val selected = (state.automations as? RemindoUiState.Success)?.data?.firstOrNull { candidate ->
                candidate.id == id && (
                    if (category == "weather") candidate.type == "WEATHER"
                    else candidate.type == "REMINDER" && candidate.category == category
                )
            }
            when {
                id != null && state.automations !is RemindoUiState.Success -> {
                    Text("Loading automation…", modifier = Modifier.padding(24.dp))
                }
                id != null && selected == null -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("This automation could not be found.", color = MaterialTheme.colorScheme.onSurface)
                    }
                }
                else -> AutomationEditorScreen(
                    category = category,
                    item = selected,
                    defaultCity = entry.arguments?.getString("city").orEmpty(),
                    onBack = { navController.popBackStack() },
                    onSave = { item ->
                        automationViewModel.save(item)
                        navController.popBackStack()
                    },
                    onDelete = { itemId ->
                        automationViewModel.delete(itemId)
                        navController.popBackStack()
                    }
                )
            }
        }
}
