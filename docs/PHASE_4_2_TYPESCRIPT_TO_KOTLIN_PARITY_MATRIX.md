# Phase 4.2 — TypeScript-to-Kotlin Parity Matrix

## Audit baseline

Inspected branch: `phase-4.2-native-host-parity`

The repository currently contains 41 `.ts/.tsx` files. This matrix maps all 41 files to the native implementation or explains why a TypeScript compatibility/build file remains. A Kotlin counterpart existing does not by itself mean the behavior is fully accepted: CI and physical-device regression remain separate gates.

## File-by-file mapping

| TypeScript file | Native counterpart / disposition | Status |
|---|---|---|
| `src/app/App.tsx` | `core/navigation/RemindoAppShell.kt`, `RemindoNavHost.kt`, onboarding gate and feature ViewModels | Native shell exists; release launcher still WebView |
| `src/app/hooks/useCallScheduler.ts` | AlarmManager schedulers, receivers, `ReminderAlarmScheduler`, `AutomationAlarmScheduler`, `WeatherAlarmScheduler` | Native scheduling owns Android; browser timer fallback retained |
| `src/app/services/storage.ts` | Kotlin feature stores/repositories and `RemindoJavascriptBridge.kt` | Native storage owns Android; bridge adapter retained for React |
| `src/app/types.ts` | `RemindoDestination.kt`, feature state and navigation models | Native routing/state exists |
| `src/features/automation/screens/AutomationEditorView.tsx` | `features/automation/presentation/AutomationScreens.kt` | Native list/editor exists; regression pending |
| `src/features/automation/screens/AutomationItemEditorView.tsx` | `AutomationScreens.kt`, `NativeTimeWheelField.kt`, `HydrationQuantityField.kt`, `SwipeActionButton.kt` | Native interaction parity implemented; device validation pending |
| `src/features/automation/screens/AutomationView.tsx` | `AutomationScreens.kt` and AutomationViewModel | Native counterpart exists; regression pending |
| `src/features/automation/types.ts` | `features/automation/domain/model/AutomationItem.kt` | Native domain model exists |
| `src/features/onboarding/screens/OnboardingAccountView.tsx` | `features/onboarding/presentation/OnboardingGateScreen.kt` and profile/account setup native screens | Native onboarding exists; owner regression pending |
| `src/features/onboarding/screens/PermissionsOnboardingView.tsx` | `OnboardingPermissionsScreen.kt`, PermissionCoordinator and PermissionCoordinator host | Native permission flow exists; owner regression pending |
| `src/features/onboarding/types.ts` | Native profile/account domain model | Native model exists |
| `src/features/reminders/screens/ReminderDetailView.tsx` | `ReminderDetailScreen.kt` | Migrated; device validation pending |
| `src/features/reminders/screens/ReminderEditorView.tsx` | `ReminderEditorScreen.kt`, `NativeTimeWheelField.kt`, `SwipeActionButton.kt` | Native editor interaction migrated; device validation pending |
| `src/features/reminders/screens/ReminderHomeView.tsx` | `ReminderHomeScreen.kt` | Native counterpart exists; regression pending |
| `src/features/reminders/screens/RemindersCalendarView.tsx` | `ReminderCalendarScreen.kt` | Native counterpart exists; regression pending |
| `src/features/reminders/screens/RemindersListView.tsx` | `ReminderHomeScreen.kt` and ReminderViewModel | Native list exists; regression pending |
| `src/features/reminders/services/speech.ts` | ReminderSpeechMessageFactory, ReminderSpeechController, WebSpeechCoordinator and Android Telecom/ringtone behavior | Native call/TTS path exists; Web Speech retained for React fallback |
| `src/features/reminders/types.ts` | `ReminderItem.kt`, `ReminderCallContract.kt` and call payload models | Native contracts exist |
| `src/features/todo/components/TodoTaskCard.tsx` | `TodoTaskCard.kt`, `TodoSwipePolicy.kt` | Swipe parity migrated; device validation pending |
| `src/features/todo/data/motivationQuotes.ts` | `MotivationQuotes.kt` and TodoListScreen integration | All 112 quotes connected; no-repeat rotation migrated |
| `src/features/todo/screens/TodoCalendarView.tsx` | `TodoCalendarScreen.kt` | Native counterpart exists; regression pending |
| `src/features/todo/screens/TodoEditorView.tsx` | `TodoEditorScreen.kt` and TodoViewModel | Native counterpart exists; regression pending |
| `src/features/todo/screens/TodoListView.tsx` | `TodoListScreen.kt` and TodoViewModel | Native counterpart exists; regression pending |
| `src/features/todo/screens/TodoProgressView.tsx` | `TodoProgressScreen.kt` | Native counterpart exists; regression pending |
| `src/features/todo/types.ts` | `TodoItem.kt` | Native domain model exists |
| `src/features/weather/screens/AddWeatherView.tsx` | `WeatherScreen.kt` and WeatherViewModel | Native settings flow exists; regression pending |
| `src/features/weather/screens/WeatherReportView.tsx` | `WeatherScreen.kt`, DetailedWeatherMapper and WeatherReportPolicy | Native report flow exists; regression pending |
| `src/features/weather/services/weather.ts` | OpenMeteoWeatherDataSource, DetailedWeatherMapper and WeatherReportPolicy | Native service/policy exists; regression pending |
| `src/features/weather/types.ts` | DetailedWeather, HourlyWeatherSlot and WeatherSettings domain models | Native domain models exist |
| `src/main.tsx` | Android MainActivity/native host entry points | React bootstrap retained until release cutover |
| `src/shared/components/BrushStrokeRow.tsx` | `TodoBrushDivider` Canvas drawing in TodoListScreen | Native drawing equivalent exists; visual review pending |
| `src/shared/components/IncomingCallOverlay.tsx` | Android Telecom ConnectionService, call notification and ReminderSpeechController | Native call presentation path exists; browser overlay retained for React fallback |
| `src/shared/components/SwipeDeleteButton.tsx` | `SwipeActionButton.kt` | Migrated; device validation pending |
| `src/shared/components/SwipeRightButton.tsx` | `SwipeActionButton.kt` | Migrated for reminder/automation save and detail actions; device validation pending |
| `src/shared/inputs/TimePickerField.tsx` | `NativeTimeWheelField.kt` and NativeTimeSelectionPolicy | Migrated for Reminder and Automation; device validation pending |
| `src/shared/inputs/WaterQuantityField.tsx` | `HydrationQuantityField.kt` and HydrationQuantityOptions | Migrated; device validation pending |
| `src/shared/navigation/BottomNav.tsx` | TodoBottomNavigation / NavigationBar in RemindoAppShell | Native navigation exists; tab sound migrated; device validation pending |
| `src/shared/navigation/types.ts` | `RemindoDestination.kt` | Native route model exists |
| `src/shared/services/soundEffects.ts` | WheelTickPlayer, NavigationTabSoundPlayer and native Telecom ringtone | Wheel and tab sounds migrated; device audio validation pending |
| `src/types/reminder.ts` | ReminderItem and related Kotlin domain/call contracts | Native models exist |
| `vite.config.ts` | No Kotlin runtime equivalent; frontend build tooling | Retain until React/WebView retirement |

## Remaining TypeScript inventory

The following files are intentionally retained at this stage because the production release launcher still loads the React app or because they are build-only compatibility assets:
- React entry/routing: `App.tsx`, `main.tsx`, app types.
- React-to-native compatibility: `storage.ts`, `useCallScheduler.ts`, browser Web Speech/call overlay.
- Feature TSX screens/components and TS type declarations.
- Vite build configuration.

These files must not be deleted just because a similarly named Kotlin file exists. Phase 4.4/4.5 must first close bridge callers, approve native-primary release, verify rollback and accept native feature regression.

## Current known validation gaps

- CI has not yet executed on the current Phase 4.2 head; the 25 newly authored JVM test methods remain unexecuted until a branch build runs.
- Physical-device acceptance is still required for reminder, automation, hydration, To-do swipe/quote and audio interactions.
- Visual fidelity for the To-do page remains a separate owner-approved polish task; this migration restores behavior without redesigning the page.
- The source-line TypeScript/Kotlin percentage has not been recalculated. The 41/120 file counts are not a substitute for line-based language percentages.

Phase 4.2 remains in progress. This matrix is an audit baseline, not an authorization to delete the TypeScript compatibility runtime.
