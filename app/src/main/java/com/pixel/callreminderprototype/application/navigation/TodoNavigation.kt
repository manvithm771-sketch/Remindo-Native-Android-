package com.pixel.callreminderprototype.application.navigation

import com.pixel.callreminderprototype.core.navigation.RemindoDestination

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.pixel.callreminderprototype.application.di.RemindoAppContainer
import com.pixel.callreminderprototype.features.todo.presentation.TodoCalendarScreen
import com.pixel.callreminderprototype.features.todo.presentation.TodoEditorScreen
import com.pixel.callreminderprototype.features.todo.presentation.TodoListScreen
import com.pixel.callreminderprototype.features.todo.presentation.TodoProgressScreen
import com.pixel.callreminderprototype.features.todo.presentation.TodoViewModel

/** Registers To-do destinations and preserves the list-scoped ViewModel shared by child screens. */
fun NavGraphBuilder.registerTodoDestinations(
    navController: NavHostController,
    appContainer: RemindoAppContainer
) {
        composable(RemindoDestination.Todo.route) {
            val todoViewModel: TodoViewModel = viewModel(factory = appContainer.todoViewModelFactory)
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
            val todoViewModel: TodoViewModel = viewModel(parentEntry, factory = appContainer.todoViewModelFactory)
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
            val todoViewModel: TodoViewModel = viewModel(parentEntry, factory = appContainer.todoViewModelFactory)
            TodoEventEffect(todoViewModel)
            TodoCalendarScreen(todoViewModel, onBack = { navController.popBackStack() })
        }

        composable(RemindoDestination.TodoProgress.route) {
            val parentEntry = remember(navController) {
                navController.getBackStackEntry(RemindoDestination.Todo.route)
            }
            val todoViewModel: TodoViewModel = viewModel(parentEntry, factory = appContainer.todoViewModelFactory)
            TodoEventEffect(todoViewModel)
            TodoProgressScreen(todoViewModel, onBack = { navController.popBackStack() })
        }
}
