package com.pixel.callreminderprototype.platform.tts

import java.time.LocalTime

/**
 * Builds the spoken greeting and reminder body independently of Telecom and TTS.
 * Time windows intentionally match the existing Remindo voice behaviour.
 */
object ReminderSpeechMessageFactory {
    fun build(
        title: String,
        customSpokenMessage: String?,
        now: LocalTime = LocalTime.now()
    ): String {
        val minuteOfDay = now.hour * 60 + now.minute
        val greeting = when (minuteOfDay) {
            in 300..719 -> "Good morning!"
            in 720..929 -> "Good afternoon!"
            in 990..1229 -> "Good evening!"
            else -> ""
        }
        val spokenBody = customSpokenMessage?.takeIf { it.isNotBlank() } ?: title
        return (listOf("Hello boss.", greeting, spokenBody))
            .filter { it.isNotBlank() }
            .joinToString(" ")
    }
}
