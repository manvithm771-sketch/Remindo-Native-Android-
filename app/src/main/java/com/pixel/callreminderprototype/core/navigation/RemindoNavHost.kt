package com.pixel.callreminderprototype.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.pixel.callreminderprototype.core.di.RemindoAppContainer

/** Composes the feature-owned navigation graphs for the native Remindo application. */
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
        registerProfileAndOnboardingDestinations(navController, appContainer, context, sessionScope)
        registerPlaceholderDestinations()
    }
}
