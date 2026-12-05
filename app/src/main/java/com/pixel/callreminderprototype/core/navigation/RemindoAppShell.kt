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
 * Standalone Compose shell for upcoming native feature screens.
 * It is intentionally not installed in MainActivity during Phase 3.3.
 */
@Composable
fun RemindoAppShell(modifier: Modifier = Modifier) {
    RemindoTheme {
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination =
            RemindoDestination.fromRoute(backStackEntry?.destination?.route)
                ?: RemindoDestination.Home

        Scaffold(
            modifier = modifier,
            topBar = { RemindoTopAppBar(title = currentDestination.title) },
            bottomBar = {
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
        ) { contentPadding ->
            RemindoNavHost(
                navController = navController,
                modifier = Modifier.padding(contentPadding)
            )
        }
    }
}
