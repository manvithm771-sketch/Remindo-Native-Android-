# Phase 3.7.2 — Automation ViewModel and UI State

## Status

Implementation committed. Integrated APK build and device validation remain required.

## Added files

- `features/automation/presentation/AutomationFeatureState.kt`
- `features/automation/presentation/AutomationViewModel.kt`
- `features/automation/presentation/AutomationViewModelFactory.kt`

## State contract

- Automation records use the shared `RemindoUiState` Loading / Success / Error contract.
- One-time messages are delivered through the shared buffered ViewModel event channel.
- Screen state is immutable and exposed as a read-only StateFlow by `RemindoViewModel`.

## ViewModel operations

- `refresh()`: loads automation records from the repository.
- `save(item)`: validates required identity, supported record type, local time, weather city and reminder title; delegates persistence to the repository.
- `setEnabled(id, enabled)`: delegates pause/resume behaviour to the repository.
- `delete(id)`: delegates deletion to the repository.
- Successful mutations reload the persisted list; failures emit a one-time message and refresh the state.

## Architecture boundaries

- The ViewModel depends only on `AutomationRepository` and domain model.
- The factory is the composition boundary that constructs `AutomationRepositoryImpl` with application Context.
- No Context, JSON, SharedPreferences, AlarmManager, receivers, Telecom or TTS APIs are used in the ViewModel.
- Daily recurrence remains unchanged; records are normalized with `days = emptyList()` as the existing store already does.
- Alarm scheduling remains exclusively owned by the existing AutomationStore / AutomationAlarmScheduler path.

## Validation

- [x] Immutable feature state and event types added.
- [x] ViewModel and validation added.
- [x] Factory added.
- [ ] Integrated GitHub Actions debug APK build passes.
- [ ] Owner installs and validates APK before native Automation UI work.

## Next

Phase 3.7.3 implements the Automation overview and editor screens after this batch passes build and device validation.
