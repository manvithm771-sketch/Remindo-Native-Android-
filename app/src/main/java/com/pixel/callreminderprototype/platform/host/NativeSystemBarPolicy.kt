package com.pixel.callreminderprototype.platform.host

/** Pure route-to-system-bar policy matching the legacy frontend's top-edge colours. */
internal object NativeSystemBarPolicy {
    data class Style(
        val color: Int,
        val useDarkIcons: Boolean
    )

    private const val TAN = 0xFFFADFB6.toInt()
    private const val BLACK = 0xFF080809.toInt()
    private const val AUTOMATION_MINT = 0xFFD9F0E5.toInt()
    private const val WEATHER_MINT = 0xFFF5FAF7.toInt()

    fun forDestination(route: String?): Style = when (route) {
        "reminders/calendar", "todo/calendar" -> Style(BLACK, useDarkIcons = false)
        "automation/editor" -> Style(AUTOMATION_MINT, useDarkIcons = true)
        "weather" -> Style(WEATHER_MINT, useDarkIcons = true)
        else -> Style(TAN, useDarkIcons = true)
    }
}
