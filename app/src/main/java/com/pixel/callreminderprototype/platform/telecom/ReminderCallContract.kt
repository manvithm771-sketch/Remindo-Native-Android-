package com.pixel.callreminderprototype.platform.telecom

import android.os.Bundle

/**
 * Canonical payload contract shared by every producer and the Telecom connection.
 * Keep the literal extra names stable: existing calls and Android Telecom requests
 * depend on these keys.
 */
object ReminderCallContract {
    const val EXTRA_REMINDER_TITLE = "extra_reminder_title"
    const val EXTRA_CALLER_NAME = "extra_caller_name"
    const val EXTRA_SPEECH_LANGUAGE = "extra_speech_language"
    const val EXTRA_SPOKEN_MESSAGE = "extra_spoken_message"
    const val EXTRA_REMINDER_ID = "extra_reminder_id"
    const val EXTRA_OCCURRENCE_TIME = "extra_occurrence_time"

    fun createExtras(
        title: String,
        callerName: String? = null,
        speechLanguage: String = "en",
        spokenMessage: String? = null,
        reminderId: String? = null,
        occurrenceTimeMillis: Long? = null
    ): Bundle = Bundle().apply {
        putString(EXTRA_REMINDER_TITLE, title)
        callerName?.let { putString(EXTRA_CALLER_NAME, it) }
        putString(EXTRA_SPEECH_LANGUAGE, speechLanguage)
        spokenMessage?.let { putString(EXTRA_SPOKEN_MESSAGE, it) }
        reminderId?.let { putString(EXTRA_REMINDER_ID, it) }
        occurrenceTimeMillis?.let { putLong(EXTRA_OCCURRENCE_TIME, it) }
    }
}
