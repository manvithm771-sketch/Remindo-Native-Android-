# Phase 4.3.3 — Native JSON Serialization and Model Contracts

## Objective

Establish one Kotlin JSON codec per core record type and use it from both the Android persistence stores and the JavaScript compatibility bridge. Preserve existing JSON property names, defaults, nullable-field behavior and historical durable-file shape.

## Implemented codecs

- `features/reminders/data/ReminderJsonCodec.kt`
- `features/todo/data/TodoJsonCodec.kt`
- `features/automation/data/AutomationJsonCodec.kt`

Each codec owns record decoding, record encoding and array conversion. Each exposes a tolerant array decoder for persistence reads and a strict decoder for bridge writes, preserving the existing distinction between malformed stored data (empty collection) and malformed bridge input (error response).

## Store integration

Updated `ReminderStore`, `TodoStore` and `AutomationStore` to delegate JSON parsing and serialization to their respective codecs.

Automation has two explicit serialization shapes:
- `encodeArray` retains the bridge response contract, including the `days` array and `mealTiming` field.
- `encodeStoredArray` retains the existing durable-file shape, omitting `days` and omitting blank `mealTiming`.

This distinction avoids an accidental on-disk schema change while eliminating duplicated field-by-field conversion.

## Bridge integration

Updated `RemindoJavascriptBridge` collection methods:
- `getReminders` / `replaceReminders`
- `getTodos` / `replaceTodos`
- `getAutomations` / `replaceAutomations`

The bridge now delegates collection JSON conversion to the same codecs as native storage. Existing behavior remains in the bridge where it is orchestration rather than serialization: reminder alarm scheduling/cancellation, to-do blank-record filtering and trimming, and automation record deletion/upsert.

## Regression coverage

Added instrumentation tests for each codec:

- Reminder field round-trip, nullable-field omission, legacy defaults and strict malformed-input rejection.
- To-do due-date round-trip, null due-date omission, legacy defaults and strict malformed-input rejection.
- Automation template/delivery-field round-trip, hour/minute clamping, weekday normalization, strict malformed-input rejection, and explicit assertion that bridge and durable-file JSON shapes remain distinct and compatible.

## Compatibility boundaries

- No JSON keys were renamed.
- No existing storage files or SharedPreferences keys were renamed.
- No data was deleted or migrated to a new schema.
- Browser localStorage compatibility paths remain unchanged.
- Weather settings and user-account serialization remain outside this collection-codec migration.
- No TypeScript, React, WebView or JavaScript bridge runtime code was removed.

## Validation status

Implementation and instrumentation test source are committed. GitHub Actions runs for the latest commit are queued; compilation and emulator instrumentation results are not yet confirmed. Physical-device acceptance has not been performed.

## Next

Continue Phase 4.3 with native state/repository orchestration beyond JSON conversion. Audit the remaining bridge responsibilities and migrate a bounded service contract at a time, keeping the legacy host until native parity and release acceptance are complete.
