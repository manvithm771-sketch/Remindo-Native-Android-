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
- `app/src/main/java/com/pixel/callreminderprototype/features/automation/presentation/HydrationQuantityOptions.kt` (new)
- `app/src/main/java/com/pixel/callreminderprototype/features/automation/presentation/HydrationQuantityField.kt` (new)
- `app/src/main/java/com/pixel/callreminderprototype/features/automation/presentation/AutomationTimePickerField.kt` (new)
- `app/src/main/java/com/pixel/callreminderprototype/core/designsystem/components/SwipeActionButton.kt` (new)
- `app/src/main/java/com/pixel/callreminderprototype/core/designsystem/components/SwipeActionThreshold.kt` (new)
- `app/src/test/java/com/pixel/callreminderprototype/core/designsystem/components/SwipeActionThresholdTest.kt` (new)
- `app/src/test/java/com/pixel/callreminderprototype/features/automation/presentation/HydrationQuantityOptionsTest.kt` (new)
- `app/src/test/java/com/pixel/callreminderprototype/features/automation/presentation/AutomationTimeWheelTest.kt` (new)
- `app/src/main/java/com/pixel/callreminderprototype/core/navigation/RemindoDestination.kt`
- `app/src/main/java/com/pixel/callreminderprototype/core/navigation/RemindoNavHost.kt`

No TypeScript file has been deleted or changed. The React release host remains intact.

## Second migrated gap — Hydration quantity wheel

### Legacy TypeScript behavior

`src/shared/inputs/WaterQuantityField.tsx` presents a modal wheel with 37 choices from 100 mL to 10 L, 44 dp-equivalent rows, a centered selection indicator, scroll snapping, click-to-select, Cancel and Set Quantity. It defaults blank/unknown values to 250 mL and commits only when Set Quantity is pressed.

### Native implementation

- Added `HydrationQuantityOptions.kt` as the single source of the 37 canonical values and normalized lookup/default behavior.
- Added `HydrationQuantityField.kt` with a native Compose modal wheel, centered snap position, 44 dp rows, click selection and explicit Cancel/Set Quantity actions.
- Replaced the native automation editor's dropdown menu with the wheel component.
- Added five JVM test methods for range/count, unit boundary, default behavior and normalized lookup.
- Existing AutomationViewModel and AutomationRepository remain the persistence/scheduling owners.

## Third migrated gap — Automation time wheel and swipe actions

### Legacy TypeScript behavior

- `src/shared/inputs/TimePickerField.tsx` uses a three-column 12-hour wheel (hour, minute, AM/PM) and converts to 24-hour values.
- `AutomationItemEditorView.tsx` uses a swipe-to-save control with validation before the one-second completion delay, and a swipe-to-delete control with a two-second delay.

### Native implementation

- Added shared `core/designsystem/components/NativeTimeWheelField.kt` with three snapping Compose wheel columns and explicit Cancel/Set Time actions.
- Added `AutomationTimeWheel` conversion policy and four JVM tests covering midnight, noon, afternoon/late-night conversion and minute bounds.
- Replaced the Android system TimePickerDialog in the native Auto/Tablets/Hydration editor and Reminder editor with the shared Compose time wheel.
- Replaced the Reminder editor's standard save button with validated swipe-to-save, preserving its one-second completion delay and snapshotting the exact validated ReminderItem before the delay.
- Replaced the native automation editor's ordinary Save button with the shared swipe-to-save control. Validation runs before the one-second delay and the original reminder model/repository is used for saving.
- Replaced the native automation editor's confirmation-dialog delete action with the shared swipe-to-delete control and the legacy two-second completion delay.
- Replaced the native automation editor's confirmation-dialog delete action with the shared swipe-to-delete control and the legacy two-second completion delay.
- Extended `SwipeActionButton` with an optional pre-completion validation callback; existing reminder-detail callers retain their default behavior.

## Remaining Phase 4.2 work

- Port the React-generated wheel tick sound to native Android audio; the new native wheels currently provide visual scrolling/snapping but do not yet reproduce the synthesized Web Audio tick.
- Add the legacy reminder time-wheel disabled-item policy for past times on the selected date. The native Reminder editor currently blocks invalid past scheduling at save time, but its wheel still permits selecting those values.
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
- [ ] Confirm hydration wheel supports all 37 values, snapping, selection, cancel and commit.
- [ ] Confirm automation and Reminder time wheels support hour/minute/AM-PM selection and correct 24-hour conversion.
- [x] Implement date-aware disabled time choices and add JVM policy tests; runtime/device confirmation remains pending.
- [ ] Confirm Reminder and automation save swipes validate before their one-second delay; automation delete uses its two-second delay.
- [ ] Confirm native wheel tick audio parity or record an approved intentional omission.
- [ ] Confirm Auto/Tablets/Hydration save validates before the one-second swipe completion and delete waits two seconds.
- [ ] Confirm Edit opens the correct reminder in the native editor.
- [ ] Confirm Delete requires the full swipe gesture, waits two seconds, removes the reminder and cancels its scheduled alarm through the existing repository/store.
- [ ] Confirm back navigation returns to the reminder list.
- [ ] User physical-device acceptance.
- [ ] Continue the TypeScript-to-Kotlin audit and close additional parity gaps before claiming Phase 4.2 complete.

Phase 4.2 is in progress. The native Reminder Detail migration is implemented but not yet CI- or device-accepted.
