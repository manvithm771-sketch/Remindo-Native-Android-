package com.pixel.callreminderprototype.features.reminders.data.repository

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.pixel.callreminderprototype.InstrumentedTestData
import com.pixel.callreminderprototype.features.reminders.data.local.ReminderLocalDataSource
import com.pixel.callreminderprototype.features.reminders.domain.model.ReminderItem
import com.pixel.callreminderprototype.features.reminders.data.repository.ReminderRepositoryImpl
import com.pixel.callreminderprototype.platform.alarm.AndroidReminderAlarmController
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReminderRepositoryOrchestrationInstrumentedTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private lateinit var repository: ReminderRepositoryImpl

    @Before
    fun setUp() {
        InstrumentedTestData.clear(context)
        repository = ReminderRepositoryImpl(context, AndroidReminderAlarmController(context))
    }

    @After
    fun tearDown() = InstrumentedTestData.clear(context)

    @Test
    fun replaceAllPersistsTheCompleteCollectionAndRetainsOptionalFields() = runBlocking {
        val reminders = listOf(
            ReminderItem(
                id = "native-one",
                title = "Read chemistry",
                timeMillis = 1796553600000L,
                language = "en",
                repeat = "Daily",
                enabled = false,
                description = "Chapter 4",
                completedOccurrenceAt = 1796550000000L,
                hiddenFromHome = true,
                startAt = 1796540000000L
            ),
            ReminderItem(
                id = "native-two",
                title = "Review notes",
                timeMillis = 1796560000000L,
                language = "kn",
                repeat = "Weekly",
                enabled = false
            )
        )

        repository.replaceAll(reminders)

        assertEquals(reminders, repository.getAll())
        assertEquals(reminders, ReminderLocalDataSource.all(context))
    }

    @Test
    fun replaceAllRemovesRecordsMissingFromTheNewCollection() = runBlocking {
        repository.replaceAll(
            listOf(
                ReminderItem(
                    id = "old",
                    title = "Old reminder",
                    timeMillis = 1796553600000L,
                    language = "en",
                    repeat = "Once",
                    enabled = false
                )
            )
        )

        repository.replaceAll(
            listOf(
                ReminderItem(
                    id = "new",
                    title = "New reminder",
                    timeMillis = 1796560000000L,
                    language = "en",
                    repeat = "Once",
                    enabled = false
                )
            )
        )

        assertEquals("new", repository.getAll().single().id)
    }

    @Test
    fun replaceAllAcceptsAnEmptyCollection() = runBlocking {
        repository.replaceAll(emptyList())

        assertTrue(repository.getAll().isEmpty())
        assertTrue(ReminderLocalDataSource.all(context).isEmpty())
    }
}
