package com.pixel.callreminderprototype.features.reminders.domain.model

/** Native reminder record persisted by ReminderStore and shared with the JS bridge. */
data class ReminderItem(
    val id: String,
    val title: String,
    val timeMillis: Long,
    val language: String,
    val repeat: String,
    val enabled: Boolean = true,
    val description: String = "",
    val completedOccurrenceAt: Long? = null,
    val hiddenFromHome: Boolean = false,
    val startAt: Long? = null
)
