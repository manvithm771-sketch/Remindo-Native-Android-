package com.pixel.callreminderprototype.features.automation.domain.policy.hydration

import com.pixel.callreminderprototype.features.automation.domain.model.AutomationItem

/** Speech wording policy for hydration reminders and their configured quantity. */
internal object HydrationSpeechPolicy {
    fun build(item: AutomationItem): String {
        val quantity = item.title.ifBlank { item.subtitle }.trim()
        val amount = if (quantity.isBlank()) "some water" else "$quantity of water"
        return "Leave your work for a moment and take a refreshing water break. " +
            "Drink $amount. Then continue your work."
    }
}
