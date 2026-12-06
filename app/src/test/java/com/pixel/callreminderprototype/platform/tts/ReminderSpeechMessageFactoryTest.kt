package com.pixel.callreminderprototype.platform.tts

import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Test

class ReminderSpeechMessageFactoryTest {
    @Test
    fun greetingWindowsMatchExistingScheduleBoundaries() {
        assertEquals("Hello boss. task", ReminderSpeechMessageFactory.build("task", null, LocalTime.of(4, 59)))
        assertEquals("Hello boss. Good morning! task", ReminderSpeechMessageFactory.build("task", null, LocalTime.of(5, 0)))
        assertEquals("Hello boss. Good morning! task", ReminderSpeechMessageFactory.build("task", null, LocalTime.of(11, 59)))
        assertEquals("Hello boss. Good afternoon! task", ReminderSpeechMessageFactory.build("task", null, LocalTime.of(12, 0)))
        assertEquals("Hello boss. Good afternoon! task", ReminderSpeechMessageFactory.build("task", null, LocalTime.of(15, 29)))
        assertEquals("Hello boss. task", ReminderSpeechMessageFactory.build("task", null, LocalTime.of(15, 30)))
        assertEquals("Hello boss. Good evening! task", ReminderSpeechMessageFactory.build("task", null, LocalTime.of(16, 30)))
        assertEquals("Hello boss. Good evening! task", ReminderSpeechMessageFactory.build("task", null, LocalTime.of(20, 29)))
        assertEquals("Hello boss. task", ReminderSpeechMessageFactory.build("task", null, LocalTime.of(20, 30)))
    }

    @Test
    fun customSpeechOverridesTitleAndBlankCustomSpeechFallsBackToTitle() {
        assertEquals(
            "Hello boss. custom message",
            ReminderSpeechMessageFactory.build("title", "custom message", LocalTime.MIDNIGHT)
        )
        assertEquals(
            "Hello boss. title",
            ReminderSpeechMessageFactory.build("title", "   ", LocalTime.MIDNIGHT)
        )
    }
}
