package com.pixel.callreminderprototype.core.navigation

import android.net.Uri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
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
import com.pixel.callreminderprototype.core.di.RemindoAppContainer
import com.pixel.callreminderprototype.core.presentation.events.NativeUiEventBus
import com.pixel.callreminderprototype.core.presentation.state.RemindoUiState
import com.pixel.callreminderprototype.features.automation.presentation.AutomationCategoryScreen
import com.pixel.callreminderprototype.features.automation.presentation.AutomationEditorScreen
import com.pixel.callreminderprototype.features.automation.presentation.AutomationFeatureEvent
import com.pixel.callreminderprototype.features.automation.presentation.AutomationOverviewScreen
import com.pixel.callreminderprototype.features.automation.presentation.AutomationViewModel
import com.pixel.callreminderprototype.features.reminders.domain.model.ReminderItem
import com.pixel.callreminderprototype.features.reminders.presentation.ReminderCalendarScreen
import com.pixel.callreminderprototype.features.reminders.presentation.ReminderDetailScreen
import com.pixel.callreminderprototype.features.reminders.presentation.ReminderEditorScreen
import com.pixel.callreminderprototype.features.reminders.presentation.ReminderFeatureEvent
import com.pixel.callreminderprototype.features.reminders.presentation.ReminderHomeScreen
import com.pixel.callreminderprototype.features.reminders.presentation.ReminderViewModel
import com.pixel.callreminderprototype.features.todo.presentation.TodoCalendarScreen
import com.pixel.callreminderprototype.features.todo.presentation.TodoEditorScreen
import com.pixel.callreminderprototype.features.todo.presentation.TodoFeatureEvent
import com.pixel.callreminderprototype.features.todo.presentation.TodoListScreen
import com.pixel.callreminderprototype.features.todo.presentation.TodoProgressScreen
import com.pixel.callreminderprototype.features.todo.presentation.TodoViewModel
import com.pixel.callreminderprototype.features.weather.presentation.WeatherFeatureEvent
import com.pixel.callreminderprototype.features.weather.presentation.WeatherScreen
import com.pixel.callreminderprototype.features.weather.presentation.WeatherViewModel
import com.pixel.callreminderprototype.features.profile.presentation.AccountSetupScreen
import com.pixel.callreminderprototype.features.profile.presentation.ProfileScreen
import com.pixel.callreminderprototype.features.profile.presentation.ProfileViewModel
import com.pixel.callreminderprototype.features.onboarding.presentation.OnboardingPermissionsScreen
import com.pixel.callreminderprototype.features.onboarding.presentation.OnboardingGateScreen
import com.pixel.callreminderprototype.features.onboarding.presentation.OnboardingViewModel
import com.pixel.callreminderprototype.features.onboarding.presentation.OnboardingFeatureEvent
import com.pixel.callreminderprototype.features.onboarding.presentation.OnboardingPermissionAction
import com.pixel.callreminderprototype.platform.permission.NativeOnboardingPermissionHost

/** Owns the native destination graph for migrated features. */
@Composable
fun RemindoNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    startDestination: String = RemindoDestination.OnboardingGate.route
) {
    val context = LocalContext.current
    val sessionScope = rememberCoroutineScope()
    val appContainer = remember(context) {
        RemindoAppContainer(context.applicationContext)
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        registerReminderDestinations(navController, appContainer)

        registerTodoDestinations(navController, appContainer)

        registerAutomationDestinations(navController, appContainer)

        composable(RemindoDestination.OnboardingGate.route) {
            val profileViewModel: ProfileViewModel = viewModel(factory = appContainer.profileViewModelFactory)
            val profileState by profileViewModel.uiState.collectAsStateWithLifecycle()
            val permissionHost = remember(context) {
                NativeOnboardingPermissionHost.find(context)
            }

            LaunchedEffect(profileState, permissionHost) {
                val loadedProfile = profileState.profile as? RemindoUiState.Success
                val profile = loadedProfile?.data
                val permissionStatus = profile?.let { permissionHost?.readPermissionStatus() }
                when (
                    NativeAppEntryPolicy.resolve(
                        profileLoaded = loadedProfile != null,
                        profileExists = profile != null,
                        city = profile?.city,
                        permissionCheckAvailable = permissionHost != null,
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
                permissionCheckAvailable = permissionHost != null,
                onRetry = profileViewModel::loadProfile
            )
        }

        composable(RemindoDestination.OnboardingAccountSetup.route) {
            val onboardingEntry = remember(navController) {
                navController.getBackStackEntry(RemindoDestination.OnboardingGate.route)
            }
            val profileViewModel: ProfileViewModel = viewModel(onboardingEntry, factory = appContainer.profileViewModelFactory)
            val profileState by profileViewModel.uiState.collectAsStateWithLifecycle()
            val isEditing = (profileState.profile as? RemindoUiState.Success)?.data != null
            AccountSetupScreen(
                viewModel = profileViewModel,
                isEditing = isEditing,
                onBack = { navController.popBackStack() },
                onSaved = {
                    sessionScope.launch {
                        try {
                            appContainer.appSessionCoordinator.synchronizeWeatherCityFromProfile()
                        } catch (_: Exception) {
                            NativeUiEventBus.showMessage("Account saved, but the weather city could not be synchronized.")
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
            val profileViewModel: ProfileViewModel = viewModel(factory = appContainer.profileViewModelFactory)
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
            val profileViewModel: ProfileViewModel = viewModel(profileEntry, factory = appContainer.profileViewModelFactory)
            val profileState by profileViewModel.uiState.collectAsStateWithLifecycle()
            val isEditing = (profileState.profile as? RemindoUiState.Success)?.data != null
            AccountSetupScreen(
                viewModel = profileViewModel,
                isEditing = isEditing,
                onBack = { navController.popBackStack() },
                onSaved = {
                    sessionScope.launch {
                        try {
                            appContainer.appSessionCoordinator.synchronizeWeatherCityFromProfile()
                        } catch (_: Exception) {
                            NativeUiEventBus.showMessage("Account saved, but the weather city could not be synchronized.")
                        }
                        navController.popBackStack()
                    }
                }
            )
        }

        composable(RemindoDestination.OnboardingPermissions.route) {
            val permissionHost = remember(context) {
                NativeOnboardingPermissionHost.find(context)
            }
            if (permissionHost == null) {
                Text("Unable to access Android permission settings from this screen.")
            } else {
                val onboardingViewModel: OnboardingViewModel = viewModel()
                val lifecycleOwner = LocalLifecycleOwner.current

                // Refresh only while the native host is resumed. This also detects
                // permission changes made in Android Settings when the user returns.
                LaunchedEffect(lifecycleOwner, onboardingViewModel, permissionHost) {
                    lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                        while (true) {
                            onboardingViewModel.updatePermissionStatus(
                                permissionHost.readPermissionStatus()
                            )
                            delay(1_200L)
                        }
                    }
                }

                LaunchedEffect(onboardingViewModel, permissionHost) {
                    onboardingViewModel.uiEvents.collect { event ->
                        when (event) {
                            is OnboardingFeatureEvent.PerformPermissionAction -> {
                                when (event.action) {
                                    OnboardingPermissionAction.RequestNotifications -> permissionHost.requestNotifications()
                                    OnboardingPermissionAction.RequestPhoneState -> permissionHost.requestPhoneState()
                                    OnboardingPermissionAction.OpenExactAlarmSettings -> permissionHost.openExactAlarmSettings()
                                    OnboardingPermissionAction.OpenCallingAccountSettings -> permissionHost.openCallingAccountSettings()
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
}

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
