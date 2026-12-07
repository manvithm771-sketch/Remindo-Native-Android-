package com.pixel.callreminderprototype.platform.lifecycle

import android.content.Context
import com.pixel.callreminderprototype.application.alarms.AlarmReconciliationService
import com.pixel.callreminderprototype.platform.identity.InstallIdentity
import com.pixel.callreminderprototype.platform.notification.ReminderNotification
import com.pixel.callreminderprototype.platform.tts.ReminderTtsPreloader

/** Coordinates platform initialization and host-resume behavior. */
object RemindoHostLifecycle {
    fun initialize(context: Context) {
        val appContext = context.applicationContext
        InstallIdentity.initialize(appContext)
        ReminderTtsPreloader.prepare(appContext)
        ReminderNotification.createChannel(appContext)
    }

    fun onHostResumed(context: Context) {
        AlarmReconciliationService.reconcileAll(context.applicationContext)
    }
}
