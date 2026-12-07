package com.pixel.callreminderprototype.application.navigation

import com.pixel.callreminderprototype.core.navigation.RemindoDestination

/**
 * Maps native top-level destinations to the shared Remindo root navigation.
 * Nested screens intentionally return null so they do not acquire a root tab bar.
 */
internal object NativeNavigationPolicy {
    fun rootSelection(route: String?): RemindoDestination? = when (route) {
        RemindoDestination.Home.route,
        RemindoDestination.Reminders.route -> RemindoDestination.Reminders

        RemindoDestination.Automation.route -> RemindoDestination.Automation
        RemindoDestination.Todo.route -> RemindoDestination.Todo
        else -> null
    }
}
