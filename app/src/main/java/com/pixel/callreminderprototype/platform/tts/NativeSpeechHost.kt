package com.pixel.callreminderprototype.platform.tts

/** Typed speech boundary for native Compose features; contains no WebView contract. */
internal interface NativeSpeechHost {
    fun speakText(text: String, rate: Float = 0.96f, pitch: Float = 1.0f, utteranceId: String = ""): Boolean
    fun stopSpeech()
}
