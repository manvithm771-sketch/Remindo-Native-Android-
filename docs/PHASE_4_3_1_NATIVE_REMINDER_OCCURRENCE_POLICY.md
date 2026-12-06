# Phase 4.3.1 — Native Reminder Occurrence Policy

## Objective

Begin Phase 4.3 by moving recurring-reminder business logic into a dedicated Kotlin domain policy and making the Android alarm scheduler consume that policy.

## TypeScript responsibility

The legacy browser scheduler calls `advanceOccurrence(timeMillis, repeat, now)` for Daily and Weekly reminders. It advances overdue occurrences until the next occurrence is strictly later than the current time. The JavaScript `Date.setDate` operation uses local calendar dates, preserving the intended local wall-clock time across daylight-saving transitions.

## Kotlin implementation

Added:

- `features/reminders/domain/ReminderOccurrencePolicy.kt`
  - Pure domain-level entry point for occurrence advancement.
  - Supports Daily and Weekly.
  - Uses local `Calendar` date arithmetic in one-day or seven-day steps.
  - Leaves one-time and unsupported repeat modes unchanged.
  - Advances overdue recurring reminders until the next occurrence is strictly after the supplied current time.

Updated:

- `platform/alarm/ReminderAlarmScheduler.kt`
  - Delegates recurring occurrence calculation to `ReminderOccurrencePolicy`.
  - Retains the guard that prevents an overdue one-time reminder from being scheduled again.
  - Continues to own Android AlarmManager and PendingIntent operations.

Added:

- `features/reminders/domain/ReminderOccurrencePolicyTest.kt`
  - Daily catch-up behavior.
  - Weekly seven-day advancement.
  - Future occurrence stability.
  - One-time reminder stability.
  - Unsupported repeat-mode stability.
  - Uses UTC in tests for deterministic calendar assertions and restores the original timezone afterward.

## Compatibility and scope

- No stored reminder fields, JSON keys, IDs, or SharedPreferences migration rules changed.
- No user-facing screen or reminder copy changed.
- The browser TypeScript fallback remains in place while the React/WebView host is still part of the release architecture. It is not safe to delete that fallback yet.
- Android alarm scheduling now uses the Kotlin policy; this is a concrete native business-logic migration, not a file-count or language-percentage claim.

## Validation status

Implementation and test source are committed. CI execution must confirm compilation and test results. Physical-device recurrence, reboot, timezone and DST acceptance remains outstanding.

## Next Phase 4.3 work

Continue with storage and state-contract reconciliation, then migrate weather/report and speech orchestration responsibilities into native Kotlin services with explicit regression coverage. Keep the legacy runtime until native parity, acceptance and approved cutover are complete.
