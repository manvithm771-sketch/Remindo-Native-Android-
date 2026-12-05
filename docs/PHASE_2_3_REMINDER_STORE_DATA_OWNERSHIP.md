# Phase 2.3 — Reminder store data ownership

## Change
Moved `ReminderStore.kt` from the root application package to:

`com.pixel.callreminderprototype.features.reminders.data`

## Callers updated
- `MainActivity.kt`
- `ReminderAlarmReceiver.kt`
- `ReminderConnectionService.kt`

## Preserved contracts
- Durable JSON filename: `reminders`
- Legacy SharedPreferences migration keys: `pixel_call_reminders/items`
- Reminder JSON field names and nullable `startAt` handling
- Reminder alarm action format and request-code identity
- Alarm scheduling, cancellation, repeat handling, and boot recovery call paths
- Telecom completion callback behaviour

## Scope
Package-ownership move only. No persistence schema, alarm logic, manifest component, permission, UI, or Telecom behaviour was intentionally changed.

## Verification
A source-level reference scan found exactly three external Kotlin callers. APK build and device verification are pending for this commit.
