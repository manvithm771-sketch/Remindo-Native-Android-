package com.pixel.callreminderprototype.core.navigation

import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController

/** Centralized back-stack policy; callers pass destination objects, not route strings. */
fun NavHostController.navigateTo(destination: RemindoDestination) {
    navigate(destination.route) {
        launchSingleTop = true
        restoreState = true
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
    }
}
