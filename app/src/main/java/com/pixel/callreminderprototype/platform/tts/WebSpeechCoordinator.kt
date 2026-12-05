package com.pixel.callreminderprototype.platform.tts

import android.app.Activity
import android.media.AudioAttributes
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import android.webkit.WebView
import org.json.JSONObject
import java.util.Locale

/** Owns the Web Speech TextToSpeech engine, voice selection, utterance queue and cleanup. */
internal class WebSpeechCoordinator(
    private val activity: Activity,
    private val webViewProvider: () -> WebView?
) {
    private data class PendingWebSpeech(
        val text: String,
        val rate: Float,
        val pitch: Float,
        val utteranceId: String
    )

    private var webSpeechTts: TextToSpeech? = null
    private var webSpeechTtsReady = false
    private var pendingWebSpeech: PendingWebSpeech? = null

    fun initialize() {
        if (webSpeechTts != null) return
        webSpeechTts = TextToSpeech(activity) { status ->
            activity.runOnUiThread {
                if (status == TextToSpeech.SUCCESS) {
                    webSpeechTtsReady = true
                    configureWebSpeechEngine()
                    val pending = pendingWebSpeech
                    pendingWebSpeech = null
                    if (pending != null) speakWithWebSpeechEngine(pending)
                } else {
                    webSpeechTtsReady = false
                    pendingWebSpeech?.let { dispatchWebSpeechEvent("error", it.utteranceId) }
                    pendingWebSpeech = null
                }
            }
        }
    }

    fun speakText(text: String, rate: Float, pitch: Float, utteranceId: String): Boolean {
        val cleanText = text.trim().take(4000)
        if (cleanText.isBlank()) return false
        val request = PendingWebSpeech(
            text = cleanText,
            rate = rate.coerceIn(0.5f, 2.0f),
            pitch = pitch.coerceIn(0.5f, 2.0f),
            utteranceId = utteranceId.ifBlank { "remindo-${System.currentTimeMillis()}" }.take(100)
        )
        activity.runOnUiThread {
            if (!webSpeechTtsReady) {
                pendingWebSpeech = request
                initialize()
            } else {
                speakWithWebSpeechEngine(request)
            }
        }
        return true
    }

    fun stop() {
        pendingWebSpeech = null
        activity.runOnUiThread { webSpeechTts?.stop() }
    }

    fun shutdown() {
        webSpeechTts?.stop()
        webSpeechTts?.shutdown()
        webSpeechTts = null
        webSpeechTtsReady = false
        pendingWebSpeech = null
    }

    private fun isMaleEnglishVoice(voice: android.speech.tts.Voice): Boolean {
        val name = voice.name.lowercase(Locale.ROOT)
        val features = voice.features.orEmpty().joinToString(" ").lowercase(Locale.ROOT)
        val explicitMaleName = Regex("(^|[^a-z])(male|masculine|man|david|mark|james|daniel|guy|alex|tom|matthew)([^a-z]|$)")
            .containsMatchIn(name)
        val explicitMaleFeature = Regex("(^|[^a-z])(male|masculine)([^a-z]|$)")
            .containsMatchIn(features)
        val explicitlyFemale = Regex("(^|[^a-z])(female|feminine|woman)([^a-z]|$)")
            .containsMatchIn(name) || Regex("(^|[^a-z])(female|feminine)([^a-z]|$)")
            .containsMatchIn(features)
        return !explicitlyFemale && (explicitMaleName || explicitMaleFeature)
    }

    private fun orderedOfflineEnglishVoices(engine: TextToSpeech): List<android.speech.tts.Voice> {
        return engine.voices
            ?.filter { it.locale.language == "en" && !it.isNetworkConnectionRequired }
            ?.sortedWith(
                compareByDescending<android.speech.tts.Voice> { isMaleEnglishVoice(it) }
                    .thenByDescending { it.quality }
                    .thenByDescending { it.locale.country == "IN" }
                    .thenBy { it.name }
            )
            .orEmpty()
    }

    private fun configureWebSpeechEngine() {
        val engine = webSpeechTts ?: return
        val voices = orderedOfflineEnglishVoices(engine)
        val selected = voices.firstOrNull { isMaleEnglishVoice(it) }
        val requestedLocale = selected?.locale ?: Locale("en", "IN")
        var languageResult = engine.setLanguage(requestedLocale)
        if (languageResult == TextToSpeech.LANG_MISSING_DATA ||
            languageResult == TextToSpeech.LANG_NOT_SUPPORTED
        ) {
            languageResult = engine.setLanguage(Locale.ENGLISH)
        }
        // setLanguage can reset voice selection on some engines; set voice last.
        if (selected != null) {
            engine.voice = selected
            engine.setPitch(1.0f)
            Log.i("RemindoTTS", "Selected actual male web-speech voice: ${selected.name} (${selected.locale})")
        } else {
            engine.setPitch(0.88f)
            Log.e("RemindoTTS", "NO MALE OFFLINE ENGLISH VOICE FOUND. Available voices: ${voices.joinToString { "${it.name} [${it.locale}, features=${it.features}]" }}")
        }
        engine.setSpeechRate(0.96f)
        engine.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
        )
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                if (!utteranceId.isNullOrBlank()) dispatchWebSpeechEvent("start", utteranceId)
            }
            override fun onDone(utteranceId: String?) {
                if (!utteranceId.isNullOrBlank()) dispatchWebSpeechEvent("done", utteranceId)
            }
            override fun onError(utteranceId: String?) {
                if (!utteranceId.isNullOrBlank()) dispatchWebSpeechEvent("error", utteranceId)
            }
            override fun onStop(utteranceId: String?, interrupted: Boolean) {
                if (!utteranceId.isNullOrBlank()) dispatchWebSpeechEvent("stopped", utteranceId)
            }
        })
    }

    private fun dispatchWebSpeechEvent(type: String, utteranceId: String) {
        val webView = webViewProvider() ?: return
        val detail = JSONObject().put("type", type).put("id", utteranceId).toString()
        activity.runOnUiThread {
            webViewProvider()?.evaluateJavascript(
                "window.dispatchEvent(new CustomEvent('remindo-native-speech', { detail: $detail }));",
                null
            )
        }
    }

    private fun speakWithWebSpeechEngine(request: PendingWebSpeech) {
        val engine = webSpeechTts
        if (engine == null || !webSpeechTtsReady) {
            pendingWebSpeech = request
            return
        }
        engine.setSpeechRate(request.rate)
        engine.setPitch(request.pitch)
        val result = engine.speak(request.text, TextToSpeech.QUEUE_FLUSH, null, request.utteranceId)
        if (result == TextToSpeech.ERROR) dispatchWebSpeechEvent("error", request.utteranceId)
    }
}
