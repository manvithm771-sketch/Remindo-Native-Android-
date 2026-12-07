package com.pixel.callreminderprototype.features.reminders.data.mapper

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.pixel.callreminderprototype.features.reminders.domain.model.ReminderItem
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReminderJsonCodecInstrumentedTest {
    @Test
    fun reminderCodecRoundTripsAllFieldsAndOmitsAbsentOptionalValues() {
        val item = ReminderItem(
            id = "reminder-1",
            title = "Read",
            timeMillis = 1_800_000_000_000L,
            language = "en",
            repeat = "Daily",
            enabled = false,
            description = "Chapter 1",
            completedOccurrenceAt = null,
            hiddenFromHome = true,
            startAt = null
        )

        val encoded = ReminderJsonCodec.encode(item)
        val decoded = ReminderJsonCodec.decode(encoded)

        assertEquals(item, decoded)
        assertFalse(encoded.has("completedOccurrenceAt"))
        assertFalse(encoded.has("startAt"))
    }

    @Test
    fun reminderCodecAppliesLegacyDefaultsAndNullableFields() {
        val decoded = ReminderJsonCodec.decode(JSONObject("""{"id":"old","title":"Old","timeMillis":10}"""))

        assertEquals("en", decoded.language)
        assertEquals("None", decoded.repeat)
        assertTrue(decoded.enabled)
        assertEquals("", decoded.description)
        assertEquals(null, decoded.startAt)
        assertEquals(null, decoded.completedOccurrenceAt)
    }

    @Test(expected = Exception::class)
    fun strictReminderDecoderRejectsMalformedJson() {
        ReminderJsonCodec.decodeArrayStrict("{")
    }
}
