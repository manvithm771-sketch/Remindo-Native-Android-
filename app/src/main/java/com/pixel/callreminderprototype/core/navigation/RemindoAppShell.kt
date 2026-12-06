package com.pixel.callreminderprototype.core.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.pixel.callreminderprototype.core.designsystem.components.NavigationTabSoundPlayer
import com.pixel.callreminderprototype.core.designsystem.components.RemindoTopAppBar
import com.pixel.callreminderprototype.core.designsystem.theme.RemindoTheme
import com.pixel.callreminderprototype.platform.host.ApplyNativeSystemBarStyle
import com.pixel.callreminderprototype.core.presentation.events.NativeUiEventBus

private val TodoNavBrown = Color(0xFF32190F)
private val TodoNavTan = Color(0xFFFADFB6)

@Composable
fun RemindoAppShell(
    modifier: Modifier = Modifier,
    startDestination: String = RemindoDestination.OnboardingGate.route
) {
    RemindoTheme {
        val navController = rememberNavController()
        val snackbarHostState = remember { SnackbarHostState() }
        LaunchedEffect(snackbarHostState) {
            NativeUiEventBus.messages.collect { message ->
                snackbarHostState.showSnackbar(message)
            }
        }
        val backStackEntry by navController.currentBackStackEntryAsState()
        val route = backStackEntry?.destination?.route
        ApplyNativeSystemBarStyle(route)
        val currentDestination =
            RemindoDestination.fromRoute(route) ?: RemindoDestination.Home
        val isTodoRoute = route?.startsWith("todo") == true
        val isReminderRoute = route?.startsWith("reminders") == true || route == RemindoDestination.Home.route
        val rootNavigationSelection = NativeNavigationPolicy.rootSelection(route)
        val isReminderCalendar = route == RemindoDestination.ReminderCalendar.route
        val isOnboardingRoute = route?.startsWith("onboarding") == true
        val isAutomationRoute = route?.startsWith("automation") == true ||
            route == RemindoDestination.Tablets.route ||
            route == RemindoDestination.AutoReminder.route ||
            route == RemindoDestination.Hydration.route
        val showBottomBar = RemindoDestination.bottomBar.any { it.route == route }

        Scaffold(
            modifier = modifier,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            containerColor = when { isTodoRoute -> TodoNavTan; isReminderCalendar -> Color(0xFF050506); isReminderRoute -> TodoNavTan; else -> Color(0xFF0F0F10) },
            topBar = {
                if (!isTodoRoute && !isReminderRoute && !isAutomationRoute && !isOnboardingRoute) {
                    RemindoTopAppBar(title = currentDestination.title)
                }
            },
            bottomBar = {
                if (rootNavigationSelection != null) {
                    TodoBottomNavigation(
                        selected = rootNavigationSelection,
                        onSelect = { destination -> navController.navigateTo(destination) }
                    )
                } else if (showBottomBar) {
                    NavigationBar {
                        RemindoDestination.bottomBar.forEach { destination ->
                            NavigationBarItem(
                                selected = currentDestination.route == destination.route,
                                onClick = {
                                    val soundKey = when (destination.route) {
                                        RemindoDestination.Reminders.route -> "reminder"
                                        RemindoDestination.Automation.route -> "automation"
                                        RemindoDestination.Todo.route -> "todo"
                                        else -> null
                                    }
                                    soundKey?.let(NavigationTabSoundPlayer::play)
                                    navController.navigateTo(destination)
                                },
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
                modifier = Modifier.padding(contentPadding),
                startDestination = startDestination
            )
        }
    }
}

@Composable
private fun TodoBottomNavigation(
    selected: RemindoDestination,
    onSelect: (RemindoDestination) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(TodoNavTan)
            .navigationBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .background(TodoNavBrown, RoundedCornerShape(40.dp))
                .padding(5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            TodoNavigationItem(
                modifier = Modifier.weight(1f),
                label = "Reminder",
                destination = RemindoDestination.Reminders,
                soundKey = "reminder",
                selected = selected == RemindoDestination.Reminders,
                onSelect = onSelect
            ) {
                Icon(Icons.Default.Alarm, contentDescription = null, modifier = Modifier.size(23.dp))
            }
            TodoNavigationItem(
                modifier = Modifier.weight(1f),
                label = "Automation",
                destination = RemindoDestination.Automation,
                soundKey = "automation",
                selected = selected == RemindoDestination.Automation,
                onSelect = onSelect
            ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(23.dp))
            }
            TodoNavigationItem(
                modifier = Modifier.weight(1f),
                label = "To Do",
                destination = RemindoDestination.Todo,
                soundKey = "todo",
                selected = selected == RemindoDestination.Todo,
                onSelect = onSelect
            ) {
                Icon(Icons.Default.Checklist, contentDescription = null, modifier = Modifier.size(23.dp))
            }
            TodoNavigationItem(
                modifier = Modifier.weight(1f),
                label = "Profile",
                destination = RemindoDestination.Profile,
                soundKey = null,
                selected = false,
                onSelect = onSelect
            ) {
                Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(23.dp))
            }
        }
    }
}

@Composable
private fun TodoNavigationItem(
    modifier: Modifier,
    label: String,
    destination: RemindoDestination,
    soundKey: String?,
    selected: Boolean,
    onSelect: (RemindoDestination) -> Unit,
    icon: @Composable () -> Unit
) {
    Surface(
        onClick = {
            soundKey?.let(NavigationTabSoundPlayer::play)
            onSelect(destination)
        },
        modifier = modifier.height(54.dp),
        shape = CircleShape,
        color = if (selected) TodoNavTan else Color.Transparent,
        contentColor = if (selected) TodoNavBrown else TodoNavTan
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 5.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            androidx.compose.foundation.layout.Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                icon()
                Text(
                    text = label,
                    fontSize = 11.sp,
                    lineHeight = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
