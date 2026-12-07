package com.pixel.callreminderprototype.platform.alarm

import com.pixel.callreminderprototype.ReminderAlarmReceiver
import com.pixel.callreminderprototype.features.reminders.domain.model.ReminderItem
import com.pixel.callreminderprototype.features.reminders.domain.ReminderOccurrencePolicy

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.util.Calendar

/**
 * Owns Android AlarmManager/PendingIntent operations for normal reminders.
 * Reminder data and repeat policy remain owned by the reminders feature.
 */
object ReminderAlarmScheduler {
    fun schedule(context: Context, item: ReminderItem) {
        val alarm = context.getSystemService(AlarmManager::class.java) ?: return
        val now = System.currentTimeMillis()
        val occurrenceTimeMillis = ReminderOccurrencePolicy.nextOccurrence(
            timeMillis = item.timeMillis,
            repeat = item.repeat,
            completedOccurrenceAt = item.completedOccurrenceAt,
            nowMillis = now
        )
        if (occurrenceTimeMillis == null) {
            cancel(context, item.id)
            return
        }
        val calendar = Calendar.getInstance().apply { timeInMillis = occurrenceTimeMillis }
        val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            action = "com.pixel.callreminderprototype.REMINDER_${item.id}"
            putExtra("id", item.id)
            putExtra("title", item.title)
            putExtra("language", item.language)
            putExtra("repeat", item.repeat)
            putExtra("description", item.description)
            putExtra("occurrenceTimeMillis", occurrenceTimeMillis)
        }
        val pending = PendingIntent.getBroadcast(
            context, item.id.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S &&
                alarm.canScheduleExactAlarms()
            ) {
                alarm.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    occurrenceTimeMillis,
                    pending
                )
            } else {
                alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, occurrenceTimeMillis, pending)
                android.util.Log.w("ReminderStore", "Exact alarm access unavailable; scheduled an inexact fallback")
            }
            android.util.Log.i("ReminderStore", "Scheduled reminder id=${item.id} at ${calendar.time}")
        } catch (error: SecurityException) {
            android.util.Log.e("ReminderStore", "Alarm scheduling failed for ${item.id}", error)
        }
    }

    fun cancel(context: Context, id: String) {
        val intent = Intent(context, ReminderAlarmReceiver::class.java)
            .setAction("com.pixel.callreminderprototype.REMINDER_$id")
        val pending = PendingIntent.getBroadcast(
            context, id.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        context.getSystemService(AlarmManager::class.java)?.cancel(pending)
        pending.cancel()
    }
}
