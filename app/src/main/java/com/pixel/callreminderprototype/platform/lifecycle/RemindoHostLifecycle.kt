package com.pixel.callreminderprototype.platform.lifecycle

import android.content.Context
import com.pixel.callreminderprototype.InstallIdentity
import com.pixel.callreminderprototype.ReminderNotification
import com.pixel.callreminderprototype.features.automation.data.AutomationStore
import com.pixel.callreminderprototype.features.reminders.data.ReminderStore
import com.pixel.callreminderprototype.platform.alarm.WeatherAlarmScheduler
import com.pixel.callreminderprototype.platform.tts.ReminderTtsPreloader

/**
 * Coordinates the app-wide startup and resume work shared by every Remindo host.
 *
 * This object deliberately accepts only Context and immediately normalizes it
 * to applicationContext. It does not retain an Activity or own UI lifecycle.
 * Existing stores, schedulers, install identity and TTS engine remain authoritative.
 */
object RemindoHostLifecycle {

    /**
     * Initializes shared platform facilities before a host reads feature data.
     */
    fun initialize(context: Context) {
        val appContext = context.applicationContext
        InstallIdentity.initialize(appContext)
        ReminderTtsPreloader.prepare(appContext)
        ReminderNotification.createChannel(appContext)
    }

    /**
     * Restores all persisted alarm families whenever a Remindo host returns to the foreground.
     */
    fun onHostResumed(context: Context) {
        val appContext = context.applicationContext
        ReminderStore.scheduleAll(appContext)
        AutomationStore.scheduleAll(appContext)
        WeatherAlarmScheduler.scheduleNext(appContext)
    }
}