package com.pixel.callreminderprototype.platform.tts

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import java.util.Locale

/**
 * Owns one Telecom connection's TTS attachment, fallback engine, playback,
 * audio focus/volume handling, and release lifecycle.
 *
 * The application-scoped warm engine remains owned by ReminderTtsPreloader.
 */
class ReminderSpeechController(context: Context) {
    companion object {
        private const val TAG = "ReminderTelecomTest"
    }

    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(AudioManager::class.java)

    private var reminderTts: TextToSpeech? = null
    private var fallbackTtsEngine: TextToSpeech? = null
    private var reminderTtsReady = false
    private var released = false
    private var previousAnnouncementVolume: Int? = null
    private var announcementAudioFocus: AudioFocusRequest? = null

    fun prepare(onReady: () -> Unit) {
        if (released) return
        ReminderTtsPreloader.prepare(
            appContext,
            onReady = { engine -> attachReminderTts(engine, onReady) },
            onFailure = {
                Log.e(TAG, "Shared TTS initialization failed; creating a connection-local fallback engine")
                initializeFallbackReminderTts(onReady)
            }
        )
    }

    private fun initializeFallbackReminderTts(onReady: () -> Unit) {
        if (released) return
        try {
            TextToSpeech(appContext) { status ->
                if (released) return@TextToSpeech
                if (status != TextToSpeech.SUCCESS) {
                    Log.e(TAG, "Connection-local Android TTS fallback also failed: status=$status")
                    return@TextToSpeech
                }
                val fallback = fallbackTtsEngine
                if (fallback == null) {
                    Log.e(TAG, "Connection-local Android TTS fallback engine was not retained")
                    return@TextToSpeech
                }
                try {
                    fallback.setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .setLegacyStreamType(AudioManager.STREAM_MUSIC)
                            .build()
                    )
                    val languageResult = fallback.setLanguage(Locale("en", "IN"))
                    if (languageResult == TextToSpeech.LANG_MISSING_DATA ||
                        languageResult == TextToSpeech.LANG_NOT_SUPPORTED
                    ) {
                        fallback.setLanguage(Locale.ENGLISH)
                    }
                    fallback.setPitch(0.88f)
                    fallback.setSpeechRate(0.96f)
                    attachReminderTts(fallback, onReady)
                    Log.i(TAG, "Connection-local Android TTS fallback is ready")
                } catch (error: Exception) {
                    Log.e(TAG, "Could not configure connection-local TTS fallback", error)
                }
            }.also { fallbackTtsEngine = it }
        } catch (error: Exception) {
            Log.e(TAG, "Could not create connection-local Android TTS fallback", error)
        }
    }

    private fun attachReminderTts(engine: TextToSpeech, onReady: () -> Unit) {
        if (released) {
            if (engine === fallbackTtsEngine) engine.shutdown()
            return
        }
        reminderTts = engine
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                Log.i(TAG, "Android TextToSpeech reminder playback started")
            }

            override fun onDone(utteranceId: String?) {
                Log.i(TAG, "Android TextToSpeech reminder playback completed")
                restoreCallVolume()
            }

            override fun onStop(utteranceId: String?, interrupted: Boolean) {
                Log.e(TAG, "Android TextToSpeech reminder playback stopped; interrupted=$interrupted")
                restoreCallVolume()
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                Log.e(TAG, "Android TextToSpeech reminder playback failed")
                restoreCallVolume()
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                Log.e(TAG, "Android TextToSpeech reminder playback failed: error=$errorCode")
                restoreCallVolume()
            }
        })
        reminderTtsReady = true
        onReady()
    }

    fun speak(spokenText: String): Boolean {
        if (released || !reminderTtsReady || spokenText.isBlank()) return false
        val engine = reminderTts ?: return false
        raiseCallVolumeForAnnouncement()
        Log.i(TAG, "Submitting reminder speech to Android TTS; textLength=${spokenText.length}")
        val result = engine.speak(
            spokenText,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "remindo-reminder-${System.currentTimeMillis()}"
        )
        if (result == TextToSpeech.ERROR) {
            Log.e(TAG, "Android TextToSpeech rejected reminder announcement")
            restoreCallVolume()
            return false
        }
        Log.i(TAG, "Android TextToSpeech reminder announcement queued; textLength=${spokenText.length}")
        return true
    }

    private fun raiseCallVolumeForAnnouncement() {
        try {
            val attributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
            val focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(attributes)
                .setAcceptsDelayedFocusGain(false)
                .setOnAudioFocusChangeListener { change ->
                    Log.i(TAG, "Reminder speech audio focus changed: $change")
                }
                .build()
            announcementAudioFocus = focusRequest
            val focusResult = audioManager.requestAudioFocus(focusRequest)
            Log.i(TAG, "Reminder speech audio focus request result=$focusResult")
            if (previousAnnouncementVolume == null) {
                previousAnnouncementVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
            }
            val maximum = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, maximum, 0)
            Log.i(TAG, "Telecom audio mode=${audioManager.mode}; raised media volume to $maximum")
        } catch (error: Exception) {
            Log.w(TAG, "Could not raise in-call volume; using current phone volume", error)
        }
    }

    private fun restoreCallVolume() {
        val previous = previousAnnouncementVolume ?: return
        try {
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, previous, 0)
            Log.i(TAG, "Restored previous call volume")
        } catch (error: Exception) {
            Log.w(TAG, "Could not restore previous call volume", error)
        } finally {
            previousAnnouncementVolume = null
            announcementAudioFocus?.let { audioManager.abandonAudioFocusRequest(it) }
            announcementAudioFocus = null
        }
    }

    fun release() {
        if (released) return
        released = true
        reminderTts?.stop()
        reminderTts = null
        fallbackTtsEngine?.shutdown()
        fallbackTtsEngine = null
        reminderTtsReady = false
        restoreCallVolume()
    }
}
