# Phase 4.2 — Native Host Parity

## Status

**Implementation started.** This phase closes the native destination system-bar styling gap and records the disposition of two WebView-only host contracts: generic Web Speech and file selection.

Branch: `phase-4.2-native-host-parity`  
Base: `phase-4.1-legacy-frontend-retirement-audit`

## 1. Destination-specific status-bar styling

### Legacy behavior verified

The React `App.tsx` applies these Android status-bar colours through `RemindoNative.setStatusBarBackground`:

| React screen | Status-bar colour |
|---|---|
| Reminders Calendar | `#080809` |
| To-do Calendar | `#080809` |
| Automation Editor | `#D9F0E5` |
| Weather Report | `#F5FAF7` |
| Other screens | `#FADFB6` |

### Native implementation

- `platform/host/NativeSystemBarPolicy.kt` provides a pure route-to-style policy.
- `platform/host/NativeSystemBarStyle.kt` applies the status-bar colour and dark/light status-bar icon mode to the current native Activity window.
- `RemindoAppShell` invokes the policy from the current Navigation Compose route.
- The change is scoped to the status bar. It does not change navigation-bar styling, window inset layout, the release launcher or MainActivity.

### JVM coverage

`NativeSystemBarPolicyTest` adds four test methods covering calendar dark bars, automation editor mint, weather pale mint, and the tan fallback including unknown routes.

## 2. Generic Web Speech contract

The React speech service uses native bridge speech callbacks for the React `IncomingCallOverlay` fallback. The bridge's `WebSpeechCoordinator` emits start/done/error/stopped events to the WebView.

This is not the native reminder-call speech path:

- Android reminder calls are delivered by the existing Telecom ConnectionService.
- The native reminder-call path uses `ReminderSpeechController` and the reminder speech message factory after the call is answered.
- The Compose application does not contain the React browser-style incoming-call overlay or a general-purpose speech-preview feature.

**Decision:** Do not create a second generic native speech subsystem merely to imitate a React-only fallback. Keep `WebSpeechCoordinator`, `speakText` and `stopSpeech` untouched while MainActivity/WebView remains the release host. They can be retired together with the React fallback after native Telecom call presentation and speech are accepted on-device.

## 3. File chooser contract

The WebView factory installs a generic `WebChromeClient.onShowFileChooser` callback, and MainActivity can launch a content picker. The current native Compose feature screens inspected for this phase do not expose an image/file-import workflow.

**Decision:** No native file-picker feature is added without a real product flow requiring it. Keep the WebView callback unchanged until the final source-wide audit confirms there are no file-input callers and the WebView host is ready to retire.

## 4. Explicit non-changes

- No Web Speech bridge method or coordinator was deleted or modified.
- No file chooser or Activity result handling was deleted or modified.
- No React source or generated `assets/www` file was changed.
- No image/resource files were deleted.
- No MainActivity, release manifest, production launcher, notification target, storage schema, alarms, Telecom identity, permission request code or TTS call contract was changed.
- No destination `main` merge, signing or publishing was performed.
- Original RemindoX remains strictly off-limits.

## 5. Validation required

- [x] Implement pure destination-to-status-bar policy.
- [x] Apply policy from the native Compose navigation route.
- [x] Add JVM tests for all style branches.
- [x] Record why Web Speech is a React fallback rather than a missing native reminder-call feature.
- [x] Record file-picker disposition without removing compatibility code.
- [ ] Run JVM unit tests and debug APK build in CI.
- [ ] Review CI logs and artifact.
- [ ] User physical-device validation of status-bar colours on calendar, automation editor, weather and ordinary pages.
- [ ] Continue to keep Phase 3.9.10 and production cutover owner gates separate; this phase does not authorize launcher cutover.

## Exit criteria

Phase 4.2 is not complete until CI passes and the user confirms native status-bar behavior on the device. The Web Speech and file chooser contracts remain deliberately retained in the hybrid release; their retirement is gated on the React/WebView retirement phase.
