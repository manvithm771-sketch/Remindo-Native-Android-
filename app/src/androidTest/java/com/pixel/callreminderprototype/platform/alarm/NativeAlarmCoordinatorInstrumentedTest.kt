package com.pixel.callreminderprototype.platform.alarm

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.pixel.callreminderprototype.AutomationAlarmReceiver
import com.pixel.callreminderprototype.InstrumentedTestData
import com.pixel.callreminderprototype.ReminderAlarmReceiver
import com.pixel.callreminderprototype.features.automation.data.AutomationStore
import com.pixel.callreminderprototype.features.automation.domain.model.AutomationItem
import com.pixel.callreminderprototype.features.reminders.data.ReminderStore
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
        ReminderStore.cancel(context, reminderId)
        AutomationStore.cancel(context, automationId)
        InstrumentedTestData.clear(context)
    }

    @Test
    fun reconcileAllRestoresReminderAndAutomationPendingIntentsIdempotently() {
        ReminderStore.save(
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
        AutomationStore.save(
            context,
            AutomationItem(
                id = automationId,
                type = AutomationStore.TYPE_REMINDER,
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
        ReminderStore.save(
            context,
            ReminderItem(
                id = reminderId,
                title = "Disabled reminder",
                timeMillis = System.currentTimeMillis() + 3_600_000L,
                language = "en",
                repeat = "None",
                enabled = false
            )
        )
        AutomationStore.save(
            context,
            AutomationItem(
                id = automationId,
                type = AutomationStore.TYPE_REMINDER,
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
