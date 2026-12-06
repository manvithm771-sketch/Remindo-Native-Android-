# Phase 3.9.5 — Reversible Native Compose Host

## Objective

Provide a reusable Activity host capable of running the existing native Compose application shell, while retaining the current WebView MainActivity as the only release launcher.

## Implementation

- Added `platform/host/NativeComposeHostActivity.kt` in the main source set.
- The host delegates app-wide startup and resume work to `RemindoHostLifecycle`.
- It installs the existing `RemindoAppShell` and its Compose Navigation graph.
- It implements `CityLocationPermissionHost` and forwards location permission results to the existing `CityLocationPermissionController`.
- It reads the validated `NativeNotificationRoute` destination contract; invalid/missing destinations fall back to the onboarding gate.
- It retains the native host's current status/navigation bar presentation.
- Refactored debug-only `NativePreviewActivity` into a minimal subclass of `NativeComposeHostActivity`.
- Renamed the debug launcher label to **Remindo Native Host** for clearer device testing.

## Release and rollback boundary

- The main manifest is unchanged: `.MainActivity` remains the only release MAIN/LAUNCHER Activity.
- `NativeComposeHostActivity` is not registered as a release launcher or exported entry point.
- The debug manifest alone registers `NativePreviewActivity` as an additional launcher.
- The normal Remindo icon continues to launch the existing WebView app.
- The debug native host remains independently launchable for regression testing.
- Reminder notifications in debug builds continue to target `NativePreviewActivity`, which inherits the shared native host implementation. Release notification taps continue to target `MainActivity`.
- WebView, React assets, JavaScript bridge, local stores, alarm identities, Telecom account/service identity, notification channel/IDs, permission request codes and existing speech coordinators are unchanged.

## Device acceptance checklist

1. Install the debug APK and verify both launcher entries are present.
2. Open **Remindo** and confirm it still launches the original WebView UI.
3. Open **Remindo Native Host** and confirm the Compose onboarding gate launches.
4. Complete or pass the existing account/permission onboarding paths.
5. Navigate between Reminders, To-do, Automation, Weather and Profile.
6. Use native Account Setup city lookup and verify manual city entry remains available.
7. Tap a reminder notification and confirm it opens the native Reminders destination in the debug host.
8. Confirm reminders and automation alarms restore after returning to the app.
9. Confirm reminder-call presentation and speech still work.
10. Confirm release manifest inspection still shows MainActivity as the only launcher.

## Exit criteria

- [x] Reusable main-source Compose host implemented.
- [x] Debug-only reversible launcher entry delegates to the reusable host.
- [x] Release launcher and notification target remain unchanged.
- [x] Integrated debug APK CI succeeds on this branch (run 47586811881).
- [ ] Physical-device checklist passes.
