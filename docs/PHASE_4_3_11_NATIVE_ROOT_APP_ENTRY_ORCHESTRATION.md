# Phase 4.3.11 — Native Root App Entry Orchestration

## Objective

Extract the native first-run root routing decision from the Compose navigation graph into a deterministic Kotlin policy. This migrates a bounded portion of the root React App.tsx orchestration without duplicating persistence or platform permission ownership.

## Implementation

- Added `core/navigation/NativeAppEntryPolicy.kt`.
- The policy resolves the first-run state into WAIT, ACCOUNT_SETUP, PERMISSIONS or HOME.
- Updated the onboarding gate in `RemindoNavHost.kt` to use the policy before performing navigation.
- Profile loading errors continue to wait rather than being misclassified as a missing profile; the existing retry action remains available.
- A missing profile or blank city routes to account setup.
- A valid profile waits if the native permission controller is unavailable.
- A valid profile with incomplete permissions routes to the permission screen.
- A valid profile with complete permissions routes to the native reminders root.

## Tests

Added six JVM tests covering:
- Profile still loading.
- Missing profile.
- Existing profile with blank city.
- Permission controller unavailable.
- Incomplete permissions.
- Completed onboarding.

## Scope boundaries

- This does not migrate all root React state, feature data ownership, toast/call overlays, or every screen transition.
- It does not replace the production WebView launcher or remove React/TypeScript/JavaScript.
- No persistence schema, permission request, navigation route, screen UI, reminder schedule or alarm behavior was intentionally changed.
- No assets were deleted.
- Original RemindoX and destination main were not modified; PR #28 remains the working draft.

## Validation

The JVM tests have been added but require CI execution. Physical-device onboarding acceptance remains outstanding. Do not mark this milestone fully validated until the branch CI result is inspected.
