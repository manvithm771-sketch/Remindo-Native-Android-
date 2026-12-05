# Phase 3.5.1 — To-do Data and State Foundation

**Branch:** `phase-3.5-todo-native-migration`  
**Base:** `phase-3.4-viewmodel-ui-state`

## Scope

Establish the native To-do repository boundary and ViewModel state owner before implementing Compose screens. This batch does not change the active WebView UI or route production navigation to Compose.

## Existing behaviour inspected

The current To-do feature contains four screens:

- **List:** displays tasks where neither `completed` nor `missed` is true; exposes calendar, progress and add actions; supports swipe-right to complete and swipe-left to mark missed.
- **Editor:** requires a nonblank title and a selected date; stores the due date at local noon.
- **Calendar:** groups records by local date using `dueAt`; displays task counts and the selected day's tasks.
- **Progress:** separates completed, pending and missed records into tabs.

The task record contract is:

| Field | Type | Compatibility |
|---|---|---|
| `id` | String | Stable record identity |
| `title` | String | Required nonblank task title |
| `completed` | Boolean | Defaults to false |
| `createdAt` | Long | Millisecond timestamp |
| `dueAt` | Nullable Long | Optional millisecond timestamp |
| `missed` | Boolean | Defaults to false for older records |

## Persistence boundary

- `TodoStore` remains the source of truth.
- `TodoRepository` is the domain-facing contract.
- `TodoRepositoryImpl` adapts the existing store and uses the application context.
- Existing durable JSON file name, SharedPreferences migration keys, JSON field names, UUID generation, ordering, and mutation semantics are unchanged.
- Store access is dispatched to `Dispatchers.IO`.

## State ownership

- `TodoViewModel` owns in-memory screen state.
- State is exposed as the shared `RemindoUiState<List<TodoItem>>` contract.
- Transient messages use the shared one-time event channel.
- The ViewModel depends on `TodoRepository`, not on Android Context or `TodoStore`.

## Not changed

- MainActivity and the JavaScript bridge.
- React/WebView To-do screens and navigation.
- Native app shell production routing.
- TodoStore JSON schema or persistence implementation.
- Alarm, Telecom, permissions, voice, manifest and application ID.

## Next batch

**3.5.2 — Native To-do presentation and navigation integration.** Implement the list/editor/calendar/progress Compose screens in controlled steps, then connect the To-do destination to the repository-backed ViewModel. Keep WebView as rollback until the new screens pass device testing.
