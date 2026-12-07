# Phase 3.8.6 — Connect Native Onboarding to App Navigation

## Objective

Make the debug-only native Compose app shell enter the correct first-run flow automatically, using the existing local profile and permission coordinators. Production MainActivity remains on the existing WebView until the later native integration review.

## Startup decision sequence

1. Open the local profile through ProfileViewModel/ProfileRepository.
2. If no profile exists, or a migrated legacy profile has a blank city, route to native account setup.
3. After account setup is saved, route to the native permission screen.
4. If a profile already exists, inspect the existing Android permission status.
5. If any required permission/calling-account capability is missing, route to permission setup.
6. If profile and all required permission capabilities are available, open the native Reminders destination.
7. After first-run permission setup is complete, clear the onboarding back stack and enter Reminders.

## Compatibility and safeguards

- The gate reads the same local profile repository and the same existing PermissionCoordinator/TelecomAccountCoordinator adapter.
- Legacy profile records with no city are directed to account setup so the user can complete that required field.
- No new onboarding-completed preference, account ID, database, cloud service or duplicate permission system is introduced.
- The four existing permission requirements remain notifications, exact alarms, phone state and Telecom calling account.
- User-initiated permission prompts and Android Settings actions remain unchanged.
- Native onboarding is connected only to the debug NativePreviewActivity's Compose shell in this phase.
- Production MainActivity, WebView, JavaScript bridge, original RemindoX repository, manifest identities, alarm scheduling, voice and Telecom call delivery remain unchanged.
- Existing users can still open Profile and review permissions after entering the native app.

## Validation

- Integrated debug APK build for Phases 3.8.5–3.8.6.
- Fresh-install path: account setup → permission setup → Reminders.
- Existing-profile path: permission check → Reminders or permission setup as appropriate.
- Legacy profile path: blank city → account completion → permission setup.
- Relaunch path: completed setup should enter Reminders directly.
- Manual Profile → Review permissions path should return to Profile after review.
