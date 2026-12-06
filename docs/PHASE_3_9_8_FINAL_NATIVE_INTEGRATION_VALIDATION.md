# Phase 3.9.8 — Final Native Integration Validation

## Status

**Implementation and CI validation in progress.** This phase closes source-level integration checks and defines the final owner regression evidence required before production cutover. It does not switch the production launcher or retire WebView.

## Confirmed input from the owner

The owner reported that the Phase 3.9.5 Native Host APK works successfully on their physical device. This closes the previously pending Phase 3.9.5 device checklist at the owner-confirmation level.

This report does not infer that every feature, migration, alarm edge case, Telecom lifecycle, bridge caller or rollback scenario has separately passed.

## Objectives

1. Verify the 23-method JavaScript bridge contract has not drifted.
2. Verify required native host, lifecycle, feature-store and platform-owner source files remain present.
3. Keep the current release entry point and compatibility architecture unchanged.
4. Add a repeatable CI source-contract check and execute the available Android unit-test task.
5. Consolidate the remaining end-to-end device regression and rollback acceptance evidence.

## Source-level validation added in this phase

The script scripts/verify_native_integration_contracts.py checks:
- The exact expected set of 23 @JavascriptInterface methods.
- No unexpected bridge method was added and no expected method disappeared.
- Required native host, lifecycle, Telecom, TTS and feature-store source files remain present.
- The main manifest still declares MainActivity, the Telecom connection service and all three alarm receivers.
- The native host is not registered in the main manifest by this phase.

The existing merged-release-manifest verifier remains the authority for release variant launcher assertions. The new script is a source-level guard, not a substitute for merged-manifest validation or physical testing.

## Automated validation

The phase CI workflow is configured to:
- Build the React/Vite frontend.
- Run the native integration source-contract verifier.
- Run Gradle testDebugUnitTest.
- Build and upload the integrated debug APK.

Repository inspection at phase start found no app/src/test or app/src/androidTest source tree. Therefore a successful Gradle unit-test task may report that there are no tests to execute; it must not be described as comprehensive automated feature coverage. The current phase does not invent test coverage.

## End-to-end acceptance matrix

| Area | Required evidence | Status |
|---|---|---|
| Native host launch and onboarding | Owner confirmed Phase 3.9.5 device checklist | Accepted by owner |
| Reminders | Create/edit/enable/disable/delete; recurrence; alarm restoration; notification tap | Pending explicit regression evidence |
| To-do | Create/edit/complete/reopen; due-date classification; calendar/progress consistency; persistence after restart | Pending |
| Automation | Auto/Tablets/Hydration create/edit/enable/disable/delete; category payload and alarm restoration | Pending |
| Weather | City/language/enabled settings; forecast; daily 08:00 alarm; disable/cancel; offline startup | Pending |
| Profile and migration | New profile save/edit; legacy SharedPreferences migration; city-less legacy account handling | Pending |
| Permissions and location | Notification, phone state, exact alarm, Telecom account, coarse location; denial/manual city path | Native Host launch path accepted; full matrix pending |
| Telecom and speech | Call presentation, answer lifecycle, speech content, stop/cleanup, return to app | Pending explicit regression evidence |
| Alarm lifecycle | Boot, time change/time zone, package replacement, app resume; no duplicate alarms | Pending |
| Data compatibility | Existing JSON records, SharedPreferences keys, install identity, IDs and timestamps preserved | Source contract retained; migration regression pending |
| Bridge closure | All React callers mapped to native replacement or retained compatibility owner | Inventory exists; final owner disposition pending |
| Rollback | Demonstrated tested route to previous launcher/release without data loss | Pending |

## Bridge dependency disposition

The 3.9.4 matrix remains the source of truth for all 23 methods. Until React screens are removed from the release build:
- Keep storage/profile/permission bridge adapters used by React.
- Keep city lookup and status-bar adapters used by React onboarding and screen styling.
- Keep requestIncomingCall while React call scheduling still invokes it.
- Keep speakText and stopSpeech while the React reminder speech service and incoming-call overlay use them.
- Do not independently remove testWeatherCall until diagnostic/product use is explicitly ruled out.
- Do not delete WebView, React assets, Vite build dependency, MainActivity or the bridge in this phase.

## Rollback rehearsal protocol

Before production cutover is authorized, the owner and implementation must establish:
1. The exact last-known-good production release artifact/version.
2. A reviewed hybrid-release rollback build that restores MainActivity as the sole launcher.
3. Notification routing back to MainActivity in the rollback build.
4. Confirmation that application ID, local JSON/SharedPreferences, install identity, alarm PendingIntent identities, receiver/service names, Telecom PhoneAccount identity and notification identifiers remain unchanged.
5. A physical-device rehearsal using a test installation and representative existing local data.
6. A written result showing the legacy host can be restored without relying on Play Store APK downgrade.

No release signing credentials are to be added to the repository. No publishing action is part of this phase.

## Explicit safety boundaries

- No runtime feature code or Android manifest changes are intended in this phase.
- No production launcher or release notification target changes.
- No WebView, React, JavaScript bridge or legacy storage deletion.
- No schema migration or new persistence layer.
- No merge to destination main.
- Original RemindoX is strictly off-limits and must not be inspected or modified.

## Exit criteria

- [ ] Static bridge/native-owner contract verifier passes in CI.
- [ ] Gradle unit-test task completes successfully; actual test count is reported accurately.
- [ ] Integrated debug APK build and artifact upload pass.
- [ ] Owner completes the remaining feature/notification/Telecom/data regression matrix.
- [ ] Remaining React bridge callers receive an explicit keep/replace/retire disposition.
- [ ] Rollback rehearsal evidence is recorded.
- [ ] Owner accepts the final integration report.
- [ ] Separate explicit approval is obtained before any production launcher implementation.
