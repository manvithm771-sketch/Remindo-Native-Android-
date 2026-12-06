# Phase 4.2.16 — Native Root Navigation Parity

## Objective
Keep the native Compose root navigation consistent across the three primary product areas: Reminder, Automation and To-do.

## Gap identified
The native shell routed Reminder and To-do root destinations through the shared custom bottom navigation, but the Automation root destination fell through to a separate generic Material navigation bar. This made the primary navigation presentation inconsistent when entering Automation.

## Implementation
- Added `NativeNavigationPolicy` as a pure route-to-root-selection policy.
- Home and Reminders select the Reminder root.
- Automation selects the Automation root.
- To-do selects the To-do root.
- Nested, weather and unknown destinations do not select a primary root tab.
- Updated `RemindoAppShell` to use the shared custom root navigation for all three primary roots.
- Added JVM tests covering each root selection and nested/unknown route behavior.

## Files changed
- `app/src/main/java/com/pixel/callreminderprototype/core/navigation/NativeNavigationPolicy.kt`
- `app/src/main/java/com/pixel/callreminderprototype/core/navigation/RemindoAppShell.kt`
- `app/src/test/java/com/pixel/callreminderprototype/core/navigation/NativeNavigationPolicyTest.kt`

## Validation
- Source changes and test cases are committed.
- CI validation for this change is pending.
- Physical-device visual acceptance is not yet performed.

## Boundaries preserved
- No production launcher cutover.
- No TypeScript, React, WebView, JavaScript bridge or generated frontend assets removed.
- No PNG/JPG asset cleanup.
- No persistence, reminder scheduling, notification or Telecom contracts changed.
- No merge or destination-main changes.
- Original `RemindoX` remains strictly untouched.

Phase 4.2.16 remains in progress until CI passes and the native navigation is checked on a physical device.
