# Phase 3.9.3 — Native Notification, Permission and Location Routing Parity

## Status

- [x] Notification tap destination contract added and validated against known native routes.
- [x] Debug reminder notifications route to the Compose Reminders destination.
- [x] Release reminder notifications continue to target production MainActivity.
- [x] Permission result handling remains Activity-owned and native onboarding refreshes status on resume.
- [x] City lookup separated from WebView event delivery.
- [x] Native account setup can request coarse location and populate the city field.
- [x] Legacy WebView city-detected/city-error event contract retained.
- [x] Existing permission request codes 913, 914 and 915 preserved.
- [ ] Integrated debug APK build succeeds.
- [ ] Owner device-tests notification taps, permission return paths and city lookup.

## Notification routing

- Added `platform/notification/NativeNotificationRoute.kt`.
- Only the known Reminders root route is accepted from the notification extra; unknown values are ignored.
- In a debuggable APK, reminder notifications target the debug-only `NativePreviewActivity` and carry the validated Reminders destination.
- In a release APK, reminder notifications still target `MainActivity`. The production launcher and release notification path are not switched in this phase.
- The existing notification channel, notification ID, PendingIntent request-code derivation, title/message, auto-cancel behaviour and reminder key remain unchanged.
- `RemindoAppShell` and `RemindoNavHost` now accept an initial destination while retaining OnboardingGate as the default.

## Permission routing

- Existing `PermissionCoordinator` and `NativeOnboardingPermissionController` remain authoritative.
- Runtime notification and phone-state prompts still use request codes 913 and 914.
- Exact-alarm and calling-account Settings intents remain unchanged.
- The Compose onboarding permissions screen continues to refresh the status when its lifecycle returns to ON_RESUME after permission prompts or Android Settings.
- Location permission continues to use request code 915 and `ACCESS_COARSE_LOCATION`.

## Location routing

- `CityLocationCoordinator` now performs location-to-city resolution and reports results only through callbacks. It no longer imports or calls WebView.
- `CityLocationPermissionController` owns the Activity permission request and forwards the result to the location resolver.
- `CityLocationPermissionHost` is the host boundary used by account setup.
- Both MainActivity and the debug NativePreviewActivity implement that boundary.
- Native account setup now exposes a **Use current location** action. A successful lookup fills the city field; an error is shown while manual city entry remains available.
- The existing district-first reverse-geocoding fallback order is preserved: sub-administrative area, locality, sub-locality, then administrative area.
- MainActivity continues translating the callback into the exact legacy WebView events `remindo-city-detected` and `remindo-city-error`, so the React frontend contract is retained.

## Compatibility invariants

- Application ID, package namespace and main launcher unchanged.
- MainActivity remains the production MAIN/LAUNCHER Activity.
- NativePreviewActivity remains debug-only.
- Release notifications still target MainActivity; debug notifications target NativePreviewActivity only in debuggable builds.
- Notification channel ID `remindo_reminder_alerts`, notification identity, PendingIntent request-code derivation and reminder keys unchanged.
- Permission request codes 913, 914 and 915 unchanged.
- Permission coordinator Settings actions and Telecom PhoneAccount component/ID unchanged.
- Coarse-location permission unchanged; no fine/background location permission added.
- Location city fallback order and legacy WebView event names unchanged.
- No profile schema, local storage, alarm, call, TTS or reminder wording changes.
- WebView, React assets and JavaScript bridge are retained.
- Original RemindoX and destination `main` remain untouched.

## Device acceptance checklist

1. Tap a reminder notification in the debug APK; Native Preview should open directly on the native Reminders screen.
2. Launch the normal Remindo icon; it should still open the original WebView app.
3. In native account setup, request current location, grant coarse permission and confirm the detected city fills the city field.
4. Deny location permission and confirm a clear error appears while manual city entry still works.
5. Return from notification permission, phone-state permission, exact-alarm settings and calling-account settings; verify the native permission screen refreshes each status.
6. Verify reminder notifications still appear and reminder calls/TTS are unaffected.
7. Confirm release manifest/launcher and release notification target remain unchanged.
