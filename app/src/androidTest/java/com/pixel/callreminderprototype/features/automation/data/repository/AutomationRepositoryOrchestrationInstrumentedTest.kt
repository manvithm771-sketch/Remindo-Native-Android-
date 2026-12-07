package com.pixel.callreminderprototype.features.automation.data.repository

import com.pixel.callreminderprototype.features.automation.data.local.AutomationLocalDataSource

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.pixel.callreminderprototype.InstrumentedTestData
import com.pixel.callreminderprototype.features.automation.domain.model.AutomationItem
import com.pixel.callreminderprototype.platform.alarm.AndroidAutomationAlarmController
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AutomationRepositoryOrchestrationInstrumentedTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private lateinit var repository: AutomationRepositoryImpl

    @Before
    fun setUp() {
        InstrumentedTestData.clear(context)
        repository = AutomationRepositoryImpl(context, AndroidAutomationAlarmController(context))
    }

    @After
    fun tearDown() {
        InstrumentedTestData.clear(context)
    }

    @Test
    fun replaceAllPersistsAutomationFieldsAndNormalizesDailySchedule() = runBlocking {
        repository.replaceAll(
            listOf(
                AutomationItem(
                    id = "automation-replace-1",
                    type = AutomationLocalDataSource.TYPE_REMINDER,
                    title = "Vitamin reminder",
                    city = "",
                    hour = 8,
                    minute = 45,
                    language = "en",
                    enabled = false,
                    category = "tablets",
                    subtitle = "Tablet reminder",
                    mealTiming = "After breakfast",
                    days = listOf(1, 3, 5),
                    startAt = 1_790_000_000_000L
                )
            )
        )

        val restored = repository.getAll().single()
        assertEquals("automation-replace-1", restored.id)
        assertEquals("Vitamin reminder", restored.title)
        assertEquals(8, restored.hour)
        assertEquals(45, restored.minute)
        assertEquals("tablets", restored.category)
        assertEquals("Tablet reminder", restored.subtitle)
        assertEquals("After breakfast", restored.mealTiming)
        assertTrue(restored.days.isEmpty())
        assertEquals(1_790_000_000_000L, restored.startAt ?: -1L)
    }

    @Test
    fun replaceAllRemovesRecordsMissingFromIncomingCollection() = runBlocking {
        repository.replaceAll(
            listOf(
                AutomationItem(
                    id = "automation-old",
                    type = AutomationLocalDataSource.TYPE_REMINDER,
                    title = "Old reminder",
                    city = "",
                    hour = 7,
                    minute = 0,
                    language = "en",
                    enabled = false
                )
            )
        )

        repository.replaceAll(
            listOf(
                AutomationItem(
                    id = "automation-new",
                    type = AutomationLocalDataSource.TYPE_REMINDER,
                    title = "New reminder",
                    city = "",
                    hour = 9,
                    minute = 30,
                    language = "en",
                    enabled = false
                )
            )
        )

        val restored = repository.getAll()
        assertEquals(1, restored.size)
        assertEquals("automation-new", restored.single().id)
    }

    @Test
    fun emptyReplacementClearsAutomationCollection() = runBlocking {
        repository.replaceAll(
            listOf(
                AutomationItem(
                    id = "automation-clear",
                    type = AutomationLocalDataSource.TYPE_REMINDER,
                    title = "Temporary reminder",
                    city = "",
                    hour = 10,
                    minute = 0,
                    language = "en",
                    enabled = false
                )
            )
        )

        repository.replaceAll(emptyList())

        assertTrue(repository.getAll().isEmpty())
    }
}
