package com.pixel.callreminderprototype.application.navigation

import com.pixel.callreminderprototype.core.navigation.RemindoDestination

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.NavGraphBuilder
import androidx.navigation.navArgument
import androidx.navigation.compose.composable
import com.pixel.callreminderprototype.application.di.RemindoAppContainer
import com.pixel.callreminderprototype.core.presentation.state.RemindoUiState
import com.pixel.callreminderprototype.features.reminders.presentation.ReminderCalendarScreen
import com.pixel.callreminderprototype.features.reminders.presentation.ReminderDetailScreen
import com.pixel.callreminderprototype.features.reminders.presentation.ReminderEditorScreen
import com.pixel.callreminderprototype.features.reminders.presentation.ReminderHomeScreen
import com.pixel.callreminderprototype.features.reminders.presentation.ReminderViewModel

/** Registers reminder destinations while keeping their existing ViewModel scopes and routes. */
fun NavGraphBuilder.registerReminderDestinations(
    navController: NavHostController,
    appContainer: RemindoAppContainer
) {
        // The Home route is an explicit alias for the native reminder home.
        composable(RemindoDestination.Home.route) {
            val reminderViewModel: ReminderViewModel = viewModel(factory = appContainer.reminderViewModelFactory)
            ReminderEventEffect(reminderViewModel)
            ReminderHomeScreen(
                viewModel = reminderViewModel,
                onAdd = { navController.navigate(RemindoDestination.ReminderEditor.route) },
                onCalendar = { navController.navigate(RemindoDestination.ReminderCalendar.route) },
                onEdit = { item ->
                    navController.navigate(RemindoDestination.ReminderDetail.route + "?id=" + Uri.encode(item.id))
                }
            )
        }

        composable(RemindoDestination.Reminders.route) {
            val reminderViewModel: ReminderViewModel = viewModel(factory = appContainer.reminderViewModelFactory)
            ReminderEventEffect(reminderViewModel)
            ReminderHomeScreen(
                viewModel = reminderViewModel,
                onAdd = { navController.navigate(RemindoDestination.ReminderEditor.route) },
                onCalendar = { navController.navigate(RemindoDestination.ReminderCalendar.route) },
                onEdit = { item -> navController.navigate(RemindoDestination.ReminderDetail.route + "?id=" + item.id) }
            )
        }

        composable(
            route = RemindoDestination.ReminderDetail.route + "?id={id}",
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { entry ->
            val parentEntry = remember(navController) {
                navController.getBackStackEntry(RemindoDestination.Reminders.route)
            }
            val reminderViewModel: ReminderViewModel = viewModel(parentEntry, factory = appContainer.reminderViewModelFactory)
            ReminderEventEffect(reminderViewModel)
            val reminderState by reminderViewModel.uiState.collectAsStateWithLifecycle()
            val id = entry.arguments?.getString("id")
            val reminders = (reminderState.reminders as? RemindoUiState.Success)?.data
            val selected = reminders?.firstOrNull { it.id == id }
            when {
                selected != null -> ReminderDetailScreen(
                    item = selected,
                    index = reminders?.indexOf(selected) ?: 0,
                    onBack = { navController.popBackStack() },
                    onEdit = { item ->
                        navController.navigate(RemindoDestination.ReminderEditor.route + "?id=" + item.id)
                    },
                    onDelete = { reminderId ->
                        reminderViewModel.delete(reminderId)
                        navController.popBackStack()
                    }
                )
                reminderState.reminders is RemindoUiState.Loading -> {
                    Text("Loading reminder details…")
                }
                else -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("This reminder is no longer available.", style = MaterialTheme.typography.bodyLarge)
                        TextButton(onClick = { navController.popBackStack() }) { Text("Back") }
                    }
                }
            }
        }

        composable(
            route = RemindoDestination.ReminderEditor.route + "?id={id}",
            arguments = listOf(navArgument("id") { type = NavType.StringType; nullable = true; defaultValue = null })
        ) { entry ->
            val parentEntry = remember(navController) {
                navController.getBackStackEntry(RemindoDestination.Reminders.route)
            }
            val reminderViewModel: ReminderViewModel = viewModel(parentEntry, factory = appContainer.reminderViewModelFactory)
            ReminderEventEffect(reminderViewModel)
            val id = entry.arguments?.getString("id")
            val currentItems = (reminderViewModel.uiState.value.reminders as? RemindoUiState.Success)?.data.orEmpty()
            val selected = currentItems.firstOrNull { it.id == id }
            ReminderEditorScreen(
                item = selected,
                onBack = { navController.popBackStack() },
                onSave = { item ->
                    reminderViewModel.save(item)
                    navController.popBackStack()
                }
            )
        }

        composable(RemindoDestination.ReminderCalendar.route) {
            val parentEntry = remember(navController) {
                navController.getBackStackEntry(RemindoDestination.Reminders.route)
            }
            val reminderViewModel: ReminderViewModel = viewModel(parentEntry, factory = appContainer.reminderViewModelFactory)
            ReminderEventEffect(reminderViewModel)
            ReminderCalendarScreen(reminderViewModel, onBack = { navController.popBackStack() })
        }
}
