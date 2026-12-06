package com.pixel.callreminderprototype.features.automation.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.pixel.callreminderprototype.InstrumentedTestData
import com.pixel.callreminderprototype.data.local.DurableJsonStore
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AutomationStoreMigrationInstrumentedTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Before
    fun setUp() = InstrumentedTestData.clear(context)

    @After
    fun tearDown() = InstrumentedTestData.clear(context)

    @Test
    fun legacyAutomationKeepsTemplateFieldsAndNormalizesToDailySchedule() {
        context.getSharedPreferences("pixel_daily_automations", Context.MODE_PRIVATE).edit()
            .putString(
                "items",
                """[{"id":"legacy-tablet","type":"REMINDER","title":"Vitamin D","city":"","hour":8,"minute":30,"language":"en","enabled":true,"category":"tablets","subtitle":"Tablet reminder","mealTiming":"After breakfast","days":[1,3,5],"startAt":1796553600000}]"""
            ).commit()

        val migrated = AutomationStore.all(context).single()
        assertEquals("legacy-tablet", migrated.id)
        assertEquals("tablets", migrated.category)
        assertEquals("Tablet reminder", migrated.subtitle)
        assertEquals("After breakfast", migrated.mealTiming)
        assertEquals(8, migrated.hour)
        assertEquals(30, migrated.minute)
        assertTrue(migrated.days.isEmpty())
        assertEquals(1796553600000L, migrated.startAt ?: -1L)
        assertTrue(DurableJsonStore.exists(context, "automations"))
    }
}
