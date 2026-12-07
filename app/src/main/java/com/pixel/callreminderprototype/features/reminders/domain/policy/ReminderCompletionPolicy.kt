package com.pixel.callreminderprototype.features.reminders.domain.policy

/**
 * Prevents late or repeated Telecom callbacks from replacing a newer completed
 * reminder occurrence with an older occurrence timestamp.
 */
object ReminderCompletionPolicy {
    fun shouldApply(currentCompletedAt: Long?, requestedOccurrenceAt: Long): Boolean {
        if (requestedOccurrenceAt <= 0L) return false
        return currentCompletedAt == null || requestedOccurrenceAt > currentCompletedAt
    }
}
