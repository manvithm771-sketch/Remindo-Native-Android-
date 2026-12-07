package com.pixel.callreminderprototype.platform.alarm

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.pixel.callreminderprototype.platform.alarm.AutomationAlarmReceiver
import com.pixel.callreminderprototype.InstrumentedTestData
import com.pixel.callreminderprototype.platform.alarm.ReminderAlarmReceiver
import com.pixel.callreminderprototype.platform.alarm.WeatherAlarmReceiver
import com.pixel.callreminderprototype.features.automation.data.local.AutomationLocalDataSource
import com.pixel.callreminderprototype.features.automation.domain.model.AutomationItem
import com.pixel.callreminderprototype.features.reminders.data.local.ReminderLocalDataSource
import com.pixel.callreminderprototype.features.weather.data.local.WeatherSettingsLocalDataSource
import com.pixel.callreminderprototype.features.reminders.domain.model.ReminderItem
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NativeAlarmCoordinatorInstrumentedTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val reminderId = "phase-4-3-10-reminder"
    private val automationId = "phase-4-3-10-automation"

    @Before
    fun setUp() {
        InstrumentedTestData.clear(context)
    }

    @After
    fun tearDown() {
        ReminderAlarmScheduler.cancel(context, reminderId)
        AutomationAlarmScheduler.cancel(context, automationId)
        WeatherAlarmScheduler.cancelScheduled(context)
        InstrumentedTestData.clear(context)
    }

    @Test
    fun reconcileAllRestoresReminderAndAutomationPendingIntentsIdempotently() {
        ReminderLocalDataSource.save(
            context,
            ReminderItem(
                id = reminderId,
                title = "Coordinator test reminder",
                timeMillis = System.currentTimeMillis() + 3_600_000L,
                language = "en",
                repeat = "None",
                enabled = true
            )
        )
        AutomationLocalDataSource.save(
            context,
            AutomationItem(
                id = automationId,
                type = AutomationLocalDataSource.TYPE_REMINDER,
                title = "Coordinator test automation",
                city = "",
                hour = 23,
                minute = 59,
                language = "en",
                enabled = true
            )
        )

        NativeAlarmCoordinator.reconcileAll(context)
        val restoredReminderPendingIntent = reminderPendingIntent()
        val restoredAutomationPendingIntent = automationPendingIntent()

        assertNotNull(restoredReminderPendingIntent)
        assertNotNull(restoredAutomationPendingIntent)

        NativeAlarmCoordinator.reconcileAll(context)

        assertNotNull(reminderPendingIntent())
        assertNotNull(automationPendingIntent())
    }

    @Test
    fun reconcileAllDoesNotCreateAlarmsForDisabledRecords() {
        val previouslyScheduled = ReminderItem(
            id = reminderId,
            title = "Previously scheduled reminder",
            timeMillis = System.currentTimeMillis() + 3_600_000L,
            language = "en",
            repeat = "None",
            enabled = true
        )
        ReminderAlarmScheduler.schedule(context, previouslyScheduled)
        ReminderLocalDataSource.saveAll(context, listOf(previouslyScheduled.copy(enabled = false)))
        AutomationLocalDataSource.save(
            context,
            AutomationItem(
                id = automationId,
                type = AutomationLocalDataSource.TYPE_REMINDER,
                title = "Disabled automation",
                city = "",
                hour = 23,
                minute = 59,
                language = "en",
                enabled = false
            )
        )

        NativeAlarmCoordinator.reconcileAll(context)

        assertNull(reminderPendingIntent())
        assertNull(automationPendingIntent())
    }


    @Test
    fun weatherReconciliationCancelsStaleAlarmWhenSettingsAreDisabledOrCityIsBlank() {
        WeatherSettingsLocalDataSource.save(context, "Bengaluru", "en", true)
        WeatherAlarmScheduler.scheduleNext(context, enabled = true, city = "Bengaluru")
        assertNotNull(weatherPendingIntent())

        WeatherSettingsLocalDataSource.save(context, "Bengaluru", "en", false)
        WeatherAlarmScheduler.scheduleNext(context, enabled = false, city = "Bengaluru")
        assertNull(weatherPendingIntent())

        WeatherSettingsLocalDataSource.save(context, "Bengaluru", "en", true)
        WeatherAlarmScheduler.scheduleNext(context, enabled = true, city = "Bengaluru")
        assertNotNull(weatherPendingIntent())

        WeatherSettingsLocalDataSource.save(context, "", "en", true)
        WeatherAlarmScheduler.scheduleNext(context, enabled = true, city = "")
        assertNull(weatherPendingIntent())
    }

    private fun weatherPendingIntent(): PendingIntent? = PendingIntent.getBroadcast(
        context,
        8021,
        Intent(context, WeatherAlarmReceiver::class.java)
            .setAction("com.pixel.callreminderprototype.WEATHER_CALL"),
        PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
    )

    private fun reminderPendingIntent(): PendingIntent? = PendingIntent.getBroadcast(
        context,
        reminderId.hashCode(),
        Intent(context, ReminderAlarmReceiver::class.java)
            .setAction("com.pixel.callreminderprototype.REMINDER_$reminderId"),
        PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
    )

    private fun automationPendingIntent(): PendingIntent? = PendingIntent.getBroadcast(
        context,
        automationId.hashCode(),
        Intent(context, AutomationAlarmReceiver::class.java)
            .setAction("com.pixel.callreminderprototype.AUTOMATION_$automationId"),
        PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
    )
}
