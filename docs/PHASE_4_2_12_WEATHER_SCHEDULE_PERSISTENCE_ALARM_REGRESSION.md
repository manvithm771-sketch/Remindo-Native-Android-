# Phase 4.2.12 — Weather Schedule Persistence and Alarm Regression

## Scope

Validate the native Weather automation lifecycle without changing the established JSON schema, SharedPreferences migration source, receiver dispatch contract, or PendingIntent identity.

## Audited implementation

- `AutomationViewModel` validates Weather records and delegates save, enable/disable, and delete to `AutomationRepository`.
- `AutomationRepositoryImpl` delegates to the existing `AutomationStore`; it does not introduce a second persistence path.
- `AutomationStore` persists the Weather record fields already used by delivery: `id`, `type`, `title`, `city`, `hour`, `minute`, `language`, and `enabled`. It also preserves the existing optional `startAt` field.
- `AutomationAlarmScheduler` keeps the established receiver component, action format `com.pixel.callreminderprototype.AUTOMATION_<id>`, and request code `id.hashCode()`.
- `AutomationAlarmReceiver` loads the saved record by ID, reschedules the next daily occurrence, and dispatches `WEATHER` records to `WeatherAlarmReceiver.fetchAndCall`.
- Boot, time, time-zone, and package-replacement events rebuild enabled automation schedules through `AutomationStore.scheduleAll`.

## Regression coverage added

Updated `AutomationStoreMigrationInstrumentedTest` with instrumentation cases for:

1. Weather record round-trip persistence, including city, local time, language, enabled state, and optional `startAt`.
2. Editing a Weather schedule in place without changing its ID or creating a duplicate record.
3. Rebuilding the Weather schedule's existing PendingIntent identity through `scheduleAll`.
4. Cancelling that identity when a schedule is paused or deleted.
5. Cleanup of test alarm identities before and after each test to prevent test leakage.

The existing legacy SharedPreferences migration test remains in place.

## Deliberately unchanged

- No JSON keys, file names, SharedPreferences names, or migration rules changed.
- No receiver class, intent action, request code, or alarm recurrence semantics changed.
- No Weather forecast, network, Telecom, notification, or TTS behavior changed.
- No production source files changed in this phase.

## Validation status

- Instrumentation regression tests: authored; execution not yet verified.
- Android debug build: not yet verified for this phase.
- Emulator/physical-device alarm delivery: not yet verified.
- PendingIntent identity checks do not prove that Android delivered an alarm at the requested wall-clock time. Runtime delivery, exact-alarm permission behavior, reboot restoration, and network-to-call behavior still require device testing.

## Acceptance checklist

- [x] Audit native persistence and Weather receiver path.
- [x] Add Weather persistence and edit-in-place regression tests.
- [x] Add schedule rebuild, pause, and delete PendingIntent-identity tests.
- [ ] Run Android instrumentation tests on an emulator/device.
- [ ] Run Android debug build and inspect CI results.
- [ ] Verify real scheduled delivery, pause/delete cancellation, reboot restoration, and changed-city delivery on a physical device.
