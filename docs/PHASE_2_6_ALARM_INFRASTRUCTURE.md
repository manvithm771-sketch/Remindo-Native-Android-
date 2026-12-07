# Phase 2.6 — Android alarm infrastructure separation

## Changes
- Added `platform/alarm/ReminderAlarmScheduler.kt`.
- Added `platform/alarm/AutomationAlarmScheduler.kt`.
- Added `platform/alarm/WeatherAlarmScheduler.kt`.
- Moved AlarmManager/PendingIntent creation, scheduling and cancellation into the platform schedulers.
- ReminderStore and AutomationStore retain their existing public scheduling methods as thin delegates, so feature call sites and receiver recovery flows remain stable.
- WeatherAlarmReceiver retains its existing manifest component identity and delivery logic; its boot and daily scheduling now delegate to WeatherAlarmScheduler.
- MainActivity now calls WeatherAlarmScheduler directly for weather alarm enable/disable.

## Preserved Android contracts
- Receiver component class names and manifest declarations unchanged.
- Reminder action: `com.pixel.callreminderprototype.REMINDER_<id>`; request code `id.hashCode()`.
- Automation action: `com.pixel.callreminderprototype.AUTOMATION_<id>`; request code `id.hashCode()`; extra `automation_id`.
- Weather action: `com.pixel.callreminderprototype.WEATHER_CALL`; request code `8021`; local daily time `08:00`.
- PendingIntent flags, receiver targets, extras, RTC_WAKEUP type, exact/inexact fallback policy, and cancellation semantics preserved.
- Boot/time/timezone/package-replacement receiver filters unchanged.
- Feature-owned recurrence rules and stored data remain in their existing feature classes.

## Deliberate non-changes
- No receiver class was renamed or moved. Changing an explicit BroadcastReceiver component would change PendingIntent identity and could strand existing scheduled alarms across an app update.
- No manifest, permission, notification, Telecom, TTS, or user-facing UI changes.

## Verification
Source-level comparison and reference scans are required after commit. APK build and device verification remain pending.
