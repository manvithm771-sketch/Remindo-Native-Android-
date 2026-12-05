# Native Data-Contract Alignment

**Branch:** `native-architecture-foundation`  
**Implementation commits:** `3b088a9`, `2bae677`  
**Scope:** Preserve three existing optional TypeScript fields across the native Kotlin model, durable JSON store and JavaScript bridge.

## Approved fields

| Field | Frontend model | Kotlin model | Durable JSON | JavaScript bridge |
|---|---|---|---|---|
| `ReminderItem.startAt` | Optional number | Nullable `Long` | Read/write when non-null | Read/write when non-null |
| `AutomationItem.startAt` | Optional number | Nullable `Long` | Read/write when non-null | Read/write when non-null |
| `TodoItem.missed` | Optional boolean | Boolean defaulting to `false` | Read/write | Read/write |

## Compatibility rules

1. Existing reminder and automation records that do not contain `startAt` remain valid. Kotlin reads the missing key as `null` and does not invent a timestamp.
2. When a non-null `startAt` arrives from the frontend, native storage retains it and returns it on subsequent reads.
3. Existing to-do records without `missed` remain valid and read as `false`.
4. The native `markMissed` operation sets `missed = true`, matching the frontend's explicit state, while retaining its existing timestamp adjustment.
5. Automation weekday handling remains unchanged: all four automation templates continue to be daily. This work does not restore weekday scheduling.
6. Reminder alarm scheduling, automation alarm scheduling, Telecom, manifest declarations, UI and package structure are outside this change.

## Files changed

- `ReminderStore.kt`: nullable `startAt` model field and durable JSON read/write.
- `AutomationStore.kt`: nullable `startAt` model field and durable JSON read/write.
- `TodoStore.kt`: explicit `missed` model field, durable JSON read/write and missed-state update.
- `MainActivity.kt`: bridge serialization/deserialization for all three fields, including the direct to-do JSON persistence path.

## Required verification before declaring this batch complete

- [ ] GitHub Actions produces a successful APK from the latest branch head.
- [ ] Existing records without the optional keys still load.
- [ ] Reminder with a non-null `startAt` survives frontend save, app restart and reload.
- [ ] Automation with a non-null `startAt` survives frontend save, app restart and reload.
- [ ] To-do with `missed = true` remains missed after save, app restart and reload.
- [ ] To-do with the key absent loads as `missed = false`.
- [ ] Existing reminder and automation alarms still schedule and deliver normally.
- [ ] Existing to-do completion, editing and deletion still work.

**Status:** Source implementation committed. Build and device round-trip verification are still pending; do not describe this batch as runtime-verified until those checks pass.
