package com.pixel.callreminderprototype.core.data.local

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
    fun legacyPreferencesAreImportedOnceAndDurableDocumentBecomesAuthoritative() {
        val legacy = context.getSharedPreferences("pixel_call_todos", Context.MODE_PRIVATE)
        legacy.edit().putString("items", """[{"id":"legacy-1"}]""").commit()

        val firstRead = DurableJsonStore.readWithLegacyPreferences(
            context = context,
            name = "todos",
            legacyPreferencesName = "pixel_call_todos",
            legacyKey = "items"
        )
        assertEquals("""[{"id":"legacy-1"}]""", firstRead)
        assertTrue(DurableJsonStore.exists(context, "todos"))

        legacy.edit().putString("items", """[{"id":"changed-legacy"}]""").commit()
        val secondRead = DurableJsonStore.readWithLegacyPreferences(
            context = context,
            name = "todos",
            legacyPreferencesName = "pixel_call_todos",
            legacyKey = "items"
        )
        assertEquals("""[{"id":"legacy-1"}]""", secondRead)
    }

    @Test
    fun emptyLegacyPreferencesDoNotCreateAnEmptyDurableDocument() {
        context.getSharedPreferences("pixel_call_todos", Context.MODE_PRIVATE)
            .edit().putString("items", "[]").commit()

        val raw = DurableJsonStore.readWithLegacyPreferences(
            context = context,
            name = "todos",
            legacyPreferencesName = "pixel_call_todos",
            legacyKey = "items"
        )

        assertEquals("[]", raw)
        assertFalse(DurableJsonStore.exists(context, "todos"))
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
