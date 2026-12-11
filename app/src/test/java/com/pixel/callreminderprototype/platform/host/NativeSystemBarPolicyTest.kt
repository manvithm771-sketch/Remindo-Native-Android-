package com.pixel.callreminderprototype.platform.host

import com.pixel.callreminderprototype.core.navigation.RemindoDestination
import org.junit.Assert.assertEquals
import org.junit.Test

class NativeSystemBarPolicyTest {
    private val calendarStyle = NativeSystemBarPolicy.Style(
        color = 0xFF080809.toInt(),
        useDarkIcons = false
    )
    private val tanStyle = NativeSystemBarPolicy.Style(
        color = 0xFFFADFB6.toInt(),
        useDarkIcons = true
    )
    private val accountStyle = NativeSystemBarPolicy.Style(
        color = 0xFF10164F.toInt(),
        useDarkIcons = false
    )

    @Test
    fun reminderAndTodoCalendarsUseDarkBarWithLightIcons() {
        assertEquals(calendarStyle, NativeSystemBarPolicy.forDestination(RemindoDestination.ReminderCalendar.route))
        assertEquals(calendarStyle, NativeSystemBarPolicy.forDestination(RemindoDestination.TodoCalendar.route))
    }

    @Test
    fun accountCreationUsesNavyStatusBarWithLightIcons() {
        assertEquals(
            accountStyle,
            NativeSystemBarPolicy.forDestination(RemindoDestination.OnboardingAccountSetup.route)
        )
    }

    @Test
    fun automationEditorUsesMintBarWithDarkIcons() {
        assertEquals(
            NativeSystemBarPolicy.Style(0xFFD9F0E5.toInt(), useDarkIcons = true),
            NativeSystemBarPolicy.forDestination(RemindoDestination.AutomationEditor.route)
        )
    }

    @Test
    fun weatherUsesPaleMintBarWithDarkIcons() {
        assertEquals(
            NativeSystemBarPolicy.Style(0xFFF5FAF7.toInt(), useDarkIcons = true),
            NativeSystemBarPolicy.forDestination(RemindoDestination.Weather.route)
        )
    }

    @Test
    fun everyDeclaredDestinationHasAnExplicitExpectedStatusBarStyle() {
        RemindoDestination.all.forEach { destination ->
            val expected = when (destination) {
                RemindoDestination.ReminderCalendar,
                RemindoDestination.TodoCalendar -> calendarStyle
                RemindoDestination.OnboardingAccountSetup -> accountStyle
                RemindoDestination.AutomationEditor ->
                    NativeSystemBarPolicy.Style(0xFFD9F0E5.toInt(), useDarkIcons = true)
                RemindoDestination.Weather ->
                    NativeSystemBarPolicy.Style(0xFFF5FAF7.toInt(), useDarkIcons = true)
                else -> tanStyle
            }
            assertEquals("Unexpected status-bar style for ${destination.route}", expected,
                NativeSystemBarPolicy.forDestination(destination.route))
        }
    }

    @Test
    fun unknownAndNullRoutesUseTanFallback() {
        assertEquals(tanStyle, NativeSystemBarPolicy.forDestination("unregistered/route"))
        assertEquals(tanStyle, NativeSystemBarPolicy.forDestination(null))
    }
}
