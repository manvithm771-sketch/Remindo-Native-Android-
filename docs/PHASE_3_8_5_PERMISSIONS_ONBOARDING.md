# Phase 3.8.5 — Permissions and Onboarding Flow

## Scope

- Define an immutable permission status model for notifications, exact alarms, phone state and the Remindo Telecom calling account.
- Add a native onboarding ViewModel that owns the current permission snapshot and emits platform-action requests.
- Add a Compose permission setup screen with granted/needed states, action buttons and a continue gate.
- Add an Activity-scoped platform controller that reuses the existing PermissionCoordinator and TelecomAccountCoordinator.
- Keep the permission request codes, Android Settings actions and PhoneAccountHandle identity unchanged.

## Permission semantics

- Notifications are treated as available on Android versions before runtime notification permission exists.
- Exact alarms are treated as available before Android 12; Android 12+ uses AlarmManager.canScheduleExactAlarms().
- Phone state uses the existing READ_PHONE_STATE permission flow.
- Calling-account status is queried only through the existing Telecom status check, which safely reports false when permission is missing or Android denies access.
- Calling-account setup registers the existing managed PhoneAccount and opens Android Calling Accounts settings.
- Continue is enabled only when all four existing reminder-call capabilities are reported available.

## Architecture and compatibility

- Compose screen depends on the onboarding ViewModel and emits user intent; it does not call Android permission APIs directly.
- ViewModel owns no Activity, Context, JSON, TelecomManager, AlarmManager or SharedPreferences.
- Native platform controller is Activity-scoped and reuses existing permission and Telecom coordinators.
- No permission is requested automatically on screen entry; the user initiates each request.
- Location permission is intentionally not included here. City lookup is optional and the current CityLocationCoordinator is coupled to the WebView event contract; native city autofill is a separate integration decision.
- Production MainActivity/WebView, JavaScript bridge, original RemindoX repository, alarm scheduling, voice, and reminder-call behavior remain unchanged.
- First-run automatic routing through account setup and this permission screen is reserved for Phase 3.8.6.

## Validation

- Integrated debug APK build.
- Device test each permission action, return-from-Settings refresh, and the Continue gate.
