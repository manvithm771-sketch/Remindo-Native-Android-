package com.pixel.callreminderprototype.platform.alarm

import com.pixel.callreminderprototype.AutomationAlarmReceiver
import com.pixel.callreminderprototype.features.automation.domain.model.AutomationItem

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.util.Calendar

/**
 * Owns Android AlarmManager/PendingIntent operations for daily automations.
 * Daily recurrence and automation data remain owned by the automation feature.
 */
object AutomationAlarmScheduler {
    fun schedule(context: Context, item: AutomationItem) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val intent = Intent(context, AutomationAlarmReceiver::class.java).apply {
            action = "com.pixel.callreminderprototype.AUTOMATION_${item.id}"
            putExtra(AutomationAlarmReceiver.EXTRA_ID, item.id)
        }
        val pending = PendingIntent.getBroadcast(
            context,
            item.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val now = Calendar.getInstance()
        val next = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, item.hour)
            set(Calendar.MINUTE, item.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (!after(now)) add(Calendar.DAY_OF_YEAR, 1)
        }
        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S &&
                alarmManager.canScheduleExactAlarms()
            ) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    next.timeInMillis,
                    pending
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    next.timeInMillis,
                    pending
                )
                android.util.Log.w("DailyAutomation", "Exact alarm access unavailable; scheduled an inexact fallback")
            }
            android.util.Log.i("DailyAutomation", "Scheduled ${item.category} id=${item.id} at ${next.time}")
        } catch (error: SecurityException) {
            android.util.Log.e("DailyAutomation", "Alarm scheduling failed for ${item.id}", error)
        }
    }

    fun cancel(context: Context, id: String) {
        val intent = Intent(context, AutomationAlarmReceiver::class.java)
            .setAction("com.pixel.callreminderprototype.AUTOMATION_$id")
        val pending = PendingIntent.getBroadcast(
            context,
            id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        context.getSystemService(AlarmManager::class.java)?.cancel(pending)
        pending.cancel()
    }
}
