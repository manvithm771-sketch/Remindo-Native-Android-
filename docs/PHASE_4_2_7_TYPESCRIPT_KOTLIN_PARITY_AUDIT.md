# Phase 4.2.7 — TypeScript-to-Kotlin Parity Audit

## Audit scope and snapshot

- Repository: `manvithm771-sketch/Remindo-Native-Android-`
- Branch: `phase-4.2-native-host-parity`
- Audited head: `07a5b005eb7432a04e893f0df0f233fd0b84af65`
- Audit method: recursive Git tree of the branch, filtering tracked `src/**/*.ts` and `src/**/*.tsx`, and production `app/src/main/**/*.kt`.
- Files found: **40 TypeScript/TSX files** and **117 production Kotlin files**. Kotlin test source is excluded from this production count.
- The tree also contains 6 Android instrumentation-test Kotlin files and 11 JVM-test Kotlin files.
- This is an inventory and structural counterpart audit. It does not claim that a matching Kotlin filename proves behavioral parity.

## Language-share measurement

The previous 66% TypeScript / 34% Kotlin figure is not reproducible from file counts: this snapshot contains 40 TypeScript/TSX files and 117 production Kotlin files.

The Git tree reports byte sizes, not source line counts. The tracked source byte totals are:
- TypeScript/TSX: 265,589 bytes.
- Production Kotlin: 430,168 bytes.

These byte totals are not a source-line metric and should not be presented as a definitive language percentage. The correct line-based measurement must count non-generated source lines with one agreed policy for blank lines, comments, tests and compatibility code. That exact LOC report remains open; do not claim a new 66/34 or 38/62 line ratio from this audit.

## File-by-file migration matrix

Status meanings:
- **Native counterpart exists**: a Kotlin implementation for the same broad responsibility is present; behavioral parity still needs comparison/testing.
- **Compatibility retained**: TypeScript remains part of the current WebView production host or bridge contract.
- **Gap to verify**: no clearly equivalent Kotlin component was established by this structural audit.
- **Contract/model**: type declarations must be reconciled with native domain models and bridge serialization, not mechanically translated.

### App shell, scheduling and storage

| TypeScript source | Kotlin counterpart / owner | Audit status |
|---|---|---|
| `src/app/App.tsx` | `MainActivity.kt`, `RemindoWebViewFactory.kt`, `RemindoJavascriptBridge.kt`; Compose shell in `RemindoAppShell.kt` | Compatibility retained. MainActivity is still the release launcher; Compose is not yet the release host. |
| `src/app/hooks/useCallScheduler.ts` | `ReminderAlarmScheduler.kt`, `AutomationAlarmScheduler.kt`, `WeatherAlarmScheduler.kt`, alarm receivers | Native scheduling components exist. Trigger parity, cancellation, rescheduling, reboot and lifecycle behavior need end-to-end audit. |
| `src/app/services/storage.ts` | `DurableJsonStore.kt`, feature stores and migration instrumentation tests | Native storage exists. Key-by-key schema, ordering, defaults, IDs and migration parity need verification. |
| `src/app/types.ts` | `ReminderItem.kt`, `TodoItem.kt`, `AutomationItem.kt`, `UserProfile.kt`, weather domain models and bridge DTOs | Contract/model reconciliation required. |
| `src/main.tsx` | `MainActivity.kt` and Vite-generated `assets/www` entry point | Compatibility retained; do not remove before approved native release cutover. |

### Automation, tablets and hydration

| TypeScript source | Kotlin counterpart / owner | Audit status |
|---|---|---|
| `src/features/automation/screens/AutomationEditorView.tsx` | `AutomationScreens.kt`, `AutomationViewModel.kt` | Native counterpart exists; edit/create, validation and save-state parity need scenario comparison. |
| `src/features/automation/screens/AutomationItemEditorView.tsx` | `AutomationScreens.kt`, `NativeTimeWheelField.kt`, `HydrationQuantityField.kt` | Native counterpart exists; meal timing, category-specific fields, wheel behavior and boundary validation need device tests. |
| `src/features/automation/screens/AutomationView.tsx` | `AutomationScreens.kt`, `AutomationStore.kt`, `AutomationAlarmScheduler.kt` | Native counterpart exists; list grouping, actions, recurring schedule and alarm lifecycle require verification. |
| `src/features/automation/types.ts` | `AutomationItem.kt` and store serialization | Contract/model reconciliation required. |

### Onboarding and account

| TypeScript source | Kotlin counterpart / owner | Audit status |
|---|---|---|
| `src/features/onboarding/screens/OnboardingAccountView.tsx` | `AccountSetupScreen.kt`, `ProfileViewModel.kt`, `ProfileRepositoryImpl.kt` | Native counterpart exists; field validation, city persistence and first-run routing require parity tests. |
| `src/features/onboarding/screens/PermissionsOnboardingView.tsx` | `OnboardingPermissionsScreen.kt`, `NativeOnboardingPermissionController.kt`, `PermissionCoordinator.kt` | Native counterpart exists; permission rationale, denied/permanently-denied and return-from-settings paths need device validation. |
| `src/features/onboarding/types.ts` | `OnboardingPermissionStatus.kt`, profile/domain models | Contract/model reconciliation required. |

### Reminders and speech

| TypeScript source | Kotlin counterpart / owner | Audit status |
|---|---|---|
| `src/features/reminders/screens/ReminderDetailView.tsx` | `ReminderDetailScreen.kt` | Native counterpart exists; detail fields, edit/delete/back flow need device acceptance. |
| `src/features/reminders/screens/ReminderEditorView.tsx` | `ReminderEditorScreen.kt`, `NativeTimeWheelField.kt`, `ReminderViewModel.kt` | Native counterpart exists; repeat options, date/time validation and save behavior need complete parity comparison. |
| `src/features/reminders/screens/ReminderHomeView.tsx` | `ReminderHomeScreen.kt` | Native counterpart exists; home content and action parity need comparison. |
| `src/features/reminders/screens/RemindersCalendarView.tsx` | `ReminderCalendarScreen.kt` | Native counterpart exists; month navigation, date selection, markers and empty states need comparison. |
| `src/features/reminders/screens/RemindersListView.tsx` | `ReminderHomeScreen.kt` and `ReminderViewModel.kt` | Native counterpart exists; filtering, sorting, grouping and list actions need comparison. |
| `src/features/reminders/services/speech.ts` | `ReminderSpeechController.kt`, `ReminderSpeechMessageFactory.kt`, `ReminderTtsPreloader.kt`, `WebSpeechCoordinator.kt` | Native speech/call path exists. Generic browser speech-preview/fallback behavior remains WebView-coupled until React callers retire. |
| `src/features/reminders/types.ts` | `ReminderItem.kt`, `ReminderCallContract.kt` | Contract/model reconciliation required. |

### To-do

| TypeScript source | Kotlin counterpart / owner | Audit status |
|---|---|---|
| `src/features/todo/components/TodoTaskCard.tsx` | `TodoTaskCard.kt`, `TodoSwipePolicy.kt` | Native counterpart exists; complete/missed/future-task gestures and status rendering need device acceptance. |
| `src/features/todo/data/motivationQuotes.ts` | `MotivationQuotes.kt`, `TodoListScreen.kt` | Native counterpart connected; 112 quote entries and no-repeat rotation have JVM tests, but device check remains. |
| `src/features/todo/screens/TodoCalendarView.tsx` | `TodoCalendarScreen.kt` | Native counterpart exists; calendar navigation, date selection and task aggregation need comparison. |
| `src/features/todo/screens/TodoEditorView.tsx` | `TodoEditorScreen.kt` | Native counterpart exists; validation, date semantics and edit/create behavior need comparison. |
| `src/features/todo/screens/TodoListView.tsx` | `TodoListScreen.kt` | Native counterpart exists; sorting, empty states, status logic and task actions need comparison. |
| `src/features/todo/screens/TodoProgressView.tsx` | `TodoProgressScreen.kt` | Native counterpart exists; calculation windows, progress values and empty-state parity need comparison. |
| `src/features/todo/types.ts` | `TodoItem.kt` | Contract/model reconciliation required. |

### Weather

| TypeScript source | Kotlin counterpart / owner | Audit status |
|---|---|---|
| `src/features/weather/screens/AddWeatherView.tsx` | `WeatherScreen.kt`, `WeatherViewModel.kt` | Native counterpart exists; city entry, validation, location selection and scheduling need comparison. |
| `src/features/weather/screens/WeatherReportView.tsx` | `WeatherScreen.kt`, `DetailedWeatherMapper.kt` | Native counterpart exists; current/hourly forecast, sunrise/sunset and report display need comparison. |
| `src/features/weather/services/weather.ts` | `OpenMeteoWeatherDataSource.kt`, `OpenMeteoHttpClient.kt`, `WeatherReportPolicy.kt`, `WeatherCallCoordinator.kt` | Native data/report path exists; network failure, timezone, weather advice thresholds and scheduled call parity need verification. |
| `src/features/weather/types.ts` | weather domain models | Contract/model reconciliation required. |

### Shared components, navigation and sound

| TypeScript source | Kotlin counterpart / owner | Audit status |
|---|---|---|
| `src/shared/components/BrushStrokeRow.tsx` | No clearly identified direct reusable Compose equivalent; used by `ReminderHomeView.tsx` and `WeatherReportView.tsx` | Confirmed visual-parity gap. The component renders the numbered brush-stroke image rows, title/subtitle and optional top-right label. Native Reminder Home and Weather screens need a matching shared Compose row (or documented deliberate redesign) before the legacy visual behavior can be retired. |
| `src/shared/components/IncomingCallOverlay.tsx` | `ReminderConnectionService.kt`, `ReminderSpeechController.kt`, `ReminderNotification.kt` | Native Telecom incoming-call path exists, but browser overlay lifecycle and generic speech fallback are not a one-to-one Compose screen. Retain compatibility until call UX is explicitly accepted. |
| `src/shared/components/SwipeDeleteButton.tsx` | `SwipeActionButton.kt`, `SwipeActionThreshold.kt` | Native shared swipe action exists; gesture, delay and callback parity need device tests. |
| `src/shared/components/SwipeRightButton.tsx` | `SwipeActionButton.kt`, `SwipeActionThreshold.kt` | Native shared swipe action exists; validation and completion threshold need device tests. |
| `src/shared/inputs/TimePickerField.tsx` | `NativeTimeWheelField.kt` | Native counterpart exists; snapping, AM/PM, midnight/noon, date-aware limits and sound need device tests. |
| `src/shared/inputs/WaterQuantityField.tsx` | `HydrationQuantityField.kt`, `HydrationQuantityOptions.kt` | Native counterpart exists; 37 options, default, cancel/commit and wheel behavior need device tests. |
| `src/shared/navigation/BottomNav.tsx` | `RemindoAppShell.kt`, `RemindoDestination.kt` | Native navigation exists; route parity, selected states, back-stack behavior and sound need device tests. |
| `src/shared/navigation/types.ts` | `RemindoDestination.kt` | Contract/model counterpart exists; confirm every legacy route is mapped or intentionally retired. |
| `src/shared/services/soundEffects.ts` | `WheelTickPlayer.kt`, `NavigationTabSoundPlayer.kt` | Native sound implementations exist; timbre, rate limiting, volume and AudioTrack lifecycle require device acceptance. |
| `src/types/reminder.ts` | `ReminderItem.kt`, `ReminderCallContract.kt` | Contract/model reconciliation required. |

## Findings and remaining gaps

1. **The production app is not Kotlin-only.** The release launcher remains `MainActivity`, which loads the React app through WebView and attaches the JavaScript bridge. Native Compose is available through the native/debug host, but production cutover has not been approved.
2. **Most user-facing feature areas now have Kotlin counterparts.** This is not equivalent to complete parity. The largest remaining work is behavioral comparison, not blindly creating another screen for every TypeScript file.
3. **Confirmed shared visual component gap:** `BrushStrokeRow.tsx` is actively used by the legacy Reminder Home and Weather Report screens. No direct reusable Compose counterpart was identified. Its numbered brush-stroke image row, title/subtitle and optional label need a native equivalent or an explicitly accepted redesign.
4. **Incoming-call UI is an architectural difference:** Android Telecom owns the native incoming-call presentation. The React overlay also contains browser speech fallback behavior. Do not build a duplicate call UI; test the actual Telecom call experience and retain bridge fallback until owner acceptance.
5. **Cross-layer behavior still requires explicit audits:** scheduling, durable storage, permission denial/settings return, profile migration, weather timezone/failure handling, reminder repeat rules and notification/deep-link routing.
6. **Type declarations remain in TypeScript** because the React/WebView compatibility app still compiles. They must not be deleted while TS callers depend on them.

## Recommended execution order after this audit

1. Fix/verify any source-level or build failures introduced during 4.2.1–4.2.6 before further migration.
2. Complete the missing `BrushStrokeRow` usage analysis and decide whether it is a real native parity gap.
3. Run detailed feature scenario comparisons, beginning with Reminder recurrence/scheduling and Automation recurrence/meal timing.
4. Validate all existing native counterparts on device: To-do, reminders, automation/tablets/hydration, weather and onboarding/profile.
5. Audit bridge methods against remaining React call sites and mark each as native-replaced, compatibility-required or unused-but-not-yet-retirable.
6. Produce a reproducible source-line report from a checked-out source snapshot, with explicit inclusion/exclusion rules. Do not infer LOC percentages from file counts or bytes.
7. Only after parity and owner acceptance, plan the separate native-primary release candidate. React/WebView retirement and asset deletion remain later gated phases.

## Explicit safety boundaries

- This audit did not change runtime source code.
- No TypeScript files, WebView, JavaScript bridge or generated `assets/www` files were deleted.
- No launcher, manifest, notification, alarm, Telecom, permission, TTS or persistence contract was changed.
- No image/resource cleanup, signing, publishing or merge was performed.
- Original `RemindoX` remains strictly off-limits.
- Destination `main` remains untouched; this audit belongs on the Phase 4.2 working branch and its draft PR.
