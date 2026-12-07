package com.pixel.callreminderprototype.platform.tts

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NativeSpeechRequestPolicyTest {
    @Test
    fun trimsTextAndPreservesRequestedPlaybackParameters() {
        val request = NativeSpeechRequestPolicy.create("  Hello Remindo  ", 1.2f, 0.9f, "hello-1")!!
        assertEquals("Hello Remindo", request.text)
        assertEquals(1.2f, request.rate)
        assertEquals(0.9f, request.pitch)
        assertEquals("hello-1", request.utteranceId)
    }

    @Test
    fun clampsPlaybackParametersToSupportedRange() {
        val request = NativeSpeechRequestPolicy.create("Hello", 3.0f, 0.1f, "id")!!
        assertEquals(2.0f, request.rate)
        assertEquals(0.5f, request.pitch)
    }

    @Test
    fun rejectsBlankTextAndBoundsInputLengthAndUtteranceId() {
        assertNull(NativeSpeechRequestPolicy.create("   ", 1f, 1f, "id"))
        val request = NativeSpeechRequestPolicy.create("x".repeat(4_100), 1f, 1f, "i".repeat(120))!!
        assertEquals(4_000, request.text.length)
        assertEquals(100, request.utteranceId.length)
    }

    @Test
    fun generatesAnIdWhenCallerDoesNotProvideOne() {
        val request = NativeSpeechRequestPolicy.create("Hello", 1f, 1f, "")!!
        assertEquals(true, request.utteranceId.startsWith("remindo-"))
    }
}
