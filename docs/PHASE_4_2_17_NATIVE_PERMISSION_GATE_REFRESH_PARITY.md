# Phase 4.2.17 — Native Permission Gate Refresh Parity

## Objective
Keep the native onboarding permission gate synchronized with Android permission and Telecom-account settings while the gate is visible.

## Gap identified
The legacy `PermissionsOnboardingView` refreshes permission state on WebView focus/pageshow and also polls every 1,200 ms while the gate is mounted. The native Compose screen refreshed on initial entry and Activity resume only. Some OEM settings flows may not reliably produce the expected focus/resume callback after returning from Telecom settings.

## Implementation
- Replaced the onboarding screen's one-shot resume observer with a lifecycle-aware refresh loop.
- While the Activity is in `RESUMED`, the native gate reads the current permission snapshot every 1,200 ms.
- `repeatOnLifecycle` cancels the loop when the screen is no longer resumed, so it does not poll in the background.
- The existing permission action handlers and Continue gating remain unchanged.

## File changed
- `app/src/main/java/com/pixel/callreminderprototype/core/navigation/RemindoNavHost.kt`

## Validation
- Implementation committed.
- CI validation is pending.
- Physical-device checks across notification, exact-alarm and Calling Accounts settings are pending.

## Boundaries preserved
- No permission definitions or request codes changed.
- No notification, alarm, Telecom, storage or scheduling contracts changed.
- No TypeScript, React, WebView, JavaScript bridge or generated frontend assets removed.
- No image assets removed.
- No launcher cutover, merge or destination-main changes.
- Original `RemindoX` remains untouched.

Phase 4.2.17 remains in progress until CI passes and settings-return behavior is verified on a physical Android device.
