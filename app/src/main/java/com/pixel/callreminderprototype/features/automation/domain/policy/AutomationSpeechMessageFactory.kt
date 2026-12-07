package com.pixel.callreminderprototype.features.automation.domain.policy

import com.pixel.callreminderprototype.features.automation.domain.model.AutomationItem

/**
 * Builds the spoken message for each automation category.
 *
 * This is feature policy, not Android BroadcastReceiver or Telecom behaviour.
 * Keep wording stable unless a separately approved product change is made.
 */
object AutomationSpeechMessageFactory {
    fun build(item: AutomationItem): String {
        val title = item.title.trim()
        val detail = item.subtitle.trim()
        return when (item.category.lowercase()) {
            "auto" -> {
                val reminderText = detail.ifBlank { title }
                listOf(reminderText, "Believe in your efforts, move forward.")
                    .filter { it.isNotBlank() }
                    .joinToString(" ")
            }
            "tablets" -> {
                val meal = item.mealTiming.trim()
                val tablet = title.ifBlank { "your tablet" }
                buildString {
                    append("It's time to take your tablet. ")
                    if (meal.isNotBlank()) {
                        append(meal).append(" ")
                    }
                    append("take ").append(tablet)
                    append(". Have a good day, and take care!")
                }
            }
            "hydration" -> {
                val quantity = title.ifBlank { detail }.trim()
                val amount = if (quantity.isBlank()) "some water" else "$quantity of water"
                "Leave your work for a moment and take a refreshing water break. " +
                    "Drink $amount. Then continue your work."
            }
            else -> listOf(title, "Don't push it to tomorrow; you can do it today.")
                .filter { it.isNotBlank() }
                .joinToString(" ")
        }
    }
}
