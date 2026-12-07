# Remindo — Dependency Map

**Status:** Initial dependency map; Phase 1 verification required  
**Repository:** manvithm771-sketch/Remindo-Native-Android-  
**Branch audited:** native-architecture-foundation  
**Audited source baseline:** 018323ab88aca60bf0b6b02842a0d1afa3697813  
**Audit branch HEAD before this documentation update:** 36caf322226303f7b987b35790bb3ff002e34b80

> This document separates confirmed architectural relationships from relationships that still require call-site tracing. It is not a complete compiler-generated dependency graph. Do not use an unverified edge as permission to move or delete code.

## 1. System-level architecture

Current hybrid architecture:

1. React components render the visible UI.
2. src/App.tsx composes screens, owns cross-feature state and calls stores/bridge functions.
3. Frontend hooks and services coordinate scheduling, storage, speech and weather.
4. MainActivity hosts the built frontend in WebView and exposes native methods through a JavaScript interface.
5. Kotlin stores and Android platform components persist data, schedule alarms, manage Telecom, notifications and speech.
6. Android alarm receivers trigger the native delivery path.
7. The Telecom service manages call lifecycle and answer-time speech.

The high-level flow is:

React UI -> App.tsx -> hooks/services -> window.RemindoNative bridge -> MainActivity -> Kotlin stores/platform APIs -> Android receivers/Telecom/TTS.

This is a system overview. Exact method-level call edges and callback paths must be verified in Phase 1.

## 2. Confirmed frontend dependency relationships

### Application composition root

src/App.tsx imports and composes:
- src/hooks/useCallScheduler.ts
- BottomNav
- Reminder home, list, detail, editor and calendar components
- Automation overview, editor and item editor components
- Weather report and add-weather components
- To-do list, editor, calendar and progress components
- Incoming-call overlay
- Account onboarding and permissions onboarding
- Types from src/types/reminder.ts
- Store APIs from src/services/storage.ts

App.tsx owns substantial cross-feature screen and state coordination today. It is a high-risk migration boundary, not a simple screen.

### Confirmed hook/service edges

| Source | Direct dependency | Reason |
|---|---|---|
| src/hooks/useCallScheduler.ts | src/services/storage.ts | Uses reminder occurrence advancement and works with reminder/automation state |
| src/hooks/useCallScheduler.ts | src/services/weather.ts | Builds weather report content for scheduled weather automation |
| src/services/storage.ts | src/types/reminder.ts | Persists and normalises application entity types |
| src/services/speech.ts | window.RemindoNative when available | Delegates speech to native Android bridge; Web Speech API is fallback |
| src/services/speech.ts | Web Speech API and Web Audio API | Browser fallback speech and ringtone/audio playback |
| src/services/weather.ts | External geocoding and forecast HTTP endpoints | Retrieves weather data and calculates summaries |
| src/App.tsx | window.RemindoNative | Requests incoming calls and synchronises native reminder state |

### Component dependency groups

| Component group | Dependencies to verify/map |
|---|---|
| Reminder screens/editors | Reminder models, reminder store methods, shared time picker, swipe controls and sound effects |
| Automation screens/editors | Automation models/store, day-label formatting, weather functions, time and water-quantity inputs, swipe controls |
| Weather screens | Weather settings, forecast/report functions, automation store and city-edit interactions |
| To-do screens | To-do models/store, calendar/date helpers, task-card and progress components |
| Onboarding screens | Account model/store, permission status/store and Android permission bridge |
| Incoming-call overlay | Call payload model, speech text builder, speech playback and call/answer/decline bridge |
| Shared navigation and visual components | Tab/navigation types, sound effects and reusable presentation primitives |

These are ownership groups, not a claim that every component imports every listed service. Phase 1 must record exact imports per file.

## 3. Native Android dependency boundaries

### Android entry and bridge

MainActivity.kt currently acts as WebView host and native bridge. Source inspection found methods for:
- WebView and WebViewAssetLoader initialisation.
- JavaScript calls for reminders, automations, to-do, weather and account data.
- Reminder call requests.
- Calling-account setup/settings.
- Permission status and permission requests.
- City/location detection.
- Native speech engine configuration, speech playback and stop operations.
- Dispatching native events back to JavaScript.

This creates a central dependency hub. Reduce its responsibilities without changing the public bridge contract until the frontend is migrated.

### Kotlin component relationship inventory

| Current class/file | Depends on / coordinates with | Category | Verification required |
|---|---|---|---|
| MainActivity | WebView, JavaScript interface, WebViewAssetLoader, Telecom, TextToSpeech, location APIs, stores and permission APIs | Entry/bridge/platform | Trace every JS interface method and Activity lifecycle callback |
| ReminderStore | Android Context, AlarmManager, PendingIntent, ReminderAlarmReceiver and JSON persistence | Reminder storage/scheduling | Confirm DurableJsonStore use, alarm intent contract and callers |
| ReminderAlarmReceiver | ReminderStore and reminder-call/notification path | Alarm delivery | Verify receiver-to-call path and boot/reschedule behaviour |
| ReminderConnectionService | Android Telecom, call extras and TTS lifecycle | Telecom/voice platform | Trace connection lifecycle, answer/disconnect and speech cleanup |
| ReminderTtsPreloader | Android TextToSpeech and voice configuration | TTS platform | Verify singleton/lifecycle ownership and call sites |
| ReminderNotification | Android notification/channel APIs | Notification platform | Verify receiver/store callers |
| AutomationStore | Android Context, AlarmManager, PendingIntent, AutomationAlarmReceiver and JSON persistence | Automation storage/scheduling | Verify shared alarm semantics and weather subtype behaviour |
| AutomationAlarmReceiver | AutomationStore and reminder/Telecom call path | Automation alarm delivery | Trace subtype dispatch and call payload |
| WeatherAlarmReceiver | AlarmManager/PendingIntent, HTTP APIs, weather JSON, Telecom call path | Weather schedule/data/report/call | Split and test each responsibility before movement |
| TodoStore | Android Context and JSON persistence | To-do data/state | Verify storage key/schema and bridge callers |
| DurableJsonStore | Android file APIs/Context | Shared persistence primitive | Identify every store using it |
| InstallIdentity | Android preferences/identity storage | Installation identity | Verify callers and identity stability |
| MotivationQuotes | Kotlin standard library/data | Quote data/helper | Compare TypeScript source and find consumers |

This table records dependency areas from source declarations and responsibility inspection. Exact call graph must be completed from full source before package moves.

## 4. Android manifest dependency map

The current manifest declares permission families for:
- Internet.
- Boot-completed receiver support.
- Exact alarms.
- Notifications.
- Phone state.
- Coarse location.
- Audio settings.

It also declares an Activity, a service and three receivers. Phase 1 must record exact fully-qualified class names, exported flags, intent filters and permission requirements.

Critical rule: moving/renaming a manifest component requires updating manifest declarations, PendingIntent/component references and intent action/extra contracts. Kotlin compilation alone does not prove Android can instantiate the component at runtime.

## 5. Persistence and data-flow map

| Entity/capability | Frontend owner | Native owner | Compatibility concern |
|---|---|---|---|
| Normal reminders | ReminderItem in src/types/reminder.ts; ReminderStore in storage.ts | ReminderItem/ReminderStore.kt | JSON keys, repeat semantics, enabled state, hidden/completed occurrences and alarm identity |
| Automations | AutomationItem and AutomationStore | AutomationItem/AutomationStore.kt | Type values, day/time fields, start/created timestamps and subtype configuration |
| To-do tasks | TodoItem and TodoStore | TodoItem/TodoStore.kt | IDs, due dates, completion/missed states and legacy localStorage migration |
| Weather settings | WeatherSettings and WeatherSettingsStore | Native weather preferences | City, language, enabled state and schedule |
| Account | UserAccount and UserAccountStore | Native account bridge/storage | Registration state, fields and one-time onboarding semantics |
| Install identity | InstallIdentityStore | InstallIdentity.kt | Must remain stable across app updates/migration |

Migration must preserve existing keys, JSON formats and defaults unless a versioned migration is deliberately designed and tested.

## 6. Scheduling and call execution flow

Critical scheduling/call chain:

1. Reminder/automation is saved through UI and storage abstraction.
2. Native bridge may persist data in Kotlin.
3. Native stores schedule Android alarms.
4. Android invokes the matching BroadcastReceiver.
5. Receiver validates/loads the scheduled item.
6. Receiver initiates reminder call or automation delivery.
7. Telecom manages the call connection.
8. Answer-time speech is coordinated with TTS.

The frontend also contains useCallScheduler.ts, a timer-based scheduler. Phase 1 must determine when it is active, how duplicate native calls are prevented, and which platform is authoritative in production. Do not remove either scheduler until duplicate-trigger behaviour and fallback requirements are understood.

## 6A. Verified JavaScript bridge and data contracts

### JavaScript bridge

MainActivity has 23 @JavascriptInterface methods:

- requestCityLocation
- setStatusBarBackground
- getRequiredPermissionStatus
- requestNotificationPermission
- requestPhoneStatePermission
- openExactAlarmPermissionSettings
- openCallingAccountSetup
- getInstallIdentity
- getReminders / replaceReminders
- getTodos / replaceTodos
- getAutomations / replaceAutomations
- getWeatherSettings / saveWeatherSettings
- isCallingAccountEnabled
- speakText / stopSpeech
- requestIncomingCall
- testWeatherCall
- getUserAccount / saveUserAccount

The TypeScript Window.RemindoNative declaration contains 22 methods and omits requestCityLocation. OnboardingAccountView.tsx calls that method through a separate narrow type cast. This is a confirmed contract drift. Do not rename or remove the Kotlin method during organisation.

### Frontend bridge caller map

- `src/App.tsx`: calls `setStatusBarBackground()` and `requestIncomingCall()`.
- `src/services/storage.ts`: owns the shared TypeScript bridge declaration and calls the reminder, automation, to-do, weather-settings, permission-status, permission-request, calling-account, installation-identity and account persistence methods.
- `src/components/OnboardingAccountView.tsx`: calls `requestCityLocation()` through a local narrow type cast because the shared bridge declaration omits it.
- `src/services/speech.ts`: calls `speakText()` and `stopSpeech()`; `IncomingCallOverlay.tsx` uses this service.
- `src/hooks/useCallScheduler.ts`: disables browser timer scheduling when the native bridge exists, preventing the browser scheduler from competing with Android alarms.
- `testWeatherCall()` is declared in the bridge type and implemented in Kotlin; no direct caller was found in the 33 TypeScript/TSX files during this audit. Treat it as a potentially unused test hook, not as permission to remove it without checking runtime/debug usage.

### Persistence and model compatibility

- Reminder JSON fields: id, title, timeMillis, language, repeat, enabled, description, optional completedOccurrenceAt, hiddenFromHome. Frontend also normalises optional startAt, but native bridge/store serialization omits it.
- Automation JSON fields: id, type, title, city, hour, minute, language, enabled, category, subtitle, mealTiming, days. Frontend also uses optional startAt; native serialization omits it. AutomationStore deliberately returns empty days, enforcing daily scheduling.
- To-do JSON fields: id, title, completed, createdAt, optional dueAt. Frontend type also declares optional missed; native TodoItem and bridge serialization omit missed.
- Weather settings are stored natively in SharedPreferences (city, language, enabled); browser fallback uses localStorage key call_reminder_weather_prefs.
- Browser fallback keys: pixel_call_reminders_items, pixel_daily_automations_items, pixel_call_todo_items, call_reminder_weather_prefs and remindo_user_account.
- Native legacy migrations exist for reminder, automation and to-do SharedPreferences stores, plus user account migration from call_reminder_user_account. To-do also imports legacy browser localStorage once and removes the old key.
- Installation identity is persisted separately using an AtomicFile-backed JSON record. Preserve installationId and firstInstalledAt.
- DurableJsonStore is a shared atomic JSON file helper; reminder, automation, to-do, user-account and installation-identity data use distinct file names/paths.

Confirmed mismatches (startAt and missed) need an explicit compatibility decision before canonical domain models are finalised. Do not silently discard or invent values.

### Exact alarm identities and delivery lifecycle

- Normal reminders use ReminderAlarmReceiver with action `com.pixel.callreminderprototype.REMINDER_<id>`, request code `id.hashCode()`, and `FLAG_UPDATE_CURRENT | FLAG_IMMUTABLE`. The scheduled intent carries `id`, `title`, `language`, `repeat`, `description` and `occurrenceTimeMillis`. Cancellation reconstructs the same action and request code; both must remain stable.
- Daily automations use AutomationAlarmReceiver with action `com.pixel.callreminderprototype.AUTOMATION_<id>`, the same id-hash request-code pattern and immutable/update-current flags. The receiver extra is `automation_id`. It schedules the next daily occurrence before dispatching the current item.
- Weather uses WeatherAlarmReceiver action `com.pixel.callreminderprototype.WEATHER_CALL` and fixed request code `8021`. It schedules at 08:00 local device time, reschedules the next occurrence before fetching, and stores city/language/enabled in SharedPreferences. The receiver also rebuilds its schedule after boot.
- Reminder schedules are rebuilt at device boot and from MainActivity.onResume(). Automation schedules are rebuilt at boot, time change, time-zone change and package replacement, and also from MainActivity.onResume().
- ReminderAlarmReceiver keeps the broadcast alive with goAsync(), waits for ReminderTtsPreloader (with an eight-second fallback), then posts a notification and calls TelecomManager.addNewIncomingCall(). A one-time reminder is hidden from the home list after Android accepts the call; recurring reminders are rescheduled.
- AutomationAlarmReceiver dispatches REMINDER items to its spoken-message builder and WEATHER items to WeatherAlarmReceiver.fetchAndCall(). Both delivery paths reuse ReminderConnectionService.
- ReminderConnectionService reads the shared Telecom extras. It initializes TTS before/around ringing, starts speech one second after answer once TTS is ready, marks the reminder occurrence complete on reject or on disconnect after answer, and releases speech/audio resources when the connection ends.
- These intent action strings, extras, request codes, flags, boot/time-change triggers and receiver identities are persisted OS integration contracts. Treat them as migration-critical, not internal names.

### Android component and alarm contracts

The manifest registers five components: MainActivity, ReminderConnectionService and three BroadcastReceivers. Telecom extras shared by call delivery include extra_reminder_title, extra_caller_name, extra_speech_language, extra_spoken_message, extra_reminder_id and extra_occurrence_time. ReminderAlarmReceiver also reads reminder intent fields id, title, language, repeat, description and occurrenceTimeMillis. AutomationAlarmReceiver uses automation_id to look up the persisted automation. Preserve these names, receiver class references, PendingIntent request codes/actions and scheduling/cancellation identities during package moves.

## 7. Build dependency graph

Build sequence:
1. GitHub Actions checks out repository.
2. npm ci installs frontend dependencies.
3. npm run build generates dist/.
4. Gradle copies frontend output into app/src/main/assets/www/.
5. Gradle assembles Android application.
6. Workflow uploads debug APK artifact.

Current build characteristics:
- JDK 17 and Gradle 8.9 in GitHub Actions.
- Android SDK platform 35 and build-tools 35.0.0.
- Workflow invokes gradle --no-daemon --stacktrace assembleDebug.
- APK artifact name: Remindo-debug-apk.
- No Gradle wrapper files were present in the tracked tree at the audited commit.

A successful build verifies compile/package only; it does not verify alarms, calls, permissions, persistence or TTS on a device.

## 8. High-risk dependency hubs

| Hub | Why high risk | Safe approach |
|---|---|---|
| MainActivity.kt | Central bridge and platform entry point | Extract one integration at a time; preserve bridge methods until callers migrate |
| src/App.tsx | Coordinates screens and application state | Map state ownership and transitions before splitting |
| src/services/storage.ts | Multiple entity stores and hybrid persistence | Split by entity and adapter after recording schemas/callers |
| ReminderStore.kt and AutomationStore.kt | Persistence and alarm scheduling coupled | Separate storage from scheduling with contract tests and unchanged alarm identity |
| WeatherAlarmReceiver.kt | Scheduling, network, report and call responsibilities | Extract weather provider/report logic while preserving receiver contract |
| ReminderConnectionService.kt | Telecom lifecycle and speech | Keep Telecom lifecycle isolated; depend on voice abstraction |
| src/services/speech.ts | Message construction, browser/native playback and ringtone | Separate message policy, playback adapter and audio feedback |
| Generated assets/www | Runtime entry depends on correct Vite output and relative paths | Make output deterministic; never edit hashed bundles manually |

## 9. Phase 1 dependency-audit tasks

- [x] Capture imports for all 33 TypeScript/TSX source files (plus the frontend CSS entry).
- [x] Capture imports and top-level declarations for all 13 Kotlin source files; detailed cross-class call graph and intent-contract verification remains in progress.
- [x] Record all 23 @JavascriptInterface methods and identify the missing TypeScript declaration for requestCityLocation.
- [x] Map all bridge methods to their direct frontend call sites; testWeatherCall has no direct TS/TSX caller found and remains flagged for runtime/debug-use review.
- [x] Record manifest Activity, service and receiver declarations, exported flags and intent filters (five registered components).
- [x] Trace reminder, automation and weather alarm scheduling/cancellation identities, rescheduling and boot/time-change recovery.
- [x] Trace Telecom call creation, answer, reject/disconnect and speech lifecycle.
- [x] Trace core persistence keys, JSON fields, defaults and legacy migration fallbacks; startAt/missed mismatches remain open compatibility decisions.
- [x] Trace direct TSX asset URLs, dynamic brush/circle paths, CSS url() references, manifest/theme/splash resource references and direct native resource usage; unreferenced assets are explicitly flagged for retention review.
- [x] Trace Vite dist output into Android assets; identify stale hashed bundles and the Create_account.png source/bundle discrepancy for clean-build verification.
- [ ] Identify cycles and excessive cross-feature dependencies after the complete call graph is recorded.
- [ ] Mark each edge as source-confirmed, inferred or unknown across the complete graph.

## 10. Target dependency rules

Desired direction:

- Feature UI -> feature state holder/ViewModel -> use cases -> domain contracts.
- Data implementations -> domain repository contracts.
- Platform adapters implement platform-facing interfaces and are called through application operations.
- Core contains shared, feature-independent utilities and design system.
- Domain must not depend on Android UI, Compose, WebView or Android framework classes.
- Compose UI must not call AlarmManager, Telecom, file persistence or TTS directly.
- Feature A must not reach into Feature B's private implementation; shared behaviour belongs in shared contracts/components.
- Data implementations must not own screen navigation.
- Platform receivers should be thin entry points that delegate to application operations.
- Voice text generation must be separate from speech-engine lifecycle and playback.
- No feature should create a competing reminder scheduler.


## 6. Verified frontend service locations — Batch 10

Current service ownership and dependency edges after Batch 10:

| Current source | Current dependency / consumer relationship |
|---|---|
| `src/app/App.tsx` | Uses `src/app/services/storage.ts`; composes features and calls the native bridge |
| `src/app/hooks/useCallScheduler.ts` | Uses app storage for occurrence advancement and weather feature service for browser weather reports |
| `src/app/services/storage.ts` | Uses shared frontend models in `src/types/reminder.ts`; exposes reminder, automation, to-do, weather settings, permission, account and install-identity stores |
| `src/features/weather/services/weather.ts` | Used by the weather feature and browser scheduler; performs weather data retrieval and report construction |
| `src/features/reminders/services/speech.ts` | Used by the incoming-call overlay for browser/native speech and ringtone fallback |
| `src/shared/services/soundEffects.ts` | Used by reminder/automation/weather editors, swipe controls, time/water inputs and bottom navigation |

All 19 audited relative imports affected by Batch 10 resolve to existing files in the current Git tree. The former `src/services/{storage,soundEffects,speech,weather}.ts` paths are absent. This is path-level verification; APK compilation and device behaviour remain separate test gates.


## 7. Verified TypeScript model dependency update — Batch 11

Feature-owned model files now define the canonical TypeScript contracts. The application-level `ActiveScreen` union imports the reminder and automation models it references. The app composition root and storage facade import models from their owning feature modules. Shared navigation imports `TabId` from the shared navigation owner.

The compatibility barrel `src/types/reminder.ts` re-exports the canonical model definitions; it does not define duplicate interfaces. The motivation quote dataset/helper is owned by the To-do feature and consumed by `TodoListView`.

Path-level verification checked 42 relative type/data import edges against the current Git tree; all resolve. The original `src/data/motivationQuotes.ts` path is removed. This does not replace the TypeScript compiler or APK workflow gate.


## 8. Frontend dependency audit — Batch 12

The feature and shared source folders now have direct ownership boundaries. One remaining legacy type edge was found in `src/shared/services/soundEffects.ts`: its `TabId` import passed through the compatibility barrel. It now imports from `src/shared/navigation/types.ts` directly.

The compatibility barrel remains for transition safety. Do not delete it until a repository-wide search proves there are no consumers and the TypeScript build passes.

Build-system observations requiring separate changes: the APK workflow builds `dist/` and copies it into the Android assets directory using a Gradle `Copy` task; the task does not clean stale destination files. The workflow's pull-request path filter omits `public/**`, unlike its push path filter. The repository tracks generated `.gradle/` cache files and currently has no `.gitignore`. See `docs/FRONTEND_ARCHITECTURE_AUDIT.md` for remediation order. Do not clean generated assets or caches until a reproducible build gate is established.
