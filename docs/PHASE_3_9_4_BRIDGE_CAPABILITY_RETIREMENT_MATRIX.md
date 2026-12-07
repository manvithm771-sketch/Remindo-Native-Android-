# Phase 3.9.4 — JavaScript Bridge Capability Retirement Matrix

## Status and scope

- [x] Enumerate all 23 methods exposed by `RemindoNative`.
- [x] Map each method to its current native owner or identify the missing native contract.
- [x] Record whether each bridge method is replaceable, temporarily retained, or a candidate for intentional retirement.
- [x] Review shared data ownership and compatibility-sensitive platform identities.
- [ ] Confirm frontend call sites and classify every caller as migrated, retained, or obsolete.
- [ ] Complete integrated debug APK build on this phase branch.
- [ ] Owner reviews the matrix and accepts any intentional product-capability retirement.

This is a source and architecture review. It does not remove or change the bridge, WebView, React assets, production launcher, local data, alarms, permissions, Telecom or speech behaviour.

## Decision vocabulary

- **Native replacement exists** — a native Compose/ViewModel/repository/platform path currently provides the corresponding capability. This does not by itself authorize deleting the bridge while React still ships.
- **Retain during hybrid stage** — React or an Activity/WebView compatibility path still depends on the method or callback contract.
- **Retirement candidate** — the method appears to be a testing/legacy-only surface or lacks a product-facing native use. It must not be removed until frontend call sites and product requirements are checked.
- **Host responsibility** — not a feature API; the replacement belongs to the native Activity/window/navigation host.

## Complete 23-method inventory

| # | JavaScript bridge method | Existing responsibility | Native owner / replacement | Decision |
|---:|---|---|---|---|
| 1 | `requestCityLocation()` | Requests coarse location, resolves city and emits a WebView event | `CityLocationPermissionHost`, `CityLocationPermissionController`, callback-based `CityLocationCoordinator`; native Account Setup fills the city field | Native replacement exists; keep the bridge adapter for React until the WebView is retired |
| 2 | `setStatusBarBackground(colorHex)` | Validates a hex colour and changes the Activity status-bar/root background | Native host/window styling in `MainActivity` and the Compose host; no equivalent feature-level Compose API is established yet | Retain during hybrid stage; define one native window-chrome owner before bridge removal |
| 3 | `getRequiredPermissionStatus()` | Returns notification, phone-state, exact-alarm and calling-account status | `OnboardingViewModel`, `NativeOnboardingPermissionController`, existing `PermissionCoordinator` and `TelecomAccountCoordinator` | Native replacement exists; bridge response remains for React |
| 4 | `requestNotificationPermission()` | Requests notification permission | Native onboarding permission action through the existing permission coordinator | Native replacement exists; preserve request code and permission policy |
| 5 | `requestPhoneStatePermission()` | Requests phone-state permission | Native onboarding permission action through the existing permission coordinator | Native replacement exists; preserve request code and permission policy |
| 6 | `openExactAlarmPermissionSettings()` | Opens exact-alarm access settings | Native onboarding permission action through the existing permission coordinator | Native replacement exists; preserve the existing Settings intent |
| 7 | `openCallingAccountSetup()` | Registers the existing Telecom account and opens account settings | Native onboarding action through `NativeOnboardingPermissionController` and `TelecomAccountCoordinator` | Native replacement exists; preserve PhoneAccount component and ID |
| 8 | `getInstallIdentity()` | Returns installation ID, first-install time, app version and device-installation scope | `InstallIdentity` plus shared `RemindoHostLifecycle.initialize` | Native replacement exists; keep identity storage and format stable |
| 9 | `getReminders()` | Serializes reminder records for React | `ReminderRepository`, `ReminderRepositoryImpl`, `ReminderViewModel`, existing `ReminderStore` | Native replacement exists; shared store remains authoritative during migration |
| 10 | `replaceReminders(raw)` | Validates/decodes reminder JSON, saves records and schedules/cancels alarms | Native reminder editor/list/ViewModel and repository over the existing `ReminderStore` and scheduler adapters | Native replacement exists at feature level; verify field-by-field and scheduling parity before removing the bridge |
| 11 | `getTodos()` | Serializes to-do records for React | `TodoRepository`, `TodoRepositoryImpl`, `TodoViewModel`, existing `TodoStore` | Native replacement exists; shared store remains authoritative |
| 12 | `replaceTodos(raw)` | Normalizes and saves to-do records | Native To-do list/editor/calendar/progress and repository over the existing `TodoStore` | Native replacement exists; verify legacy JSON semantics and all UI mutations before bridge removal |
| 13 | `getAutomations()` | Serializes Auto, Tablets, Hydration and Weather-related automation records | `AutomationRepository`, `AutomationRepositoryImpl`, `AutomationViewModel`, existing `AutomationStore` | Native replacement exists for the migrated Automation categories; shared store remains authoritative |
| 14 | `replaceAutomations(raw)` | Decodes automation JSON, updates records and schedules through the existing store | Native Automation overview/editor and repository over `AutomationStore` | Native replacement exists at feature level; verify optional fields, recurrence, IDs and scheduler parity before bridge removal |
| 15 | `getWeatherSettings()` | Returns city, language and enabled settings | `WeatherRepository`, `WeatherRepositoryImpl`, `WeatherViewModel`, existing `WeatherSettingsStore` | Native replacement exists; existing preferences remain authoritative |
| 16 | `saveWeatherSettings(raw)` | Persists weather settings and schedules/cancels the daily weather alarm | Native Weather screen/ViewModel and repository; existing `WeatherAlarmScheduler` remains the platform owner | Native replacement exists; verify alarm enable/disable and saved-language semantics before bridge removal |
| 17 | `isCallingAccountEnabled()` | Queries whether the existing PhoneAccount is call-capable | Typed calling-account status in native onboarding via the existing Telecom coordinator | Native status replacement exists; preserve safe handling when Android restricts the query |
| 18 | `speakText(text, rate, pitch, utteranceId)` | Provides arbitrary Web Speech playback and dispatches utterance lifecycle events to React | `WebSpeechCoordinator` remains WebView-callback-coupled; reminder-call speech separately uses native reminder TTS components | Retain during hybrid stage. Native reminder-call TTS is not a complete replacement for arbitrary Web Speech plus start/done/error/stopped callbacks |
| 19 | `stopSpeech()` | Stops the Web Speech queue and clears its pending utterance | `WebSpeechCoordinator.stop()`; native reminder-call speech has its own controller/lifecycle | Retain with `speakText` until all React speech callers are removed or a general native speech contract is implemented |
| 20 | `requestIncomingCall(title, spokenMessage)` | Requests a Telecom reminder call using the existing account/service | Existing native Telecom coordinator, call contract, connection service and reminder-call delivery path | Native platform capability exists; direct UI/use-case parity and caller migration must be verified before removing the bridge adapter |
| 21 | `testWeatherCall(city)` | Manually triggers the weather fetch-and-call path | Existing `WeatherAlarmReceiver.fetchAndCall` platform path; no confirmed native user-facing test action is recorded | Retirement candidate, not approved for removal. Check React call sites and decide whether a native diagnostic action is still required |
| 22 | `getUserAccount()` | Reads durable account data and migrates legacy SharedPreferences when needed | `ProfileRepository`, `ProfileRepositoryImpl`, `ProfileViewModel`, existing `DurableJsonStore` | Native replacement exists; preserve migration and city-less legacy handling |
| 23 | `saveUserAccount(raw)` | Validates and writes account JSON | Native Account Setup/Profile and repository over the same `user-account` durable record | Native replacement exists; preserve required fields, normalization and `createdAt` behaviour |

## Additional WebView host contracts (not counted among the 23 methods)

These are not JavaScript bridge methods, but WebView retirement must account for them:

| Existing contract | Current owner | Native-host decision |
|---|---|---|
| File selection via `WebChromeClient.onShowFileChooser`, request code 7401 | `MainActivity` and `RemindoWebViewFactory` | No native feature requirement has yet been established. Confirm whether any product flow uses uploads; otherwise retire with WebView. If required, add a Compose/Activity Result-based native picker. |
| External HTTP/HTTPS URL opening | `RemindoWebViewFactory` | Native host should use explicit safe external-intent handling only if a product flow still needs it. |
| WebView back-stack navigation | `MainActivity.onBackPressed` | Replace with Compose Navigation/back handling; do not preserve WebView back-stack semantics in the native host. |
| Dynamic status/navigation bar and edge-to-edge styling | `MainActivity` window configuration and bridge method 2 | Move to a single native window-chrome owner; no feature screen should call window APIs directly. |
| Speech lifecycle event `remindo-native-speech` | `WebSpeechCoordinator` dispatches events into WebView | Keep only while React speech callers exist; Compose should consume typed native speech state/events if general speech remains required. |
| Permission event `remindo-permissions-updated` | `MainActivity` dispatches WebView event | Native permission UI uses lifecycle refresh and typed state; event can retire with React. |
| City events `remindo-city-detected` and `remindo-city-error` | `MainActivity` compatibility adapter | Native account setup uses callbacks; retain event names only for React compatibility. |
| Bundled React asset URL and Vite-to-Android asset sync | Gradle preBuild and WebView asset loader | Retain until production Compose host is selected and the release build no longer requires React assets. |

## Data ownership and compatibility decisions

- Reminder, To-do and Automation repositories continue to use the existing feature stores. This phase does not create a second database or copy records into a new schema.
- Profile remains in the existing durable `user-account` record. Legacy SharedPreferences migration remains supported.
- Weather settings remain in the existing `call_reminder_weather` preferences and the existing daily alarm scheduler.
- Install identity remains the existing installation-scoped record.
- Alarm receiver classes, PendingIntent identities/request codes, notification channel and IDs, Telecom service/account identity, permission request codes and call payload contracts are outside the scope of bridge retirement and must remain stable.
- The bridge is currently an adapter that directly exposes several stores/platform services. Native Compose screens use repositories/ViewModels, but both paths share the same underlying stores/platform owners during the hybrid stage. Do not introduce parallel persistence.

## Required caller verification before any bridge deletion

The bridge method inventory is complete, but deletion requires an additional caller audit against the bundled React source:

1. Search all React/TypeScript sources for each of the 23 method names and the `RemindoNative` interface.
2. Record every call site and its user-visible flow.
3. Confirm that each required flow reaches the native replacement and that no React page still calls the bridge.
4. Verify the following cross-cutting behaviours on a physical device: create/edit/delete reminders and alarm restoration; To-do state and date classification; Auto/Tablets/Hydration scheduling; weather settings and daily alarm; account migration/edit; all permission paths; city lookup; reminder-call presentation and speech; notification tap routing.
5. Only then mark a method as removable. A method classified as a retirement candidate still requires explicit product-owner acceptance.

## Phase exit criteria

- [x] All 23 bridge methods inventoried.
- [x] Native owner or missing-contract decision recorded for every method.
- [x] Data ownership and compatibility-sensitive platform contracts recorded.
- [x] Non-bridge WebView host contracts recorded.
- [ ] React/TypeScript call-site audit completed.
- [ ] Required feature parity and device regression accepted.
- [ ] Integrated debug APK CI succeeds on this phase branch.
- [ ] Owner accepts the final keep/replace/retire decisions.

## Explicitly out of scope

- No bridge method deletion or signature change.
- No WebView or React asset deletion.
- No production launcher or release manifest change.
- No local storage/schema migration.
- No alarm, notification, permission, Telecom or TTS identity change.
- No merge to destination `main`; the original RemindoX repository remains read-only.


## React/TypeScript caller audit

A recursive source-tree review covered the React/TypeScript files under `src/` on this phase branch. The bridge declaration is centralized in `src/app/services/storage.ts`; feature code calls through the storage, permission and speech adapters rather than scattering direct Android calls.

Confirmed caller relationships:

| Capability | React/TypeScript caller evidence | Migration implication |
|---|---|---|
| Reminder / To-do / Automation / Weather settings reads and writes | `src/app/services/storage.ts`; `App.tsx` consumes these stores and `useCallScheduler.ts` owns browser-only fallback scheduling | Native repository/ViewModel replacements exist, but React continues to use bridge-backed storage in Android builds until the React screens are no longer shipped |
| Profile read/write | `UserAccountStore` in `src/app/services/storage.ts`; `App.tsx` and `OnboardingAccountView.tsx` use the account store | Native Profile/Account Setup exists; keep bridge migration compatibility while React onboarding remains in the bundle |
| Permission status/actions | `RequiredPermissionsStore` in `src/app/services/storage.ts`; `PermissionsOnboardingView.tsx` invokes the permission store | Native onboarding replacement exists; the React event/status contract is still live |
| City lookup | `OnboardingAccountView.tsx` calls `requestCityLocation()` | Native Account Setup has its own host callback path; React requires the legacy bridge adapter until its onboarding flow is retired |
| Status-bar colour | `App.tsx` calls `setStatusBarBackground()` when the active React screen changes | This is an active React dependency. Native host must own equivalent per-destination system-bar styling before WebView removal |
| Incoming reminder call | `App.tsx` calls `requestIncomingCall()`; `useCallScheduler.ts` is the React scheduling hook but returns early when the native bridge is present | Native Telecom/alarm delivery exists; retain the bridge entry point until the React call-scheduler caller is removed |
| Speech playback / cancellation | `src/features/reminders/services/speech.ts` calls `speakText()` and `stopSpeech()`; `IncomingCallOverlay.tsx` consumes the speech helpers | Active React dependency. Keep both bridge methods until the React overlay and its speech lifecycle are retired or replaced |
| Weather test call | `testWeatherCall()` is declared in the TypeScript bridge interface, but no direct call site was found in the inspected `src/` TypeScript/TSX files | Strong retirement candidate. Recheck for indirect/dynamic invocation and confirm it is not a required diagnostic workflow before removing |
| Install identity | `InstallIdentityStore` in `src/app/services/storage.ts` calls `getInstallIdentity()` | Native `InstallIdentity` and shared host initialization are the same source of truth; remove the bridge read only when React storage adapter is retired |
| Calling-account enabled status | Declared in the bridge interface and used through the required-permission status adapter | Native onboarding status is the replacement; keep the bridge response for React onboarding |

### Audit boundary

- The inspected `src/` tree includes the app root, storage adapter, call scheduler, onboarding screens, reminder screens/speech service, To-do screens, automation screens, weather screens and shared components.
- No direct TypeScript call to `testWeatherCall()` was found; the method remains declared in the bridge type.
- The audit does not infer that a method is safe to delete merely because its direct caller is indirect through a store.
- Bundled `app/src/main/assets/www/assets/*.js` files are generated Vite output and were not treated as independent source-of-truth call sites. The source files under `src/` are the editable frontend contract.
- This audit confirms callers; it does not constitute device-level parity acceptance.

### Updated retirement classification

- **Keep while React is bundled:** `setStatusBarBackground`, permission methods/status, `requestCityLocation`, `requestIncomingCall`, `speakText`, `stopSpeech`, and the storage/profile bridge methods used by the React stores.
- **Retire only with the React host:** bridge methods whose native replacements are complete but whose React callers remain, including reminder, To-do, automation, weather settings, profile and install-identity adapters.
- **Candidate for independent retirement:** `testWeatherCall`, subject to confirmation that no diagnostic or product workflow relies on it.
- **Native host work still required:** move screen-specific system-bar styling into a Compose destination/window-chrome contract. This is an active React dependency and is not yet a completed native parity item.


## Build prerequisite carried forward from Phase 3.9.3

The first integrated build for the latest Phase 3.9.3 branch head failed during Kotlin compilation in the debug-only `NativePreviewActivity` permission callback override. The compiler reported that the override signature did not match `ComponentActivity` and that the permissions array type was incompatible.

A narrow compatibility correction is included in this 3.9.4 branch: the `ComponentActivity` override now accepts `Array<String>`, matching the AndroidX API signature. No permission request code, controller call, runtime permission policy or production Activity behaviour was changed. The correction is awaiting the current branch's CI result; it is not yet considered build-verified.
