package com.pixel.callreminderprototype.application.navigation

import com.pixel.callreminderprototype.core.navigation.RemindoDestination

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.pixel.callreminderprototype.application.di.RemindoAppContainer

/** Composes the feature-owned navigation graphs for the native Remindo application. */
@Composable
fun RemindoNavHost(
    navController: NavHostController,
    appContainer: RemindoAppContainer,
    modifier: Modifier = Modifier,
    startDestination: String = RemindoDestination.OnboardingGate.route
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val sessionScope = rememberCoroutineScope()

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        registerReminderDestinations(navController, appContainer)
        registerTodoDestinations(navController, appContainer)
        registerAutomationDestinations(navController, appContainer)
        registerProfileAndOnboardingDestinations(navController, appContainer, context, sessionScope)
        registerPlaceholderDestinations()
    }
}
