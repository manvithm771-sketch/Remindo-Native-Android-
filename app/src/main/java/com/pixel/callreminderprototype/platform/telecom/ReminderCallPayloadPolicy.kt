package com.pixel.callreminderprototype.platform.telecom

/** Normalizes Telecom payload metadata without changing the public extra-key contract. */
internal object ReminderCallPayloadPolicy {
    data class Payload(
        val title: String,
        val callerName: String?,
        val speechLanguage: String,
        val spokenMessage: String?,
        val reminderId: String?,
        val occurrenceTimeMillis: Long?
    )

    fun create(
        title: String,
        callerName: String?,
        speechLanguage: String,
        spokenMessage: String?,
        reminderId: String?,
        occurrenceTimeMillis: Long?
    ): Payload {
        val validReminderId = reminderId?.takeIf { it.isNotBlank() }
        return Payload(
            title = title.ifBlank { "Reminder" },
            callerName = callerName,
            speechLanguage = speechLanguage.ifBlank { "en" },
            spokenMessage = spokenMessage,
            reminderId = validReminderId,
            occurrenceTimeMillis = occurrenceTimeMillis
                ?.takeIf { validReminderId != null && it > 0L }
        )
    }
}
