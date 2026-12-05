package com.pixel.callreminderprototype.core.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import android.widget.Toast
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.pixel.callreminderprototype.core.designsystem.components.RemindoCard
import com.pixel.callreminderprototype.features.todo.presentation.TodoCalendarScreen
import com.pixel.callreminderprototype.features.todo.presentation.TodoEditorScreen
import com.pixel.callreminderprototype.features.todo.presentation.TodoFeatureEvent
import com.pixel.callreminderprototype.features.todo.presentation.TodoListScreen
import com.pixel.callreminderprototype.features.todo.presentation.TodoProgressScreen
import com.pixel.callreminderprototype.features.todo.presentation.TodoViewModel
import com.pixel.callreminderprototype.features.todo.presentation.TodoViewModelFactory

/** Owns the native destination graph. The To-do feature is migrated here. */
@Composable
fun RemindoNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val factory = remember(context) { TodoViewModelFactory(context.applicationContext) }

    NavHost(
        navController = navController,
        startDestination = RemindoDestination.Home.route,
        modifier = modifier
    ) {
        composable(RemindoDestination.Todo.route) {
            val todoViewModel: TodoViewModel = viewModel(factory = factory)
            TodoEventEffect(todoViewModel)
            TodoListScreen(
                viewModel = todoViewModel,
                onOpenAddTodo = { navController.navigate(RemindoDestination.TodoEditor.route) },
                onOpenCalendar = { navController.navigate(RemindoDestination.TodoCalendar.route) },
                onOpenProgress = { navController.navigate(RemindoDestination.TodoProgress.route) }
            )
        }

        composable(RemindoDestination.TodoEditor.route) {
            val parentEntry = remember(navController) {
                navController.getBackStackEntry(RemindoDestination.Todo.route)
            }
            val todoViewModel: TodoViewModel = viewModel(parentEntry, factory = factory)
            TodoEventEffect(todoViewModel)
            TodoEditorScreen(
                onBack = { navController.popBackStack() },
                onSave = { title, dueAt ->
                    todoViewModel.addTask(title, dueAt)
                    navController.popBackStack()
                }
            )
        }

        composable(RemindoDestination.TodoCalendar.route) {
            val parentEntry = remember(navController) {
                navController.getBackStackEntry(RemindoDestination.Todo.route)
            }
            val todoViewModel: TodoViewModel = viewModel(parentEntry, factory = factory)
            TodoEventEffect(todoViewModel)
            TodoCalendarScreen(todoViewModel, onBack = { navController.popBackStack() })
        }

        composable(RemindoDestination.TodoProgress.route) {
            val parentEntry = remember(navController) {
                navController.getBackStackEntry(RemindoDestination.Todo.route)
            }
            val todoViewModel: TodoViewModel = viewModel(parentEntry, factory = factory)
            TodoEventEffect(todoViewModel)
            TodoProgressScreen(todoViewModel, onBack = { navController.popBackStack() })
        }

        RemindoDestination.all
            .filterNot {
                it == RemindoDestination.Todo ||
                    it == RemindoDestination.TodoEditor ||
                    it == RemindoDestination.TodoCalendar ||
                    it == RemindoDestination.TodoProgress
            }
            .forEach { destination ->
                composable(route = destination.route) {
                    DestinationPlaceholder(destination)
                }
            }
    }
}

@Composable
private fun TodoEventEffect(viewModel: TodoViewModel) {
    val context = LocalContext.current
    LaunchedEffect(viewModel) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                is TodoFeatureEvent.ShowMessage ->
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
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
                Text(
                    text = destination.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Native " + destination.title + " screen is reserved for its feature migration phase.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
