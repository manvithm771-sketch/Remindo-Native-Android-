package com.pixel.callreminderprototype.application.navigation

import androidx.compose.runtime.mutableStateListOf

/**
 * Temporary in-process trace for diagnosing first-run navigation on a phone
 * without requiring a computer or ADB. Displayed only in debuggable builds.
 */
internal object OnboardingNavigationTrace {
    val events = mutableStateListOf<String>()

    fun record(message: String) {
        val timestamp = System.currentTimeMillis() % 100000L
        events.add("$timestamp  $message")
        while (events.size > 12) events.removeAt(0)
    }
}
