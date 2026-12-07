### 3.9.10 — Final Phase 3 Integration and Release-Readiness Acceptance

- [x] Configure AndroidJUnitRunner and test-only AndroidX instrumentation dependencies.
- [x] Add six emulator instrumentation tests for DurableJsonStore, ReminderStore legacy migration, TodoStore migration, AutomationStore migration and ProfileRepository migration.
- [x] Add API 35 emulator execution and instrumentation-report upload to the final branch workflow.
- [x] Configure source-contract, JVM unit, emulator instrumentation, debug build, unsigned release build and merged release-manifest checks for this branch.
- [ ] Verify all final CI jobs pass and record executed JVM/instrumentation test counts.
- [ ] Review and resolve evidence-backed failures.
- [ ] Keep Phase 3.9.8 owner-controlled physical-device regression, bridge disposition and rollback rehearsal gates pending until explicitly accepted.

Scope: final engineering validation only. No production launcher, notification target, alarm identity, Telecom identity, persistence schema, WebView/React/bridge removal, signing, publishing or main-branch merge. Original RemindoX remains strictly off-limits.

Implementation record: [PHASE_3_9_10_FINAL_INTEGRATION_ACCEPTANCE.md](PHASE_3_9_10_FINAL_INTEGRATION_ACCEPTANCE.md)

### 3.9.9 — Native Regression Test Foundation

- [x] Add JUnit 4.13.2 as app-module test-only dependency.
- [x] Add 11 JVM regression tests covering reminder speech boundaries/fallback, Auto/Tablets/Hydration speech rules, weather formatting/condition/hourly summary, and To-do date normalization/conversion.
- [x] Add the 3.9.9 branch to the build workflow.
- [x] Run the native integration source-contract verifier and Gradle `testDebugUnitTest` on both 3.9.8 and 3.9.9 validation branches.
- [ ] Final 3.9.9 CI run passes and reports executed test count.
- [ ] Investigate and fix any evidence-backed test or implementation failures.

Scope: test-only infrastructure; no runtime app behavior, manifest, launcher, notification/alarm routing, storage schema, WebView/React/bridge, signing or publishing changes. The JVM tests do not replace physical-device tests for persistence, alarms, Telecom, permissions, notifications or Compose UI. Phase 3.9.8 owner acceptance gates remain open. Original RemindoX remains strictly off-limits; destination main remains untouched.

Implementation record: [PHASE_3_9_9_NATIVE_REGRESSION_TEST_FOUNDATION.md](PHASE_3_9_9_NATIVE_REGRESSION_TEST_FOUNDATION.md)

### 3.9.8 — Final Native Integration Validation

- [x] Record owner confirmation that the Phase 3.9.5 Native Host works on the physical device.
- [x] Add a static source-contract verifier for the complete 23-method JavaScript bridge and required native host/platform/feature owners.
- [x] Define the final feature, data, permission, Telecom, alarm, bridge and rollback acceptance matrix.
- [x] CI: static integration-contract verifier passes (run 47635726831).
- [x] CI: Gradle unit-test task completes successfully; repository has no `app/src/test` or `app/src/androidTest` source tree, so this is not evidence of behavioral test coverage.
- [x] CI: integrated debug APK build and artifact upload pass (run 47635726831).
- [x] CI: unsigned release APK build, merged release-manifest verification and artifact upload pass (run 47635726831).
- [ ] Owner completes remaining end-to-end feature and lifecycle regression.
- [ ] Owner accepts the final keep/replace/retire disposition for remaining React bridge callers.
- [ ] Physical-device rollback rehearsal is documented and accepted.
- [ ] Owner accepts the final integration report.

**Engineering disposition:** Implementation and CI work for 3.9.8 is complete. The phase remains open for the owner-controlled physical regression, bridge disposition and rollback gates above. Any production launcher implementation is a separate phase and requires separate explicit approval.

Safety: no runtime source, main/release manifest, notification routing, WebView, React assets, bridge API, persistence schema, alarm identity, Telecom identity, signing or publishing changes. Destination main remains untouched. Original RemindoX remains strictly off-limits and was not inspected or modified.

Implementation record: [PHASE_3_9_8_FINAL_NATIVE_INTEGRATION_VALIDATION.md](PHASE_3_9_8_FINAL_NATIVE_INTEGRATION_VALIDATION.md)

### 3.9 — Full native integration and WebView retirement review

#### Completed engineering / CI work
- [x] 3.9.1: audit production launcher, Compose navigation, React asset build dependency, WebView/JavaScript bridge capabilities and cutover blockers; no production behaviour changed.
- [x] 3.9.2: document shared host startup/resume ownership and implement `RemindoHostLifecycle`; MainActivity and debug NativePreviewActivity delegate install identity, TTS warm-up, notification-channel creation and reminder/automation alarm restoration.
- [x] 3.9.2: keep Activity-bound Telecom, permission, location, WebSpeech, WebView, file chooser and window responsibilities in their existing owners.
- [x] 3.9.3: establish native notification/deep-link, permission and location routing parity while preserving legacy WebView callbacks.
- [x] 3.9.4: inventory all 23 JavaScript bridge methods and map each to its current native owner, temporary retention requirement or retirement-candidate decision.
- [x] 3.9.4: document data ownership, compatibility invariants, non-bridge WebView contracts and React/TypeScript caller relationships.
- [x] 3.9.5: add reusable NativeComposeHostActivity with shared lifecycle, native permission/location host contract and validated Compose notification route.
- [x] 3.9.5: expose the host through a debug-only NativePreviewActivity launcher; MainActivity remains the release launcher.
- [x] 3.9.5 integrated debug APK CI succeeds (run 47586811881).
- [x] 3.9.6: add merged release-manifest assertions for MainActivity launcher, native-host exclusion and required Telecom/alarm components.
- [x] 3.9.6: add branch-scoped unsigned release build and manifest verification while retaining the React/Vite asset build pipeline.
- [x] 3.9.6 debug APK and unsigned release verification builds pass; merged release manifest assertions pass (run 47588363252).
- [x] 3.9.7: prepare a separate production launcher cutover proposal, staged as a native-primary hybrid release with legacy WebView retained for rollback/compatibility.
- [x] 3.9.7: define hard blockers, feature/notification/Telecom regression matrix, release manifest target, staged implementation sequence and rollback strategy.
- [x] 3.9.7: keep production runtime source and release launcher unchanged; no cutover is implemented or authorized by this proposal.

#### Owner acceptance gates — still pending
- [ ] Owner reviews and accepts Phase 3.9.6 release readiness report.
- [ ] End-to-end native feature regression accepted.
- [ ] Remaining React/bridge callers dispositioned; arbitrary Web Speech, status-bar styling, incoming-call adapter, city/permission events and file chooser explicitly resolved.
- [ ] Native UI fidelity reviewed and accepted; known To-do visual gap must be addressed or explicitly accepted.
- [ ] Rollback rehearsal completed.
- [ ] Separate explicit owner approval for a production launcher implementation phase.
- [ ] Signed release candidate and physical-device acceptance before publishing.

#### Cutover safety
- Do not change the production launcher, release notification target, or release manifest without explicit approval.
- Do not delete MainActivity, WebView, React assets, RemindoJavascriptBridge or legacy compatibility code as part of the first native-primary release.
- Keep the existing application ID, local data formats, preferences, install identity, alarm PendingIntent identities, receiver/service names, Telecom PhoneAccount and permission request codes.
- Keep a tested rollback path until the native-primary release acceptance window is complete.
- Original RemindoX remains strictly off-limits; destination main remains untouched; no PR is merged without explicit approval.

Implementation records:
- [PHASE_3_9_1_PRODUCTION_HOST_READINESS_AUDIT.md](PHASE_3_9_1_PRODUCTION_HOST_READINESS_AUDIT.md)
- [PHASE_3_9_2_SHARED_NATIVE_HOST_LIFECYCLE_DESIGN.md](PHASE_3_9_2_SHARED_NATIVE_HOST_LIFECYCLE_DESIGN.md)
- [PHASE_3_9_3_NATIVE_NOTIFICATION_PERMISSION_LOCATION_ROUTING.md](PHASE_3_9_3_NATIVE_NOTIFICATION_PERMISSION_LOCATION_ROUTING.md)
- [PHASE_3_9_4_BRIDGE_CAPABILITY_RETIREMENT_MATRIX.md](PHASE_3_9_4_BRIDGE_CAPABILITY_RETIREMENT_MATRIX.md)
- [PHASE_3_9_5_REVERSIBLE_NATIVE_COMPOSE_HOST.md](PHASE_3_9_5_REVERSIBLE_NATIVE_COMPOSE_HOST.md)
- [PHASE_3_9_6_RELEASE_HOST_READINESS.md](PHASE_3_9_6_RELEASE_HOST_READINESS.md)
- [PHASE_3_9_7_PRODUCTION_LAUNCHER_CUTOVER_PROPOSAL.md](PHASE_3_9_7_PRODUCTION_LAUNCHER_CUTOVER_PROPOSAL.md)
