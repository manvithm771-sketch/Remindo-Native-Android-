package com.pixel.callreminderprototype.features.automation.domain.policy.auto

import com.pixel.callreminderprototype.features.automation.domain.model.AutomationItem

/** Speech wording policy for the generic daily auto-reminder category. */
internal object AutoReminderSpeechPolicy {
    fun build(item: AutomationItem): String {
        val reminderText = item.subtitle.trim().ifBlank { item.title.trim() }
        return listOf(reminderText, "Believe in your efforts, move forward.")
            .filter { it.isNotBlank() }
            .joinToString(" ")
    }
}
