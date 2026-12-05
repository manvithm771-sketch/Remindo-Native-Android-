# Phase 3 — Jetpack Compose Foundation and Native UI Migration

Date started: 2026-12-05  
Base branch: `native-architecture-foundation`  
Phase 3 working branch: `phase-3-compose-foundation`

## Objective

Introduce Jetpack Compose as the native Android UI technology and migrate Remindo feature-by-feature. Preserve the current React/WebView application as the known-good behavioural reference until each native replacement is implemented, built and tested.

## Guardrails

1. Do not modify the original `Remindo-Android-` repository.
2. Do not merge Phase 2 or Phase 3 work into destination `main` without explicit review and successful device acceptance.
3. Do not remove the React frontend, WebView, JavaScript bridge or existing assets during the foundation stage.
4. Do not change application ID/namespace, local JSON formats, SharedPreferences keys, alarm actions/request codes, manifest receiver/service identities, permission request codes, Telecom account ID or call payload contract.
5. Do not migrate multiple user-facing features in one batch.
6. Every implementation batch must build an APK. The project owner must install and test it before the next behaviour-changing batch.
7. A Compose screen must not directly own alarm scheduling, Telecom, permission, raw storage or TextToSpeech lifecycle.
8. Keep Compose UI, ViewModels/application state, domain rules, repositories and Android platform adapters in separate responsibilities.

## Phase 3 work register

### 3.1 — Compose toolchain and design-system theme
- [x] Compose compiler plugin and toolchain.
- [x] Compose enabled in the Android app module.
- [x] Initial Remindo Material 3 colour/theme tokens.
- [x] Existing WebView launcher retained.

### 3.2 — Reusable design-system components
- [x] Buttons, cards, fields, top bars, dialogs, loading/empty states and spacing/shape tokens.
- [x] Compose preview coverage for foundational components.
- [x] Components independent of feature data and Android service APIs.
- [x] CI APK build passed and user confirmed device test.

Implementation record: [PHASE_3_2_DESIGN_SYSTEM_COMPONENTS.md](PHASE_3_2_DESIGN_SYSTEM_COMPONENTS.md).

### 3.3 — Native app shell and navigation
- [x] Typed destination definitions and centralized navigation ownership.
- [x] Isolated Compose app shell and placeholder destination graph.
- [x] Existing WebView launcher retained.
- [x] User confirmed successful APK test.

Implementation record: [PHASE_3_3_NATIVE_APP_SHELL.md](PHASE_3_3_NATIVE_APP_SHELL.md).

### 3.4 — ViewModels and UI state conventions
- [x] Shared immutable UI state contract.
- [x] Shared ViewModel base exposing StateFlow and one-time UI events.
- [x] Lifecycle-aware Compose collection dependencies.
- [x] State ownership, saved-state, event and dependency-boundary rules documented.
- [x] Fresh GitHub Actions APK build succeeds.
- [x] User confirms device regression test.

Implementation record: [PHASE_3_4_VIEWMODELS_UI_STATE.md](PHASE_3_4_VIEWMODELS_UI_STATE.md).

### 3.5 — To-do native migration
- [x] 3.5.1: inspect existing To-do behaviour and establish repository/ViewModel state boundary.
- [x] 3.5.2: implement native To-do list and editor Compose screens.
- [x] 3.5.3: implement native To-do calendar and progress screens.
- [x] 3.5.4: connect native To-do destinations and shared ViewModel navigation.
- [x] Add a debug-only native preview launcher so the Compose shell can be device-tested without changing the production WebView launcher.
- [x] Fresh integrated debug APK build succeeds (GitHub Actions run 47518076879).
- [ ] Owner confirms existing WebView app and native preview To-do regression checklist on device.
- [ ] Keep WebView To-do implementation available until native device acceptance.

Implementation records:
- [PHASE_3_5_1_TODO_DATA_AND_STATE_FOUNDATION.md](PHASE_3_5_1_TODO_DATA_AND_STATE_FOUNDATION.md)
- [PHASE_3_5_TODO_NATIVE_MIGRATION.md](PHASE_3_5_TODO_NATIVE_MIGRATION.md)

### 3.6 — Reminder native migration
- [ ] 3.6.1: reminder repository contract and IO-backed adapter around the existing ReminderStore.
- [ ] 3.6.2: reminder ViewModel, immutable feature state and one-time UI events.
- [ ] 3.6.3: native reminder home/list, enabled/paused controls and deletion confirmation.
- [ ] 3.6.4: native create/edit form with title, description, date, time and repeat selection.
- [ ] 3.6.5: native reminder calendar with one-time/daily/weekly occurrence projection.
- [ ] 3.6.6: native navigation integration and debug preview launcher flow.
- [ ] Fresh integrated debug APK build succeeds.
- [ ] Owner confirms reminder creation, edit, persistence, repeat scheduling, pause/resume, delete and calendar behaviour on device.
- Keep WebView reminder screens and JS bridge available until native device acceptance.

Implementation record: [PHASE_3_6_REMINDER_NATIVE_MIGRATION.md](PHASE_3_6_REMINDER_NATIVE_MIGRATION.md).

### 3.7 — Automation and weather native migration
- [x] 3.7.1: define AutomationRepository and add IO-backed adapter around the existing AutomationStore.
- [x] 3.7.2: add Automation ViewModel, immutable feature state, validation and one-time UI events.
- [x] 3.7.3: implement native Automation overview, Auto, Tablets and Hydration lists, and category-specific add/edit/delete flows.
- [x] 3.7.3 integrated debug APK build succeeds (GitHub Actions run 47543606776).
- [ ] Owner confirms native Automation data, create/edit/delete, scheduling and restart persistence on device.
- [x] 3.7.4: define WeatherRepository and settings boundary around the existing Open-Meteo source and preferences.
- [ ] 3.7.4 integrated debug APK build succeeds.
- [ ] Owner confirms Phase 3.7.4 build and regression behaviour on device.
- [x] 3.7.5: add Weather ViewModel and native weather screen with loading/error/retry states.
- [x] 3.7.6: source-level Weather destination integration and compatibility review recorded (CI/device validation pending).
- [ ] Fresh integrated debug APK build succeeds for Phases 3.7.4–3.7.6.
- [ ] Owner confirms Automation and Weather regression tests on device.
- [ ] Owner verifies weather call language behaviour; current coordinator still supplies the existing literal `en` TTS payload.
- Preserve message wording, thresholds, scheduling, preferences, call labels and all existing WebView fallbacks.

Implementation records:
- [PHASE_3_7_AUTOMATION_WEATHER_MIGRATION.md](PHASE_3_7_AUTOMATION_WEATHER_MIGRATION.md)
- [PHASE_3_7_1_AUTOMATION_REPOSITORY.md](PHASE_3_7_1_AUTOMATION_REPOSITORY.md)
- [PHASE_3_7_2_AUTOMATION_VIEWMODEL.md](PHASE_3_7_2_AUTOMATION_VIEWMODEL.md)
- [PHASE_3_7_3_AUTOMATION_NATIVE_UI.md](PHASE_3_7_3_AUTOMATION_NATIVE_UI.md)
- [PHASE_3_7_4_WEATHER_REPOSITORY.md](PHASE_3_7_4_WEATHER_REPOSITORY.md)
- [PHASE_3_7_5_WEATHER_VIEWMODEL_SCREEN.md](PHASE_3_7_5_WEATHER_VIEWMODEL_SCREEN.md)
- [PHASE_3_7_6_WEATHER_INTEGRATION_REVIEW.md](PHASE_3_7_6_WEATHER_INTEGRATION_REVIEW.md)

### 3.8 — Profile, onboarding and native integration
- [x] 3.8.1: define profile domain model and repository contract.
- [x] 3.8.2: inspect original RemindoX persistence and implement the local compatibility adapter.
- [x] 3.8.3: add profile ViewModel, immutable UI state, validation and one-time UI events.
- [x] 3.8.3 integrated debug APK build succeeds (GitHub Actions run 47581052784).
- [ ] Owner confirms profile load, validation, save, reload and timestamp preservation on device.
- [x] 3.8.4: native profile overview and account setup/edit Compose screens implemented; integrated CI APK build passed (run 47581623908); device acceptance pending.
- [x] 3.8.5: permission status model, ViewModel, native permission setup screen and existing-platform-coordinator adapter implemented; CI build passed (run 47581977702); device acceptance pending.
- [x] 3.8.6: add native startup gate, account setup → permissions → Reminders routing, existing-profile permission routing and manual Profile permission review return; integrated CI build passed (run 47582285539); device acceptance pending.
- [x] 3.8.7: profile/onboarding integration audit; NativePreviewActivity mirrors install identity, reminder TTS warm-up, notification-channel creation and alarm restoration; integrated CI run 47582611847 succeeded and owner confirmed device test successful.
- Preserve install identity, profile data, permission request behaviour, location fallback and Telecom setup.

Implementation records:
- [PHASE_3_8_1_PROFILE_DOMAIN_REPOSITORY.md](PHASE_3_8_1_PROFILE_DOMAIN_REPOSITORY.md)
- [PHASE_3_8_2_PROFILE_PERSISTENCE_COMPATIBILITY.md](PHASE_3_8_2_PROFILE_PERSISTENCE_COMPATIBILITY.md)
- [PHASE_3_8_3_PROFILE_VIEWMODEL_UI_STATE.md](PHASE_3_8_3_PROFILE_VIEWMODEL_UI_STATE.md)
- [PHASE_3_8_4_NATIVE_PROFILE_ACCOUNT_SCREENS.md](PHASE_3_8_4_NATIVE_PROFILE_ACCOUNT_SCREENS.md)
- [PHASE_3_8_5_PERMISSIONS_ONBOARDING.md](PHASE_3_8_5_PERMISSIONS_ONBOARDING.md)
- [PHASE_3_8_6_NATIVE_ONBOARDING_NAVIGATION.md](PHASE_3_8_6_NATIVE_ONBOARDING_NAVIGATION.md)
- [PHASE_3_8_7_INTEGRATION_COMPATIBILITY_REVIEW.md](PHASE_3_8_7_INTEGRATION_COMPATIBILITY_REVIEW.md)

### 3.9 — Full native integration and WebView retirement review
- [x] 3.9.1: audit the production launcher, Compose navigation, React asset build dependency, WebView/JavaScript bridge capabilities and cutover blockers; no production behaviour changed.
- [ ] 3.9.1 integrated debug APK build succeeds.
- [x] 3.9.2: document shared host startup/resume ownership, Activity-bound responsibilities and initialization ordering; no runtime or launcher changes in this design subphase.
- [ ] 3.9.2 design-branch integrated debug APK build succeeds.
- [ ] 3.9.2 implementation subtask: add the shared context-only lifecycle coordinator and delegate duplicate host startup/resume work to it after design acceptance.
- [ ] 3.9.3: establish notification/deep-link, permission and location routing parity.
- [ ] 3.9.4: map every JavaScript bridge capability to a tested native replacement or explicit retained/retired decision.
- [ ] 3.9.5: implement the production Compose host behind a reversible test entry; retain MainActivity/WebView as production launcher.
- [ ] 3.9.6: validate release manifest and build-pipeline readiness while preserving rollback.
- [ ] 3.9.7: prepare a separate production launcher cutover proposal; requires explicit owner approval.
- Remove WebView/React only after all required feature replacements are accepted and the owner explicitly approves.
- Keep a rollback path until final release acceptance.

Implementation records:
- [PHASE_3_9_1_PRODUCTION_HOST_READINESS_AUDIT.md](PHASE_3_9_1_PRODUCTION_HOST_READINESS_AUDIT.md)
- [PHASE_3_9_2_SHARED_NATIVE_HOST_LIFECYCLE_DESIGN.md](PHASE_3_9_2_SHARED_NATIVE_HOST_LIFECYCLE_DESIGN.md).

## Phase 2 prerequisite / acceptance note

Phase 2 implementation and CI build passed. Its full physical-device regression acceptance remains a separate baseline record; Phase 3 does not change its data or platform contracts.
