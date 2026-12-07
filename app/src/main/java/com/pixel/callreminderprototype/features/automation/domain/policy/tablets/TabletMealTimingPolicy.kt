package com.pixel.callreminderprototype.features.automation.domain.policy.tablets

/** Defines the existing meal-timing choices available for a tablet reminder. */
internal object TabletMealTimingPolicy {
    fun availableOptions(hour: Int): List<String> = when {
        hour >= 5 && hour < 12 -> listOf("Before Breakfast", "After Breakfast")
        hour >= 12 && hour < 15 -> listOf("Before Lunch", "After Lunch")
        hour >= 18 && hour < 23 -> listOf("Before Dinner", "After Dinner")
        else -> emptyList()
    }
}
