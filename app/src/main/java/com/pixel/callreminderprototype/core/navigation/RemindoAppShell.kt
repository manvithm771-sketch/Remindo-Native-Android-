package com.pixel.callreminderprototype.core.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.pixel.callreminderprototype.core.designsystem.components.RemindoTopAppBar
import com.pixel.callreminderprototype.core.designsystem.theme.RemindoTheme

/**
 * Standalone Compose shell for native feature screens.
 * MainActivity remains on the existing WebView during incremental migration.
 */
@Composable
fun RemindoAppShell(modifier: Modifier = Modifier) {
    RemindoTheme {
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val route = backStackEntry?.destination?.route
        val currentDestination =
            RemindoDestination.fromRoute(route) ?: RemindoDestination.Home
        val isTodoRoute = route?.startsWith("todo") == true
        val showBottomBar = RemindoDestination.bottomBar.any { it.route == route }

        Scaffold(
            modifier = modifier,
            topBar = {
                if (!isTodoRoute) {
                    RemindoTopAppBar(title = currentDestination.title)
                }
            },
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar {
                        RemindoDestination.bottomBar.forEach { destination ->
                            NavigationBarItem(
                                selected = currentDestination.route == destination.route,
                                onClick = { navController.navigateTo(destination) },
                                icon = { Text(destination.navigationMark) },
                                label = { Text(destination.navigationLabel) }
                            )
                        }
                    }
                }
            }
        ) { contentPadding ->
            RemindoNavHost(
                navController = navController,
                modifier = Modifier.padding(contentPadding)
            )
        }
    }
}
