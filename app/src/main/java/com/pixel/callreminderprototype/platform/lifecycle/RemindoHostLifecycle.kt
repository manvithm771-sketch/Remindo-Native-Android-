package com.pixel.callreminderprototype.platform.lifecycle

import android.content.Context
import com.pixel.callreminderprototype.application.alarms.AlarmReconciliationService
import com.pixel.callreminderprototype.platform.identity.InstallIdentity
import com.pixel.callreminderprototype.platform.notification.ReminderNotification
import com.pixel.callreminderprototype.platform.tts.ReminderTtsPreloader

/**
 * Coordinates process-level platform initialization and host resume behavior.
 *
 * This object accepts Context only to normalize it immediately to
 * applicationContext. It does not retain an Activity or own UI lifecycle.
 */
object RemindoHostLifecycle {
    /** Initializes shared platform facilities before a host reads feature data. */
    fun initialize(context: Context) {
        val appContext = context.applicationContext
        InstallIdentity.initialize(appContext)
        ReminderTtsPreloader.prepare(appContext)
        ReminderNotification.createChannel(appContext)
    }

    /** Restores all persisted alarm families whenever a Remindo host resumes. */
    fun onHostResumed(context: Context) {
        AlarmReconciliationService.reconcileAll(context.applicationContext)
    }
}
