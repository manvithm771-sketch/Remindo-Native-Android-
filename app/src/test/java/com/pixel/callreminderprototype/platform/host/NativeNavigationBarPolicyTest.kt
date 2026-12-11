package com.pixel.callreminderprototype.platform.host

import com.pixel.callreminderprototype.core.navigation.RemindoDestination
import org.junit.Assert.assertEquals
import org.junit.Test

class NativeNavigationBarPolicyTest {
    @Test
    fun reminderAndTodoCalendarsUseBlackNavigationBarWithLightIcons() {
        val expected = NativeNavigationBarPolicy.Style(0xFF050506.toInt(), useDarkIcons = false)

        assertEquals(expected, NativeNavigationBarPolicy.forDestination(RemindoDestination.ReminderCalendar.route))
        assertEquals(expected, NativeNavigationBarPolicy.forDestination(RemindoDestination.TodoCalendar.route))
    }

    @Test
    fun accountCreationUsesNavyNavigationBarWithLightIcons() {
        assertEquals(
            NativeNavigationBarPolicy.Style(0xFF10164F.toInt(), useDarkIcons = false),
            NativeNavigationBarPolicy.forDestination(RemindoDestination.OnboardingAccountSetup.route)
        )
    }

    @Test
    fun otherRoutesUseTanNavigationBarWithDarkIcons() {
        val expected = NativeNavigationBarPolicy.Style(0xFFFADFB6.toInt(), useDarkIcons = true)

        assertEquals(expected, NativeNavigationBarPolicy.forDestination(RemindoDestination.Home.route))
        assertEquals(expected, NativeNavigationBarPolicy.forDestination(RemindoDestination.Weather.route))
        assertEquals(expected, NativeNavigationBarPolicy.forDestination(null))
    }
}
