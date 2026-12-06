# Phase 3.9.10 — Final Phase 3 Integration and Release-Readiness Acceptance

## Status

**Implementation complete; final CI validation is being rerun after correcting the emulator runner configuration.** This is the final planned engineering phase in the 3.9 integration sequence. It strengthens validation of Android-backed persistence and migration contracts, then performs a final debug/release build and manifest audit. It does not authorize a production launcher cutover or close owner-controlled physical-device gates by inference.

## Baseline carried forward

Phase 3.9.9 CI run **47638987757** completed successfully:
- React/Vite build passed.
- Native integration source-contract verifier passed.
- Gradle testDebugUnitTest passed.
- Debug APK build and upload passed.
- Debug APK artifact: 24,381,701 bytes; artifact ID 15983057755; expires 20 December 2026.
- The source contains 11 authored JVM test methods. The available job log confirms the test task succeeded but does not print a distinct executed-test count.

[3.9.9 successful workflow](https://github.com/manvithm771-sketch/Remindo-Native-Android-/actions/runs/47638987757)

## Objectives

1. Add Android instrumentation coverage that runs against a real Android runtime rather than the local JVM.
2. Verify AtomicFile-backed JSON document read/write behavior.
3. Verify legacy SharedPreferences import for Reminders, To-do, Automations and Profile.
4. Verify compatibility invariants: record IDs, timestamps, optional fields, profile city behavior and durable-store precedence after migration.
5. Execute JVM tests and instrumentation tests in CI.
6. Build the integrated debug APK and unsigned release verification APK.
7. Re-run source-contract and merged release-manifest checks on the final branch.
8. Publish a final evidence-based Phase 3 status report, clearly separating CI evidence from owner/device acceptance.

## Android instrumentation tests added

Test runner: androidx.test.runner.AndroidJUnitRunner.

Test-only dependencies:
- androidx.test:runner:1.6.2
- androidx.test:core-ktx:1.6.1
- androidx.test.ext:junit:1.2.1

| Test class | Test methods | Coverage |
|---|---:|---|
| DurableJsonStoreInstrumentedTest | 2 | Missing-file fallback; AtomicFile document creation, overwrite and readback |
| ReminderStoreMigrationInstrumentedTest | 1 | Legacy SharedPreferences import; optional reminder fields; durable data takes precedence after first import |
| TodoStoreMigrationInstrumentedTest | 1 | Legacy To-do import; ID, completion, created timestamp, due timestamp and missed state |
| AutomationStoreMigrationInstrumentedTest | 1 | Legacy automation import; category, subtitle, meal timing, time, start timestamp and daily schedule normalization |
| ProfileRepositoryMigrationInstrumentedTest | 1 | Legacy account import; trimmed name, phone, normalized email, blank legacy city and preserved creation timestamp; durable record precedence |

Total authored instrumentation methods: **6**. Together with the 11 JVM test methods from 3.9.9, the source suite contains **17 authored test methods** before execution evidence is collected.

Each test clears its app-local test preferences and remindo-data directory before and after execution. Tests avoid scheduling alarms or starting Telecom calls; they do not alter production records on the user's phone.

## CI validation added

On phase-3.9.10-final-integration-acceptance, CI is configured to:
- Build the React/Vite frontend.
- Run the native integration source-contract verifier.
- Run testDebugUnitTest.
- Boot an API 35 Google APIs x86_64 emulator and run connectedDebugAndroidTest.
- Upload Android instrumentation reports even when the emulator test step fails.
- Build and upload the debug APK.
- Build the unsigned release APK.
- Verify the merged release manifest and rollback boundary.
- Upload the unsigned release verification APK.

The CI job timeout is increased to 50 minutes to accommodate emulator boot and test execution. The first 3.9.10 run (`47639949665`) confirmed that the emulator process exited before registering with ADB: the runner had disabled hardware acceleration, while the emulator explicitly rejected software CPU emulation unless `ANDROID_I_WANT_MY_TCG=yes` was set. This was an emulator infrastructure/configuration failure; the six instrumentation methods did not execute. The workflow was corrected to set that documented TCG opt-in and to continue collecting debug/release build evidence even if instrumentation fails; the job is still marked failed at the end when instrumentation does not pass. These are validation artifacts only; the release APK is unsigned and is not publishable as a Play Store release.

## Acceptance limits

Passing emulator tests would establish only the Android-backed storage and migration scenarios named above. They do not prove:
- AlarmManager delivery, exact-alarm permission flows, reboot/time-zone restoration or duplicate prevention.
- Notification delivery/tap routing across cold start and existing task stacks.
- Telecom account registration, incoming-call UI, answer/disconnect lifecycle or real TTS playback.
- Runtime permission denial/regrant, location provider behavior or physical device OEM restrictions.
- Compose visual fidelity, accessibility, navigation under real user interaction or UI parity.
- Full cross-feature end-to-end behavior on the user's phone.

The Phase 3.9.8 physical acceptance matrix, bridge disposition and rollback rehearsal remain owner-controlled gates. CI must not mark those gates complete.

## Explicit safety boundaries

- No production runtime feature behavior is intentionally changed.
- No main/release manifest launcher change.
- No notification target, alarm identity, Telecom identity, permission request code or persistence schema change.
- No WebView, React asset, JavaScript bridge, MainActivity or legacy storage removal.
- No signing credentials, signing configuration or publishing.
- No merge to destination main.
- Original RemindoX remains strictly off-limits and must not be inspected or modified.

## Exit criteria

- [x] Add AndroidJUnitRunner and test-only AndroidX instrumentation dependencies.
- [x] Add six Android instrumentation test methods for durable JSON and legacy store/profile migration.
- [x] Add API 35 emulator execution and report upload to the final branch workflow.
- [x] Scope debug, unsigned release and merged-manifest validation to the final branch.
- [ ] Corrected CI rerun completes with JVM tests, emulator instrumentation tests, debug build and unsigned release build all passing.
- [ ] Record the actual JVM and instrumentation executed-test counts from reports.
- [ ] Review and fix only evidence-backed failures.
- [ ] Final manifest/source-contract checks pass on the final branch.
- [ ] Final report records owner-controlled device, bridge and rollback gates as pending unless explicitly accepted by the owner.

**Phase disposition:** Engineering implementation is complete. Final 3.9.10 acceptance remains pending the corrected workflow results. A successful CI run is not production cutover approval. The production launcher remains MainActivity; native-primary launcher implementation requires a separate explicit authorization.
