package com.pixel.callreminderprototype.platform.tts

/** Validates and normalizes requests before they reach Android TextToSpeech. */
internal object NativeSpeechRequestPolicy {
    data class Request(
        val text: String,
        val rate: Float,
        val pitch: Float,
        val utteranceId: String
    )

    fun create(text: String, rate: Float, pitch: Float, utteranceId: String): Request? {
        val cleanText = text.trim().take(4_000)
        if (cleanText.isBlank()) return null
        return Request(
            text = cleanText,
            rate = rate.coerceIn(0.5f, 2.0f),
            pitch = pitch.coerceIn(0.5f, 2.0f),
            utteranceId = utteranceId.ifBlank { "remindo-${System.currentTimeMillis()}" }.take(100)
        )
    }
}
