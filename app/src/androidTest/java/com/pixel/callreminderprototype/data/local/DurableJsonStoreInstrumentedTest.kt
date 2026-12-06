package com.pixel.callreminderprototype.data.local

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.pixel.callreminderprototype.InstrumentedTestData
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DurableJsonStoreInstrumentedTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Before
    fun setUp() = InstrumentedTestData.clear(context)

    @After
    fun tearDown() = InstrumentedTestData.clear(context)

    @Test
    fun missingDocumentReturnsCallerFallbackAndDoesNotCreateARecord() {
        assertFalse(DurableJsonStore.exists(context, "instrumented-test"))
        assertEquals("{\"fallback\":true}", DurableJsonStore.read(context, "instrumented-test", "{\"fallback\":true}"))
        assertFalse(DurableJsonStore.exists(context, "instrumented-test"))
    }

    @Test
    fun writesAndReplacementsAreReadableAsCompleteDocuments() {
        DurableJsonStore.write(context, "instrumented-test", "{\"version\":1}")
        assertTrue(DurableJsonStore.exists(context, "instrumented-test"))
        assertEquals("{\"version\":1}", DurableJsonStore.read(context, "instrumented-test"))

        DurableJsonStore.write(context, "instrumented-test", "{\"version\":2,\"payload\":[1,2,3]}")
        assertEquals("{\"version\":2,\"payload\":[1,2,3]}", DurableJsonStore.read(context, "instrumented-test"))
    }
}
