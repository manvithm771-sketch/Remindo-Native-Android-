package com.pixel.callreminderprototype.features.automation.domain.policy.tablets

import com.pixel.callreminderprototype.features.automation.domain.model.AutomationItem

/** Speech wording policy for tablet reminders, including the saved meal timing. */
internal object TabletSpeechPolicy {
    fun build(item: AutomationItem): String {
        val meal = item.mealTiming.trim()
        val tablet = item.title.trim().ifBlank { "your tablet" }
        return buildString {
            append("It's time to take your tablet. ")
            if (meal.isNotBlank()) append(meal).append(" ")
            append("take ").append(tablet)
            append(". Have a good day, and take care!")
        }
    }
}
