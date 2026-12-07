package com.pixel.callreminderprototype.platform.lifecycle

import android.content.Context
import com.pixel.callreminderprototype.platform.identity.InstallIdentity
import com.pixel.callreminderprototype.platform.notification.ReminderNotification
import com.pixel.callreminderprototype.platform.alarm.NativeAlarmCoordinator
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
        NativeAlarmCoordinator.reconcileAll(appContext)
    }
}