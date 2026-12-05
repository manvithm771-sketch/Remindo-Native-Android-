# Phase 3.5 — Native To-do Migration

**Branch:** `phase-3.5-todo-native-migration`  
**Base:** `phase-3.4-viewmodel-ui-state`  
**Production launcher:** unchanged WebView `MainActivity`  
**Native test entry:** debug-only `NativePreviewActivity`

## Objective

Migrate the complete To-do feature into Jetpack Compose while preserving the established task data contract and user-visible task rules. The React/WebView feature remains available as the known-good fallback.

## Existing behaviour preserved

- Active list excludes completed and missed records.
- Overdue tasks remain visible so the user can record an outcome.
- Future-dated tasks cannot be marked completed or missed before their due date.
- Swipe right marks an eligible task completed.
- Swipe left marks an eligible task missed.
- New task title must be nonblank.
- A due date is required when creating a task.
- Due dates are stored at local noon to avoid day-boundary display drift.
- Calendar groups tasks by local due date and displays per-day counts.
- Progress separates completed, pending and missed tasks using the existing date classification.

## Architecture

`TodoListScreen`, `TodoEditorScreen`, `TodoCalendarScreen` and `TodoProgressScreen` are Compose presentation surfaces.

`TodoViewModel` owns transient feature state and user events. It depends on the `TodoRepository` interface, not Android Context or storage APIs.

`TodoRepositoryImpl` is the data adapter. It dispatches existing `TodoStore` calls to `Dispatchers.IO`.

`TodoStore` remains the sole persistence implementation. The durable JSON file name, SharedPreferences migration keys, field names, UUID IDs, timestamp representation, ordering and mutation semantics are unchanged.

## Navigation

The native navigation graph now contains dedicated To-do list, editor, calendar and progress destinations. The editor/calendar/progress destinations share the ViewModel scoped to the To-do list back-stack entry. Their back actions return to the list.

The native shell hides its global top/bottom chrome on To-do sub-screens so each screen can retain its own page layout.

## Device testing entry

A second launcher entry named **Remindo Native Preview** is added only under `app/src/debug`. It opens the isolated Compose shell so the owner can test native To-do screens without changing the production launcher.

The normal **Remindo** launcher remains the existing WebView application. The debug-only preview activity and manifest are not included in release builds.

## Files introduced

- `features/todo/domain/repository/TodoRepository.kt`
- `features/todo/data/TodoRepositoryImpl.kt`
- `features/todo/presentation/TodoFeatureState.kt`
- `features/todo/presentation/TodoViewModel.kt`
- `features/todo/presentation/TodoViewModelFactory.kt`
- `features/todo/presentation/TodoDateUtils.kt`
- `features/todo/presentation/TodoTaskCard.kt`
- `features/todo/presentation/TodoListScreen.kt`
- `features/todo/presentation/TodoEditorScreen.kt`
- `features/todo/presentation/TodoCalendarScreen.kt`
- `features/todo/presentation/TodoProgressScreen.kt`
- `NativePreviewActivity.kt` in the debug source set

## Integration safeguards

- No change to `MainActivity` or its WebView launcher.
- No change to the React To-do implementation or JavaScript bridge.
- No change to the existing JSON schema, legacy preference keys or local storage location.
- No change to reminders, automation, weather, alarms, receivers, Telecom, permissions, location, TTS or app identity.
- No change to destination `main` or the original Remindo Android repository.

## Acceptance checklist

### Build
- [ ] React frontend build succeeds.
- [ ] Kotlin/Compose compilation succeeds.
- [ ] Debug APK artifact is uploaded.

### Device — existing app
- [ ] Normal Remindo launcher still opens the existing WebView app.
- [ ] Existing tasks remain visible and unchanged.

### Device — native preview launcher
- [ ] Native Preview opens.
- [ ] To-do list loads the same stored tasks.
- [ ] Add task rejects a blank title and requires a date.
- [ ] A new task appears after save and remains after app restart.
- [ ] Eligible task can be completed by swiping right.
- [ ] Eligible task can be marked missed by swiping left.
- [ ] Future-dated task cannot be completed or marked missed early.
- [ ] Calendar month navigation, day selection and task counts work.
- [ ] Progress counts and Completed/Pending/Missed tabs are correct.
- [ ] Back navigation returns to the To-do list.

Phase 3.5 is not considered device-accepted until the owner confirms this checklist. The WebView feature must not be removed until then.
