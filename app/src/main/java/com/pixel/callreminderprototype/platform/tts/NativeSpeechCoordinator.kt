package com.pixel.callreminderprototype.platform.tts

import android.content.Context
import android.media.AudioAttributes
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import java.util.Locale

/**
 * Android-owned speech engine for native screens.
 *
 * This class deliberately has no WebView or JavaScript dependency. The legacy
 * Web Speech adapter remains separate until its React callers are retired.
 */
internal class NativeSpeechCoordinator(
    context: Context,
    private val onUtteranceEvent: (type: String, utteranceId: String) -> Unit = { _, _ -> }
) {
    private data class Pending(val request: NativeSpeechRequestPolicy.Request)

    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private var engine: TextToSpeech? = null
    private var ready = false
    private var released = false
    private var pending: Pending? = null

    fun speakText(text: String, rate: Float, pitch: Float, utteranceId: String): Boolean {
        val request = NativeSpeechRequestPolicy.create(text, rate, pitch, utteranceId) ?: return false
        mainHandler.post {
            if (released) return@post
            if (!ready) {
                pending = Pending(request)
                initialize()
            } else {
                speak(request)
            }
        }
        return true
    }

    private fun initialize() {
        if (engine != null || released) return
        try {
            engine = TextToSpeech(appContext) { status ->
                mainHandler.post {
                    if (released) return@post
                    val tts = engine ?: return@post
                    if (status != TextToSpeech.SUCCESS) {
                        ready = false
                        pending?.let { onUtteranceEvent("error", it.request.utteranceId) }
                        pending = null
                        Log.e(TAG, "Native Android TTS initialization failed: status=$status")
                        return@post
                    }
                    configure(tts)
                    ready = true
                    pending?.request?.let(::speak)
                    pending = null
                }
            }
        } catch (error: Exception) {
            Log.e(TAG, "Could not initialize native Android TTS", error)
            pending?.let { onUtteranceEvent("error", it.request.utteranceId) }
            pending = null
        }
    }

    private fun configure(tts: TextToSpeech) {
        val voices = tts.voices.orEmpty()
            .filter { it.locale.language == "en" && !it.isNetworkConnectionRequired }
            .sortedWith(
                compareByDescending<android.speech.tts.Voice> { isMaleEnglishVoice(it) }
                    .thenByDescending { it.quality }
                    .thenByDescending { it.locale.country == "IN" }
                    .thenBy { it.name }
            )
        val selected = voices.firstOrNull { isMaleEnglishVoice(it) }
        val locale = selected?.locale ?: Locale("en", "IN")
        val result = tts.setLanguage(locale)
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            tts.setLanguage(Locale.ENGLISH)
        }
        if (selected != null) {
            tts.voice = selected
            tts.setPitch(1.0f)
        } else {
            tts.setPitch(0.88f)
            Log.w(TAG, "No explicitly identifiable offline male English voice is installed")
        }
        tts.setSpeechRate(0.96f)
        tts.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
        )
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(id: String?) { id?.let { onUtteranceEvent("start", it) } }
            override fun onDone(id: String?) { id?.let { onUtteranceEvent("done", it) } }
            override fun onError(id: String?) { id?.let { onUtteranceEvent("error", it) } }
            override fun onStop(id: String?, interrupted: Boolean) {
                id?.let { onUtteranceEvent("stopped", it) }
            }
        })
    }

    private fun speak(request: NativeSpeechRequestPolicy.Request) {
        val tts = engine
        if (released || !ready || tts == null) {
            pending = Pending(request)
            return
        }
        tts.setSpeechRate(request.rate)
        tts.setPitch(request.pitch)
        if (tts.speak(request.text, TextToSpeech.QUEUE_FLUSH, null, request.utteranceId) == TextToSpeech.ERROR) {
            onUtteranceEvent("error", request.utteranceId)
        }
    }

    fun stopSpeech() {
        pending = null
        mainHandler.post { engine?.stop() }
    }

    fun release() {
        if (released) return
        released = true
        pending = null
        mainHandler.removeCallbacksAndMessages(null)
        engine?.stop()
        engine?.shutdown()
        engine = null
        ready = false
    }

    private fun isMaleEnglishVoice(voice: android.speech.tts.Voice): Boolean {
        val name = voice.name.lowercase(Locale.ROOT)
        val features = voice.features.orEmpty().joinToString(" ").lowercase(Locale.ROOT)
        val male = Regex("(^|[^a-z])(male|masculine|man|david|mark|james|daniel|guy|alex|tom|matthew)([^a-z]|$)")
        val female = Regex("(^|[^a-z])(female|feminine|woman)([^a-z]|$)")
        return !female.containsMatchIn(name) && !female.containsMatchIn(features) &&
            (male.containsMatchIn(name) || Regex("(^|[^a-z])(male|masculine)([^a-z]|$)").containsMatchIn(features))
    }

    private companion object {
        const val TAG = "RemindoNativeSpeech"
    }
}
