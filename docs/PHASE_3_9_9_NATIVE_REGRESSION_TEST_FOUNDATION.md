# Phase 3.9.9 — Native Regression Test Foundation

## Objective

Turn the previously empty Android local-test task into a real regression safety net for deterministic native business rules. This phase adds JVM unit tests for pure policy/date/message-building code and makes CI execute them on the dedicated branch.

This is a test-only foundation. It does not change runtime behavior, persisted data, Android manifests, alarms, notification routing, production launcher, WebView or React integration.

## Why this phase exists

Phase 3.9.8 confirmed that Gradle's `testDebugUnitTest` task passed but the repository had no `app/src/test` or `app/src/androidTest` source tree. A green empty test task is not meaningful behavioral coverage. Phase 3.9.9 addresses that specific gap without pretending that JVM tests replace physical-device testing.

## Test dependency

- Add JUnit 4.13.2 as an app module `testImplementation` dependency.
- Keep tests in `app/src/test/java`; do not add test-only dependencies to the shipped APK runtime.
- Reuse the existing Gradle `testDebugUnitTest` task.

## Regression tests added

| Test class | Coverage |
|---|---|
| `ReminderSpeechMessageFactoryTest` | Greeting boundaries at 04:59, 05:00, 11:59, 12:00, 15:29, 15:30, 16:30, 20:29 and 20:30; custom speech override and title fallback |
| `AutomationSpeechMessageFactoryTest` | Auto subtitle/title fallback; tablet meal timing and name; hydration quantity and empty-quantity fallback |
| `WeatherReportPolicyTest` | 12-hour time formatting; weather condition mapping; hourly-summary priority and six-slot boundary |
| `TodoDateUtilsTest` | Local start-of-day normalization; date key/display formatting; UTC date-picker selection converted to local noon |

Total authored test methods: **11**.

## CI integration

The build workflow now:
- Triggers on pushes to `phase-3.9.9-native-regression-test-foundation`.
- Runs the existing native integration source-contract verifier.
- Runs `./gradlew --no-daemon --stacktrace testDebugUnitTest` on both the 3.9.8 and 3.9.9 validation branches.
- Builds and uploads the integrated debug APK as before.

The unsigned release verification job remains scoped to the 3.9.6 and 3.9.8 readiness branches; 3.9.9 makes no release-host or manifest changes.

## Explicit test limitations

These tests exercise pure JVM-compatible logic only. They do not prove:
- Android Context/SharedPreferences/AtomicFile persistence or legacy migration.
- AlarmManager scheduling, boot/time-change restoration or duplicate prevention.
- Notification delivery and tap routing.
- Telecom call presentation, answer/disconnect lifecycle or TTS playback.
- Permission prompts, location providers or Activity lifecycle.
- Compose rendering, navigation behavior or visual parity.
- Cross-feature end-to-end behavior on the user's phone.

Those remain in the Phase 3.9.8 physical regression matrix and later instrumentation/device-validation work. Do not claim Android integration or end-to-end coverage from these JVM tests.

## Safety boundaries

- No runtime application source changes.
- No production manifest or launcher changes.
- No notification target, alarm identity, Telecom identity or persistence schema changes.
- No WebView, React assets, bridge methods or legacy storage removal.
- No signing, publishing or merge to destination `main`.
- Original RemindoX remains strictly off-limits and must not be inspected or modified.

## Exit criteria

- [x] Add JUnit dependency without adding it to the runtime APK.
- [x] Add deterministic JVM tests for reminder speech windows and fallback.
- [x] Add deterministic JVM tests for Auto/Tablets/Hydration speech policy.
- [x] Add deterministic JVM tests for weather formatting/classification/summary policy.
- [x] Add deterministic JVM tests for To-do date normalization and conversion.
- [x] Add branch-scoped CI execution for source-contract and JVM regression tests.
- [ ] CI run on the final 3.9.9 head passes with all test cases executed and count recorded.
- [ ] Review failures, if any, and correct tests or implementation only when evidence establishes the expected behavior.

**Phase disposition:** Test foundation authored; final validation awaits the new branch's GitHub Actions result. This phase does not close Phase 3.9.8's owner-controlled physical regression or rollback gates.
