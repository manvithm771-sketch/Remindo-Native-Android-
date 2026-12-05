# Phase 2.2 — Shared Persistence Foundation

**Repository:** `manvithm771-sketch/Remindo-Native-Android-`  
**Branch:** `native-architecture-foundation`  
**Implementation commit:** `3f1c53b7a263f9929fa37adde8fddec90829c225`  
**Scope:** Establish the shared local persistence package boundary by moving the existing atomic JSON helper. No storage redesign is included.

## 1. Before and after

Before:

```
com.pixel.callreminderprototype/
  DurableJsonStore.kt
  MainActivity.kt
  ReminderStore.kt
  AutomationStore.kt
  TodoStore.kt
  InstallIdentity.kt
```

After:

```
com.pixel.callreminderprototype/
  MainActivity.kt
  ReminderStore.kt
  AutomationStore.kt
  TodoStore.kt
  InstallIdentity.kt
  data/
    local/
      DurableJsonStore.kt
```

The Kotlin package is now:

```kotlin
package com.pixel.callreminderprototype.data.local
```

## 2. Updated consumers

The following files now import `com.pixel.callreminderprototype.data.local.DurableJsonStore`:

- `MainActivity.kt`
- `ReminderStore.kt`
- `AutomationStore.kt`
- `TodoStore.kt`

A repository-wide scan of the 13 Kotlin source files found no other consumers of `DurableJsonStore`.

## 3. Existing persistence behavior preserved

The implementation itself was moved without changing its operations:

- Storage directory remains `context.filesDir/remindo-data/`.
- Named JSON documents continue to use the `.json` suffix.
- Reminder data file remains `reminders.json`.
- Automation data file remains `automations.json`.
- To-do data file remains `todos.json`.
- User account data file remains `user-account.json`.
- `exists(context, name)`, `read(context, name, fallback)` and `write(context, name, value)` signatures remain unchanged.
- The shared synchronization lock remains in place.
- Reads still use `AtomicFile.openRead()` and UTF-8.
- Writes still use `AtomicFile.startWrite()`, UTF-8 bytes, `fd.sync()`, `finishWrite()` and `failWrite()` on failure.
- Existing SharedPreferences migration paths in the feature stores remain unchanged.
- Install identity remains independent and continues to use its own AtomicFile under `noBackupFilesDir`.

## 4. Scope boundaries

This change does not:

- Alter JSON schemas or serialization.
- Change legacy SharedPreferences names or migration behavior.
- Change reminder, automation or to-do business rules.
- Change alarm scheduling or receiver identities.
- Change account or install-identity storage ownership.
- Add a database, Room, DataStore, dependency injection or Compose.
- Change the JavaScript bridge method names or contracts.

## 5. Source verification

- [x] New helper path exists.
- [x] New package declaration verified.
- [x] Old root-package helper path removed.
- [x] All four consumer imports verified.
- [x] Public helper methods `exists`, `read` and `write` verified.
- [x] One commit contains the move, consumer import changes and deletion of the old path.
- [ ] GitHub Actions APK build from the new branch head.
- [ ] Device launch and core-feature smoke test.
- [ ] Confirm existing reminder, automation and to-do data still loads after the move.
- [ ] Confirm user account loading/saving still works.
- [ ] Confirm alarm delivery remains unchanged.

**Status:** Source-level package move committed and verified. Build and device verification are pending. Do not treat the batch as runtime-verified until those checks pass.
