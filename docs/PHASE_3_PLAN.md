### 3.9.8 — Final Native Integration Validation

- [x] Record owner confirmation that the Phase 3.9.5 Native Host works on the physical device.
- [x] Add a static source-contract verifier for the complete 23-method JavaScript bridge and required native host/platform/feature owners.
- [x] Define the final feature, data, permission, Telecom, alarm, bridge and rollback acceptance matrix.
- [ ] CI: static integration-contract verifier passes.
- [ ] CI: Gradle unit-test task completes; report the actual number of tests (do not imply coverage if no tests exist).
- [ ] CI: integrated debug APK build and artifact upload pass.
- [ ] Owner completes remaining end-to-end feature and lifecycle regression.
- [ ] Owner accepts the final keep/replace/retire disposition for remaining React bridge callers.
- [ ] Physical-device rollback rehearsal is documented and accepted.
- [ ] Explicit owner approval for a separate production launcher implementation phase.

Safety: no runtime source, main/release manifest, notification routing, WebView, React assets, bridge API, persistence schema, alarm identity, Telecom identity, signing or publishing changes. Destination main remains untouched. Original RemindoX remains strictly off-limits.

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
- [ ] Owner device-tests Phase 3.9.5 Native Host (both launchers, onboarding, native destinations, city lookup, notification route, alarms and reminder-call speech).
- [ ] Owner reviews and accepts Phase 3.9.6 release readiness report.
- [ ] End-to-end native feature regression accepted.
- [ ] Remaining React/bridge callers dispositioned; arbitrary Web Speech, status-bar styling, incoming-call adapter, city/permission events and file chooser explicitly resolved.
- [ ] Native UI fidelity reviewed and accepted; known To-do visual gap must be addressed or explicitly accepted.
- [ ] Rollback rehearsal completed.
- [ ] Explicit owner approval for a separate production launcher implementation phase.
- [ ] Signed release candidate and physical-device acceptance before publishing.

#### Cutover safety
- Do not change the production launcher, release notification target, or release manifest without explicit approval.
- Do not delete MainActivity, WebView, React assets, RemindoJavascriptBridge or legacy compatibility code as part of the first native-primary release.
- Keep the existing application ID, local data formats, preferences, install identity, alarm PendingIntent identities, receiver/service names, Telecom PhoneAccount and permission request codes.
- Keep a tested rollback path until the native-primary release acceptance window is complete.
- Original RemindoX remains read-only; destination main remains untouched; no PR is merged without explicit approval.

Implementation records:
- [PHASE_3_9_1_PRODUCTION_HOST_READINESS_AUDIT.md](PHASE_3_9_1_PRODUCTION_HOST_READINESS_AUDIT.md)
- [PHASE_3_9_2_SHARED_NATIVE_HOST_LIFECYCLE_DESIGN.md](PHASE_3_9_2_SHARED_NATIVE_HOST_LIFECYCLE_DESIGN.md)
- [PHASE_3_9_3_NATIVE_NOTIFICATION_PERMISSION_LOCATION_ROUTING.md](PHASE_3_9_3_NATIVE_NOTIFICATION_PERMISSION_LOCATION_ROUTING.md)
- [PHASE_3_9_4_BRIDGE_CAPABILITY_RETIREMENT_MATRIX.md](PHASE_3_9_4_BRIDGE_CAPABILITY_RETIREMENT_MATRIX.md)
- [PHASE_3_9_5_REVERSIBLE_NATIVE_COMPOSE_HOST.md](PHASE_3_9_5_REVERSIBLE_NATIVE_COMPOSE_HOST.md)
- [PHASE_3_9_6_RELEASE_HOST_READINESS.md](PHASE_3_9_6_RELEASE_HOST_READINESS.md)
- [PHASE_3_9_7_PRODUCTION_LAUNCHER_CUTOVER_PROPOSAL.md](PHASE_3_9_7_PRODUCTION_LAUNCHER_CUTOVER_PROPOSAL.md)
