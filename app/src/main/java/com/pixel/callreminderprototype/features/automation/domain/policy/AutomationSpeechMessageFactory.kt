package com.pixel.callreminderprototype.features.automation.domain.policy

import com.pixel.callreminderprototype.features.automation.domain.model.AutomationItem
import com.pixel.callreminderprototype.features.automation.domain.policy.auto.AutoReminderSpeechPolicy
import com.pixel.callreminderprototype.features.automation.domain.policy.hydration.HydrationSpeechPolicy
import com.pixel.callreminderprototype.features.automation.domain.policy.tablets.TabletSpeechPolicy

/**
 * Dispatches speech generation to the policy owned by each automation category.
 * Keep category wording stable unless a separately approved product change is made.
 */
object AutomationSpeechMessageFactory {
    fun build(item: AutomationItem): String =
        when (item.category.lowercase()) {
            "auto" -> AutoReminderSpeechPolicy.build(item)
            "tablets" -> TabletSpeechPolicy.build(item)
            "hydration" -> HydrationSpeechPolicy.build(item)
            else -> listOf(
                item.title.trim(),
                "Don't push it to tomorrow; you can do it today."
            ).filter { it.isNotBlank() }.joinToString(" ")
        }
}
