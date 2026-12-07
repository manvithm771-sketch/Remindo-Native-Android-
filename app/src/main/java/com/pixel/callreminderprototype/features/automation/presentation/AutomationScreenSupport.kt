package com.pixel.callreminderprototype.features.automation.presentation

import androidx.compose.ui.graphics.Color
import java.text.DateFormat
import java.util.Calendar

internal val AutomationPaper = Color(0xFFFADFB6)
internal val AutomationInk = Color(0xFF19191D)
internal val AutomationMint = Color(0xFFE4F1E9)
internal val AutomationGreen = Color(0xFF438568)

internal data class AutomationCategoryOption(
    val key: String,
    val title: String,
    val description: String
)

internal val automationCategories = listOf(
    AutomationCategoryOption("auto", "Auto Reminder", "Create a daily reminder with a title and note."),
    AutomationCategoryOption("tablets", "Tablets", "Schedule tablet reminders with meal timing."),
    AutomationCategoryOption("hydration", "Hydration", "Set a daily water quantity reminder.")
)

internal fun categoryTitle(category: String): String =
    automationCategories.firstOrNull { it.key == category }?.title ?: "Auto Reminder"

internal fun formatAutomationTime(hour: Int, minute: Int): String {
    val calendar = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return DateFormat.getTimeInstance(DateFormat.SHORT).format(calendar.time)
}

internal fun tabletMealOptions(hour: Int): List<String> = when {
    hour >= 5 && hour < 12 -> listOf("Before Breakfast", "After Breakfast")
    hour >= 12 && hour < 15 -> listOf("Before Lunch", "After Lunch")
    hour >= 18 && hour < 23 -> listOf("Before Dinner", "After Dinner")
    else -> emptyList()
}

