# Phase 3.6 — Native Reminder Migration

## Objective

Move the core normal-reminder experience into native Kotlin and Jetpack Compose while retaining the existing reminder data store, alarm scheduler, receiver, Telecom call flow and WebView implementation as compatibility references.

This phase prioritizes feature completeness and behavioural compatibility. Detailed visual matching and UI polish are deliberately deferred until the native feature set is implemented.

## Implemented structure

- features/reminders/domain/repository/ReminderRepository.kt
- features/reminders/data/ReminderRepositoryImpl.kt
- features/reminders/presentation/ReminderFeatureState.kt
- features/reminders/presentation/ReminderViewModel.kt
- features/reminders/presentation/ReminderViewModelFactory.kt
- features/reminders/presentation/ReminderHomeScreen.kt
- features/reminders/presentation/ReminderEditorScreen.kt
- features/reminders/presentation/ReminderCalendarScreen.kt

## Behaviour and compatibility rules

1. ReminderStore remains the only persistence implementation.
2. The existing JSON file, legacy SharedPreferences migration, field names and reminder IDs are unchanged.
3. Saving and enabling reminders continue through ReminderStore, which delegates to the existing ReminderAlarmScheduler.
4. Pause/resume uses the existing ReminderStore.setEnabled operation.
5. Delete uses the existing store operation, which cancels the alarm with the established action and request-code identity.
6. Existing language, repeat mode, description, completion occurrence, hidden-from-home and startAt values are retained when editing.
7. The Compose UI and ViewModel do not call AlarmManager, ReminderAlarmReceiver, Telecom or raw JSON storage.
8. The original React screens, WebView launcher and JavaScript bridge remain intact.

## Current functional scope

- Reminder home list with enabled/paused state.
- Create and edit reminder form.
- Required title and description validation.
- Date and time selection with a minimum one-minute future validation.
- One-time, daily and weekly repeat choices.
- Pause/resume and delete with confirmation.
- Monthly calendar showing one-time, daily and weekly normal reminders, including paused entries.

The legacy reminder calendar also displays automation entries. That cross-feature calendar aggregation is intentionally deferred until Phase 3.7 migrates automation data/presentation ownership; no automation store calls were added to the reminder UI.

## Device acceptance checklist

- [ ] Existing reminders load from the current local store.
- [ ] Create a one-time reminder and verify it appears after returning to the list.
- [ ] Edit its title, description, date and time; verify the same ID is retained.
- [ ] Create daily and weekly reminders and verify repeat selection persists.
- [ ] Pause a reminder and verify its alarm is cancelled.
- [ ] Resume a reminder and verify its alarm is scheduled.
- [ ] Delete a reminder and verify it disappears and its alarm is cancelled.
- [ ] Calendar month navigation and date selection work.
- [ ] Calendar displays one-time, daily and weekly occurrences correctly.
- [ ] Existing call delivery still works for a scheduled reminder.
- [ ] Relaunch the app and verify reminder data persists.

## Explicitly deferred

- Pixel-level visual matching and final typography/spacing/colour polish.
- Automation entries inside the combined reminders calendar.
- Removal of the WebView reminder screens or JavaScript bridge.
- Production launcher migration and PR merge.
