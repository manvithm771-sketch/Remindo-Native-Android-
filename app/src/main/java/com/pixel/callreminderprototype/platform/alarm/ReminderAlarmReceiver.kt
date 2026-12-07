package com.pixel.callreminderprototype.platform.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import android.os.Handler
import android.os.Looper
import com.pixel.callreminderprototype.application.alarms.ReminderAlarmEventService
import com.pixel.callreminderprototype.platform.notification.ReminderNotification
import com.pixel.callreminderprototype.platform.tts.ReminderTtsPreloader
import com.pixel.callreminderprototype.platform.telecom.ReminderTelecomGateway

class ReminderAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED -> {
                ReminderAlarmEventService.restoreAlarms(context)
                return
            }
        }

        val id = intent.getStringExtra("id") ?: return
        val title = intent.getStringExtra("title") ?: "Reminder"
        val language = "en"
        val repeat = intent.getStringExtra("repeat") ?: "None"
        val description = intent.getStringExtra("description").orEmpty().trim()
        val reminderText = description.ifBlank { title }
        val spokenMessage = "$reminderText. Don't push it to tomorrow; you can do it today."
        try {
            // Keep this broadcast alive while the shared TTS engine warms up.
            // Only show the incoming call after TTS is ready, so answering it
            // can be followed by the requested one-second delay without waiting
            // for engine initialization to finish.
            val pendingResult = goAsync()
            val completed = java.util.concurrent.atomic.AtomicBoolean(false)
            val fallbackHandler = Handler(Looper.getMainLooper())

            fun presentIncomingCall() {
                if (!completed.compareAndSet(false, true)) return
                fallbackHandler.removeCallbacksAndMessages(null)
                try {
                    ReminderNotification.show(context, title, reminderText, "reminder:$id")
                    check(ReminderTelecomGateway.requestIncomingCall(
                        context = context,
                        title = title,
                        spokenMessage = spokenMessage,
                        reminderId = id,
                        occurrenceTimeMillis = intent.getLongExtra(
                            "occurrenceTimeMillis",
                            System.currentTimeMillis()
                        ),
                        speechLanguage = language
                    )) {
                        "Android Telecom did not accept the reminder call request"
                    }

                    // Keep the existing home-list behavior and persisted calendar record.
                    if (repeat != "Daily" && repeat != "Weekly") {
                        ReminderAlarmEventService.hideOneTimeReminderFromHome(context, id)
                    } else {
                        ReminderAlarmEventService.rescheduleRecurringReminder(context, id)
                    }
                } catch (error: Exception) {
                    Log.e("ReminderAlarm", "Could not request reminder call", error)
                } finally {
                    pendingResult.finish()
                }
            }

            // Safety fallback: do not suppress a reminder call indefinitely if
            // Android's TTS provider fails to initialize.
            fallbackHandler.postDelayed({ presentIncomingCall() }, 8_000L)
            ReminderTtsPreloader.prepare(context) { presentIncomingCall() }
        } catch (error: Exception) {
            Log.e("ReminderAlarm", "Could not request reminder call", error)
            // Keep the reminder if Android could not present the call.
        }
    }
}
