# Phase 4.3.10 — Native App Orchestration and Scheduler Parity

## Objective

Make app-wide alarm restoration an explicit native orchestration responsibility shared by the host lifecycle, while retaining feature-owned scheduling policies and the existing React browser-preview fallback.

## Implementation

- Added `platform/alarm/NativeAlarmCoordinator.kt`.
- `NativeAlarmCoordinator.reconcileAll(context)` normalizes to application context and restores all persisted alarm families:
  - Normal reminders through `ReminderStore.scheduleAll`.
  - Daily automations through `AutomationStore.scheduleAll`.
  - Daily 08:00 weather through `WeatherAlarmScheduler.scheduleNext`.
- Updated `RemindoHostLifecycle.onHostResumed` to delegate to this single coordinator.
- Both existing Android hosts already call `RemindoHostLifecycle.onHostResumed`, so they now share the same app-wide alarm reconciliation path.
- Feature stores and schedulers remain authoritative for record validation, repeat behavior, PendingIntent identity, exact/inexact alarm fallback and cancellation.
- Per-family broadcast receivers retain their own boot, clock-change, timezone-change and package-replacement restoration paths. They were not changed to call the all-family coordinator, avoiding redundant cross-family rescheduling when Android delivers those system broadcasts to multiple receivers.

## Legacy scheduler relationship

The React `useCallScheduler` hook is explicitly browser-preview-only: it exits when `window.RemindoNative` is present. Android scheduling is owned by AlarmManager and native receivers. This milestone preserves that separation; it does not add a second timer loop to Android.

## Tests added

Instrumentation tests verify:
- Enabled reminder and automation PendingIntents are restored by the app-wide coordinator.
- Calling reconciliation twice preserves the PendingIntent identities.
- Disabled reminder and automation records do not acquire scheduled PendingIntents.

These tests require Android instrumentation execution; source creation alone is not evidence of passing results.

## Compatibility and safety

- Reminder and automation persistence schemas and IDs are unchanged.
- Repeat and daily automation policies are unchanged.
- Weather settings and the daily 08:00 alarm contract are unchanged.
- No React/TypeScript/JavaScript source, WebView runtime or generated bundle was removed.
- No image assets were deleted.
- Original RemindoX, destination `main`, release launcher and PR merge state were not changed.

## Validation status

Implementation and instrumentation test source are committed. CI build and instrumentation results must be checked before calling the milestone validated. Physical-device reboot, time-change, timezone-change, background delivery and resume acceptance remain outstanding.
