package com.pixel.callreminderprototype.features.reminders.domain

import java.util.Calendar

/**
 * Advances a recurring reminder using local calendar arithmetic.
 *
 * This mirrors the former TypeScript advanceOccurrence contract: Daily and
 * Weekly reminders advance until their next occurrence is strictly after now.
 * Calendar arithmetic preserves the local wall-clock time across DST changes.
 */
object ReminderOccurrencePolicy {
    fun advanceOccurrence(
        timeMillis: Long,
        repeat: String,
        nowMillis: Long = System.currentTimeMillis()
    ): Long {
        if (repeat != "Daily" && repeat != "Weekly") return timeMillis

        val occurrence = Calendar.getInstance().apply {
            timeInMillis = timeMillis
        }
        val incrementDays = if (repeat == "Daily") 1 else 7

        while (occurrence.timeInMillis <= nowMillis) {
            occurrence.add(Calendar.DAY_OF_YEAR, incrementDays)
        }
        return occurrence.timeInMillis
    }
}
