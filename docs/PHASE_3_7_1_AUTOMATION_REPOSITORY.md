# Phase 3.7.1 — Automation Repository Foundation

## Status

Implementation added. Integrated APK build and owner device validation are the next gates.

## Added files

- `features/automation/domain/repository/AutomationRepository.kt`
- `features/automation/data/AutomationRepositoryImpl.kt`

## Repository contract

The domain-facing `AutomationRepository` exposes four suspend operations:

- `getAll()`
- `save(item)`
- `setEnabled(id, enabled)`
- `delete(id)`

The interface depends only on the automation domain model. It does not expose Android Context, JSON, SharedPreferences or AlarmManager.

## Data adapter

`AutomationRepositoryImpl` retains the application Context only inside the data layer and delegates to the existing `AutomationStore` on `Dispatchers.IO`.

The adapter does not reimplement storage or scheduling rules.

## Preserved compatibility

The existing `AutomationStore` remains unchanged and continues to own:

- Durable JSON file `automations`.
- Legacy SharedPreferences migration from `pixel_daily_automations` / `items`.
- Existing JSON field names and optional `mealTiming` / `startAt` values.
- Existing validation for automation type, local time, city and reminder title.
- Existing daily recurrence semantics; legacy weekday restrictions remain ignored.
- Existing enabled/disabled scheduling delegation to `AutomationAlarmScheduler`.

No alarm action, PendingIntent request code, receiver identity, spoken message or production launcher code was changed.

## Validation

- [x] Repository interface added.
- [x] IO-backed adapter added.
- [x] Existing store left unchanged.
- [ ] Integrated GitHub Actions debug APK build passes.
- [ ] Owner installs and tests the resulting APK before the next behaviour-changing batch.

## Next

Phase 3.7.2 adds the Automation ViewModel and immutable UI state, after this batch's APK build is confirmed.
