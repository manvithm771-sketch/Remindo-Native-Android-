package com.pixel.callreminderprototype.features.automation.data.local

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.pixel.callreminderprototype.platform.alarm.AutomationAlarmReceiver
import com.pixel.callreminderprototype.platform.alarm.AutomationAlarmScheduler
import com.pixel.callreminderprototype.InstrumentedTestData
import com.pixel.callreminderprototype.core.data.local.DurableJsonStore
import com.pixel.callreminderprototype.features.automation.domain.model.AutomationItem
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AutomationLocalDataSourceMigrationInstrumentedTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    private val weatherTestIds = listOf(
        "weather-persist-001",
        "weather-edit-001",
        "weather-lifecycle-001"
    )

    @Before
    fun setUp() = clearTestData()

    @After
    fun tearDown() = clearTestData()

    private fun clearTestData() {
        weatherTestIds.forEach { AutomationAlarmScheduler.cancel(context, it) }
        InstrumentedTestData.clear(context)
    }

    @Test
    fun legacyAutomationKeepsTemplateFieldsAndNormalizesToDailySchedule() {
        context.getSharedPreferences("pixel_daily_automations", Context.MODE_PRIVATE).edit()
            .putString(
                "items",
                """[{"id":"legacy-tablet","type":"REMINDER","title":"Vitamin D","city":"","hour":8,"minute":30,"language":"en","enabled":true,"category":"tablets","subtitle":"Tablet reminder","mealTiming":"After breakfast","days":[1,3,5],"startAt":1796553600000}]"""
            ).commit()

        val migrated = AutomationLocalDataSource.all(context).single()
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

    @Test
    fun weatherSchedulePersistsAllDeliveryFieldsAndCreatesStableAlarmIdentity() {
        val weather = AutomationItem(
            id = "weather-persist-001",
            type = AutomationLocalDataSource.TYPE_WEATHER,
            title = "Weather - Bengaluru",
            city = "Bengaluru",
            hour = 7,
            minute = 45,
            language = "kn",
            enabled = true,
            category = "weather",
            startAt = 1796553600000L
        )

        AutomationLocalDataSource.save(context, weather)
        AutomationAlarmScheduler.schedule(context, weather)

        val restored = AutomationLocalDataSource.all(context).single()
        assertEquals(weather.id, restored.id)
        assertEquals(AutomationLocalDataSource.TYPE_WEATHER, restored.type)
        assertEquals("Weather - Bengaluru", restored.title)
        assertEquals("Bengaluru", restored.city)
        assertEquals(7, restored.hour)
        assertEquals(45, restored.minute)
        assertEquals("kn", restored.language)
        assertTrue(restored.enabled)
        assertEquals(1796553600000L, restored.startAt ?: -1L)
        assertTrue(restored.days.isEmpty())
        assertNotNull(findAutomationAlarm(weather.id))
    }

    @Test
    fun editingWeatherScheduleUpdatesExistingRecordWithoutChangingItsIdentity() {
        val original = AutomationItem(
            id = "weather-edit-001",
            type = AutomationLocalDataSource.TYPE_WEATHER,
            title = "Weather - Mysuru",
            city = "Mysuru",
            hour = 8,
            minute = 0,
            language = "en",
            enabled = true,
            category = "weather"
        )
        AutomationLocalDataSource.save(context, original)
        AutomationAlarmScheduler.schedule(context, original)

        val edited = original.copy(
            title = "Weather - Bengaluru",
            city = "Bengaluru",
            hour = 9,
            minute = 20
        )
        AutomationLocalDataSource.save(context, edited)
        AutomationAlarmScheduler.schedule(context, edited)

        val records = AutomationLocalDataSource.all(context)
        assertEquals(1, records.size)
        assertEquals(original.id, records.single().id)
        assertEquals("Bengaluru", records.single().city)
        assertEquals(9, records.single().hour)
        assertEquals(20, records.single().minute)
        assertNotNull(findAutomationAlarm(original.id))
    }

    @Test
    fun scheduleAllRebuildsWeatherAlarmAndPauseOrDeleteCancelsIt() {
        val weather = AutomationItem(
            id = "weather-lifecycle-001",
            type = AutomationLocalDataSource.TYPE_WEATHER,
            title = "Weather - Delhi",
            city = "Delhi",
            hour = 6,
            minute = 15,
            language = "en",
            enabled = true,
            category = "weather"
        )
        AutomationLocalDataSource.save(context, weather)
        AutomationAlarmScheduler.schedule(context, weather)
        assertNotNull(findAutomationAlarm(weather.id))

        AutomationAlarmScheduler.cancel(context, weather.id)
        assertNull(findAutomationAlarm(weather.id))

        AutomationLocalDataSource.all(context).filter { it.enabled }.forEach { AutomationAlarmScheduler.schedule(context, it) }
        assertNotNull(findAutomationAlarm(weather.id))

        AutomationLocalDataSource.setEnabled(context, weather.id, false)
        AutomationAlarmScheduler.cancel(context, weather.id)
        assertFalse(AutomationLocalDataSource.all(context).single().enabled)
        assertNull(findAutomationAlarm(weather.id))

        AutomationLocalDataSource.setEnabled(context, weather.id, true)
        AutomationAlarmScheduler.schedule(context, AutomationLocalDataSource.all(context).single())
        assertTrue(AutomationLocalDataSource.all(context).single().enabled)
        assertNotNull(findAutomationAlarm(weather.id))

        AutomationLocalDataSource.delete(context, weather.id)
        AutomationAlarmScheduler.cancel(context, weather.id)
        assertTrue(AutomationLocalDataSource.all(context).isEmpty())
        assertNull(findAutomationAlarm(weather.id))
    }

    private fun findAutomationAlarm(id: String): PendingIntent? {
        val intent = Intent(context, AutomationAlarmReceiver::class.java).apply {
            action = "com.pixel.callreminderprototype.AUTOMATION_$id"
        }
        return PendingIntent.getBroadcast(
            context,
            id.hashCode(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
