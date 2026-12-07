package com.pixel.callreminderprototype.platform.telecom

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReminderCallPayloadPolicyTest {
    @Test
    fun preservesExistingManagedPhoneAccountIdentity() {
        assertEquals("call_reminder_managed_account", ReminderTelecomGateway.PHONE_ACCOUNT_ID)
        assertEquals("Call Reminder - Reminder Alerts", ReminderTelecomGateway.PHONE_ACCOUNT_LABEL)
    }

    @Test
    fun preservesReminderOccurrenceIdentityForNormalReminderCalls() {
        val payload = ReminderCallPayloadPolicy.create(
            title = "Medicine",
            callerName = null,
            speechLanguage = "en",
            spokenMessage = "Take your tablet",
            reminderId = "reminder-42",
            occurrenceTimeMillis = 1_800_000_000_000L
        )
        assertEquals("Medicine", payload.title)
        assertEquals("reminder-42", payload.reminderId)
        assertEquals(1_800_000_000_000L, payload.occurrenceTimeMillis)
    }

    @Test
    fun automationAndWeatherCallsDoNotReceiveReminderCompletionMetadata() {
        val payload = ReminderCallPayloadPolicy.create(
            title = "Weather",
            callerName = "Weather",
            speechLanguage = "en",
            spokenMessage = "Forecast",
            reminderId = "",
            occurrenceTimeMillis = 1_800_000_000_000L
        )
        assertNull(payload.reminderId)
        assertNull(payload.occurrenceTimeMillis)
    }

    @Test
    fun rejectsNonPositiveOccurrenceTimestamp() {
        val payload = ReminderCallPayloadPolicy.create(
            title = "Reminder",
            callerName = null,
            speechLanguage = "en",
            spokenMessage = "Message",
            reminderId = "reminder-1",
            occurrenceTimeMillis = 0L
        )
        assertEquals("reminder-1", payload.reminderId)
        assertNull(payload.occurrenceTimeMillis)
    }

    @Test
    fun suppliesStableDefaultsForBlankTitleAndLanguage() {
        val payload = ReminderCallPayloadPolicy.create(
            title = " ",
            callerName = null,
            speechLanguage = " ",
            spokenMessage = null,
            reminderId = null,
            occurrenceTimeMillis = null
        )
        assertEquals("Reminder", payload.title)
        assertEquals("en", payload.speechLanguage)
    }
}
