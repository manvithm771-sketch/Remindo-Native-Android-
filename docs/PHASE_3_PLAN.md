### 3.9 — Full native integration and WebView retirement review
- [x] 3.9.1: audit the production launcher, Compose navigation, React asset build dependency, WebView/JavaScript bridge capabilities and cutover blockers; no production behaviour changed.
- [ ] 3.9.1 integrated debug APK build succeeds.
- [x] 3.9.2: document shared host startup/resume ownership and implement `RemindoHostLifecycle`; MainActivity and debug NativePreviewActivity now delegate shared install identity, TTS warm-up, notification-channel creation and reminder/automation alarm restoration.
- [x] 3.9.2: Activity-bound Telecom, permission, location, WebSpeech, WebView, file chooser and window responsibilities remain in their existing owners.
- [ ] 3.9.2 integrated debug APK build succeeds.
- [ ] 3.9.2 owner device-tests both launcher entries, persisted alarms and reminder-call behaviour.
- [ ] 3.9.3: establish notification/deep-link, permission and location routing parity.
- [x] 3.9.4: inventory all 23 JavaScript bridge methods and map each to its current native owner, temporary retention requirement or retirement-candidate decision.
- [x] 3.9.4: document data ownership, compatibility invariants and non-bridge WebView host contracts.
- [x] 3.9.4 React/TypeScript call-site audit completed; retirement-candidate owner acceptance remains pending.
- [x] 3.9.5: add reusable NativeComposeHostActivity using the shared lifecycle coordinator, native permission/location host contract and validated Compose notification route.
- [x] 3.9.5: expose the host only through a debug-only NativePreviewActivity subclass and debug launcher entry; MainActivity remains the release launcher.
- [ ] 3.9.5 integrated debug APK CI succeeds.
- [ ] 3.9.5 owner device-tests native host launch, onboarding, feature navigation, notification route, location and alarm restoration.
- [ ] 3.9.6: validate release manifest and build-pipeline readiness while preserving rollback.
- [ ] 3.9.7: prepare a separate production launcher cutover proposal; requires explicit owner approval.
- Remove WebView/React only after all required feature replacements are accepted and the owner explicitly approves.
- Keep a rollback path until final release acceptance.

Implementation records:
- [PHASE_3_9_1_PRODUCTION_HOST_READINESS_AUDIT.md](PHASE_3_9_1_PRODUCTION_HOST_READINESS_AUDIT.md)
- [PHASE_3_9_2_SHARED_NATIVE_HOST_LIFECYCLE_DESIGN.md](PHASE_3_9_2_SHARED_NATIVE_HOST_LIFECYCLE_DESIGN.md).


### 3.9 — Full native integration and WebView retirement review (continued)
- [x] 3.9.3: add validated native notification destination routing for debug builds; release notifications remain on MainActivity.
- [x] 3.9.3: retain permission coordinator/settings actions and refresh Compose permission state on return to the screen.
- [x] 3.9.3: separate city resolution from WebView, preserve request code 915 and legacy WebView event delivery, and add native account city autofill.
- [ ] 3.9.3 integrated debug APK CI succeeds.
- [ ] 3.9.3 owner device-tests notification routing, permission return paths and city autofill.
- Details: `PHASE_3_9_3_NATIVE_NOTIFICATION_PERMISSION_LOCATION_ROUTING.md`.
- Details: `PHASE_3_9_4_BRIDGE_CAPABILITY_RETIREMENT_MATRIX.md`.
