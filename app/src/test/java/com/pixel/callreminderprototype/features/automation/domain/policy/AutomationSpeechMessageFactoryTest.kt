package com.pixel.callreminderprototype.features.automation.domain.policy

import com.pixel.callreminderprototype.features.automation.domain.model.AutomationItem
import org.junit.Assert.assertEquals
import org.junit.Test

class AutomationSpeechMessageFactoryTest {
    private fun item(
        category: String,
        title: String = "Vitamin",
        subtitle: String = "",
        mealTiming: String = ""
    ) = AutomationItem(
        id = "test-id",
        type = category,
        title = title,
        city = "",
        hour = 8,
        minute = 0,
        language = "en",
        category = category,
        subtitle = subtitle,
        mealTiming = mealTiming
    )

    @Test
    fun autoUsesSubtitleAndFallbackTitle() {
        assertEquals(
            "Stretch break Believe in your efforts, move forward.",
            AutomationSpeechMessageFactory.build(item("auto", "Backup title", "Stretch break"))
        )
        assertEquals(
            "Backup title Believe in your efforts, move forward.",
            AutomationSpeechMessageFactory.build(item("auto", "Backup title"))
        )
    }

    @Test
    fun tabletIncludesMealTimingAndTabletName() {
        assertEquals(
            "It's time to take your tablet. Before breakfast take Vitamin. Have a good day, and take care!",
            AutomationSpeechMessageFactory.build(item("tablets", mealTiming = "Before breakfast"))
        )
    }

    @Test
    fun hydrationUsesConfiguredQuantityOrGenericWater() {
        assertEquals(
            "Leave your work for a moment and take a refreshing water break. Drink 250 ml of water. Then continue your work.",
            AutomationSpeechMessageFactory.build(item("hydration", title = "250 ml"))
        )
        assertEquals(
            "Leave your work for a moment and take a refreshing water break. Drink some water. Then continue your work.",
            AutomationSpeechMessageFactory.build(item("hydration", title = "", subtitle = ""))
        )
    }
}
