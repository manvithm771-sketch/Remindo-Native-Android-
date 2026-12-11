package com.pixel.callreminderprototype.platform.host

import com.pixel.callreminderprototype.core.navigation.RemindoDestination

/**
 * Single route-to-status-bar policy for the native Compose host.
 *
 * Navigation-bar styling is Activity-owned and intentionally excluded here.
 */
internal object NativeSystemBarPolicy {
    data class Style(
        val color: Int,
        val useDarkIcons: Boolean
    )

    private const val TAN = 0xFFFADFB6.toInt()
    private const val BLACK = 0xFF080809.toInt()
    private const val AUTOMATION_MINT = 0xFFD9F0E5.toInt()
    private const val WEATHER_MINT = 0xFFF5FAF7.toInt()
    private const val ACCOUNT_NAVY = 0xFF10164F.toInt()

    fun forDestination(route: String?): Style = when (route) {
        RemindoDestination.ReminderCalendar.route,
        RemindoDestination.TodoCalendar.route -> Style(BLACK, useDarkIcons = false)

        RemindoDestination.OnboardingAccountSetup.route -> Style(ACCOUNT_NAVY, useDarkIcons = false)

        RemindoDestination.AutomationEditor.route -> Style(AUTOMATION_MINT, useDarkIcons = true)
        RemindoDestination.Weather.route -> Style(WEATHER_MINT, useDarkIcons = true)
        else -> Style(TAN, useDarkIcons = true)
    }
}
