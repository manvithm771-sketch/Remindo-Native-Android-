# Phase 4.2.14 — Native App Orchestration Migration

## Scope

Move app-root responsibilities that were still implicit in the React `App.tsx` into native Kotlin/Compose ownership, without changing the release launcher or deleting the compatibility frontend.

Working branch: `phase-4.2-native-host-parity`

## Implemented in this increment

### 1. Native application session coordinator

Added `core/session/AppSessionCoordinator.kt`.

- Coordinates profile and weather feature repositories without moving persistence ownership out of those repositories.
- Restores the original account-creation behavior: after profile save, copy the saved profile city into Weather settings.
- Preserves existing Weather language and enabled preference.
- Does not overwrite Weather settings when no profile exists or a legacy profile has a blank city.
- Uses the existing Weather repository save path, which also applies the established weather alarm scheduling/cancellation rule.

Added JVM tests in `AppSessionCoordinatorTest.kt` for:
- Updating the weather city while preserving language and enabled state.
- Leaving Weather settings unchanged when the profile city is blank.

### 2. Home route parity

Updated `RemindoNavHost.kt`:
- `RemindoDestination.Home` now renders the native Reminder Home screen instead of the generic destination placeholder.
- Add, calendar and reminder-detail navigation use the existing native reminder ViewModel and routes.
- The Home route is excluded from the generic placeholder destination loop.

Updated `RemindoAppShell.kt`:
- Home is classified as a reminder root route.
- It receives the reminder background and reminder-root bottom navigation behavior, rather than the generic dark route treatment.

### 3. Foreground reminder refresh

Updated `ReminderEventEffect` in `RemindoNavHost.kt`:
- Observes the Compose host lifecycle.
- Refreshes the reminder repository on `ON_RESUME`.
- Replaces the old React root's focus/pageshow/visibility refresh responsibility for the native reminder feature.
- This is important because Android Telecom can complete a reminder while the app is backgrounded.

### 4. Profile-to-weather session synchronization

Both initial account setup and profile editing now invoke `AppSessionCoordinator.synchronizeWeatherCityFromProfile()` after a successful profile save. Navigation continues even if synchronization fails, and the user receives a warning.

## Files changed

- `app/src/main/java/com/pixel/callreminderprototype/core/session/AppSessionCoordinator.kt` — new
- `app/src/test/java/com/pixel/callreminderprototype/core/session/AppSessionCoordinatorTest.kt` — new
- `app/src/main/java/com/pixel/callreminderprototype/core/navigation/RemindoNavHost.kt`
- `app/src/main/java/com/pixel/callreminderprototype/core/navigation/RemindoAppShell.kt`

## Verification status

- GitHub Actions builds were triggered for these commits.
- The latest observed workflow runs had completed frontend build and were still preparing the Gradle wrapper; Android compile, JVM test and instrumentation results were not yet available at the time of this report.
- No claim of successful compilation or passing tests is made until those workflow steps complete.
- No physical-device test has been performed or confirmed.

## Remaining 4.2.14 work

- Complete a responsibility-by-responsibility comparison of every remaining `App.tsx` state transition and callback against native Compose/navigation/ViewModel behavior.
- Verify onboarding gate behavior for missing profile, migrated legacy profile, blank city, permission denial, Settings return and app resume.
- Verify status-bar color mapping and toast/event behavior against the old root.
- Verify all root navigation and back-stack transitions, including notification/deep-link entry.
- Move any remaining React-root-owned behavior that is still required by native runtime into Kotlin.
- Confirm all changes through CI and device acceptance before marking 4.2.14 complete.

## Safety boundaries

- Production launcher remains `MainActivity`; no launcher cutover was made.
- WebView, JavaScript bridge, React, TypeScript, generated bundles and assets remain intact.
- No alarms, Telecom identity, notification, permissions or existing persisted key names were removed or renamed.
- No changes were made to the original `RemindoX` repository.
- No merge to destination `main` was performed.
