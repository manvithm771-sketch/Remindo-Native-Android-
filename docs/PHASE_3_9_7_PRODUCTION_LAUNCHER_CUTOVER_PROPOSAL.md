# Phase 3.9.7 — Production Launcher Cutover Proposal

## Status

**Proposal only — no production cutover is authorized or implemented by this phase.**

This document defines the controlled path for making the existing native Jetpack Compose host the primary production app entry point. It is a decision document and acceptance plan. It does not change runtime source, Android manifests, notification routing, WebView, React assets, the JavaScript bridge, local storage, alarms, Telecom, speech, or the release launcher.

## Current verified architecture

- The release launcher remains `com.pixel.callreminderprototype.MainActivity`.
- `MainActivity` hosts the bundled React/Vite application in a WebView and attaches `RemindoJavascriptBridge`.
- The release build still runs the React/Vite frontend build and copies its assets into `app/src/main/assets/www`.
- `NativeComposeHostActivity` exists in the main source set and hosts `RemindoAppShell`, but it is not registered in the release manifest.
- Debug builds register `NativePreviewActivity`, which subclasses `NativeComposeHostActivity`, as the separate **Remindo Native Host** launcher.
- Debug reminder notifications target `NativePreviewActivity`; release reminder notifications still target `MainActivity`.
- Shared startup/resume work is delegated to `RemindoHostLifecycle`.
- Native onboarding, permission and city-location paths exist. The React bridge and WebView compatibility paths remain present.
- The 3.9.6 CI run built both debug and unsigned release variants and passed the merged release-manifest rollback assertions.

## Decision

The proposed migration is a **native-primary hybrid release first**, not a WebView deletion release.

The first production cutover should make the Compose host the app's primary launcher while retaining the WebView host, React assets and JavaScript bridge in the release package for a defined rollback/compatibility window. Removing those legacy components is a later, separately approved retirement task.

This reduces the blast radius: launcher ownership changes first; legacy implementation removal is not bundled into the same release.

## Proposed cutover architecture

### Production host

- Register `NativeComposeHostActivity` in the release manifest with the sole MAIN/LAUNCHER intent filter and `android:exported="true"`.
- Keep `MainActivity` registered as a non-launcher compatibility Activity during the hybrid period. It continues to own WebView, React bridge, file chooser, and legacy Web Speech callbacks.
- Keep `NativePreviewActivity` debug-only; it must not leak into the release manifest.
- Keep `RemindoHostLifecycle` as the shared app startup/resume owner. Avoid duplicate startup calls or a second alarm scheduler.
- Keep the same application ID, install identity, local JSON/preferences, alarm receivers, PendingIntent identities, Telecom service and PhoneAccount identity, permission request codes and notification channel/IDs.

### Notification and deep-link routing

- Change release reminder-notification taps to open `NativeComposeHostActivity` with the validated Reminders destination.
- Preserve the existing notification ID, channel, PendingIntent request-code derivation, extras required by the notification, and auto-cancel behaviour.
- Validate missing, malformed and unknown destinations; default safely to the onboarding gate.
- Verify notification taps from a cold start, while the app is backgrounded, and when an existing host task is already present.
- Audit every other explicit Intent/deep-link entry point before changing the release launcher. Do not assume notification taps are the only external entry point.

### Legacy compatibility window

- Keep `MainActivity`, `RemindoWebViewFactory`, `RemindoJavascriptBridge`, React source/assets and the Vite-to-Android asset task unchanged in the first native-primary release.
- Keep bridge methods until all React callers are retired and their product flows are accepted in native screens.
- Keep legacy Web Speech and city/permission event adapters while the React host is retained.
- Do not create parallel stores or migrate existing user records as part of launcher cutover.
- Decide whether a supported user-facing route to open the legacy host is needed during the compatibility window. If required, implement and test it before release; do not expose an undocumented launcher shortcut.

## Hard blockers before implementation approval

The following are not considered accepted merely because the CI build passed:

1. **Phase 3.9.5 physical-device test:** the user must install the debug APK and verify the original Remindo icon still opens WebView, the Native Host icon opens Compose, onboarding works, all native destinations open, city lookup works, reminder notification taps reach native Reminders, alarms restore, and reminder calls/speech remain correct.
2. **Phase 3.9.6 owner review:** the user must review the readiness report and confirm that the release build/manifest checks are accepted.
3. **End-to-end feature regression:** verify create/edit/pause/resume/delete and scheduling for Reminders; To-do create/edit/complete/missed/calendar/progress; Auto/Tablets/Hydration configuration and alarm behaviour; Weather settings and daily 08:00 alarm; Profile and legacy account migration; all four onboarding permissions; city lookup and manual city entry; offline startup.
4. **Notification and Telecom regression:** verify notification tap routing, call presentation, call audio/TTS, account registration, boot/time-change/package-replaced alarm restoration and existing PendingIntent identities.
5. **Bridge caller closure:** map every remaining React caller to a native replacement or an intentionally retained compatibility path. Specifically resolve arbitrary Web Speech lifecycle, dynamic status-bar styling, incoming-call request adapter, city/permission events, and file chooser usage. Do not remove these APIs in the first cutover.
6. **UI acceptance:** review the native screens as a coherent production app. Functional parity is necessary but not sufficient; the known To-do visual-fidelity gap must be explicitly accepted or addressed in the separate UI fidelity work before a production switch.
7. **Release verification:** build a release candidate, inspect the merged manifest, verify that NativeComposeHostActivity is the sole launcher, MainActivity remains registered as a non-launcher compatibility Activity, and debug-only NativePreviewActivity is absent.
8. **Rollback rehearsal:** demonstrate a tested way to return users to the legacy host without changing application ID or losing local data. Define the exact release rollback artifact/version and the operational steps before publishing.

## Proposed implementation sequence after explicit approval

| Step | Work | Required evidence |
|---|---|---|
| 3.9.7-A | Close device and feature regression blockers | User-confirmed test checklist |
| 3.9.7-B | Add release host declaration and launcher intent filter | Merged manifest audit; MainActivity retained |
| 3.9.7-C | Route release reminder notifications and all audited entry points to Compose host | Cold-start/background/task-stack tests |
| 3.9.7-D | Preserve legacy WebView host as non-launcher compatibility Activity | Legacy flow and data compatibility tests |
| 3.9.7-E | Build signed candidate using the user's existing signing configuration | Reproducible signed release artifact; no credentials committed |
| 3.9.7-F | Run complete physical-device acceptance and rollback rehearsal | User acceptance and rollback evidence |
| 3.9.7-G | Publish only after explicit release approval | Play Console release decision |

Each step should be isolated and reviewable. No phase should delete WebView/React or bridge APIs as a side effect of launcher registration.

## Rollback strategy

- Preserve the previous production release artifact and its Play Console version as the first rollback reference.
- Keep `MainActivity` and its WebView implementation in the hybrid release so an app-level fallback can be supported if the approved UX includes a tested route.
- Keep the same application ID and all local persistence/alarm/Telecom identities.
- Prepare a tested hotfix that restores `MainActivity` as the sole launcher and routes release notifications back to it.
- Do not rely on downgrading an installed Play Store APK as the rollback mechanism; Android/Play version rules make that unreliable.
- Do not remove the legacy implementation until the native-primary release has completed its acceptance window and a separate retirement proposal is approved.

## Explicit approval boundary

This proposal does **not** authorize:
- Editing the main/release manifest to switch the launcher.
- Changing release reminder notification targets.
- Signing or publishing an APK/AAB.
- Merging this or earlier draft PRs.
- Deleting MainActivity, WebView, React assets, the bridge or legacy compatibility code.

Those actions require a separate explicit approval after the hard blockers are closed.

## Current gate status

- [x] 3.9.6 debug and unsigned release CI passed.
- [x] 3.9.6 merged release-manifest assertions passed.
- [ ] 3.9.5 Native Host physical-device checklist accepted.
- [ ] 3.9.6 readiness report accepted by owner.
- [ ] Native feature end-to-end regression accepted.
- [ ] Remaining React/bridge callers dispositioned.
- [ ] Native UI fidelity reviewed and accepted.
- [ ] Rollback rehearsal completed.
- [ ] Explicit owner approval for implementation of production launcher cutover.

## Files and source records reviewed

- `docs/PHASE_3_9_4_BRIDGE_CAPABILITY_RETIREMENT_MATRIX.md`
- `docs/PHASE_3_9_5_REVERSIBLE_NATIVE_COMPOSE_HOST.md`
- `docs/PHASE_3_9_6_RELEASE_HOST_READINESS.md`
- `app/src/main/AndroidManifest.xml`
- `app/src/debug/AndroidManifest.xml`
- `app/src/main/java/com/pixel/callreminderprototype/platform/host/NativeComposeHostActivity.kt`
- `app/src/main/java/com/pixel/callreminderprototype/MainActivity.kt`
- `app/src/main/java/com/pixel/callreminderprototype/ReminderNotification.kt`
