# Phase 4.4.3 — Native Location and Permission Host Boundary

## Status

Implementation committed on `phase-4.2-native-host-parity`. Native Compose onboarding now talks to Android permissions through a typed host contract rather than discovering and retaining an Activity or constructing the Activity-scoped permission controller in the navigation UI.

- Repository: `manvithm771-sketch/Remindo-Native-Android-`
- Pull request: #28 (draft, open, unmerged)
- Release launcher: unchanged (`MainActivity` / WebView)
- Legacy JavaScript permission and location bridge: unchanged
- No React, TypeScript, JavaScript, WebView or image assets deleted.

## Changes

### 1. Typed permission host boundary

Added `NativeOnboardingPermissionHost` with typed operations:

- Read `OnboardingPermissionStatus`.
- Request notification permission.
- Request phone-state permission.
- Open exact-alarm settings.
- Open Calling Accounts setup.

`NativeComposeHostActivity` implements the contract and owns the Activity-scoped `NativeOnboardingPermissionController`. The controller continues to delegate to the existing `PermissionCoordinator` and `TelecomAccountCoordinator`, preserving request codes, Android Settings intents, Telecom PhoneAccount identity and permission semantics.

### 2. Compose navigation no longer holds an Activity for permission setup

`RemindoNavHost` resolves `NativeOnboardingPermissionHost` from the current Context and uses only the typed interface for the onboarding gate and permissions screen. It no longer constructs `NativeOnboardingPermissionController` from an Activity.

Permission status continues to refresh only while the native host is RESUMED, every 1.2 seconds, so changes made in Android Settings are detected on return even on devices that do not deliver a reliable focus callback.

### 3. Location remains behind a separate typed host boundary

The native Account Setup screen already uses `CityLocationPermissionHost` and receives city/error callbacks directly. `NativeComposeHostActivity` implements that interface and routes request code 915 to `CityLocationPermissionController`. The controller resolves coarse location to a city and returns it to the Compose form; it does not dispatch WebView events.

The legacy `MainActivity` continues its separate JavaScript-event adapter for the still-active WebView host. No request-code or permission changes were made.

### 4. Permission completeness tests

Added five JVM tests for the typed permission-status contract: all capabilities granted and each required capability independently missing.

## Compatibility preserved

- `ACCESS_COARSE_LOCATION` and request code 915.
- Notification request code 913 and phone-state request code 914.
- Existing exact-alarm Settings action and fallback.
- Existing Calling Accounts registration and PhoneAccount handle.
- Existing permission completion rule: notifications + exact alarms + phone state + calling account.
- Manual city entry remains available when location is denied or unavailable.
- Permission checks resume after Settings return.
- Existing WebView bridge and custom-event behaviour remain intact.

## Validation

- [x] Compose onboarding uses a typed permission-host interface.
- [x] Native Activity owns Activity-scoped permission coordination.
- [x] Native Account Setup uses the typed city-location host callback.
- [x] Permission completion rule has unit-test coverage.
- [ ] CI Kotlin unit tests and debug APK build for this commit.
- [ ] CI API 35 instrumentation suite.
- [ ] Physical-device checks for notification permission, phone-state permission, exact-alarm Settings, Calling Accounts Settings, Settings-return refresh, coarse-location grant/denial and city detection.

Implementation is complete; automated and physical-device validation remain pending until the workflow and device checks are verified.

## Explicitly unchanged

- No change to `MainActivity` or `RemindoJavascriptBridge`.
- No bridge method removal or signature change.
- No production launcher or manifest cutover.
- No data schema, alarm, Telecom, TTS or feature UI redesign.
- No TypeScript/React/WebView removal.
- No image/resource deletion.
- No merge to destination `main`; original `RemindoX` remains untouched.
