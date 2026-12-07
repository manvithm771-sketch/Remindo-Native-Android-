# Phase 2.3 — Reminder domain model ownership

## Status
Source change committed. APK/device verification pending for this batch.

## Change
Moved the reminder record model from the root application package into:

`com.pixel.callreminderprototype.features.reminders.domain.model`

The model is now located at `features/reminders/domain/model/ReminderItem.kt`. Updated the two Kotlin consumers that directly reference the model: `MainActivity.kt` and `ReminderStore.kt`.

## Boundary decision
The reminder model belongs to the reminders feature's domain layer because it represents the reminder data contract, not Android storage or UI. The store remains in its current package for now; moving it is a separate migration step after this package boundary is verified.

## Preserved
- All ReminderItem properties, types, defaults, and nullability.
- JSON keys and serialization behaviour.
- SharedPreferences legacy migration.
- Reminder alarm action, request-code calculation, extras, scheduling and cancellation behaviour.
- Telecom and JavaScript bridge contracts.
- Android manifest and UI.

## Verification
GitHub source diff is the only verification completed here. Build the APK and test existing reminder records plus create, edit, enable/disable, complete-occurrence, and delete flows before continuing.
