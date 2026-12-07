package com.pixel.callreminderprototype.application.navigation

import com.pixel.callreminderprototype.core.navigation.RemindoDestination

import com.pixel.callreminderprototype.application.navigation.NativeNavigationPolicy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NativeNavigationPolicyTest {
    @Test
    fun homeAndReminderRoutesSelectReminderRoot() {
        assertEquals(
            RemindoDestination.Reminders,
            NativeNavigationPolicy.rootSelection(RemindoDestination.Home.route)
        )
        assertEquals(
            RemindoDestination.Reminders,
            NativeNavigationPolicy.rootSelection(RemindoDestination.Reminders.route)
        )
    }

    @Test
    fun automationRouteSelectsAutomationRoot() {
        assertEquals(
            RemindoDestination.Automation,
            NativeNavigationPolicy.rootSelection(RemindoDestination.Automation.route)
        )
    }

    @Test
    fun todoRouteSelectsTodoRoot() {
        assertEquals(
            RemindoDestination.Todo,
            NativeNavigationPolicy.rootSelection(RemindoDestination.Todo.route)
        )
    }

    @Test
    fun nestedAndUnknownRoutesDoNotSelectARootTab() {
        assertNull(NativeNavigationPolicy.rootSelection(RemindoDestination.ReminderEditor.route))
        assertNull(NativeNavigationPolicy.rootSelection(RemindoDestination.AutomationEditor.route))
        assertNull(NativeNavigationPolicy.rootSelection(RemindoDestination.Weather.route))
        assertNull(NativeNavigationPolicy.rootSelection(null))
    }
}
