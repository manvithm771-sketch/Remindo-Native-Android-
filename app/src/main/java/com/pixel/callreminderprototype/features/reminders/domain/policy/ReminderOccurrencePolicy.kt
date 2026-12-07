package com.pixel.callreminderprototype.features.reminders.domain.policy

import java.util.Calendar

/**
 * Advances a recurring reminder using local calendar arithmetic.
 *
 * Calendar arithmetic preserves the local wall-clock time across DST changes.
 * Completion timestamps act as a watermark so a clock rollback or lifecycle
 * reconciliation cannot schedule an already-completed occurrence again.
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

    /**
     * Returns the next alarm timestamp, or null when no future occurrence
     * should be scheduled. A completed one-time reminder is terminal.
     */
    fun nextOccurrence(
        timeMillis: Long,
        repeat: String,
        completedOccurrenceAt: Long?,
        nowMillis: Long
    ): Long? {
        if (completedOccurrenceAt != null && completedOccurrenceAt >= timeMillis) {
            if (repeat != "Daily" && repeat != "Weekly") return null

            val incrementDays = if (repeat == "Daily") 1 else 7
            val occurrence = Calendar.getInstance().apply {
                timeInMillis = completedOccurrenceAt
                add(Calendar.DAY_OF_YEAR, incrementDays)
            }
            while (occurrence.timeInMillis <= nowMillis) {
                occurrence.add(Calendar.DAY_OF_YEAR, incrementDays)
            }
            return occurrence.timeInMillis
        }

        if (repeat != "Daily" && repeat != "Weekly") {
            return timeMillis.takeIf { it > nowMillis }
        }

        return advanceOccurrence(timeMillis, repeat, nowMillis)
    }
}
