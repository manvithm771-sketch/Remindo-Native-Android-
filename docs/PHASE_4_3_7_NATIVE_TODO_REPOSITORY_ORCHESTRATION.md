# Phase 4.3.7 — Native To-do Repository Orchestration

## Objective

Move To-do collection reads, input normalization and replacement persistence out of the JavaScript compatibility bridge and into the existing Kotlin `TodoRepository`.

## Implemented

- Extended `TodoRepository` with a bulk `replaceAll(items)` operation.
- Implemented replacement in `TodoRepositoryImpl` using the established `TodoStore` on `Dispatchers.IO`.
- Moved the legacy bridge normalization rules into the repository: records with blank IDs or titles are ignored, and retained IDs/titles are trimmed.
- Updated `RemindoJavascriptBridge.getTodos()` to read through `TodoRepository`.
- Updated `replaceTodos(raw)` to strictly decode the existing JSON contract and delegate collection replacement to `TodoRepository`.
- Removed direct `TodoStore` access from the To-do bridge collection methods.
- Added instrumentation coverage for field preservation and normalization, replacement rather than append, and empty-collection clearing.

## Compatibility boundaries

- Existing bridge method names and JSON field names remain unchanged.
- `TodoJsonCodec` remains the shared serialization contract.
- Existing durable filename, SharedPreferences migration source and keys remain unchanged.
- To-do completion, missed-state, due-date and created-time semantics remain unchanged.
- Native Compose callers continue using the same repository contract.
- No TypeScript, React, WebView, JavaScript bundle or image asset was removed.
- Original RemindoX, destination `main`, PR merge state and release launcher were not changed.

## Validation

Implementation and instrumentation-test source are committed. CI compilation and emulator instrumentation results must be checked before calling this milestone validated. Physical-device acceptance remains outstanding.

## Next

Continue Phase 4.3 by moving the next remaining bridge-owned collection orchestration responsibility into its native Kotlin repository, preserving legacy bridge contracts until native-host acceptance and release cutover.
