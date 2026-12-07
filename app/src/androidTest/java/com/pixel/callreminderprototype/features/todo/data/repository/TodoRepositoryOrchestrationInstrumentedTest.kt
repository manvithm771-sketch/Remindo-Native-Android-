package com.pixel.callreminderprototype.features.todo.data.repository

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.pixel.callreminderprototype.InstrumentedTestData
import com.pixel.callreminderprototype.features.todo.domain.model.TodoItem
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TodoRepositoryOrchestrationInstrumentedTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private lateinit var repository: TodoRepositoryImpl

    @Before
    fun setUp() {
        InstrumentedTestData.clear(context)
        repository = TodoRepositoryImpl(context)
    }

    @After
    fun tearDown() = InstrumentedTestData.clear(context)

    @Test
    fun replaceAllPersistsCompleteRecordsAndNormalizesLegacyBridgeInput() = runBlocking {
        val dueAt = 1_800_000_000_000L
        repository.replaceAll(
            listOf(
                TodoItem(
                    id = " task-1 ",
                    title = "  Finish chemistry notes  ",
                    completed = true,
                    createdAt = 1_790_000_000_000L,
                    dueAt = dueAt,
                    missed = true
                ),
                TodoItem(id = " ", title = "Ignored blank identifier"),
                TodoItem(id = "task-2", title = "   ")
            )
        )

        val restored = repository.getAll()
        assertEquals(1, restored.size)
        assertEquals("task-1", restored.single().id)
        assertEquals("Finish chemistry notes", restored.single().title)
        assertTrue(restored.single().completed)
        assertEquals(1_790_000_000_000L, restored.single().createdAt)
        assertEquals(dueAt, restored.single().dueAt)
        assertTrue(restored.single().missed)
    }

    @Test
    fun replaceAllReplacesPreviousCollectionRatherThanAppending() = runBlocking {
        repository.replaceAll(listOf(TodoItem(id = "old", title = "Old task")))
        repository.replaceAll(listOf(TodoItem(id = "new", title = "New task")))

        val restored = repository.getAll()
        assertEquals(1, restored.size)
        assertEquals("new", restored.single().id)
    }

    @Test
    fun emptyReplacementClearsTheCollection() = runBlocking {
        repository.replaceAll(listOf(TodoItem(id = "existing", title = "Existing task")))
        repository.replaceAll(emptyList())

        assertTrue(repository.getAll().isEmpty())
    }
}
