# Phase 4.2.14 — Native App Orchestration Migration

## Status

**Implementation and source-level parity review complete.** Automated validation is partially complete: the React frontend build and Android debug JVM unit-test task passed on the current branch head; API 35 instrumentation is still running. Physical-device acceptance remains an owner test and is not claimed here.

Working branch: `phase-4.2-native-host-parity`  
Draft PR: #28 — no merge or production launcher change.

## Objective

Move the React `App.tsx` root responsibilities that belong to the native application into Kotlin/Jetpack Compose, preserving existing feature repositories, platform contracts and the release rollback boundary.

## Responsibility-by-responsibility migration

| Legacy `App.tsx` responsibility | Native owner | Parity result |
|---|---|---|
| Initial account/profile load | `ProfileViewModel`, `ProfileRepository`, `OnboardingGate` route | Native gate loads the persisted profile; missing profile or blank city routes to account setup |
| Initial permission gate | `NativeOnboardingPermissionController`, `OnboardingViewModel`, `OnboardingPermissionsScreen` | Native host reads the same required notification, exact-alarm, phone-state and calling-account status; incomplete setup routes to permissions |
| Permission refresh on focus/pageshow/custom event | Lifecycle observer in the native permissions route | Reads permission state on initial entry and each `ON_RESUME`, including return from Android Settings |
| Profile creation/edit side effect | `AppSessionCoordinator` | After successful profile save, copies the saved city into Weather settings while preserving Weather language and enabled state; blank/missing city does not overwrite settings |
| Reminder state and screen selection | `ReminderViewModel`, `ReminderRepository`, `RemindoNavHost` | Home, list alias, detail, editor and calendar are native routes backed by the shared reminder ViewModel |
| Reminder persistence refresh after Telecom call | `ReminderEventEffect` lifecycle observer | Refreshes reminder state on `ON_RESUME` |
| To-do state and actions | `TodoViewModel` and native To-do routes | List, editor, calendar and progress route to native screens; completion/missed rules remain in the native feature owner |
| Automation state and actions | `AutomationViewModel` and native Automation routes | Automation overview, categories and item editor use the shared native ViewModel/repository |
| Weather settings and weather automations | `WeatherViewModel`, `AutomationViewModel`, `WeatherRepository` | Weather screen and weather automation editor use native state and repository owners |
| Incoming reminder call request / overlay | Android Telecom `ReminderConnectionService`, notification and speech controllers | Android call path is authoritative; React's browser overlay remains only as legacy fallback until frontend retirement |
| Toast messages | Native feature event collectors in `RemindoNavHost` | Feature ViewModel messages are surfaced through Android Toast |
| Bottom-tab selection and root navigation | `RemindoAppShell`, `RemindoDestination` | Native navigation owns Reminder, Automation, To-do and Profile destinations; root selection is handled by Compose Navigation |
| Page-specific status-bar colour | `NativeSystemBarPolicy` and `ApplyNativeSystemBarStyle` | Calendar black, Automation editor mint, Weather pale mint and default tan mappings are applied by route |
| App startup/resume platform work | `RemindoHostLifecycle` | Shared initialization and persisted reminder/automation alarm restoration remain native |

## Implementation delivered

- Added `core/session/AppSessionCoordinator.kt`.
- Added `AppSessionCoordinatorTest.kt` covering profile-city synchronization and the blank-city guard.
- Wired profile save in both onboarding account setup and profile editing to the session coordinator.
- Routed the native Home destination to `ReminderHomeScreen`, with add/calendar/detail navigation and reminder-root shell treatment.
- Added reminder repository refresh on lifecycle `ON_RESUME`.
- Confirmed native permission state is refreshed on permission-screen entry and lifecycle resume.
- Reviewed root status-bar policy and its JVM tests.
- Reviewed notification destination validation and debug Compose host entry. Release notification/launcher behavior remains unchanged.

## Automated verification

Current branch head at the time of the check: `965c2afa92da7b7968f3f60490ef9d0848b518f5`.

GitHub Actions run: https://github.com/manvithm771-sketch/Remindo-Native-Android-/actions/runs/47674561760

- React frontend build: **passed**.
- Android debug JVM unit-test task: **passed**.
- API 35 emulator instrumentation: **in progress** at last check; not counted as passed.
- Debug APK and unsigned release readiness tasks: waiting behind instrumentation in the workflow.
- Physical-device acceptance: **not performed/confirmed**.

The CI job-log download endpoint did not return a usable log artifact during this check, so no instrumentation result is inferred.

## Acceptance still required outside this implementation

Run the native preview on a physical Android device and verify:
1. Fresh install with no profile opens account setup.
2. Saving an account routes to the permission gate and synchronizes the city into Weather settings.
3. Denying a required permission keeps the permission gate visible; granting it in Android Settings and returning refreshes the gate state.
4. Existing profile with permissions already granted enters Reminder Home.
5. Editing the profile city updates Weather settings without resetting its language/enabled preference.
6. Reminder Home add, calendar, detail, edit, delete and back navigation work.
7. Reminder state refreshes after returning from a Telecom reminder call.
8. To-do and Automation root tabs navigate to their native screens.
9. Status-bar colours match the documented route policy.
10. Reminder notification tap opens the native Reminders route in the debug preview.

## Explicit boundaries

- Release launcher remains `MainActivity` and continues to load the existing WebView frontend.
- No TypeScript, React, JavaScript bridge, WebView or generated `assets/www` files were deleted.
- No notification routing, Telecom identity, alarm identity, permission contract, TTS contract or persistence schema was changed.
- No image/resource cleanup, signing, publishing, PR merge or destination-`main` change was performed.
- Original `RemindoX` remains strictly off-limits.

**4.2.14 implementation is complete.** The pending emulator instrumentation result and owner physical-device acceptance are validation gates, not claims of success. Continue to 4.2.15 only after those gates are reviewed; do not remove the compatibility frontend as part of this phase.
