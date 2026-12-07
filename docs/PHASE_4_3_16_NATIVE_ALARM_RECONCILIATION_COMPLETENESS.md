# Phase 4.3.16 — Native Alarm Reconciliation Completeness

## Scope
Make native foreground, boot, clock-change, time-zone-change and app-update reconciliation converge to the persisted enabled state for all alarm families.

## Findings
- Automation reconciliation already schedules enabled records and cancels disabled records.
- Reminder reconciliation previously scheduled only enabled records. A stale PendingIntent for a now-disabled reminder could therefore survive a clock/time-zone reconciliation path.
- Weather reconciliation previously returned immediately when weather was disabled. It did not cancel a stale daily weather PendingIntent. It also did not reject an enabled setting with a blank city.

## Implementation
- `ReminderStore.scheduleAll` now visits every persisted reminder: enabled records are scheduled; disabled records have their matching alarm cancelled.
- `WeatherAlarmScheduler.scheduleNext` now reads the complete settings record and cancels the matching weather alarm when weather is disabled or the city is blank. Valid enabled settings continue to schedule the next local 08:00 occurrence.
- The existing AutomationStore reconciliation behavior remains unchanged.
- Expanded `NativeAlarmCoordinatorInstrumentedTest` to seed a previously scheduled reminder alarm, persist the record as disabled without invoking save side effects, run reconciliation, and assert that the PendingIntent is removed.
- Added weather alarm checks for enabled-to-disabled and enabled-with-blank-city transitions.

## Related correction
The Phase 4.3.15 TypeScript nullability correction was tightened so a timestamp is forwarded only when the call is a reminder occurrence:
`isReminderOccurrence ? (payload.occurrenceTimeMillis ?? 0) : 0`.
This preserves the contract that automation/weather calls carry no normal-reminder occurrence identity.

## Validation
The tests are committed for API 35 instrumentation execution. CI results must be checked on the resulting branch head; this report does not claim emulator or physical-device success.

## Safety boundary
No release launcher cutover, PR merge, destination main change, legacy source deletion, asset deletion, signing or publishing. Original `RemindoX` was not accessed.
