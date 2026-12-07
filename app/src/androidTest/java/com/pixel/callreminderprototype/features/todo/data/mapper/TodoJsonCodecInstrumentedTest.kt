package com.pixel.callreminderprototype.features.todo.data.mapper

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.pixel.callreminderprototype.features.todo.domain.model.TodoItem
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TodoJsonCodecInstrumentedTest {
    @Test
    fun todoCodecRoundTripsOptionalDueDateAndCompletionState() {
        val item = TodoItem(
            id = "todo-1",
            title = "Finish notes",
            completed = true,
            createdAt = 1_800_000_000_000L,
            dueAt = 1_800_086_400_000L,
            missed = false
        )

        val encoded = TodoJsonCodec.encode(item)
        assertEquals(item, TodoJsonCodec.decode(encoded))
        assertEquals(item.dueAt, encoded.getLong("dueAt"))
    }

    @Test
    fun todoCodecOmitsNullDueDateAndUsesLegacyDefaults() {
        val item = TodoItem("todo-2", "No due date", createdAt = 123L)
        val encoded = TodoJsonCodec.encode(item)
        val decoded = TodoJsonCodec.decode(JSONObject("""{"id":"legacy","title":"Legacy"}"""), defaultCreatedAt = 456L)

        assertFalse(encoded.has("dueAt"))
        assertEquals(456L, decoded.createdAt)
        assertEquals(false, decoded.completed)
        assertEquals(false, decoded.missed)
    }

    @Test(expected = Exception::class)
    fun strictTodoDecoderRejectsMalformedJson() {
        TodoJsonCodec.decodeArrayStrict("not-json")
    }
}
