package com.pixel.callreminderprototype.features.reminders.domain.policy

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReminderCompletionPolicyTest {
    @Test
    fun appliesFirstCompletion() {
        assertTrue(ReminderCompletionPolicy.shouldApply(null, 1_000L))
    }

    @Test
    fun ignoresDuplicateCompletionForSameOccurrence() {
        assertFalse(ReminderCompletionPolicy.shouldApply(1_000L, 1_000L))
    }

    @Test
    fun ignoresLateCallbackForOlderOccurrence() {
        assertFalse(ReminderCompletionPolicy.shouldApply(2_000L, 1_000L))
    }

    @Test
    fun acceptsNewerOccurrence() {
        assertTrue(ReminderCompletionPolicy.shouldApply(1_000L, 2_000L))
    }

    @Test
    fun rejectsInvalidOccurrenceTimestamp() {
        assertFalse(ReminderCompletionPolicy.shouldApply(null, 0L))
        assertFalse(ReminderCompletionPolicy.shouldApply(null, -1L))
    }
}
