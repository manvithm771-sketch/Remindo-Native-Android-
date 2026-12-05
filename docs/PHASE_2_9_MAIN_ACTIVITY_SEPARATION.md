# Phase 2.9 — MainActivity responsibility separation

Branch: `native-architecture-foundation`

## Objective

Reduce `MainActivity` to the Android application host by moving platform integration behind focused owners. This is a responsibility migration, not a UI rewrite or Compose migration.

## Contracts that must remain stable

- WebView JavaScript interface name: `RemindoNative`.
- All existing `@JavascriptInterface` method names, argument types and serialized response shapes.
- WebView settings: JavaScript, DOM storage, file/content access, popup/multiple-window restrictions.
- Asset loader path: `/assets/`; bundled app URL: `https://appassets.androidplatform.net/assets/www/index.html`.
- External HTTP/HTTPS navigation continues to open through Android's external activity handler.
- File chooser request code: `7401`; existing callback cancellation and result handling.
- Permission request codes: notification `913`, phone state `914`, location `915`.
- Location provider selection, district-first geocoder fallback and existing UI event names.
- Web speech voice selection, language fallback, audio attributes, utterance callbacks and lifecycle cleanup.
- Telecom PhoneAccount component and account ID: `call_reminder_managed_account`.
- Reminder/automation rescheduling on resume and delayed permission refresh events.
- Existing window/status/navigation-bar appearance and edge-to-edge insets.

## Batch sequence

### Batch 1 — WebView construction and configuration (completed)
- Added `platform/webview/RemindoWebViewFactory.kt` to own WebView creation, settings, WebViewAssetLoader, WebChromeClient and WebViewClient.
- MainActivity supplies its existing `RemindoBridge` instance to the factory.
- File chooser Activity Result state and request code `7401` remain in MainActivity through a callback.
- The bundled URL and root/inset layout remain in MainActivity unchanged.

### Batch 2 — JavaScript bridge boundary (implementation committed; device verification pending)
- Extracted the 23 `@JavascriptInterface` methods into top-level `RemindoJavascriptBridge.kt`.
- MainActivity now registers `RemindoJavascriptBridge(this)` with the existing WebView factory.
- The bridge delegates platform operations through MainActivity host methods/coordinators and retains feature store serialization/normalization behavior.
- A source scan confirms exactly 23 methods remain, with all original names and argument signatures preserved. JavaScript interface name remains `RemindoNative` in the WebView factory.

### Batch 3 — Permission management (implementation committed; device verification pending)
- Added `platform/permission/PermissionCoordinator.kt` for permission status serialization, notification/phone-state requests and exact-alarm/app-settings navigation.
- The bridge retains the same five permission-related method names and delegates to the coordinator. MainActivity retains permission-result callbacks and city-permission state.
- Preserved request codes `913` and `914`, preference file/key `remindo_permission_setup` / `notification_prompt_attempted`, and JSON keys `notifications`, `exactAlarms`, `phoneState`, `callingAccount`.

### Batch 4 — Location detection (implementation committed; device verification pending)
- Added `platform/location/CityLocationCoordinator.kt` for provider selection, single location update, reverse geocoding and city/error WebView events.
- MainActivity now delegates location lookup and error dispatch to the coordinator; permission request code `915` and the permission-result gate remain in MainActivity.
- Preserved district-first fallback (`subAdminArea`, `locality`, `subLocality`, `adminArea`), existing user-facing error messages and event names/payload keys.

### Batch 5 — Web speech lifecycle (implementation committed; device verification pending)
- Added `platform/tts/WebSpeechCoordinator.kt` to own TextToSpeech initialization, voice selection, utterance callbacks, queueing, stop and shutdown.
- MainActivity now delegates initialization and destruction; bridge methods `speakText` and `stopSpeech` delegate to the coordinator.
- Preserved text/rate/pitch/utterance-ID normalization, male offline English voice preference, locale fallback, pitch/rate/audio attributes, `remindo-native-speech` event and callback states.

### Batch 6 — Telecom account setup (implementation committed; integration/device verification pending)
- Added `platform/telecom/TelecomAccountCoordinator.kt` for PhoneAccount registration, Calling Accounts settings navigation and incoming-call request dispatch.
- MainActivity retains TelecomManager and PhoneAccountHandle creation and delegates these operations through a coordinator.
- Preserved account label, account ID `call_reminder_managed_account`, call extras contract, toast/error behaviour and existing bridge entry points.
- Host integration now uses the extracted bridge and coordinators; final end-to-end verification remains pending.

## Verification policy

Every batch requires source-level checks and a focused diff review. Run the APK workflow and device tests after integration. Do not declare Phase 2.9 complete until the user verifies launch, file chooser, permissions, city detection, web speech, incoming calls and existing reminder/automation behaviour.

## Explicit non-goals

- No React/frontend UI redesign.
- No Jetpack Compose migration.
- No bridge method renaming or response schema changes.
- No manifest component, permission, Telecom identity or alarm contract changes.
- No broad refactor of reminder, automation, todo or weather feature logic.

## Implementation checkpoint (2026-12-05)

- Batch 1: completed and user device-tested.
- Batch 4: extracted to `CityLocationCoordinator`; source reviewed, APK/device verification pending.
- Batch 6 account setup: extracted to `TelecomAccountCoordinator`; source reviewed, APK/device verification pending.
- Batches 2, 3 and 5 remain pending. Phase 2.9 is not complete.

- Batch 3: extracted to `PermissionCoordinator`; source-level contract scan passed, APK/device verification pending.
- Batch 5: extracted to `WebSpeechCoordinator`; source-level contract scan passed, APK/device verification pending.

## Updated implementation checkpoint (2026-12-05)

All six planned responsibility areas now have implementation in place: WebView factory (Batch 1), standalone JavaScript bridge (Batch 2), permission coordinator (Batch 3), location coordinator (Batch 4), Web Speech coordinator (Batch 5), and Telecom account coordinator (Batch 6). Source-level contract scans confirm the 23 bridge method names and request codes `913`, `914`, `915`, and `7401` remain present, along with the Telecom account ID and district-first geocoder fallback.

This is an implementation checkpoint, not final sign-off. The current branch is not covered by the workflow's automatic `push` trigger (it is configured for `main`); use the workflow's manual dispatch on this branch to build the APK. Device verification is still required for permissions, city detection, Web Speech, Telecom incoming calls, file chooser, existing reminders, automations and to-do data. Do not merge or declare the phase complete until build and device tests pass.


## Final implementation and CI checkpoint (2026-12-05)

The six planned responsibility areas are implemented on `native-architecture-foundation`:

- `platform/webview/RemindoWebViewFactory.kt` owns WebView construction, settings, asset loading, navigation and JavaScript interface registration.
- `RemindoJavascriptBridge.kt` is a standalone top-level bridge with the original 23 annotated methods.
- `platform/permission/PermissionCoordinator.kt` owns permission status serialization, permission prompts and settings navigation.
- `platform/location/CityLocationCoordinator.kt` owns location lookup, reverse geocoding and city/error events.
- `platform/tts/WebSpeechCoordinator.kt` owns Web Speech TTS initialization, voice selection, utterance callbacks, queueing and shutdown.
- `platform/telecom/TelecomAccountCoordinator.kt` owns PhoneAccount registration, settings navigation and incoming-call request dispatch.

MainActivity remains the Android host and lifecycle owner. It still owns Activity permission-result callbacks, file chooser Activity result handling, root window/insets, PhoneAccountHandle construction, resume-time alarm rescheduling and the composition of the extracted coordinators. This is intentional for the current hybrid stage; Phase 2 does not claim a Compose/ViewModel architecture.

### Build verification

- A fresh pull-request Actions run for commit `2dea9a2e45204bc08f62c0b4afecd11bd2c012db` completed successfully and uploaded the `Remindo-debug-apk` artifact.
- The build run exposed and led to correction of two integration defects: the missing `RemindoWebViewFactory` import and the `WeatherAlarmReceiver.onReceive` method being left inside its companion object.
- Additional Phase 2.10 cleanup subsequently moved automation speech composition into `features/automation/domain/AutomationSpeechMessageFactory.kt` and made the weather alarm scheduler read through `WeatherSettingsStore`. A new Actions run for that newer HEAD is required before those latest edits are considered build-verified.

### Device verification

The user previously device-tested Phase 2.9 Batch 1. The extracted bridge, permissions, location, Web Speech and Telecom account paths still require a fresh device regression test. Do not mark Phase 2.9 fully signed off until the latest HEAD builds and the user confirms the regression checklist.


## Superseding final CI update (2026-12-05)

The additional Phase 2.10 cleanups were included in the successful latest-source Actions build. Run `47501416103` built commit `6c4acc68d7fecd25a59b4e78e53f30e9cb264e16` and uploaded `Remindo-debug-apk`. The only later commits on this branch update documentation; no application source changed after the successful build. Phase 2.9 source and CI gates are complete. Physical-device regression remains required before final acceptance.
