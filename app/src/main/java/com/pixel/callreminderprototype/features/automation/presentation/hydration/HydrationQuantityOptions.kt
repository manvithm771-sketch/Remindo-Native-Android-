package com.pixel.callreminderprototype.features.automation.presentation.hydration

/** Canonical hydration wheel values shared by the native picker and tests. */
internal object HydrationQuantityOptions {
    val values: List<String> =
        (0 until 18).map { "${100 + it * 50} mL" } +
            (0 until 19).map {
                val liters = 1.0 + it * 0.5
                "${if (liters % 1.0 == 0.0) liters.toInt().toString() else liters.toString()} L"
            }

    fun indexOf(value: String): Int =
        values.indexOfFirst { it.equals(value.trim().replace(Regex("\\s+"), " "), ignoreCase = true) }
            .takeIf { it >= 0 } ?: 3

    fun valueAt(index: Int): String = values.getOrElse(index) { values[3] }
}
