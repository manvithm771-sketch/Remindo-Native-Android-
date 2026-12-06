# Phase 4.2 — TypeScript-to-Kotlin Feature Migration

## Objective

Move application functionality that still exists only in the React/TypeScript implementation into native Kotlin/Jetpack Compose. This is the actual Phase 4 priority. Cosmetic work is secondary.

Phase 3 created native equivalents for the major feature areas, but the release launcher still loads the React application. Phase 4 closes remaining feature-parity gaps and then retires the TypeScript runtime in controlled steps.

## Migration rules

1. Inspect each TypeScript component, its call sites, state transitions, persistence effects and platform interactions.
2. Identify whether a Kotlin/Compose equivalent already exists.
3. If an equivalent exists, verify behavior and record parity; do not create a duplicate.
4. If functionality is missing, implement it in the existing native feature package and connect it to the native navigation/ViewModel/repository layers.
5. Add tests for deterministic business rules and run Android builds.
6. Keep the TypeScript source and WebView bundle until the native implementation is validated and the native release host is separately approved.
7. Do not remove generated assets, bridge methods or compatibility components as part of an individual feature migration.

## Repository baseline

Branch: `phase-4.2-native-host-parity`

At the inspected branch head, the repository tree contained 41 `.ts/.tsx` files and 120 `.kt` files. These are file counts, not language line percentages. The user's reported 66% TypeScript / 34% Kotlin split remains the planning baseline; a reproducible line-count report is still required before reporting a new percentage.

The native feature areas already present include reminders, To-do, automation, weather, profile/onboarding, persistence, alarms, Telecom and TTS. The remaining React screens must be checked individually because the existence of a similarly named Kotlin file does not prove behavioral parity.

## First migrated gap — Reminder details

### Legacy TypeScript behavior

`src/features/reminders/screens/ReminderDetailView.tsx` provides:
- Reminder title and ordinal/index context.
- Spoken/reminder description, including an empty-description fallback.
- Date and time formatting.
- Edit action.
- Delete action that ultimately cancels the associated scheduled reminder through the existing native persistence/scheduling owner.

### Native implementation

- Added `features/reminders/presentation/ReminderDetailScreen.kt`.
- Added reusable `core/designsystem/components/SwipeActionButton.kt`, porting the legacy right-swipe threshold, early-release reset, waiting state and delayed completion behavior.
- Extracted the gesture completion thresholds into `SwipeActionThreshold.kt` and added four JVM tests for edge completion, 85% release, below-threshold reset and zero-width safety.
- Added `RemindoDestination.ReminderDetail`.
- Changed the native reminder-list selection route to open the detail screen instead of jumping directly to the editor.
- Added the detail destination to `RemindoNavHost`, sharing the existing reminder ViewModel/repository and persistence authority.
- Detail Edit opens the existing native editor for the selected reminder.
- Detail Edit uses the native swipe action with the legacy 150 ms completion delay.
- Detail Delete uses the native swipe action with the legacy 2-second completion delay, delegates deletion to the existing ReminderViewModel/repository, and returns to the reminder list.
- The screen shows title, description, date, time, repeat mode and enabled state.

### Files changed for this migration

- `app/src/main/java/com/pixel/callreminderprototype/features/reminders/presentation/ReminderDetailScreen.kt` (new)
- `app/src/main/java/com/pixel/callreminderprototype/core/designsystem/components/SwipeActionButton.kt` (new)
- `app/src/main/java/com/pixel/callreminderprototype/core/designsystem/components/SwipeActionThreshold.kt` (new)
- `app/src/test/java/com/pixel/callreminderprototype/core/designsystem/components/SwipeActionThresholdTest.kt` (new)
- `app/src/main/java/com/pixel/callreminderprototype/core/navigation/RemindoDestination.kt`
- `app/src/main/java/com/pixel/callreminderprototype/core/navigation/RemindoNavHost.kt`

No TypeScript file has been deleted or changed. The React release host remains intact.

## Remaining Phase 4.2 work

- Audit every remaining TypeScript/TSX screen and shared component against its native counterpart.
- Check interaction parity, not merely file-name parity. In particular, compare swipe actions, wheel time selection, hydration quantity selection, and reminder detail flows.
- Migrate any missing native behavior into the owning Kotlin feature package.
- Verify onboarding/profile, all reminder paths, To-do, Auto/Tablets/Hydration and weather flows end-to-end.
- Establish automated source/behavioral coverage for every migrated feature.
- Run JVM tests, Android build and emulator instrumentation where suitable.
- Produce a source-wide migration matrix and a reproducible Kotlin/TypeScript line-count report.

## Explicitly not authorized by this phase

- No production launcher cutover.
- No removal of MainActivity, WebView, React, TypeScript, JavaScript bridge, Vite build, or generated `assets/www`.
- No deletion of PNG/JPG or Android resources.
- No storage schema, alarm identity, notification routing, Telecom identity, permission code or TTS contract changes.
- No signing, Play Store publishing, destination-main merge or changes to the original RemindoX repository.

## Validation and exit criteria

- [ ] Run CI for this branch: React build, JVM tests, debug APK build.
- [x] Add four JVM tests for the reusable swipe threshold policy (execution still awaits CI).
- [ ] Confirm native Reminder Detail opens from a reminder card.
- [ ] Confirm Edit opens the correct reminder in the native editor.
- [ ] Confirm Delete requires the full swipe gesture, waits two seconds, removes the reminder and cancels its scheduled alarm through the existing repository/store.
- [ ] Confirm back navigation returns to the reminder list.
- [ ] User physical-device acceptance.
- [ ] Continue the TypeScript-to-Kotlin audit and close additional parity gaps before claiming Phase 4.2 complete.

Phase 4.2 is in progress. The native Reminder Detail migration is implemented but not yet CI- or device-accepted.
