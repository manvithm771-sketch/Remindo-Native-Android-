# Phase 4.2.15 — Native Alarm Lifecycle Parity

## Status

**Implementation started; automated verification pending.** The changes below are committed on the existing native-host migration branch. Do not treat this phase as complete until the CI workflow passes and the alarm lifecycle behavior is accepted on a physical Android device.

Working branch: `phase-4.2-native-host-parity`  
Draft PR: #28 — remains open, draft and unmerged.

## Scope

Close the remaining native scheduler lifecycle gap found while comparing the legacy `useCallScheduler` behavior with the Android AlarmManager implementation.

On Android, the React hook intentionally returns without creating browser timers because AlarmManager is the authoritative scheduler. The Kotlin alarm stores, schedulers and BroadcastReceivers therefore own delivery. This increment makes all three alarm families recover their local-time schedules after system events and host resume.

## Gap found

- Automation alarms already rebuild after boot, time changes, time-zone changes and package replacement.
- Reminder alarms rebuilt only after boot.
- Daily weather alarms rebuilt only after boot.
- `RemindoHostLifecycle.onHostResumed()` restored reminders and automations but did not restore the daily weather alarm.

The missing cases could leave reminder/weather alarms using stale local-time scheduling after a device clock or time-zone change, or after app replacement.

## Implementation delivered

### 1. Reminder receiver recovery

`ReminderAlarmReceiver` now rebuilds enabled reminder alarms on:
- `BOOT_COMPLETED`
- `TIME_SET`
- `TIMEZONE_CHANGED`
- `MY_PACKAGE_REPLACED`

These system events are handled before the normal reminder-delivery path, so they cannot be mistaken for a reminder occurrence.

### 2. Weather receiver recovery

`WeatherAlarmReceiver` now rebuilds the daily 08:00 local weather alarm on the same four system events. The existing scheduler still checks the saved enabled setting and retains the existing PendingIntent identity.

### 3. Manifest event delivery

The main manifest now declares the clock, time-zone and package-replacement actions for both ReminderAlarmReceiver and WeatherAlarmReceiver. Existing AutomationAlarmReceiver filters are unchanged.

### 4. Host-resume recovery

`RemindoHostLifecycle.onHostResumed()` now restores:
- Reminder alarms
- Daily automation alarms
- Daily weather alarm

The weather scheduler continues to use the saved Weather settings and does not create an alarm when weather is disabled.

## Files changed

- `app/src/main/AndroidManifest.xml`
- `app/src/main/java/com/pixel/callreminderprototype/ReminderAlarmReceiver.kt`
- `app/src/main/java/com/pixel/callreminderprototype/WeatherAlarmReceiver.kt`
- `app/src/main/java/com/pixel/callreminderprototype/platform/lifecycle/RemindoHostLifecycle.kt`

## Compatibility and safety

- No alarm action names, request codes, PendingIntent identities or persisted keys were changed.
- No recurrence, reminder content, weather report, Telecom, TTS or notification behavior was intentionally changed.
- No browser timer was added to Android; AlarmManager remains authoritative.
- No React, TypeScript, WebView, bridge or asset files were deleted.
- No release launcher, signing, publishing, merge or destination-main changes were made.
- Original `RemindoX` remains strictly off-limits.

## Verification

CI run for implementation commit `6dde958008bbcdaebb0ffe5afc3a705fa491c9ef`:
https://github.com/manvithm771-sketch/Remindo-Native-Android-/actions/runs/47678003510

At report creation, the workflow had started and was still checking out source. No compilation, unit-test, instrumentation or APK result is claimed yet.

## Acceptance checks

1. Existing enabled reminder alarms are rebuilt after boot, device time change, time-zone change and package replacement.
2. Existing enabled weather settings restore the next 08:00 local alarm after the same events.
3. Disabled weather does not create a new weather alarm.
4. Returning to either native Compose host or the existing MainActivity restores all three alarm families.
5. A normal reminder/automation/weather alarm delivery still follows its existing Telecom and speech path.
6. No duplicate delivery is introduced by schedule restoration.

**Phase 4.2.15 remains in progress until CI evidence and device acceptance are reviewed.**
