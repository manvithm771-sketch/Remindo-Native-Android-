# Phase 4.3.2 — Native Storage and State-Contract Reconciliation

## Objective

Centralize the one-time migration contract for the three JSON-backed native collections (reminders, to-dos and automations) without changing their on-disk names, SharedPreferences keys, JSON fields or user-visible behavior.

## Findings

- The Android host is the authoritative data provider for the bundled WebView while `RemindoNative` is available.
- Reminder, to-do and automation records are stored as JSON documents through `DurableJsonStore`.
- Each of those three feature stores previously implemented the same SharedPreferences-to-AtomicFile migration inline.
- The intended precedence is: once the durable JSON document exists, it remains authoritative; later changes to the old SharedPreferences value must not overwrite it.
- The WebView's old browser-localStorage to native to-do import remains a separate compatibility path. It must stay until the legacy frontend is retired.
- Weather settings remain in their existing SharedPreferences contract. User-account migration remains in the bridge. Neither format was changed in this step.

## Implementation

### Shared migration primitive

Added `DurableJsonStore.readWithLegacyPreferences(...)`.

It performs the durable-file existence check, reads the previous SharedPreferences value only when the durable document is absent, and commits a non-empty legacy value through the existing AtomicFile write path. The check and migration are synchronized using the store's existing process lock.

An empty legacy value (the existing `[]` default) does not create a durable document, preserving previous behavior.

### Feature-store integration

Updated:

- `features/reminders/data/ReminderStore.kt`
- `features/todo/data/TodoStore.kt`
- `features/automation/data/AutomationStore.kt`

All three now use the shared migration primitive. Their JSON serialization, model fields, file names, SharedPreferences names and keys are unchanged.

### Regression coverage

Extended `DurableJsonStoreInstrumentedTest` to verify:

1. A legacy preference value is imported into the durable document.
2. A subsequent legacy preference change cannot replace the durable document.
3. An empty legacy value does not create a durable document.

Existing feature migration instrumentation tests continue to cover reminder optional fields, to-do completion/due/missed fields, and automation template/schedule fields.

## Compatibility boundaries

- No existing JSON schema or stored key was renamed.
- No data was deleted.
- No browser localStorage migration was removed.
- No weather settings or profile/account storage behavior was changed.
- No TypeScript, React, WebView or JavaScript bridge code was removed.
- This step centralizes the migration contract; it does not yet make Kotlin the only runtime consumer of all app state.

## Validation status

Implementation and instrumentation-test source are committed. CI must still execute the debug build, JVM tests and API 35 instrumentation tests. Physical-device upgrade/data-preservation acceptance remains outstanding.

## Next

Continue Phase 4.3 by extracting shared native JSON record codecs and reconciling bridge/store serialization so model normalization and field defaults are defined in one Kotlin location rather than duplicated across the stores and JavaScript bridge.
