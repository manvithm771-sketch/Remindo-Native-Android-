package com.pixel.callreminderprototype.platform.host

import com.pixel.callreminderprototype.core.navigation.RemindoDestination

/** Route-specific navigation-bar appearance; calendar surfaces use a black system bar. */
internal object NativeNavigationBarPolicy {
    data class Style(
        val color: Int,
        val useDarkIcons: Boolean
    )

    private const val TAN = 0xFFFADFB6.toInt()
    private const val BLACK = 0xFF050506.toInt()
    private const val ACCOUNT_NAVY = 0xFF10164F.toInt()

    fun forDestination(route: String?): Style = when (route) {
        RemindoDestination.ReminderCalendar.route,
        RemindoDestination.TodoCalendar.route -> Style(BLACK, useDarkIcons = false)
        RemindoDestination.OnboardingAccountSetup.route -> Style(ACCOUNT_NAVY, useDarkIcons = false)
        else -> Style(TAN, useDarkIcons = true)
    }
}
