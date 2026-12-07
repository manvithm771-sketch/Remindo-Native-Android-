package com.pixel.callreminderprototype.features.todo.data.local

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
class TodoLocalDataSourceMigrationInstrumentedTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Before
    fun setUp() = InstrumentedTestData.clear(context)

    @After
    fun tearDown() = InstrumentedTestData.clear(context)

    @Test
    fun legacyTodoMigrationPreservesCompletionDueDateAndMissedState() {
        context.getSharedPreferences("pixel_call_todos", Context.MODE_PRIVATE).edit()
            .putString(
                "items",
                """[{"id":"legacy-todo","title":"Finish lab notes","completed":true,"createdAt":1796553600000,"dueAt":1796640000000,"missed":false}]"""
            ).commit()

        val migrated = TodoLocalDataSource.all(context).single()
        assertEquals("legacy-todo", migrated.id)
        assertEquals("Finish lab notes", migrated.title)
        assertTrue(migrated.completed)
        assertEquals(1796553600000L, migrated.createdAt)
        assertEquals(1796640000000L, migrated.dueAt ?: -1L)
        assertFalse(migrated.missed)
        assertTrue(DurableJsonStore.exists(context, "todos"))
    }
}
