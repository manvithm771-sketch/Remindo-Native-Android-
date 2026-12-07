# Phase 4.4.1 — JavaScript Bridge Retirement Execution Baseline

## Status

This is the execution baseline for Phase 4.4. It is a source-level audit and sequencing decision, not a claim that the JavaScript bridge has been removed.

- Repository: `manvithm771-sketch/Remindo-Native-Android-`
- Working branch: `phase-4.2-native-host-parity`
- Pull request: #28 (draft, open, unmerged)
- Baseline branch head reviewed: `6871eb6d1c51cb9d625f10d8d74dbc28a21d6f23`
- Release host remains `MainActivity` + WebView + bundled React.
- `NativeComposeHostActivity` exists but is not the release launcher.
- No bridge methods, React files, WebView code, generated bundles, or image assets are deleted in this subphase.

## Objective

Retire JavaScript-to-Kotlin bridge dependency only after each required capability has a native Compose/Kotlin caller and its behaviour is accepted. The bridge must not be deleted merely because a Kotlin repository or service exists: the current React frontend still invokes bridge-backed adapters.

## Current bridge surface

The current `RemindoJavascriptBridge` exposes 23 methods:

| Area | Methods | Current native owner / status |
|---|---|---|
| Location | `requestCityLocation` | `CityLocationPermissionController` and callback-based `CityLocationCoordinator`; MainActivity still adapts callbacks into WebView custom events |
| Window styling | `setStatusBarBackground` | Activity/window styling; destination-specific native Compose window-chrome policy must be the sole replacement |
| Permissions and Telecom status | `getRequiredPermissionStatus`, `requestNotificationPermission`, `requestPhoneStatePermission`, `openExactAlarmPermissionSettings`, `openCallingAccountSetup`, `isCallingAccountEnabled` | `PermissionCoordinator`, `NativeOnboardingPermissionController`, `OnboardingViewModel`, `TelecomAccountCoordinator`; React still consumes the bridge contract |
| Installation identity | `getInstallIdentity` | `InstallIdentity` and `RemindoHostLifecycle`; React storage adapter still reads it |
| Reminders | `getReminders`, `replaceReminders` | `ReminderRepository`, `ReminderViewModel`, `ReminderStore`; React storage adapter still reads/writes through bridge |
| To-do | `getTodos`, `replaceTodos` | `TodoRepository`, `TodoViewModel`, `TodoStore`; React storage adapter still reads/writes through bridge |
| Automation | `getAutomations`, `replaceAutomations` | `AutomationRepository`, `AutomationViewModel`, `AutomationStore`; React storage adapter still reads/writes through bridge |
| Weather settings | `getWeatherSettings`, `saveWeatherSettings` | `WeatherRepository`, `WeatherViewModel`, `WeatherAlarmScheduler`; React storage adapter still reads/writes through bridge |
| Profile | `getUserAccount`, `saveUserAccount` | `ProfileRepository`, `ProfileViewModel`, `DurableJsonStore`; React onboarding still reads/writes through bridge |
| Reminder call | `requestIncomingCall` | `TelecomAccountCoordinator`, `ReminderCallContract`, `ReminderConnectionService`, reminder alarm delivery; React app still has a caller |
| General speech | `speakText`, `stopSpeech` | `WebSpeechCoordinator` remains explicitly WebView-event-coupled; reminder-call TTS is a separate native use case and is not a drop-in replacement for general speech lifecycle callbacks |
| Weather diagnostic | `testWeatherCall` | Calls `WeatherAlarmReceiver.fetchAndCall`; no direct React call site was found in the earlier source audit. Candidate for retirement only after product-owner confirmation |

## Additional WebView-to-React event contracts

These are not among the 23 annotated bridge methods, but they are part of the same retirement boundary:

- `remindo-permissions-updated` is dispatched from MainActivity after resume and permission results.
- `remindo-city-detected` and `remindo-city-error` are dispatched by MainActivity for React onboarding.
- `remindo-native-speech` is dispatched by `WebSpeechCoordinator` for utterance start/done/error/stopped callbacks.
- MainActivity still calls `evaluateJavascript` to dispatch these events.
- WebView file chooser, back-stack handling, asset URL loading, and WebView destruction remain host-only dependencies.

## Caller evidence and migration implications

The bridge declaration is centralized in `src/app/services/storage.ts`. Feature screens consume stores and adapters rather than directly invoking every native method.

| Caller group | Source evidence | Retirement condition |
|---|---|---|
| Data and profile | `src/app/services/storage.ts` and `src/app/App.tsx` | React screens and storage adapters no longer ship; native repositories/ViewModels remain the only application callers |
| Permissions | `RequiredPermissionsStore` in `storage.ts`; React permissions onboarding | Native onboarding owns status, request actions, denial/settings-return refresh and error presentation |
| City lookup | React Account Setup invokes `requestCityLocation` | Native Account Setup uses callback-based location permission and city result; no WebView custom-event consumer remains |
| Status bar | React `App.tsx` invokes `setStatusBarBackground` on destination changes | Compose destination/window-chrome policy reproduces all required system-bar styles |
| Calls | React `App.tsx` has `requestIncomingCall` path; native alarm/Telecom path also exists | Confirm no duplicate or missing call scheduling; native call delivery and reminder completion are accepted |
| Speech | `src/features/reminders/services/speech.ts` calls speak/stop; incoming-call overlay consumes callbacks | React overlay is retired; native speech use cases have typed state/events where still required |
| Weather diagnostic | Bridge type declares `testWeatherCall`; earlier recursive source audit found no direct call | Product owner explicitly accepts retiring the diagnostic method |

The previous Phase 3.9.4 audit documented the 23-method inventory and the initial React caller relationships. This execution baseline carries those findings forward; it does not claim physical-device parity.

## Phase 4.4 execution sequence

1. **4.4.1 — Baseline and ownership audit (this document).** Freeze the bridge surface, callers, callback events, compatibility-sensitive contracts and safe retirement order.
2. **4.4.2 — Native window-chrome ownership.** Establish a single destination-aware native system-bar contract and verify it against every native Compose root/destination. Keep the React adapter unchanged while the hybrid host exists.
3. **4.4.3 — Native location and permission host boundary.** Confirm Compose onboarding consumes typed permission/location state and callbacks without depending on MainActivity-to-WebView events.
4. **4.4.4 — Speech boundary.** Decide whether any general speech capability remains product-required; if yes, expose a typed native speech use case and lifecycle events. Do not substitute reminder-call-only TTS for general speech.
5. **4.4.5 — Telecom and scheduling caller reconciliation.** Prove there is one authoritative reminder-call scheduling path, preserve Telecom account/service identity, and prevent duplicate scheduling between React and native alarms.
6. **4.4.6 — Data bridge caller retirement.** Retire React storage adapters only after native Compose screens are the accepted production UI and all repository mutations are native.
7. **4.4.7 — Bridge removal readiness gate.** Run static zero-caller checks, debug/release build checks, instrumentation tests and physical-device acceptance. Remove the bridge only as part of the separately approved host cutover/legacy-retirement sequence.

## Compatibility invariants

The following must not change as a side effect of bridge retirement:

- Existing local data keys, JSON field names, tolerant legacy reads, and SharedPreferences-to-durable-file migration.
- Reminder, Automation and Weather alarm identities, request codes, recurrence semantics and reboot/time/timezone restoration.
- Notification channel/IDs and notification tap routing.
- Telecom PhoneAccount component and ID, call extras, reminder occurrence completion semantics and the one-second post-answer speech delay.
- Permission request codes and the existing Android permission policy.
- Installation identity persistence and scope.
- Offline-first operation and existing feature behaviour.

## Acceptance gates

- [x] 23 bridge methods are inventoried.
- [x] Native owner or explicit unresolved decision is recorded for each capability.
- [x] WebView custom-event and host-only contracts are listed.
- [x] Current React caller dependencies and retirement conditions are recorded.
- [ ] Native window-chrome parity is implemented and accepted.
- [ ] Compose permission/location flows are independent of WebView callbacks.
- [ ] General speech requirement and native event contract are resolved.
- [ ] Telecom/reminder scheduling has one verified authoritative path.
- [ ] No required React caller remains before any bridge method is removed.
- [ ] CI debug/release checks and instrumentation tests pass.
- [ ] Physical-device acceptance is recorded.
- [ ] Product owner explicitly approves bridge/host retirement.

## Explicitly out of scope for 4.4.1

- No `@JavascriptInterface` method deletion or signature change.
- No removal of `RemindoJavascriptBridge`, WebView, React, TypeScript, JavaScript or generated bundles.
- No launcher, manifest, signing or publishing change.
- No data migration or schema change.
- No PNG/JPG or resource deletion.
- No merge to destination `main`; the original `RemindoX` repository remains off-limits.
