package com.pixel.callreminderprototype.core.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RemindoDestinationRegistryTest {

    @Test
    fun everyDestinationHasANonBlankUniqueRoute() {
        val destinations = RemindoDestination.all

        assertTrue("Destination registry must not be empty", destinations.isNotEmpty())
        assertTrue("Every destination must have a route", destinations.all { it.route.isNotBlank() })
        assertEquals(
            "Destination routes must be unique",
            destinations.size,
            destinations.map { it.route }.toSet().size
        )
    }

    @Test
    fun everyBottomBarDestinationIsPartOfTheFullRegistry() {
        val allRoutes = RemindoDestination.all.map { it.route }.toSet()

        assertTrue(
            "Every bottom-bar destination must be registered",
            RemindoDestination.bottomBar.all { it.route in allRoutes }
        )
    }
}
