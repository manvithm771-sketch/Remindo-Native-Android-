package com.pixel.callreminderprototype.features.automation.data.mapper

import com.pixel.callreminderprototype.features.automation.data.local.AutomationLocalDataSource

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.pixel.callreminderprototype.features.automation.domain.model.AutomationItem
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AutomationJsonCodecInstrumentedTest {
    @Test
    fun automationCodecRoundTripsDeliveryAndTemplateFields() {
        val item = AutomationItem(
            id = "automation-1",
            type = AutomationLocalDataSource.TYPE_REMINDER,
            title = "Tablet",
            city = "",
            hour = 8,
            minute = 30,
            language = "en",
            enabled = true,
            category = "tablets",
            subtitle = "Tablet reminder",
            mealTiming = "After breakfast",
            days = listOf(1, 3, 5),
            startAt = 1_800_000_000_000L
        )

        assertEquals(item, AutomationJsonCodec.decode(AutomationJsonCodec.encode(item)))
    }

    @Test
    fun storedAutomationJsonRetainsLegacyFieldOmissionRules() {
        val item = AutomationItem(
            id = "automation-legacy-shape",
            type = AutomationLocalDataSource.TYPE_REMINDER,
            title = "Hydration",
            city = "",
            hour = 10,
            minute = 0,
            language = "en",
            mealTiming = "",
            days = emptyList()
        )

        val stored = org.json.JSONArray(AutomationJsonCodec.encodeStoredArray(listOf(item)))
            .getJSONObject(0)
        val bridge = org.json.JSONArray(AutomationJsonCodec.encodeArray(listOf(item)))
            .getJSONObject(0)

        assertEquals(false, stored.has("days"))
        assertEquals(false, stored.has("mealTiming"))
        assertEquals(true, bridge.has("days"))
        assertEquals(true, bridge.has("mealTiming"))
    }

    @Test
    fun automationCodecClampsTimeAndNormalizesWeekdayValues() {
        val decoded = AutomationJsonCodec.decode(
            JSONObject("""{"id":"old","hour":29,"minute":-2,"days":[1,1,8,-1,5]}""")
        )

        assertEquals(23, decoded.hour)
        assertEquals(0, decoded.minute)
        assertEquals(listOf(1, 5), decoded.days)
        assertEquals(AutomationLocalDataSource.TYPE_REMINDER, decoded.type)
        assertEquals("en", decoded.language)
    }

    @Test(expected = Exception::class)
    fun strictAutomationDecoderRejectsMalformedJson() {
        AutomationJsonCodec.decodeArrayStrict("{broken")
    }
}
