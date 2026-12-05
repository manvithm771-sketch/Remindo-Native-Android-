# Phase 2.10 — Architecture integration and dependency verification

**Branch:** `native-architecture-foundation`  
**Audited HEAD:** `cbf557244087122058057ad1981198a07148fb7b`  
**Original repository:** untouched  
**Destination default branch:** untouched

## 1. Purpose

Phase 2.10 verifies that the Kotlin work from Phases 2.1–2.9 forms a coherent architecture. It records real package ownership, dependency direction, Android component registration, persistent-data boundaries, scheduling/call integration and the remaining MainActivity responsibilities.

This is an audit and integration-contract phase. It does not authorize a broad rewrite, UI redesign, Compose migration, manifest rename or behavioural change.

## 2. Audited implementation inventory

The destination branch currently contains 29 Kotlin source files:

- Application/root Android components: `MainActivity`, `ReminderAlarmReceiver`, `AutomationAlarmReceiver`, `WeatherAlarmReceiver`, `ReminderConnectionService`, `ReminderNotification`, `InstallIdentity`, `MotivationQuotes`.
- Shared persistence: `data/local/DurableJsonStore`.
- Feature data and models: reminder, automation, to-do and weather packages.
- Platform integrations: alarm schedulers, Telecom contract/coordinator, TTS controllers/preloader/message factory and WebView factory.

The app is still hybrid: React/TypeScript renders the UI in a bundled WebView. The Kotlin architecture is being prepared for a later feature-by-feature Compose migration; it is not yet a native Compose UI.

## 3. Verified dependency map

### Current relationships

| Caller / owner | Dependency | Audit result |
|---|---|---|
| ReminderStore | DurableJsonStore, ReminderAlarmScheduler, ReminderItem | Works as the current compatibility implementation, but feature data directly depends on Android/platform scheduling |
| AutomationStore | DurableJsonStore, AutomationAlarmScheduler, AutomationItem | Same dependency-direction concern as ReminderStore |
| TodoStore | DurableJsonStore, TodoItem | Data ownership is comparatively isolated; Android Context remains part of the current store API |
| ReminderAlarmScheduler | ReminderAlarmReceiver, ReminderItem, Android AlarmManager/PendingIntent | Platform implementation owns alarm mechanics, but imports a feature model and concrete receiver |
| AutomationAlarmScheduler | AutomationAlarmReceiver, AutomationItem, Android AlarmManager/PendingIntent | Same platform-to-feature/component coupling |
| WeatherAlarmScheduler | WeatherAlarmReceiver constants/preferences, Android AlarmManager/PendingIntent | Platform scheduler currently reaches into receiver-owned settings identifiers |
| ReminderConnectionService | ReminderStore, ReminderSpeechMessageFactory, ReminderSpeechController, ReminderCallContract | Telecom lifecycle delegates speech playback and message construction; it still reads reminder completion state |
| WeatherCallCoordinator | Weather data source, weather report policy, ReminderConnectionService, ReminderNotification, Telecom contract | Crosses weather feature and Telecom/platform boundaries; preserve as an explicit integration seam for now |
| AutomationAlarmReceiver | AutomationStore, Telecom contract and category-specific speech text | Receiver still owns category-specific message composition for Auto, Tablets and Hydration |
| MainActivity | WebView, bridge, stores, alarm scheduler, permissions, location, Web Speech TTS, Telecom, account storage and system bars | Remains a large integration hub; Phase 2.9 extraction is only partially implemented |

### Dependency-direction findings

The package layout is improved, but the dependency graph is not yet clean/fully layered.

1. **Feature data -> platform:** ReminderStore and AutomationStore directly call platform alarm schedulers. A later boundary should let feature/application orchestration request scheduling through a narrow contract, with Android implementations in `platform/alarm`.
2. **Platform -> feature models:** ReminderAlarmScheduler and AutomationAlarmScheduler accept feature domain models. This is a practical current seam, but the final dependency rule should avoid making low-level platform code depend on broad feature implementation packages.
3. **Platform scheduler -> receiver settings:** WeatherAlarmScheduler reads constants and preferences through WeatherAlarmReceiver. Settings ownership should eventually be independent of the BroadcastReceiver class.
4. **Telecom -> weather feature:** WeatherCallCoordinator currently knows the Open-Meteo data source and WeatherReportPolicy. Weather report preparation should remain feature-owned; delivery should depend on a narrow call-delivery contract.
5. **Receiver -> feature speech policy:** AutomationAlarmReceiver builds Auto, Tablets and Hydration speech text. That policy should eventually move to feature-owned message factories without changing wording or timing.
6. **MainActivity -> multiple layers:** MainActivity still directly coordinates multiple feature stores and platform services. Remaining Phase 2.9 batches must complete before MainActivity can be treated as a thin host.

These are confirmed source-level relationships, not speculative package-name concerns. They are recorded for deliberate future correction; this audit does not change them.

## 4. MainActivity integration baseline

At the audited HEAD:

- `MainActivity.kt` is 921 lines.
- It exposes exactly 23 `@JavascriptInterface` methods.
- The WebView creation/settings/client setup is delegated to `platform/webview/RemindoWebViewFactory.kt`.
- The JavaScript bridge remains an inner `RemindoBridge` class in MainActivity.
- Location detection and its WebView event dispatch remain in MainActivity.
- Runtime permission requests/results remain in MainActivity.
- Web Speech TTS engine setup, voice selection, queueing and cleanup remain in MainActivity.
- Telecom PhoneAccount registration and call requests remain in MainActivity.
- Feature JSON conversion and store delegation remain inside the bridge.
- Window/system-bar handling, file chooser ownership, WebView lifecycle and resume scheduling remain in MainActivity.

The 23 bridge method names are:

`requestCityLocation`, `setStatusBarBackground`, `getRequiredPermissionStatus`, `requestNotificationPermission`, `requestPhoneStatePermission`, `openExactAlarmPermissionSettings`, `openCallingAccountSetup`, `getInstallIdentity`, `getReminders`, `replaceReminders`, `getTodos`, `replaceTodos`, `getAutomations`, `replaceAutomations`, `getWeatherSettings`, `saveWeatherSettings`, `isCallingAccountEnabled`, `speakText`, `stopSpeech`, `requestIncomingCall`, `testWeatherCall`, `getUserAccount`, `saveUserAccount`.

**Compatibility rule:** no bridge method, parameter type, return type, JSON field, event name or WebView interface name may change during extraction without a separately documented frontend/native contract migration.

## 5. Android registration and integration contracts

The current manifest still registers:

- Launcher Activity: `.MainActivity`.
- Telecom ConnectionService: `.ReminderConnectionService`.
- BroadcastReceivers: `.WeatherAlarmReceiver`, `.AutomationAlarmReceiver`, `.ReminderAlarmReceiver`.

The manifest permission set includes Internet, boot completed, exact alarms, notifications, phone state, coarse location and audio settings.

The following contracts remain fixed during architecture work:

| Contract | Current value |
|---|---|
| JavaScript interface | `RemindoNative` |
| WebView asset path | `/assets/` |
| Bundled page | `https://appassets.androidplatform.net/assets/www/index.html` |
| File chooser request code | `7401` |
| Permission request codes | Notifications `913`, phone state `914`, location `915` |
| Telecom account ID | `call_reminder_managed_account` |
| Reminder alarm action | `com.pixel.callreminderprototype.REMINDER_<id>` |
| Automation alarm action | `com.pixel.callreminderprototype.AUTOMATION_<id>` |
| Weather alarm action/request code | `com.pixel.callreminderprototype.WEATHER_CALL` / `8021` |
| Reminder/automation PendingIntent request code | `id.hashCode()` |
| Weather daily schedule | 08:00 local time |

Do not move a manifest component merely to make folders look cleaner. Component class names, PendingIntent identity and boot/time-change handling must be reviewed together.

## 6. Persistence integration baseline

| Data | Current native owner | Compatibility items |
|---|---|---|
| Reminders | ReminderStore + DurableJsonStore | File `reminders`; legacy SharedPreferences `pixel_call_reminders/items`; reminder JSON fields and occurrence state |
| Automations | AutomationStore + DurableJsonStore | File `automations`; legacy SharedPreferences `pixel_daily_automations/items`; daily semantics and `startAt` |
| To-do | TodoStore + DurableJsonStore | File `todos`; legacy SharedPreferences `pixel_call_todos/items`; `dueAt` and `missed` defaults |
| Weather settings | WeatherSettingsStore | SharedPreferences `call_reminder_weather`; keys `weather_city`, `weather_language`, `weather_enabled` |
| User account | MainActivity bridge + DurableJsonStore | File `user-account`; legacy preferences `call_reminder_user_account`; one-time migration |
| Install identity | InstallIdentity | Existing per-install identity must remain stable |

No data schema, preference key, file name, default or migration behaviour is changed by Phase 2.10 audit documentation.

## 7. Integration verification results

### Source-level checks completed

- [x] Audited the destination branch HEAD and Kotlin source inventory.
- [x] Confirmed WebView creation is delegated to RemindoWebViewFactory.
- [x] Counted and recorded all 23 JavaScript bridge methods.
- [x] Inspected the manifest Activity, service, receiver and permission declarations.
- [x] Traced reminder, automation and to-do stores to shared persistence.
- [x] Traced reminder, automation and weather alarm scheduler ownership.
- [x] Traced reminder Telecom speech delegation and weather call coordination.
- [x] Identified remaining cross-layer dependencies and MainActivity responsibilities.
- [ ] Complete remaining Phase 2.9 extractions (bridge, permissions, location, Web Speech and Telecom account setup).
- [ ] Run a fresh GitHub Actions APK build from the post-Phase-2.10 commit.
- [ ] Re-test reminder creation/editing, automation delivery, to-do persistence, weather call, permissions, city detection, file chooser, Web Speech, incoming Telecom calls and resume/boot scheduling on device.
- [ ] Mark the integrated Kotlin baseline approved only after those tests pass.

### What this audit does not prove

This is a source and contract audit. It does not prove a fresh build, runtime correctness of every receiver, device-specific permission behaviour, exact alarm delivery under battery restrictions, or every Telecom/TTS provider behaviour. APK and physical-device verification remain mandatory.

## 8. Follow-up implementation order

1. Finish Phase 2.9 Batch 2: extract the JavaScript bridge with all 23 methods and contracts unchanged.
2. Finish Phase 2.9 Batches 3–6: permission, location, Web Speech and Telecom account boundaries.
3. Re-run this integration audit against the new branch HEAD and update the dependency findings.
4. Correct dependency direction in small, independently testable steps. First isolate alarm scheduling requests from feature data stores; then isolate weather report preparation from Telecom delivery; then move automation speech composition out of the receiver.
5. Only after this baseline is stable, begin Compose foundations and migrate one feature at a time.

## 9. Phase 2.10 status

**Audit baseline documented. Integration sign-off is pending.**

The current implementation is materially better organised than the initial root-package layout, but it is not yet a fully layered Kotlin architecture. The remaining dependencies above are explicit next-work items, not reasons to perform a risky all-at-once rewrite.


## Post-Phase-2.9 extraction update (2026-12-05)

The inventory above is a historical audit snapshot from its recorded HEAD. The following newer implementation is now present on `native-architecture-foundation`:

- `MainActivity.kt` is now 247 lines in the current source snapshot (down from the 921-line audited baseline).
- The standalone `RemindoJavascriptBridge.kt` contains all 23 JavaScript methods; MainActivity registers it through the unchanged WebView factory. A source scan confirms the method names and method count are unchanged.
- `platform/permission/PermissionCoordinator.kt` owns permission status serialization and notification/phone-state/exact-alarm settings flows. MainActivity still owns Android permission-result callbacks and the location permission state.
- `platform/location/CityLocationCoordinator.kt` owns location provider lookup, reverse geocoding and city/error WebView event dispatch.
- `platform/tts/WebSpeechCoordinator.kt` owns Web Speech TTS initialization, voice selection, utterance callbacks, queueing, stop and shutdown.
- `platform/telecom/TelecomAccountCoordinator.kt` owns PhoneAccount registration, settings navigation and reminder incoming-call requests. MainActivity still creates the stable PhoneAccountHandle.
- `platform/webview/RemindoWebViewFactory.kt` remains responsible for WebView construction/configuration.

Source checks also confirm permission request codes `913`, `914`, `915`, file chooser code `7401`, Telecom account ID `call_reminder_managed_account`, and the district-first city fallback remain in source. The original repository and destination `main` branch were not modified.

**Current verification status:** source-level inspection only. No successful fresh APK build or post-extraction device test has been recorded. The GitHub Actions workflow is configured to build automatically on `main` pushes, while this working branch requires manual workflow dispatch. Phase 2.9 implementation is present, but Phase 2.9/2.10 sign-off remains pending until the manual APK build and the device regression checklist pass.


## CI bootstrap correction (2026-12-05)

Inspection of workflow run `47497895838` (for the older commit `71cd5c994c07e2946ad97c081aa38743edaeae28`) showed that the React frontend build succeeded. The job failed in the Gradle wrapper bootstrap step because it attempted to push generated wrapper files to the working branch and GitHub rejected the push as non-fast-forward while the branch had advanced. The Android compile task was skipped; this run did not test the new Kotlin extraction.

The workflow was corrected in commit `899f939807af10592c6ef50faedb33ac90b6d034`: the pinned Gradle 8.9 wrapper is now generated and checksum-verified only inside the ephemeral Actions runner, with no git commit or push. The build then runs through `./gradlew --no-daemon --stacktrace assembleDebug`. This removes the workflow's branch-mutation race. A new manual `workflow_dispatch` run on `native-architecture-foundation` is still required to establish whether the current Kotlin source compiles and to produce the APK.


## Updated Phase 2.10 integration checkpoint (2026-12-05)

This section supersedes the historical Phase 2.9 extraction checklist above where it describes the JavaScript bridge, permission, location, Web Speech or Telecom account extraction as still pending. Those extractions are now present on `native-architecture-foundation`.

### Current integration facts

- `MainActivity.kt` is reduced from the historical 921-line audit snapshot to approximately 247 lines and acts as the Android host/lifecycle coordinator.
- `RemindoJavascriptBridge.kt` contains the 23 JavaScript interface methods; the WebView interface name remains `RemindoNative`.
- WebView factory, permission, location, Web Speech and Telecom account responsibilities have dedicated platform coordinators.
- Reminder, automation and to-do models/stores have feature ownership; shared JSON persistence remains in `data/local/DurableJsonStore.kt`.
- Reminder and automation Android alarm mechanics are isolated in `platform/alarm`; weather scheduling remains there with its existing action and request-code identity.
- Weather network access, JSON mapping and report policy have separate feature packages.
- Automation speech composition has now moved from `AutomationAlarmReceiver` to the pure feature-owned `features/automation/domain/AutomationSpeechMessageFactory.kt`; wording is intentionally unchanged.
- `WeatherAlarmScheduler` now reads enabled state through `WeatherSettingsStore`, rather than reaching through `WeatherAlarmReceiver` for preference constants.
- Manifest component names, app ID/namespace, WebView URL/interface, permission request codes, file chooser request code, Telecom account ID, alarm actions/request codes and persisted file/preference names remain compatibility constraints.

### CI evidence and correction history

- The earlier run `47497895838` failed before Android compilation because the old workflow attempted to push generated Gradle wrapper files from the runner.
- The wrapper bootstrap was corrected to generate and checksum-verify the wrapper only inside the ephemeral runner. No workflow step pushes generated files to the branch.
- The first post-correction PR build exposed actual Kotlin errors: missing `RemindoWebViewFactory` import and `WeatherAlarmReceiver.onReceive` incorrectly nested inside the companion object. Both were corrected.
- Actions run `47501060797` completed successfully for commit `2dea9a2e45204bc08f62c0b4afecd11bd2c012db`; the React build, Gradle wrapper bootstrap, Android debug APK build and artifact upload all passed.
- After that successful build, automation speech composition and weather settings ownership were cleaned up in commits through `4e826f1b2d281e04888e5558a4a71220adec401e`. The corresponding newer PR Actions run must pass before the latest source state is considered CI-verified.

### Accepted transitional boundaries

Phase 2 establishes responsibility ownership and a stable hybrid baseline; it does not pretend the project is already a fully layered Clean Architecture implementation. The following dependencies are explicitly retained for controlled follow-up rather than forcing a risky rewrite into this phase:

1. `ReminderStore` and `AutomationStore` retain compatibility scheduling methods that delegate to Android alarm schedulers. A later application/use-case boundary can own persistence-plus-scheduling orchestration.
2. Alarm scheduler adapters accept feature domain models and reference the existing receiver component classes. These are deliberate Android integration seams; receiver class names and PendingIntent identity must not be changed casually.
3. `WeatherCallCoordinator` still combines weather feature retrieval/report policy with Telecom delivery. A later weather application use case should prepare the report and pass a completed call payload to a platform-only delivery adapter.
4. The JavaScript bridge still serializes feature data and calls feature stores directly. It remains a compatibility adapter until the React/WebView frontend is replaced feature-by-feature.

These are documented Phase 3 architectural targets, not unrecorded defects or blockers to the current build. Do not address them by changing persisted schemas, frontend bridge contracts, alarm identity or Telecom behaviour without a separate migration and tests.

### Phase 2.10 acceptance status

- [x] Current source inventory and manifest/platform contracts reviewed.
- [x] Phase 2.9 extracted host responsibilities and 23-method bridge reviewed.
- [x] Identified compile blockers fixed and one full debug APK build passed on commit `2dea9a2e45204bc08f62c0b4afecd11bd2c012db`.
- [x] Automation speech policy moved out of the BroadcastReceiver.
- [x] Weather alarm scheduler no longer reads preference constants through the receiver.
- [ ] Fresh CI build passes for the newer HEAD containing the final two cleanups.
- [ ] User installs the latest APK and confirms the full device regression checklist.

**Phase 2 source implementation is substantially complete. Final Phase 2 sign-off remains conditional on latest-HEAD CI and physical-device regression. Phase 3 must not begin until those checks pass.**


## Superseding final CI result (2026-12-05)

The latest source state, including the AutomationSpeechMessageFactory extraction and WeatherSettingsStore scheduler boundary cleanup, passed GitHub Actions. Run `47501416103` completed successfully for commit `6c4acc68d7fecd25a59b4e78e53f30e9cb264e16`; the React build, wrapper bootstrap, Android debug APK build and artifact upload all passed. The workflow's repository permission is now read-only. Later branch commits update documentation only, so the compiled application source matches the current branch.

The successful build closes the Phase 2.10 CI requirement. Device regression remains the final acceptance gate and is tracked in `docs/PHASE_2_FINAL_ACCEPTANCE.md`. Do not start Phase 3 until that checklist is confirmed by the user.
