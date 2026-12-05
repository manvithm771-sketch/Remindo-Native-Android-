# Phase 2.3 — Native model extraction

## Status
Source change committed. APK/device verification is pending for this batch.

## Change
The three native persistence models now each have a dedicated Kotlin source file in the existing application package:

- `ReminderItem.kt`
- `AutomationItem.kt`
- `TodoItem.kt`

Their declarations were removed from the corresponding store files. The package name and model property names, types, defaults, and nullability were preserved exactly.

## Why this is the first model step
This separates data shape from storage and scheduling implementation without changing package visibility or introducing cross-package imports. It is a low-risk preparatory boundary before moving feature code into `features/*` packages.

## Explicitly unchanged
- JSON field names and serialization logic
- SharedPreferences legacy migration keys
- Durable JSON filenames and storage directory
- Reminder and automation alarm actions, request codes, extras, and scheduling rules
- To-do state transitions
- JavaScript bridge method names and payload shapes
- Android manifest components and permissions
- UI and frontend assets

## Verification required
Run the APK workflow and test app launch, existing reminder data, automation data, to-do data, and at least one create/update/delete operation for each supported record type. Source extraction alone is not a build result.
