package com.pixel.callreminderprototype.core.common

import com.pixel.callreminderprototype.core.common.MotivationQuotes

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MotivationQuotesTest {
    @Test
    fun nativeQuoteLibraryContainsAllOneHundredTwelveEntries() {
        assertEquals(112, MotivationQuotes.all.size)
    }

    @Test
    fun nextIndexAlwaysReturnsAnExistingQuote() {
        repeat(100) {
            assertTrue(MotivationQuotes.nextIndex(-1) in MotivationQuotes.all.indices)
        }
    }

    @Test
    fun nextIndexNeverRepeatsTheExcludedQuote() {
        repeat(100) {
            val previous = it % MotivationQuotes.all.size
            val next = MotivationQuotes.nextIndex(previous)
            assertNotEquals(previous, next)
            assertTrue(next in MotivationQuotes.all.indices)
        }
    }
}
