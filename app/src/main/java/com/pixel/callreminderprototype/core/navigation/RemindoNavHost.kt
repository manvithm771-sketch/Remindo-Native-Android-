package com.pixel.callreminderprototype.core.navigation

import android.net.Uri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import kotlinx.coroutines.launch
import com.pixel.callreminderprototype.core.designsystem.components.RemindoCard
import com.pixel.callreminderprototype.core.session.AppSessionCoordinator
import com.pixel.callreminderprototype.core.presentation.state.RemindoUiState
import com.pixel.callreminderprototype.features.automation.presentation.AutomationCategoryScreen
import com.pixel.callreminderprototype.features.automation.presentation.AutomationEditorScreen
import com.pixel.callreminderprototype.features.automation.presentation.AutomationFeatureEvent
import com.pixel.callreminderprototype.features.automation.presentation.AutomationOverviewScreen
import com.pixel.callreminderprototype.features.automation.presentation.AutomationViewModel
import com.pixel.callreminderprototype.features.automation.presentation.AutomationViewModelFactory
import com.pixel.callreminderprototype.features.reminders.domain.model.ReminderItem
import com.pixel.callreminderprototype.features.reminders.presentation.ReminderCalendarScreen
import com.pixel.callreminderprototype.features.reminders.presentation.ReminderDetailScreen
import com.pixel.callreminderprototype.features.reminders.presentation.ReminderEditorScreen
import com.pixel.callreminderprototype.features.reminders.presentation.ReminderFeatureEvent
import com.pixel.callreminderprototype.features.reminders.presentation.ReminderHomeScreen
import com.pixel.callreminderprototype.features.reminders.presentation.ReminderViewModel
import com.pixel.callreminderprototype.features.reminders.presentation.ReminderViewModelFactory
import com.pixel.callreminderprototype.features.todo.presentation.TodoCalendarScreen
import com.pixel.callreminderprototype.features.todo.presentation.TodoEditorScreen
import com.pixel.callreminderprototype.features.todo.presentation.TodoFeatureEvent
import com.pixel.callreminderprototype.features.todo.presentation.TodoListScreen
import com.pixel.callreminderprototype.features.todo.presentation.TodoProgressScreen
import com.pixel.callreminderprototype.features.todo.presentation.TodoViewModel
import com.pixel.callreminderprototype.features.todo.presentation.TodoViewModelFactory
import com.pixel.callreminderprototype.features.weather.presentation.WeatherFeatureEvent
import com.pixel.callreminderprototype.features.weather.presentation.WeatherScreen
import com.pixel.callreminderprototype.features.weather.presentation.WeatherViewModel
import com.pixel.callreminderprototype.features.weather.presentation.WeatherViewModelFactory
import com.pixel.callreminderprototype.features.profile.data.ProfileRepositoryImpl
import com.pixel.callreminderprototype.features.weather.data.WeatherRepositoryImpl
import com.pixel.callreminderprototype.features.profile.presentation.AccountSetupScreen
import com.pixel.callreminderprototype.features.profile.presentation.ProfileScreen
import com.pixel.callreminderprototype.features.profile.presentation.ProfileViewModel
import com.pixel.callreminderprototype.features.profile.presentation.ProfileViewModelFactory
import com.pixel.callreminderprototype.features.onboarding.presentation.OnboardingPermissionsScreen
import com.pixel.callreminderprototype.features.onboarding.presentation.OnboardingGateScreen
import com.pixel.callreminderprototype.features.onboarding.presentation.OnboardingViewModel
import com.pixel.callreminderprototype.features.onboarding.presentation.OnboardingFeatureEvent
import com.pixel.callreminderprototype.features.onboarding.presentation.OnboardingPermissionAction
import com.pixel.callreminderprototype.platform.permission.NativeOnboardingPermissionController

/** Owns the native destination graph for migrated features. */
@Composable
fun RemindoNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    startDestination: String = RemindoDestination.OnboardingGate.route
) {
    val context = LocalContext.current
    val sessionScope = rememberCoroutineScope()
    val appSessionCoordinator = remember(context) {
        AppSessionCoordinator(
            profileRepository = ProfileRepositoryImpl(context.applicationContext),
            weatherRepository = WeatherRepositoryImpl(context.applicationContext)
        )
    }
    val todoFactory = remember(context) { TodoViewModelFactory(context.applicationContext) }
    val reminderFactory = remember(context) { ReminderViewModelFactory(context.applicationContext) }
    val automationFactory = remember(context) { AutomationViewModelFactory(context.applicationContext) }
    val weatherFactory = remember(context) { WeatherViewModelFactory(context.applicationContext) }
    val profileFactory = remember(context) { ProfileViewModelFactory(context.applicationContext) }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        // The legacy App.tsx home screen is the reminder home destination.
        // Keep the explicit home route instead of falling through to a placeholder.
        composable(RemindoDestination.Home.route) {
            val reminderViewModel: ReminderViewModel = viewModel(factory = reminderFactory)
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
            val reminderViewModel: ReminderViewModel = viewModel(factory = reminderFactory)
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
            val reminderViewModel: ReminderViewModel = viewModel(parentEntry, factory = reminderFactory)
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
            val reminderViewModel: ReminderViewModel = viewModel(parentEntry, factory = reminderFactory)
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
            val reminderViewModel: ReminderViewModel = viewModel(parentEntry, factory = reminderFactory)
            ReminderEventEffect(reminderViewModel)
            ReminderCalendarScreen(reminderViewModel, onBack = { navController.popBackStack() })
        }

        composable(RemindoDestination.Todo.route) {
            val todoViewModel: TodoViewModel = viewModel(factory = todoFactory)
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
            val todoViewModel: TodoViewModel = viewModel(parentEntry, factory = todoFactory)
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
            val todoViewModel: TodoViewModel = viewModel(parentEntry, factory = todoFactory)
            TodoEventEffect(todoViewModel)
            TodoCalendarScreen(todoViewModel, onBack = { navController.popBackStack() })
        }

        composable(RemindoDestination.TodoProgress.route) {
            val parentEntry = remember(navController) {
                navController.getBackStackEntry(RemindoDestination.Todo.route)
            }
            val todoViewModel: TodoViewModel = viewModel(parentEntry, factory = todoFactory)
            TodoEventEffect(todoViewModel)
            TodoProgressScreen(todoViewModel, onBack = { navController.popBackStack() })
        }

        composable(RemindoDestination.Weather.route) {
            val weatherViewModel: WeatherViewModel = viewModel(factory = weatherFactory)
            val automationViewModel: AutomationViewModel = viewModel(factory = automationFactory)
            WeatherEventEffect(weatherViewModel)
            AutomationEventEffect(automationViewModel)
            WeatherScreen(
                viewModel = weatherViewModel,
                automationViewModel = automationViewModel,
                onAddWeatherReport = {
                    navController.navigate(RemindoDestination.AutomationEditor.route + "?category=weather&city=" + Uri.encode((weatherViewModel.uiState.value.settings as? RemindoUiState.Success)?.data?.city.orEmpty()))
                },
                onEditWeatherReport = { item ->
                    navController.navigate(
                        RemindoDestination.AutomationEditor.route + "?category=weather&id=" + Uri.encode(item.id)
                    )
                }
            )
        }

        composable(RemindoDestination.Automation.route) {
            val automationViewModel: AutomationViewModel = viewModel(factory = automationFactory)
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
            val automationViewModel: AutomationViewModel = viewModel(parentEntry, factory = automationFactory)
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
            val automationViewModel: AutomationViewModel = viewModel(parentEntry, factory = automationFactory)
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
            val automationViewModel: AutomationViewModel = viewModel(parentEntry, factory = automationFactory)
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
            val automationViewModel: AutomationViewModel = viewModel(parentEntry, factory = automationFactory)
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

        composable(RemindoDestination.OnboardingGate.route) {
            val profileViewModel: ProfileViewModel = viewModel(factory = profileFactory)
            val profileState by profileViewModel.uiState.collectAsStateWithLifecycle()
            val activity = remember(context) { NativeOnboardingPermissionController.findActivity(context) }
            val permissionController = remember(activity) {
                activity?.let { NativeOnboardingPermissionController(it) }
            }

            LaunchedEffect(profileState, permissionController) {
                val loadedProfile = profileState.profile as? RemindoUiState.Success
                val profile = loadedProfile?.data
                val permissionStatus = profile?.let { permissionController?.readStatus() }
                when (
                    NativeAppEntryPolicy.resolve(
                        profileLoaded = profileState.profile !is RemindoUiState.Loading,
                        profileExists = profile != null,
                        city = profile?.city,
                        permissionCheckAvailable = permissionController != null,
                        permissionsComplete = permissionStatus?.isComplete == true
                    )
                ) {
                    NativeAppEntryPolicy.Decision.WAIT -> Unit
                    NativeAppEntryPolicy.Decision.ACCOUNT_SETUP -> {
                        navController.navigate(RemindoDestination.OnboardingAccountSetup.route) {
                            launchSingleTop = true
                        }
                    }
                    NativeAppEntryPolicy.Decision.PERMISSIONS,
                    NativeAppEntryPolicy.Decision.HOME -> {
                        val destination = if (permissionStatus?.isComplete == true) {
                            RemindoDestination.Reminders
                        } else {
                            RemindoDestination.OnboardingPermissions
                        }
                        navController.navigate(destination.route) {
                            popUpTo(RemindoDestination.OnboardingGate.route) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }
            }

            OnboardingGateScreen(
                profileState = profileState.profile,
                permissionCheckAvailable = permissionController != null,
                onRetry = profileViewModel::loadProfile
            )
        }

        composable(RemindoDestination.OnboardingAccountSetup.route) {
            val onboardingEntry = remember(navController) {
                navController.getBackStackEntry(RemindoDestination.OnboardingGate.route)
            }
            val profileViewModel: ProfileViewModel = viewModel(onboardingEntry, factory = profileFactory)
            val profileState by profileViewModel.uiState.collectAsStateWithLifecycle()
            val isEditing = (profileState.profile as? RemindoUiState.Success)?.data != null
            AccountSetupScreen(
                viewModel = profileViewModel,
                isEditing = isEditing,
                onBack = { navController.popBackStack() },
                onSaved = {
                    sessionScope.launch {
                        try {
                            appSessionCoordinator.synchronizeWeatherCityFromProfile()
                        } catch (_: Exception) {
                            Toast.makeText(context, "Account saved, but the weather city could not be synchronized.", Toast.LENGTH_LONG).show()
                        }
                        navController.navigate(RemindoDestination.OnboardingPermissions.route) {
                            popUpTo(RemindoDestination.OnboardingGate.route) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                },
                showCancel = false
            )
        }

        composable(RemindoDestination.Profile.route) {
            val profileViewModel: ProfileViewModel = viewModel(factory = profileFactory)
            ProfileScreen(
                viewModel = profileViewModel,
                onOpenAccountSetup = { navController.navigate(RemindoDestination.AccountSetup.route) },
                onOpenPermissions = { navController.navigate(RemindoDestination.OnboardingPermissions.route) }
            )
        }

        composable(RemindoDestination.AccountSetup.route) {
            val profileEntry = remember(navController) {
                navController.getBackStackEntry(RemindoDestination.Profile.route)
            }
            val profileViewModel: ProfileViewModel = viewModel(profileEntry, factory = profileFactory)
            val profileState by profileViewModel.uiState.collectAsStateWithLifecycle()
            val isEditing = (profileState.profile as? RemindoUiState.Success)?.data != null
            AccountSetupScreen(
                viewModel = profileViewModel,
                isEditing = isEditing,
                onBack = { navController.popBackStack() },
                onSaved = {
                    sessionScope.launch {
                        try {
                            appSessionCoordinator.synchronizeWeatherCityFromProfile()
                        } catch (_: Exception) {
                            Toast.makeText(context, "Account saved, but the weather city could not be synchronized.", Toast.LENGTH_LONG).show()
                        }
                        navController.popBackStack()
                    }
                }
            )
        }

        composable(RemindoDestination.OnboardingPermissions.route) {
            val activity = remember(context) { NativeOnboardingPermissionController.findActivity(context) }
            if (activity == null) {
                Text("Unable to access Android permission settings from this screen.")
            } else {
                val controller = remember(activity) { NativeOnboardingPermissionController(activity) }
                val onboardingViewModel: OnboardingViewModel = viewModel()
                val lifecycleOwner = LocalLifecycleOwner.current

                // Mirror the legacy onboarding gate's periodic permission refresh.
                // Some OEM Telecom settings flows do not reliably deliver a focus callback.
                LaunchedEffect(lifecycleOwner, onboardingViewModel, controller) {
                    lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                        while (true) {
                            onboardingViewModel.updatePermissionStatus(controller.readStatus())
                            delay(1_200L)
                        }
                    }
                }

                LaunchedEffect(onboardingViewModel, controller) {
                    onboardingViewModel.uiEvents.collect { event ->
                        when (event) {
                            is OnboardingFeatureEvent.PerformPermissionAction -> {
                                when (event.action) {
                                    OnboardingPermissionAction.RequestNotifications -> controller.requestNotifications()
                                    OnboardingPermissionAction.RequestPhoneState -> controller.requestPhoneState()
                                    OnboardingPermissionAction.OpenExactAlarmSettings -> controller.openExactAlarmSettings()
                                    OnboardingPermissionAction.OpenCallingAccountSettings -> controller.openCallingAccountSettings()
                                }
                            }
                        }
                    }
                }

                val hasPreviousDestination = navController.previousBackStackEntry != null
                OnboardingPermissionsScreen(
                    viewModel = onboardingViewModel,
                    onBack = { navController.popBackStack() },
                    onContinue = {
                        if (navController.previousBackStackEntry == null) {
                            navController.navigate(RemindoDestination.Reminders.route) {
                                popUpTo(RemindoDestination.OnboardingPermissions.route) { inclusive = true }
                                launchSingleTop = true
                            }
                        } else {
                            navController.popBackStack()
                        }
                    },
                    showBack = hasPreviousDestination
                )
            }
        }

        RemindoDestination.all
            .filterNot {
                it == RemindoDestination.Home ||
                    it == RemindoDestination.Reminders ||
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
}

@Composable
private fun ReminderEventEffect(viewModel: ReminderViewModel) {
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
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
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
private fun AutomationEventEffect(viewModel: AutomationViewModel) {
    val context = LocalContext.current
    LaunchedEffect(viewModel) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                is AutomationFeatureEvent.ShowMessage ->
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
            }
        }
    }
}

@Composable
private fun WeatherEventEffect(viewModel: WeatherViewModel) {
    val context = LocalContext.current
    LaunchedEffect(viewModel) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                is WeatherFeatureEvent.ShowMessage ->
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
