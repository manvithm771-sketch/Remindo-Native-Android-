# Phase 4.2 — TypeScript-to-Kotlin Feature Migration

## Objective

Replace remaining React/TypeScript feature interactions with native Kotlin/Jetpack Compose, preserving behavior and existing persistence/platform contracts. This is the actual Phase 4 priority; cosmetic work is secondary.

Phase 3 introduced native feature areas, but the production launcher still loads React through MainActivity/WebView. Phase 4.2 closes specific feature-parity gaps without removing the React compatibility runtime.

## Repository baseline

Branch: `phase-4.2-native-host-parity`

The inspected repository tree contained 41 `.ts/.tsx` files and 120 `.kt` files at the initial Phase 4.2 audit. These are file counts, not language line percentages. The reported 66% TypeScript / 34% Kotlin split remains the planning baseline; a reproducible source-line report is still required before claiming a new percentage.

## Migration rules

1. Inspect each TypeScript component, call site, state transition, persistence effect and platform interaction.
2. Verify whether a Kotlin/Compose equivalent already exists; do not create duplicate implementations.
3. Implement missing behavior in the owning native feature or shared design-system package.
4. Add deterministic JVM tests for pure rules and run Android builds.
5. Keep TypeScript source, WebView, bridge and generated assets until native behavior and the release host are accepted.
6. Do not change storage schemas, alarm identities, notifications, Telecom, permissions or TTS contracts without separate review.

## Migrated gap 1 — Reminder details

Legacy source: `src/features/reminders/screens/ReminderDetailView.tsx`

Native implementation:
- Added `features/reminders/presentation/ReminderDetailScreen.kt`.
- Added `RemindoDestination.ReminderDetail` and navigation from the reminder list.
- Detail screen shows title, description, date, time, repeat mode and enabled state.
- Edit opens the existing native editor.
- Delete uses the shared swipe action and delegates to the existing ReminderViewModel/repository, preserving alarm cancellation.
- Detail Edit uses the 150 ms legacy completion delay; Delete uses the two-second delay.

## Migrated gap 2 — Shared swipe actions

Legacy sources: `SwipeRightButton` and `SwipeDeleteButton`.

Native implementation:
- Added `core/designsystem/components/SwipeActionButton.kt`.
- Added `SwipeActionThreshold.kt` with the 85% release and edge-completion policies.
- Preserves early-release reset, waiting/done states and configurable delays.
- Added optional pre-completion validation for save actions.
- Reminder and automation editors now use validated swipe-to-save with a one-second delay.
- Automation delete uses swipe-to-delete with a two-second delay.
- Reminder detail delete uses the same native swipe control.

Tests: four JVM test methods cover edge completion, 85% release, below-threshold rejection and zero-width safety.

## Migrated gap 3 — Hydration quantity wheel

Legacy source: `src/shared/inputs/WaterQuantityField.tsx`

Native implementation:
- Added `HydrationQuantityOptions.kt` with 37 canonical values from 100 mL through 10 L.
- Added `HydrationQuantityField.kt`, a Compose modal wheel with 44 dp rows, centered selection, snapping, click selection, Cancel and Set Quantity.
- Blank/unknown values default to 250 mL.
- Set Quantity is the only action that commits the chosen amount.
- Replaced the native automation editor's dropdown.
- Existing AutomationViewModel/AutomationRepository remain the persistence and scheduling owners.

Tests: five JVM test methods cover count/range, unit boundary, default behavior and normalized lookup.

## Migrated gap 4 — Shared 12-hour time wheel

Legacy source: `src/shared/inputs/TimePickerField.tsx`

Native implementation:
- Added `core/designsystem/components/NativeTimeWheelField.kt` with snapping hour, minute and AM/PM columns.
- Added `NativeTimeWheel` conversion policy for 12-hour to 24-hour conversion.
- Replaced Android system TimePickerDialog usage in Auto/Tablets/Hydration and Reminder editors.
- Added `NativeTimeSelectionPolicy` to disable past choices for Reminder editing based on the selected date. Automation retains its legacy allow-past-time behavior.
- Reminder editor's save swipe snapshots the validated ReminderItem before the one-second delay.

Tests: four JVM methods cover midnight, noon, afternoon/late-night conversion and minute bounds. Four more cover date-aware past-time selection, future dates, past dates and allow-past-time behavior.

## Migrated gap 5 — To-do task-card swipe behavior

Legacy source: `src/features/todo/components/TodoTaskCard.tsx`

Native implementation:
- Restored the future-task swipe reveal instead of disabling all gestures for future tasks.
- Future tasks reveal the explanatory “days after you complete this task” message after a 55 dp swipe, without marking the task complete or missed.
- Current/overdue tasks retain right-swipe Complete and left-swipe Missed actions.
- Restored the responsive completion threshold: 28% of card width, bounded between 64 dp and 120 dp.
- Preserved the reveal backgrounds and left/right status labels without redesigning the To-do card itself.
- Added `TodoSwipePolicy.kt` to isolate threshold, future reveal and day-count rules.

Tests: five JVM methods cover responsive minimum/maximum thresholds, future reveal direction/threshold and rounded non-negative day counts.

## Migrated gap 6 — To-do motivation quote rotation

Legacy source: `src/features/todo/data/motivationQuotes.ts` and `TodoListView.tsx`.

Native implementation:
- The native `MotivationQuotes.kt` library already contained all 112 quote/author pairs and a no-repeat random-index selector, but `TodoListScreen.kt` was using a separate four-quote hard-coded list.
- Updated `TodoListScreen.kt` to use the complete 112-entry native library.
- Initial quote selection is random; tapping the quote selects another entry without immediately repeating the previous quote.

Tests: three JVM methods verify the 112-entry library, valid index selection and no immediate repeat.

## Migrated gap 5 — Native wheel and swipe sound

- Added `core/designsystem/components/WheelTickPlayer.kt` and `NavigationTabSoundPlayer.kt`.
- Generates the legacy directional wheel tick and marimba-like tab-selection sound using Android AudioTrack PCM.
- Hydration/time wheels play ticks as the centered item changes; swipe actions tick when completion is accepted; native bottom-navigation tabs play their corresponding sound.
- AudioTrack cleanup uses a playback marker plus a timed fallback; playback is rate-limited to avoid excessive track creation.

Runtime loudness, latency and cleanup still require device acceptance.

## New JVM test coverage authored

- 4 swipe threshold tests.
- 5 hydration quantity option tests.
- 4 shared time conversion tests.
- 4 date-aware time-selection tests.
- 5 To-do swipe-policy tests.
- 3 motivation quote selection tests.
- **25 new Phase 4.2 JVM test methods authored.** CI execution is not yet confirmed.

## Remaining Phase 4.2 work

- Audit every remaining TypeScript/TSX screen and shared component against its native counterpart.
- Compare actual behavior, not filenames: gestures, validation, state transitions, date/time edge cases, audio, persistence and platform calls.
- Migrate additional missing features into their owning Kotlin packages.
- Verify onboarding/profile, all reminder paths, To-do (future-task reveal and all 112 quote rotation), Auto/Tablets/Hydration and weather end-to-end.
- Produce a reproducible source-line language report and migration matrix.
- Run JVM tests, Android build and emulator instrumentation; complete owner device acceptance.

## Validation and exit criteria

- [ ] CI React build, JVM tests and debug APK build pass.
- [ ] Reminder Detail opens from a reminder card; Edit/Delete/back flows work.
- [ ] Reminder editor date/time wheel, past-time restrictions and swipe-to-save work.
- [ ] Hydration wheel supports all 37 values, snapping, cancel and commit.
- [ ] Automation time wheel, meal timing, save validation and swipe delays work.
- [ ] Tick audio is audible at an appropriate level and AudioTrack cleanup is stable during rapid scrolling.
- [ ] Existing persistence, alarm scheduling/cancellation and call behavior remain intact.
- [ ] User physical-device acceptance.
- [ ] Complete the remaining TypeScript-to-Kotlin parity audit and source-line measurement.

## Explicitly not authorized

- No production launcher cutover.
- No removal of MainActivity, WebView, React, TypeScript, JavaScript bridge, Vite build or generated `assets/www`.
- No PNG/JPG or Android resource deletion.
- No storage schema, alarm identity, notification routing, Telecom identity, permission or TTS contract changes.
- No signing, Play Store publishing or destination-main merge.
- Original RemindoX remains strictly off-limits.

Phase 4.2 remains in progress. Implemented work is awaiting CI and physical-device validation.
