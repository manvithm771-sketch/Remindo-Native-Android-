package com.pixel.callreminderprototype.core.navigation

/** Single source of truth for native Remindo destinations. */
sealed class RemindoDestination(
    val route: String,
    val title: String,
    val navigationLabel: String,
    val navigationMark: String
) {
    data object Home : RemindoDestination("home", "Remindo", "Home", "H")
    data object Reminders : RemindoDestination("reminders", "Reminders", "Reminders", "R")
    data object ReminderDetail : RemindoDestination("reminders/detail", "Reminder details", "", "")
    data object ReminderEditor : RemindoDestination("reminders/editor", "Add Reminder", "", "")
    data object ReminderCalendar : RemindoDestination("reminders/calendar", "Reminders Calendar", "", "")
    data object Todo : RemindoDestination("todo", "To-do List", "To-do", "T")
    data object TodoEditor : RemindoDestination("todo/editor", "Add Task", "", "")
    data object TodoCalendar : RemindoDestination("todo/calendar", "To do list Calendar", "", "")
    data object TodoProgress : RemindoDestination("todo/progress", "Progress", "", "")
    data object Automation : RemindoDestination("automation", "Automation", "Auto", "A")
    data object AutomationEditor : RemindoDestination("automation/editor", "Automation Editor", "", "")
    data object Weather : RemindoDestination("weather", "Weather", "Weather", "W")

    data object Tablets : RemindoDestination("tablets", "Tablets", "Tablets", "Tb")
    data object AutoReminder : RemindoDestination("auto-reminder", "Auto Reminder", "Auto Reminder", "Ar")
    data object Hydration : RemindoDestination("hydration", "Hydration", "Hydration", "Hy")
    data object Profile : RemindoDestination("profile", "Profile", "Profile", "P")
    data object AccountSetup : RemindoDestination("profile/account-setup", "Account Setup", "", "")
    data object OnboardingGate : RemindoDestination("onboarding/gate", "Getting Started", "", "")
    data object OnboardingAccountSetup : RemindoDestination("onboarding/account", "Create Account", "", "")
    data object OnboardingPermissions : RemindoDestination("onboarding/permissions", "Permissions", "", "")

    companion object {
        // Resolve singleton destinations on access rather than eagerly while the
        // companion object is initializing. This avoids exposing partially
        // initialized nested data-object references to the route registry.
        val bottomBar: List<RemindoDestination>
            get() = listOf(Home, Reminders, Todo, Automation, Weather, Profile)

        val all: List<RemindoDestination>
            get() = listOf(
                Home, Reminders, ReminderDetail, ReminderEditor, ReminderCalendar,
                Todo, TodoEditor, TodoCalendar, TodoProgress, Automation,
                AutomationEditor, Weather, Tablets, AutoReminder, Hydration,
                Profile, AccountSetup, OnboardingGate, OnboardingAccountSetup,
                OnboardingPermissions
            )

        fun fromRoute(route: String?): RemindoDestination? =
            all.firstOrNull { it.route == route }
    }
}
