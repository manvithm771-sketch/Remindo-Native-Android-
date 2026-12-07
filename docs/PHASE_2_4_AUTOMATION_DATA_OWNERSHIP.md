# Phase 2.4 — Automation data ownership

## Changes
- Moved `AutomationItem.kt` to `features/automation/domain/model/`.
- Moved `AutomationStore.kt` to `features/automation/data/`.
- Updated model and store imports in `MainActivity.kt` and `AutomationAlarmReceiver.kt`.

## Preserved contracts
- Durable JSON filename: `automations`.
- Legacy SharedPreferences migration keys: `pixel_daily_automations/items`.
- Existing JSON field names, including nullable `startAt`.
- Daily recurrence semantics; legacy weekday restrictions remain intentionally ignored.
- Automation type values `REMINDER` and `WEATHER`.
- Alarm action format, request-code identity, receiver extra `automation_id`, and rescheduling behaviour.
- Existing validation and weather-city requirements.

## Scope
Package ownership and import updates only. No storage schema, scheduling rules, manifest components, permissions, UI, Telecom behaviour, or automation delivery logic was intentionally changed.

## Verification
Source-level reference scan identified `MainActivity.kt` and `AutomationAlarmReceiver.kt` as external callers. APK build and device verification are pending.
