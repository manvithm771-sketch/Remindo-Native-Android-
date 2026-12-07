# Phase 4.3.15 — Native Reminder Completion Refresh and Scheduler Consistency

## Scope
Make reminder alarm reconciliation respect the persisted completion watermark. Keep the existing Compose host-resume refresh behavior and preserve reminder records and UI.

## Findings
- `ReminderConnectionService` persists the exact occurrence timestamp through `ReminderStore.markOccurrenceCompleted`.
- `ReminderEventEffect` already refreshes `ReminderViewModel` on `Lifecycle.Event.ON_RESUME`; no duplicate UI refresh mechanism is required.
- Before this phase, `ReminderAlarmScheduler` calculated recurring alarms from the original `timeMillis` and current clock only. It ignored `completedOccurrenceAt`, so a clock rollback could re-arm an already-completed occurrence.
- A completed one-time reminder could also retain a stale pending alarm during reconciliation.

## Implementation
- Added `ReminderOccurrencePolicy.nextOccurrence`.
- Daily and Weekly schedules now use `completedOccurrenceAt` as a completion watermark and advance at least one calendar interval beyond it.
- If the device clock is behind a completed occurrence, the next alarm is still scheduled after that completed occurrence, preventing replay.
- Completed one-time reminders resolve to no next alarm; scheduler reconciliation cancels any stale PendingIntent.
- Uncompleted future one-time alarms remain unchanged; overdue one-time alarms remain unscheduled.
- Corrected a TypeScript nullability expression in the existing incoming-call bridge invocation that prevented the CI frontend build from reaching Android validation. The bridge contract and runtime behavior are unchanged.

## Tests added
- Daily and Weekly completion advancement.
- Clock rollback after completion.
- Completed one-time alarm suppression.
- Future and overdue one-time scheduling behavior.
- Existing occurrence advancement tests retained.

## Validation status
CI must run against the resulting commit. No CI pass, emulator test, or physical-device test is claimed by this report. Physical acceptance should verify answer/decline completion, recurring next-day/next-week alarms, clock rollback handling, and no re-fire of completed one-time reminders.

## Safety boundary
No launcher cutover, PR merge, destination main change, legacy source deletion, asset deletion, signing, or publishing. Original `RemindoX` was not accessed.
