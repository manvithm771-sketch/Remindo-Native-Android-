package com.pixel.callreminderprototype.application.navigation

import com.pixel.callreminderprototype.core.navigation.RemindoDestination

import android.content.Context
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.pixel.callreminderprototype.application.di.RemindoAppContainer
import com.pixel.callreminderprototype.core.presentation.events.NativeUiEventBus
import com.pixel.callreminderprototype.core.presentation.state.RemindoUiState
import com.pixel.callreminderprototype.features.onboarding.presentation.OnboardingFeatureEvent
import com.pixel.callreminderprototype.features.onboarding.presentation.OnboardingGateScreen
import com.pixel.callreminderprototype.features.onboarding.presentation.OnboardingPermissionAction
import com.pixel.callreminderprototype.features.onboarding.presentation.OnboardingPermissionsScreen
import com.pixel.callreminderprototype.features.onboarding.presentation.OnboardingViewModel
import com.pixel.callreminderprototype.features.profile.presentation.AccountSetupScreen
import com.pixel.callreminderprototype.features.profile.presentation.CityLocationRequest
import com.pixel.callreminderprototype.platform.location.CityLocationPermissionHost
import com.pixel.callreminderprototype.features.profile.presentation.ProfileScreen
import com.pixel.callreminderprototype.features.profile.presentation.ProfileViewModel
import com.pixel.callreminderprototype.platform.permission.NativeOnboardingPermissionHost
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first

private fun CityLocationPermissionHost?.asCityLocationRequest(): CityLocationRequest? =
    this?.let { host ->
        { onCityDetected, onError ->
            host.requestCityLocation(onCityDetected, onError)
        }
    }

/** Registers account, profile and permission onboarding destinations. */
fun NavGraphBuilder.registerProfileAndOnboardingDestinations(
    navController: NavHostController,
    appContainer: RemindoAppContainer,
    context: Context,
    sessionScope: CoroutineScope
) {
        composable(RemindoDestination.OnboardingGate.route) {
            val profileViewModel: ProfileViewModel = viewModel(factory = appContainer.profileViewModelFactory)
            val profileState by profileViewModel.uiState.collectAsStateWithLifecycle()
            val permissionHost = remember(context) {
                NativeOnboardingPermissionHost.find(context)
            }

            LaunchedEffect(permissionHost) {
                // Resolve the gate exactly once from the profile's initial load.
                // The gate and account form share a ProfileViewModel; observing
                // the whole state here would re-run this decision after account
                // edits/save and can race Account Setup -> Permissions.
                val initialProfileState = profileViewModel.uiState.first {
                    it.profile !is RemindoUiState.Loading
                }
                if (navController.currentDestination?.route != RemindoDestination.OnboardingGate.route) {
                    Log.w("RemindoOnboarding", "GATE_ABORT route=${navController.currentDestination?.route}")
                    OnboardingNavigationTrace.record("GATE ABORT route=${navController.currentDestination?.route}")
                    return@LaunchedEffect
                }

                val loadedProfile = initialProfileState.profile as? RemindoUiState.Success
                val profile = loadedProfile?.data
                val permissionStatus = profile?.let { permissionHost?.readPermissionStatus() }
                val gateDecision = NativeAppEntryPolicy.resolve(
                    profileLoaded = loadedProfile != null,
                    profileExists = profile != null,
                    city = profile?.city,
                    permissionCheckAvailable = permissionHost != null,
                    permissionsComplete = permissionStatus?.isComplete == true
                )
                Log.i("RemindoOnboarding", "GATE_DECISION decision=$gateDecision profileExists=${profile != null} cityPresent=${!profile?.city.isNullOrBlank()} permissionHost=${permissionHost != null} permissionsComplete=${permissionStatus?.isComplete} route=${navController.currentDestination?.route}")
                OnboardingNavigationTrace.record("GATE $gateDecision profile=${profile != null} city=${!profile?.city.isNullOrBlank()} perms=${permissionStatus?.isComplete}")
                when (
                    gateDecision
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

            val accountLoadState: RemindoUiState<Unit> = when (val state = profileState.profile) {
                RemindoUiState.Loading -> RemindoUiState.Loading
                is RemindoUiState.Error -> RemindoUiState.Error(state.message)
                is RemindoUiState.Success -> RemindoUiState.Success(Unit)
            }
            OnboardingGateScreen(
                accountLoadState = accountLoadState,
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
            val cityLocationHost = remember(context) { CityLocationPermissionHost.find(context) }
            AccountSetupScreen(
                viewModel = profileViewModel,
                isEditing = isEditing,
                onRequestCityLocation = cityLocationHost.asCityLocationRequest(),
                onBack = { navController.popBackStack() },
                onSaved = {
                    Log.i("RemindoOnboarding", "ACCOUNT_ON_SAVED routeBefore=${navController.currentDestination?.route} previous=${navController.previousBackStackEntry?.destination?.route}")
                    OnboardingNavigationTrace.record("ACCOUNT onSaved route=${navController.currentDestination?.route}")
                    // Move to permissions synchronously as soon as the save event
                    // arrives. Weather synchronization is secondary work and must
                    // never delay or block the onboarding navigation transition.
                    if (navController.currentDestination?.route != RemindoDestination.OnboardingPermissions.route) {
                        navController.navigate(RemindoDestination.OnboardingPermissions.route) {
                            popUpTo(RemindoDestination.OnboardingGate.route) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                    Log.i("RemindoOnboarding", "ACCOUNT_NAVIGATED routeAfter=${navController.currentDestination?.route} previous=${navController.previousBackStackEntry?.destination?.route}")
                    OnboardingNavigationTrace.record("ACCOUNT navigate requested; current=${navController.currentDestination?.route}")
                    sessionScope.launch {
                        try {
                            appContainer.appSessionCoordinator.synchronizeWeatherCityFromProfile()
                        } catch (_: Exception) {
                            NativeUiEventBus.showMessage("Account saved, but the weather city could not be synchronized.")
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
            val cityLocationHost = remember(context) { CityLocationPermissionHost.find(context) }
            AccountSetupScreen(
                viewModel = profileViewModel,
                isEditing = isEditing,
                onRequestCityLocation = cityLocationHost.asCityLocationRequest(),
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
            Log.i("RemindoOnboarding", "PERMISSIONS_COMPOSED previous=${navController.previousBackStackEntry?.destination?.route}")
            OnboardingNavigationTrace.record("PERMISSIONS screen composed")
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
}
