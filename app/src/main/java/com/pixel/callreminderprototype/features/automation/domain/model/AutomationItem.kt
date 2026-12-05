package com.pixel.callreminderprototype.features.automation.domain.model

/** Native daily automation record shared by automation storage and alarm delivery. */
data class AutomationItem(
    val id: String,
    val type: String,
    val title: String,
    val city: String,
    val hour: Int,
    val minute: Int,
    val language: String,
    val enabled: Boolean = true,
    val category: String = "auto",
    val subtitle: String = "",
    val mealTiming: String = "",
    val days: List<Int> = emptyList(),
    val startAt: Long? = null
)
