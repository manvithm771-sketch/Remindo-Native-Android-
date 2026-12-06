# Phase 4.2.13 — Full TypeScript-to-Kotlin Feature Parity Audit

## Objective

Establish a current, file-by-file and responsibility-by-responsibility migration baseline before further implementation. The target remains 100% Kotlin application logic and Jetpack Compose UI, with no React/TypeScript/JavaScript runtime dependency. This audit is not permission to remove compatibility code prematurely.

## Snapshot and counting rules

- Repository: `manvithm771-sketch/Remindo-Native-Android-`
- Branch: `phase-4.2-native-host-parity`
- Audited commit: `70b250ac21c3ce09906eb05934ed9fa02b2e995e`
- Tracked application TypeScript/TSX source under `src/`: **40 files**, **265,589 bytes**.
- Production Kotlin under `app/src/main/`: **118 files**, **442,043 bytes**.
- Tracked JavaScript files: three generated WebView bundles under `app/src/main/assets/www/assets/` and `eslint.config.js`.
- Production Java source files: **0**.
- Kotlin test files are not included in the production Kotlin count.
- These are file and byte counts, not language-share percentages. A reproducible source-line count is a separate required measurement; do not derive a percentage from file or byte counts.
- The three generated JS bundles are runtime build outputs, not source modules. They remain required while the WebView host is active.

## Runtime architecture confirmed

1. `MainActivity` is still the manifest's exported MAIN/LAUNCHER activity.
2. The production activity loads the React frontend through WebView and the `RemindoJavascriptBridge`.
3. `NativeComposeHostActivity` and the Compose navigation graph exist, but the Compose host is not yet the production launcher.
4. The TypeScript app still owns the React application state, route rendering, browser fallback scheduler, localStorage fallback and some browser speech/audio fallback behavior.
5. Android-native alarm, Telecom, TTS, persistence and Compose feature implementations exist. Their existence alone does not prove scenario parity.

## File-by-file migration matrix

Status meanings:
- **Native counterpart — verify**: Kotlin implementation exists; compare behavior and edge cases before retiring TypeScript.
- **Compatibility owner**: currently required by the React/WebView production path.
- **Contract reconciliation**: TS data contract must be matched against Kotlin model, serializer and migration behavior.
- **Behavioral gap / high risk**: architecture or behavior is not yet demonstrated equivalent.

### App shell, state, scheduling and persistence

| TypeScript file | Kotlin owner(s) | Status / required verification |
|---|---|---|
| `src/app/App.tsx` | `MainActivity.kt`, `RemindoJavascriptBridge.kt`, `RemindoAppShell.kt`, `RemindoNavHost.kt`, feature ViewModels | **Compatibility owner + behavioral gap.** React root state, route selection, toast lifecycle, account/permission gates, active-call fallback and refresh-on-resume must all be accounted for in Compose/native owners. |
| `src/app/hooks/useCallScheduler.ts` | `ReminderAlarmScheduler.kt`, `AutomationAlarmScheduler.kt`, `WeatherAlarmScheduler.kt`, receivers | **Native counterpart — verify.** Compare exact-minute firing, late delivery window, repeat advancement, weekday filtering, deduplication, timezone/DST, reboot, package replacement, disabled/deleted schedules and weather failure behavior. |
| `src/app/services/storage.ts` | `DurableJsonStore.kt`, `ReminderStore.kt`, `TodoStore.kt`, `AutomationStore.kt`, profile/weather stores and repositories | **Compatibility owner + contract reconciliation.** Preserve keys, JSON field names, defaults, nullability, IDs, ordering, one-time migrations and old-install data. Remove localStorage only after migration and import/export acceptance. |
| `src/app/types.ts` | feature domain models and call/navigation contracts | **Contract reconciliation.** Every union state and payload must have a typed Kotlin equivalent or an explicitly retired state. |
| `src/main.tsx` | Compose application host and Android launcher | **Compatibility owner.** Vite entry point must no longer be packaged or loaded after approved Compose cutover. |

### Automation, tablets, hydration and weather

| TypeScript file | Kotlin owner(s) | Status / required verification |
|---|---|---|
| `src/features/automation/screens/AutomationEditorView.tsx` | `AutomationScreens.kt`, `AutomationViewModel.kt` | **Native counterpart — verify.** Create/edit, category selection, validation, enabled state, save/delete and navigation. |
| `src/features/automation/screens/AutomationItemEditorView.tsx` | `AutomationScreens.kt`, `NativeTimeWheelField.kt`, `HydrationQuantityField.kt` | **Native counterpart — verify.** Tablet meal windows, hydration mandatory quantity, time boundaries, swipe-to-save/delete and editing identity. |
| `src/features/automation/screens/AutomationView.tsx` | `AutomationScreens.kt`, `AutomationStore.kt`, `AutomationAlarmScheduler.kt` | **Native counterpart — verify.** Grouping, labels, pause/resume, edit/delete, recurrence and alarm cancellation/rescheduling. |
| `src/features/automation/types.ts` | `AutomationItem.kt` and repository serialization | **Contract reconciliation.** Confirm all optional fields and legacy records. |
| `src/features/weather/screens/AddWeatherView.tsx` | `AutomationScreens.kt`, Weather route in `RemindoNavHost.kt` | **Native counterpart — verify.** City input, edit/create, validation, persistence and route ownership. |
| `src/features/weather/screens/WeatherReportView.tsx` | `WeatherScreen.kt` | **Native counterpart — verify.** Forecast content, loading/error/empty states, refresh, scheduled report list and city changes. |
| `src/features/weather/services/weather.ts` | `WeatherRepositoryImpl.kt`, `OpenMeteoWeatherDataSource.kt`, `WeatherReportPolicy.kt`, speech message factories | **Native counterpart — verify.** API parsing, units, rain threshold, temperature bands, timezone, unavailable network and spoken output parity. |
| `src/features/weather/types.ts` | weather domain models and settings store | **Contract reconciliation.** Confirm units, nullable forecast values, city and enabled preferences. |

### Onboarding and account

| TypeScript file | Kotlin owner(s) | Status / required verification |
|---|---|---|
| `src/features/onboarding/screens/OnboardingAccountView.tsx` | `AccountSetupScreen.kt`, `ProfileViewModel.kt`, `ProfileRepositoryImpl.kt` | **Native counterpart — verify.** First-run gate, field validation, exact phone validation, local save, city location and registration behavior. |
| `src/features/onboarding/screens/PermissionsOnboardingView.tsx` | `OnboardingPermissionsScreen.kt`, `NativeOnboardingPermissionController.kt`, `PermissionCoordinator.kt` | **Native counterpart — verify.** Permission rationale, denial, permanent denial, settings return and permission-state refresh. |
| `src/features/onboarding/types.ts` | `OnboardingPermissionStatus.kt`, profile models | **Contract reconciliation.** Ensure every status/action is represented and no permission state is lost. |

### Reminders, incoming call and speech

| TypeScript file | Kotlin owner(s) | Status / required verification |
|---|---|---|
| `src/features/reminders/screens/ReminderDetailView.tsx` | `ReminderDetailScreen.kt` | **Native counterpart — verify.** Displayed fields, edit/delete, missing item and back behavior. |
| `src/features/reminders/screens/ReminderEditorView.tsx` | `ReminderEditorScreen.kt`, `NativeTimeWheelField.kt`, `ReminderViewModel.kt` | **Native counterpart — verify.** Date/time validation, repeat modes, description, edit identity and persistence. |
| `src/features/reminders/screens/ReminderHomeView.tsx` | `ReminderHomeScreen.kt` | **Native counterpart — verify.** Home state, sorting, swipe actions and empty states. |
| `src/features/reminders/screens/RemindersCalendarView.tsx` | `ReminderCalendarScreen.kt` | **Native counterpart — verify.** Month navigation, selected day, markers and item filtering. |
| `src/features/reminders/screens/RemindersListView.tsx` | `ReminderHomeScreen.kt`, `ReminderViewModel.kt` | **Native counterpart — verify.** List grouping, filtering, completion/hidden state and actions. |
| `src/features/reminders/services/speech.ts` | `ReminderSpeechController.kt`, `ReminderSpeechMessageFactory.kt`, `ReminderTtsPreloader.kt`, `WebSpeechCoordinator.kt` | **Compatibility owner + behavioral gap.** Native TTS must replace browser voice enumeration, utterance callbacks, fallback speech, ringtone and stop behavior without changing the intended male Remindo voice. |
| `src/features/reminders/types.ts` | `ReminderItem.kt`, `ReminderCallContract.kt` | **Contract reconciliation.** Reminder recurrence and call payloads must serialize identically. |
| `src/shared/components/IncomingCallOverlay.tsx` | `ReminderConnectionService.kt`, Android Telecom and notification routing | **Architectural replacement — verify.** Do not create a duplicate Compose incoming-call screen if Telecom owns that UI. Audit any overlay-only browser fallback and callback behavior. |

### To-do and shared UI

| TypeScript file | Kotlin owner(s) | Status / required verification |
|---|---|---|
| `src/features/todo/components/TodoTaskCard.tsx` | `TodoTaskCard.kt`, `TodoSwipePolicy.kt` | **Native counterpart — verify.** Complete/missed/future gestures, status rendering and accessibility. |
| `src/features/todo/data/motivationQuotes.ts` | `MotivationQuotes.kt` | **Native counterpart — verify.** Confirm quote count, content and selection policy. |
| `src/features/todo/screens/TodoCalendarView.tsx` | `TodoCalendarScreen.kt` | **Native counterpart — verify.** Month navigation, date selection, markers and task filtering. |
| `src/features/todo/screens/TodoEditorView.tsx` | `TodoEditorScreen.kt`, `TodoViewModel.kt` | **Native counterpart — verify.** Create/edit, date/time, validation and persistence. |
| `src/features/todo/screens/TodoListView.tsx` | `TodoListScreen.kt` | **Native counterpart — verify.** Task ordering, sections, swipe behavior and empty states. |
| `src/features/todo/screens/TodoProgressView.tsx` | `TodoProgressScreen.kt` | **Native counterpart — verify.** Progress calculation and date boundaries. |
| `src/features/todo/types.ts` | `TodoItem.kt` | **Contract reconciliation.** Preserve completion, due date, status and optional metadata. |
| `src/shared/components/BrushStrokeRow.tsx` | `NativeBrushStrokeRow.kt` | **Native counterpart added — verify.** Compare numbered row visuals, labels, spacing, interactions and all call sites. |
| `src/shared/components/SwipeDeleteButton.tsx` | `SwipeActionButton.kt`, `SwipeActionThreshold.kt` | **Native counterpart — verify.** Confirm swipe direction, threshold, cancel/commit and accessibility. |
| `src/shared/components/SwipeRightButton.tsx` | `SwipeActionButton.kt`, feature-specific swipe policies | **Native counterpart — verify.** Confirm completion/secondary action semantics and gestures. |
| `src/shared/inputs/TimePickerField.tsx` | `NativeTimeWheelField.kt` | **Native counterpart — verify.** Compare 12/24-hour formatting, minute increments, bounds, initial selection and touch behavior. |
| `src/shared/inputs/WaterQuantityField.tsx` | `HydrationQuantityField.kt`, `HydrationQuantityOptions.kt` | **Native counterpart — verify.** Compare allowed units/options, custom amount, validation and stored representation. |
| `src/shared/navigation/BottomNav.tsx` | `RemindoAppShell.kt`, `RemindoDestination.kt` | **Native counterpart — verify.** Every destination, selected state, back stack, tab sound and root navigation. |
| `src/shared/navigation/types.ts` | `RemindoDestination.kt` | **Contract reconciliation.** All routes and route arguments must map. |
| `src/shared/services/soundEffects.ts` | `WheelTickPlayer.kt`, `NavigationTabSoundPlayer.kt` | **Native counterpart — verify.** Sound cues, rate limiting, audio focus, lifecycle and resource release. |
| `src/types/reminder.ts` | `ReminderItem.kt`, `ReminderCallContract.kt` | **Contract reconciliation.** Eliminate duplicate/inconsistent reminder type definitions only after all consumers migrate. |

## Priority order for implementation after 4.2.13

1. **P0 — Release-host and app orchestration:** migrate all responsibilities still owned by `App.tsx`; verify Compose launcher readiness without switching the production launcher prematurely.
2. **P0 — Storage and contracts:** compare every persisted field/key and legacy migration path. Data loss is a release blocker.
3. **P0 — Scheduling and calls:** scenario-test reminder recurrence, automation recurrence, weather calls, Telecom, TTS, reboot and permission boundaries.
4. **P1 — Feature UI parity:** complete side-by-side scenario comparisons for reminders, automation/tablets/hydration, weather, to-do and onboarding.
5. **P1 — Browser-only fallbacks:** identify and replace all browser speech, notifications, timers, audio, localStorage, DOM and window/document dependencies that are still reachable from app runtime.
6. **P2 — Build/runtime retirement:** remove React/Vite/TS only after no production Kotlin source, manifest component, build task or release asset depends on the WebView compatibility layer.

## Acceptance criteria for 100% Kotlin

- No tracked application `.ts` or `.tsx` source remains in the Android product.
- No React, Vite or browser JavaScript runtime is built, packaged, loaded or required by the Android app.
- No generated WebView JS bundle is packaged.
- No JavaScript bridge or WebView host remains in the production application.
- All UI and navigation are native Kotlin/Jetpack Compose.
- All app business logic, storage, scheduling, permissions, speech and platform integration are owned by Kotlin.
- Existing user data and reminder/automation behavior pass migration and regression tests.
- Debug and release builds succeed; instrumentation and physical-device acceptance are completed.
- The measured application source-line report shows 100% Kotlin under a documented counting policy. Gradle build scripts and non-application project tooling are reported separately, not misrepresented as app runtime code.

## Explicit boundaries

- This is an audit-only step; no runtime source code is changed.
- No TypeScript, JavaScript, React, WebView, bridge, asset or generated bundle is deleted in this step.
- No manifest launcher, alarms, Telecom, notifications, TTS, permission, persistence or app-ID contract is changed.
- No merge or destination-main change is performed.
- Original `RemindoX` is not accessed or modified.
