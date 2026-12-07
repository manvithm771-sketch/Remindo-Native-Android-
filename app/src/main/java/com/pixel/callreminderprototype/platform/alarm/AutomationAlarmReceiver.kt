package com.pixel.callreminderprototype.platform.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.pixel.callreminderprototype.application.alarms.AutomationAlarmEventService
import com.pixel.callreminderprototype.platform.notification.ReminderNotification
import com.pixel.callreminderprototype.features.automation.domain.model.AutomationItem
import com.pixel.callreminderprototype.features.automation.domain.policy.AutomationSpeechMessageFactory
import com.pixel.callreminderprototype.platform.telecom.ReminderTelecomGateway

/**
 * Delivers one daily automation and immediately schedules its next occurrence.
 * Device lifecycle events delegate persistence coordination to the application layer.
 */
class AutomationAlarmReceiver : BroadcastReceiver() {
    companion object {
        const val EXTRA_ID = "automation_id"
        private const val TAG = "DailyAutomation"
    }

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED -> {
                AutomationAlarmEventService.restoreAlarms(context)
                return
            }
        }

        val id = intent.getStringExtra(EXTRA_ID) ?: return
        val item = AutomationAlarmEventService.findById(context, id) ?: return
        if (!item.enabled) return

        // Schedule the next daily occurrence first so one failed action does
        // not silently stop the user's recurring automation.
        AutomationAlarmScheduler.schedule(context, item)

        when (item.type) {
            AutomationAlarmEventService.TYPE_REMINDER -> deliverReminder(context, item)
            AutomationAlarmEventService.TYPE_WEATHER -> {
                val pendingResult = goAsync()
                WeatherAlarmReceiver.fetchAndCall(context, item.city, item.language, pendingResult)
            }
            else -> Log.w(TAG, "Unknown automation type: ${item.type}")
        }
    }

    private fun deliverReminder(context: Context, item: AutomationItem) {
        val spoken = AutomationSpeechMessageFactory.build(item)
        try {
            val callerName = when (item.category.lowercase()) {
                "tablets" -> "Tablet"
                "hydration" -> "Water"
                else -> item.title.trim().ifBlank { "Reminder" }
            }
            ReminderNotification.show(context, item.title, spoken, "automation:${item.id}")
            check(ReminderTelecomGateway.requestIncomingCall(
                context = context,
                title = item.title,
                callerName = callerName,
                speechLanguage = "en",
                spokenMessage = spoken
            )) {
                "Android Telecom did not accept the automation call request"
            }
            Log.i(TAG, "Daily reminder call requested: ${item.title}")
        } catch (error: Exception) {
            Log.e(TAG, "Could not request daily reminder call", error)
        }
    }
}
