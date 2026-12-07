# Phase 2.5 — To-do data ownership

## Changes
- Moved `TodoItem.kt` to `features/todo/domain/model/`.
- Moved `TodoStore.kt` to `features/todo/data/`.
- Updated `MainActivity.kt` imports for the feature model and store.
- Routed the JavaScript bridge's `replaceTodos` persistence through `TodoStore.saveAll` rather than writing the to-do JSON file directly from `MainActivity`.

## Preserved contracts
- Durable JSON filename: `todos`.
- Legacy SharedPreferences migration keys: `pixel_call_todos/items`.
- JSON fields: `id`, `title`, `completed`, `createdAt`, optional `dueAt`, and `missed`.
- Missing `missed` values default to false; missing `dueAt` remains null.
- Bridge normalization still trims IDs/titles and ignores records with blank IDs or titles.
- To-do add, toggle, title update, delete, clear-completed, mark-completed and mark-missed operations remain unchanged.

## Scope
Feature package ownership and persistence routing only. No UI, task rules, storage schema, or unrelated Android platform behaviour was intentionally changed.

## Verification
Source-level scan found `MainActivity.kt` as the only external Kotlin caller of the to-do model/store. APK build and device verification are pending.
