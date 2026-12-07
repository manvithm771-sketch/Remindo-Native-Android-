package com.pixel.callreminderprototype.features.reminders.data.local

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.pixel.callreminderprototype.InstrumentedTestData
import com.pixel.callreminderprototype.core.data.local.DurableJsonStore
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReminderLocalDataSourceMigrationInstrumentedTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Before
    fun setUp() = InstrumentedTestData.clear(context)

    @After
    fun tearDown() = InstrumentedTestData.clear(context)

    @Test
    fun legacyReminderMigratesWithOptionalFieldsAndDurableDataBecomesAuthoritative() {
        val legacy = context.getSharedPreferences("pixel_call_reminders", Context.MODE_PRIVATE)
        legacy.edit().putString(
            "items",
            """[{"id":"legacy-reminder","title":"Read chemistry","timeMillis":1796553600000,"language":"en","repeat":"Daily","enabled":true,"description":"Chapter 4","completedOccurrenceAt":1796550000000,"hiddenFromHome":true,"startAt":1796540000000}]"""
        ).commit()

        val migrated = ReminderLocalDataSource.all(context).single()
        assertEquals("legacy-reminder", migrated.id)
        assertEquals("Read chemistry", migrated.title)
        assertEquals("Daily", migrated.repeat)
        assertEquals("Chapter 4", migrated.description)
        assertEquals(1796550000000L, migrated.completedOccurrenceAt ?: -1L)
        assertTrue(migrated.hiddenFromHome)
        assertEquals(1796540000000L, migrated.startAt ?: -1L)
        assertTrue(DurableJsonStore.exists(context, "reminders"))

        legacy.edit().putString("items", """[{"id":"changed-legacy","title":"Must not replace"}]""").commit()
        assertEquals("legacy-reminder", ReminderLocalDataSource.all(context).single().id)
        assertFalse(ReminderLocalDataSource.all(context).any { it.id == "changed-legacy" })
    }
}
