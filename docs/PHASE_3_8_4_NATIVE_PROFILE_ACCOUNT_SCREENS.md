# Phase 3.8.4 — Native Profile and Account Setup Screens

## Scope

- Add a native profile overview backed by the existing ProfileViewModel.
- Add a native account creation/edit form for name, phone number, email and city.
- Display the existing profile record without exposing persistence implementation details.
- Provide loading, error/retry, empty-profile and saved-profile UI states.
- Route profile and account setup through the native Compose navigation graph.
- Make Profile reachable from the native preview navigation so the feature can be device-tested.

## Behaviour and compatibility

- The screen uses ProfileViewModel and its ProfileRepository boundary; it does not access files, JSON, SharedPreferences or Android services.
- Phone input accepts up to ten numeric digits; the ViewModel remains authoritative for exact-length validation.
- Existing city-less legacy profiles can be opened and updated by supplying a city.
- Save and reload continue to use the existing local profile document and preserve createdAt.
- No cloud account, authentication provider, Firebase dependency or network request is introduced.
- No location permission request or automatic city lookup is added in this phase.
- Existing production MainActivity, WebView, JavaScript bridge and onboarding flow remain unchanged.
- The account setup screen is available from the native Profile screen; first-run onboarding integration is reserved for Phase 3.8.5–3.8.6.

## Validation

- GitHub Actions integrated debug APK build.
- Device test: open Profile, view existing/empty state, create profile, test validation, edit profile, relaunch and verify persistence.
