# Phase 4.3.6 — Native Reminder Repository Orchestration

## Objective

Move reminder collection replacement and alarm reconciliation out of the JavaScript compatibility bridge and into the native `ReminderRepository`.

## Implemented

- Extended the `ReminderRepository` domain contract with `replaceAll(items)`.
- Implemented collection replacement in `ReminderRepositoryImpl` on `Dispatchers.IO`.
- Repository reads the prior collection, persists the replacement, cancels alarms for removed or disabled records, and schedules every enabled record.
- Updated `RemindoJavascriptBridge.getReminders()` to read through `ReminderRepository`.
- Updated `replaceReminders(raw)` to strictly decode the existing JSON contract and delegate replacement to the repository.
- Removed bridge-owned reminder collection reads, writes, cancellation and scheduling.
- Added instrumentation regression tests for full collection persistence, optional-field retention, removal and empty-collection replacement.

## Compatibility boundaries

- Existing JSON serialization remains owned by `ReminderJsonCodec`.
- Existing durable storage schema, legacy SharedPreferences migration, alarm PendingIntent identity and recurrence policy are unchanged.
- The previous bridge alarm reconciliation rule is preserved: cancel an old reminder unless the new collection contains the same ID enabled; schedule all enabled items.
- Existing JavaScript bridge method names and JSON/error response shape remain unchanged.
- No TypeScript, React, WebView, JavaScript bundle or image asset was removed.
- Original RemindoX, destination `main`, PR merge state and release launcher were not changed.

## Validation

Implementation and instrumentation-test source are committed. CI compilation and instrumentation results are pending confirmation. Physical-device acceptance has not been performed.

## Next

Continue migrating the next bounded bridge-owned state orchestration responsibility to its native repository while retaining the compatibility adapter until native-host acceptance and release cutover.
