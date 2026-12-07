package com.pixel.callreminderprototype.features.automation.presentation.hydration

import org.junit.Assert.assertEquals
import org.junit.Test

class HydrationQuantityOptionsTest {
    @Test
    fun exposesAllThirtySevenSupportedQuantities() {
        assertEquals(37, HydrationQuantityOptions.values.size)
    }

    @Test
    fun startsAtOneHundredMillilitresAndEndsAtTenLitres() {
        assertEquals("100 mL", HydrationQuantityOptions.valueAt(0))
        assertEquals("10 L", HydrationQuantityOptions.valueAt(36))
    }

    @Test
    fun preservesMillilitreToLitreBoundary() {
        assertEquals("950 mL", HydrationQuantityOptions.valueAt(17))
        assertEquals("1 L", HydrationQuantityOptions.valueAt(18))
    }

    @Test
    fun defaultsBlankOrUnknownValuesToTwoHundredFiftyMillilitres() {
        assertEquals(3, HydrationQuantityOptions.indexOf(""))
        assertEquals(3, HydrationQuantityOptions.indexOf("not a quantity"))
        assertEquals("250 mL", HydrationQuantityOptions.valueAt(3))
    }

    @Test
    fun matchesExistingValuesWithoutCaseOrExtraWhitespaceSensitivity() {
        assertEquals(18, HydrationQuantityOptions.indexOf("  1   l "))
        assertEquals(36, HydrationQuantityOptions.indexOf("10 L"))
    }
}
