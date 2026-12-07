package com.pixel.callreminderprototype.platform.telecom

import com.pixel.callreminderprototype.features.reminders.data.local.ReminderLocalDataSource
import com.pixel.callreminderprototype.platform.tts.ReminderSpeechMessageFactory
import com.pixel.callreminderprototype.platform.tts.ReminderSpeechController
import com.pixel.callreminderprototype.platform.telecom.ReminderCallContract

import android.os.Handler
import android.os.Looper
import android.telecom.Connection
import android.telecom.ConnectionRequest
import android.telecom.ConnectionService
import android.telecom.DisconnectCause
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import android.util.Log

/**
 * Handles a locally generated reminder-call connection.
 * Call lifecycle stays in Telecom; spoken playback is delegated to the voice platform.
 */
class ReminderConnectionService : ConnectionService() {
    companion object {
        // Compatibility aliases. The canonical payload keys live in ReminderCallContract.
        const val EXTRA_REMINDER_TITLE = ReminderCallContract.EXTRA_REMINDER_TITLE
        const val EXTRA_CALLER_NAME = ReminderCallContract.EXTRA_CALLER_NAME
        const val EXTRA_SPEECH_LANGUAGE = ReminderCallContract.EXTRA_SPEECH_LANGUAGE
        const val EXTRA_SPOKEN_MESSAGE = ReminderCallContract.EXTRA_SPOKEN_MESSAGE
        const val EXTRA_REMINDER_ID = ReminderCallContract.EXTRA_REMINDER_ID
        const val EXTRA_OCCURRENCE_TIME = ReminderCallContract.EXTRA_OCCURRENCE_TIME
        private const val TAG = "ReminderTelecomTest"
    }

    override fun onCreateIncomingConnection(
        connectionManagerPhoneAccount: PhoneAccountHandle,
        request: ConnectionRequest
    ): Connection {
        val title = request.extras?.getString(ReminderCallContract.EXTRA_REMINDER_TITLE) ?: "Reminder"
        val callerName = request.extras?.getString(ReminderCallContract.EXTRA_CALLER_NAME)?.trim().orEmpty().ifBlank { title }
        val customSpokenMessage = request.extras?.getString(ReminderCallContract.EXTRA_SPOKEN_MESSAGE)
        val reminderId = request.extras?.getString(ReminderCallContract.EXTRA_REMINDER_ID).orEmpty()
        val occurrenceTimeMillis = request.extras?.getLong(
            ReminderCallContract.EXTRA_OCCURRENCE_TIME,
            System.currentTimeMillis()
        ) ?: System.currentTimeMillis()
        Log.i(TAG, "Local reminder alert created; titleLength=${title.length}")

        return object : Connection() {
            private val mainHandler = Handler(Looper.getMainLooper())
            private var connectionEnded = false
            private var answeredAtMs = 0L
            private var answerHandled = false
            private var completionHandled = false
            private var answerDelayElapsed = false
            private var reminderTtsReady = false
            private var reminderSpeechStarted = false
            private val speechController = ReminderSpeechController(this@ReminderConnectionService)

            init {
                setCallerDisplayName(callerName, TelecomManager.PRESENTATION_ALLOWED)
                setAudioModeIsVoip(true)
                Log.i(TAG, "Requested Telecom VoIP audio mode for reminder connection")
                // Warm TTS before exposing the incoming-call UI.
                initializeReminderTts()
                setRinging()
            }

            override fun onAnswer() {
                if (answerHandled || connectionEnded) return
                answerHandled = true
                answeredAtMs = System.currentTimeMillis()
                markReminderOccurrenceCompleted()
                Log.i(TAG, "Reminder answered; reminder speech scheduled 1000ms after answer")
                setActive()
                // postDelayed uses the main looper's uptime clock.
                mainHandler.postDelayed({
                    answerDelayElapsed = true
                    Log.i(TAG, "One-second post-answer delay elapsed; TTS ready=$reminderTtsReady")
                    startReminderSpeechIfReady()
                }, 1_000L)
            }

            private fun initializeReminderTts() {
                speechController.prepare {
                    if (connectionEnded) return@prepare
                    reminderTtsReady = true
                    Log.i(TAG, "Android TTS engine ready for this reminder connection")
                    startReminderSpeechIfReady()
                }
            }

            private fun startReminderSpeechIfReady() {
                if (connectionEnded || !answerDelayElapsed || !reminderTtsReady || reminderSpeechStarted) return
                reminderSpeechStarted = true
                val spokenText = ReminderSpeechMessageFactory.build(
                    title = title,
                    customSpokenMessage = customSpokenMessage
                )
                if (spokenText.isBlank()) {
                    Log.e(TAG, "Android TextToSpeech received an empty reminder message")
                    return
                }
                Log.i(TAG, "Submitting reminder speech to Android TTS; textLength=${spokenText.length}")
                if (!speechController.speak(spokenText)) {
                    Log.e(TAG, "Android TextToSpeech could not queue reminder announcement")
                }
            }

            private fun markReminderOccurrenceCompleted() {
                if (completionHandled || reminderId.isBlank() || occurrenceTimeMillis <= 0L) return
                completionHandled = true
                ReminderLocalDataSource.markOccurrenceCompleted(
                    this@ReminderConnectionService,
                    reminderId,
                    occurrenceTimeMillis
                )
            }

            private fun releaseSpeech() {
                connectionEnded = true
                mainHandler.removeCallbacksAndMessages(null)
                speechController.release()
            }

            override fun onReject() {
                markReminderOccurrenceCompleted()
                releaseSpeech()
                setDisconnected(DisconnectCause(DisconnectCause.REJECTED))
                destroy()
            }

            override fun onDisconnect() {
                if (answeredAtMs > 0L) {
                    markReminderOccurrenceCompleted()
                }
                releaseSpeech()
                setDisconnected(DisconnectCause(DisconnectCause.LOCAL))
                destroy()
            }

            override fun onAbort() {
                releaseSpeech()
                setDisconnected(DisconnectCause(DisconnectCause.CANCELED))
                destroy()
            }
        }
    }

    override fun onCreateIncomingConnectionFailed(
        connectionManagerPhoneAccount: PhoneAccountHandle,
        request: ConnectionRequest
    ) {
        Log.e(TAG, "Android Telecom rejected local reminder-call request")
        super.onCreateIncomingConnectionFailed(connectionManagerPhoneAccount, request)
    }
}
