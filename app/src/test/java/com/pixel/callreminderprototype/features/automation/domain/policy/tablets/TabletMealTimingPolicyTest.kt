package com.pixel.callreminderprototype.features.automation.domain.policy.tablets

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TabletMealTimingPolicyTest {
    @Test
    fun morningOffersBreakfastChoices() {
        val expected = listOf("Before Breakfast", "After Breakfast")
        assertEquals(expected, TabletMealTimingPolicy.availableOptions(5))
        assertEquals(expected, TabletMealTimingPolicy.availableOptions(11))
    }

    @Test
    fun middayOffersLunchChoices() {
        val expected = listOf("Before Lunch", "After Lunch")
        assertEquals(expected, TabletMealTimingPolicy.availableOptions(12))
        assertEquals(expected, TabletMealTimingPolicy.availableOptions(14))
    }

    @Test
    fun eveningOffersDinnerChoices() {
        val expected = listOf("Before Dinner", "After Dinner")
        assertEquals(expected, TabletMealTimingPolicy.availableOptions(18))
        assertEquals(expected, TabletMealTimingPolicy.availableOptions(22))
    }

    @Test
    fun unavailableMealWindowsOfferNoChoices() {
        listOf(0, 4, 15, 17, 23).forEach { hour ->
            assertTrue(
                "Expected no meal options at hour $hour",
                TabletMealTimingPolicy.availableOptions(hour).isEmpty()
            )
        }
    }
}
