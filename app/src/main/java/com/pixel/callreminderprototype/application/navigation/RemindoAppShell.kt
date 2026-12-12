package com.pixel.callreminderprototype.application.navigation

import com.pixel.callreminderprototype.core.navigation.RemindoDestination
import com.pixel.callreminderprototype.core.navigation.navigateTo

import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import android.util.Log
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.pixel.callreminderprototype.application.di.RemindoAppContainer
import com.pixel.callreminderprototype.core.designsystem.components.NavigationTabSoundPlayer
import com.pixel.callreminderprototype.core.designsystem.components.RemindoTopAppBar
import com.pixel.callreminderprototype.core.designsystem.theme.RemindoTheme
import com.pixel.callreminderprototype.platform.host.ApplyNativeSystemBarStyle
import com.pixel.callreminderprototype.platform.host.ApplyNativeNavigationBarStyle
import com.pixel.callreminderprototype.core.presentation.events.NativeUiEventBus

private val RootNavBrown = Color(0xFF362013)
private val RootNavSelected = Color(0xFFE3CEAE)
private val RootNavInactive = Color(0xFFDFCAAF)
private val RemindoPaper = Color(0xFFFADFB6)
private val WeatherPaper = Color(0xFFF5FAF7)

@Composable
fun RemindoAppShell(
    appContainer: RemindoAppContainer,
    modifier: Modifier = Modifier,
    startDestination: String = RemindoDestination.OnboardingGate.route
) {
    RemindoTheme {
        val navController = rememberNavController()
        val context = LocalContext.current
        val isDebuggable = (context.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0
        DisposableEffect(navController) {
            var previousRoute: String? = null
            val destinationListener = androidx.navigation.NavController.OnDestinationChangedListener { _, destination, _ ->
                val currentRoute = destination.route
                Log.i("RemindoOnboarding", "DESTINATION_CHANGED from=$previousRoute to=$currentRoute")
                OnboardingNavigationTrace.record("ROUTE $previousRoute -> $currentRoute")
                previousRoute = currentRoute
            }
            navController.addOnDestinationChangedListener(destinationListener)
            onDispose { navController.removeOnDestinationChangedListener(destinationListener) }
        }
        val snackbarHostState = remember { SnackbarHostState() }
        LaunchedEffect(snackbarHostState) {
            NativeUiEventBus.messages.collect { message ->
                snackbarHostState.showSnackbar(message)
            }
        }
        val backStackEntry by navController.currentBackStackEntryAsState()
        val route = backStackEntry?.destination?.route
        ApplyNativeSystemBarStyle(route)
        ApplyNativeNavigationBarStyle(route)
        val currentDestination =
            RemindoDestination.fromRoute(route) ?: RemindoDestination.Home
        val isTodoRoute = route?.startsWith("todo") == true
        val isReminderRoute = route?.startsWith("reminders") == true || route == RemindoDestination.Home.route
        val rootNavigationSelection = NativeNavigationPolicy.rootSelection(route)
        val isReminderCalendar = route == RemindoDestination.ReminderCalendar.route
        val isOnboardingRoute = route?.startsWith("onboarding") == true
        val isAutomationRoute = route?.startsWith("automation") == true ||
            route == RemindoDestination.Weather.route ||
            route == RemindoDestination.Tablets.route ||
            route == RemindoDestination.AutoReminder.route ||
            route == RemindoDestination.Hydration.route

        Scaffold(
            modifier = modifier,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            containerColor = when {
                isReminderCalendar -> Color(0xFF050506)
                route == RemindoDestination.Weather.route -> WeatherPaper
                else -> RemindoPaper
            },
            topBar = {
                if (!isTodoRoute && !isReminderRoute && !isAutomationRoute && !isOnboardingRoute) {
                    RemindoTopAppBar(title = currentDestination.title)
                }
            },
            bottomBar = {
                if (rootNavigationSelection != null) {
                    RootBottomNavigation(
                        selected = rootNavigationSelection,
                        onSelect = { destination -> navController.navigateTo(destination) }
                    )
                }
            }
        ) { contentPadding ->
            Box(modifier = Modifier.fillMaxSize().padding(contentPadding)) {
                RemindoNavHost(
                    navController = navController,
                    appContainer = appContainer,
                    modifier = Modifier.fillMaxSize(),
                    startDestination = startDestination
                )
                if (isDebuggable &&
                    (route == RemindoDestination.Home.route || route == RemindoDestination.Reminders.route) &&
                    OnboardingNavigationTrace.events.isNotEmpty()
                ) {
                    androidx.compose.material3.Card(
                        modifier = Modifier.align(Alignment.TopCenter).padding(8.dp)
                    ) {
                        Text(
                            text = "DEBUG — ONBOARDING TRACE\\n" +
                                OnboardingNavigationTrace.events.joinToString("\\n"),
                            modifier = Modifier.padding(10.dp),
                            fontSize = 10.sp,
                            lineHeight = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RootBottomNavigation(
    selected: RemindoDestination,
    onSelect: (RemindoDestination) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 356.dp)
                .height(64.dp)
                .background(RootNavBrown, RoundedCornerShape(40.dp))
                .padding(5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            RootNavigationItem(
                modifier = Modifier.weight(1f),
                label = "Reminder",
                destination = RemindoDestination.Reminders,
                soundKey = "reminder",
                selected = selected == RemindoDestination.Reminders,
                onSelect = onSelect
            ) {
                Icon(Icons.Default.Alarm, contentDescription = null, modifier = Modifier.size(23.dp))
            }
            RootNavigationItem(
                modifier = Modifier.weight(1f),
                label = "Automation",
                destination = RemindoDestination.Automation,
                soundKey = "automation",
                selected = selected == RemindoDestination.Automation,
                onSelect = onSelect
            ) {
                AutomationNodesIcon(color = if (selected == RemindoDestination.Automation) RootNavBrown else RootNavInactive)
            }
            RootNavigationItem(
                modifier = Modifier.weight(1f),
                label = "To Do",
                destination = RemindoDestination.Todo,
                soundKey = "todo",
                selected = selected == RemindoDestination.Todo,
                onSelect = onSelect
            ) {
                Icon(Icons.Default.Checklist, contentDescription = null, modifier = Modifier.size(23.dp))
            }
        }
    }
}

@Composable
private fun AutomationNodesIcon(color: Color) {
    val iconColor = color
    Canvas(modifier = Modifier.size(23.dp)) {
        val left = Offset(size.width * 0.24f, size.height * 0.24f)
        val right = Offset(size.width * 0.76f, size.height * 0.24f)
        val bottom = Offset(size.width * 0.50f, size.height * 0.76f)
        val strokeWidth = 1.8.dp.toPx()
        val radius = 3.1.dp.toPx()

        drawLine(iconColor, left, bottom, strokeWidth = strokeWidth, cap = StrokeCap.Round)
        drawLine(iconColor, right, bottom, strokeWidth = strokeWidth, cap = StrokeCap.Round)
        drawLine(iconColor, left, right, strokeWidth = strokeWidth, cap = StrokeCap.Round)
        drawCircle(iconColor, radius, left)
        drawCircle(iconColor, radius, right)
        drawCircle(iconColor, radius, bottom)
    }
}

@Composable
private fun RootNavigationItem(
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
        color = if (selected) RootNavSelected else Color.Transparent,
        contentColor = if (selected) RootNavBrown else RootNavInactive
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
