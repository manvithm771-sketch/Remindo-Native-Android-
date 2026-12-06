package com.pixel.callreminderprototype.platform.host

import org.junit.Assert.assertEquals
import org.junit.Test

class NativeSystemBarPolicyTest {
    @Test
    fun reminderAndTodoCalendarsUseDarkBarWithLightIcons() {
        val expected = NativeSystemBarPolicy.Style(
            color = 0xFF080809.toInt(),
            useDarkIcons = false
        )

        assertEquals(expected, NativeSystemBarPolicy.forDestination("reminders/calendar"))
        assertEquals(expected, NativeSystemBarPolicy.forDestination("todo/calendar"))
    }

    @Test
    fun automationEditorUsesMintBarWithDarkIcons() {
        assertEquals(
            NativeSystemBarPolicy.Style(0xFFD9F0E5.toInt(), useDarkIcons = true),
            NativeSystemBarPolicy.forDestination("automation/editor")
        )
    }

    @Test
    fun weatherUsesPaleMintBarWithDarkIcons() {
        assertEquals(
            NativeSystemBarPolicy.Style(0xFFF5FAF7.toInt(), useDarkIcons = true),
            NativeSystemBarPolicy.forDestination("weather")
        )
    }

    @Test
    fun allOtherAndUnknownDestinationsUseTanBarWithDarkIcons() {
        val expected = NativeSystemBarPolicy.Style(0xFFFADFB6.toInt(), useDarkIcons = true)

        assertEquals(expected, NativeSystemBarPolicy.forDestination("home"))
        assertEquals(expected, NativeSystemBarPolicy.forDestination("profile"))
        assertEquals(expected, NativeSystemBarPolicy.forDestination(null))
    }
}
