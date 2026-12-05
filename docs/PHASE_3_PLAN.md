# Phase 3 — Jetpack Compose Foundation and Native UI Migration

Date started: 2026-12-05  
Base branch: `native-architecture-foundation`  
Phase 3 branch: `phase-3-compose-foundation`

## Objective

Introduce Jetpack Compose as the native Android UI technology and migrate Remindo feature-by-feature. Preserve the current React/WebView application as the known-good behavioural reference until each native replacement is implemented, built and tested.

## Guardrails

1. Do not modify the original `Remindo-Android-` repository.
2. Do not merge Phase 2 or Phase 3 work into destination `main` without explicit review and successful device acceptance.
3. Do not remove the React frontend, WebView, JavaScript bridge or existing assets during the foundation stage.
4. Do not change application ID/namespace, local JSON formats, SharedPreferences keys, alarm actions/request codes, manifest receiver/service identities, permission request codes, Telecom account ID or call payload contract.
5. Do not migrate multiple user-facing features in one batch.
6. Every implementation batch must build an APK. The project owner must install and test it before the next behaviour-changing batch.
7. A Compose screen must not directly own AlarmManager, Telecom, permission, raw storage or TextToSpeech lifecycle.
8. Keep Compose UI, ViewModels/application state, domain rules, repositories and Android platform adapters in separate responsibilities.

## Phase 3 work register

### 3.1 — Compose toolchain and design-system theme (implementation and CI complete; device regression pending)
- Apply the Kotlin Compose compiler plugin compatible with Kotlin 2.0.21.
- Enable Compose in the Android app module.
- Add a controlled Compose BOM and only the dependencies needed for the foundation.
- Create the initial Remindo Material 3 colour/theme tokens.
- Do not change MainActivity's WebView content, launcher, manifest, screens or runtime navigation.
- Acceptance: GitHub Actions builds the APK; existing WebView UI and native integrations remain unchanged.

### 3.2 — Reusable design-system components (implementation committed; CI verification running)
- [x] Add buttons, cards, fields, top bars, dialogs, loading/empty states and spacing/shape tokens.
- [x] Add Compose preview coverage for the foundational components.
- [x] Keep components independent of feature data and Android service APIs.
- [x] Inspect the existing frontend brand colours; use MaterialTheme roles rather than hard-coded screen styling.
- [ ] Fresh GitHub Actions APK build succeeds.
- [ ] Review Compose previews and complete device regression checks.

Implementation record: [PHASE_3_2_DESIGN_SYSTEM_COMPONENTS.md](PHASE_3_2_DESIGN_SYSTEM_COMPONENTS.md).

### 3.3 — Native app shell and navigation
- Define typed destinations and navigation ownership.
- Establish an isolated Compose host while retaining the WebView entry point as a fallback/reference.
- Do not switch the launcher experience until the first feature migration is ready and approved.

### 3.4 — UI state and ViewModel conventions
- Establish lifecycle-aware state collection, one-off event handling, saved-state rules and ViewModel construction.
- Keep domain and data layers independent from Compose.

### 3.5 — To-do native migration
- Migrate the To-do UI first as a relatively low-risk feature.
- Reuse the existing TodoItem/TodoStore persistence and preserve JSON compatibility.
- Compare add/edit/complete/delete/clear-completed and restart persistence against the WebView implementation.

### 3.6 — Reminder native migration
- Migrate reminder list, create/edit forms and calendar-facing UI in controlled batches.
- Keep reminder scheduling through existing platform adapters and preserve alarm identity and call behaviour.

### 3.7 — Automation and weather native migration
- Migrate Auto, Tablets, Hydration and Weather screens individually.
- Preserve message wording, thresholds, scheduling, preferences and call labels.

### 3.8 — Profile, onboarding and native integration
- Migrate profile/account and permission-gate UI.
- Preserve install identity, profile data, permission request behaviour, location fallback and Telecom setup.

### 3.9 — Full native integration and WebView retirement review
- Run full regression tests across persistence, reminders, automations, weather, voice, Telecom, permissions, offline launch and lifecycle.
- Remove WebView/React only after all required feature replacements are accepted.
- Keep a rollback path until final release acceptance.

## Phase 3.2 implementation record\n\nImplementation details are recorded in [PHASE_3_2_DESIGN_SYSTEM_COMPONENTS.md](PHASE_3_2_DESIGN_SYSTEM_COMPONENTS.md). The component foundation does not replace the current WebView UI.\n\n## Phase 3.2 implementation record

The reusable component foundation is committed. It is not installed into MainActivity and does not replace or alter the current WebView UI. The fresh APK build and device regression are separate acceptance gates.

## Phase 2 prerequisite / acceptance note

Phase 2 implementation and CI build passed. Its final physical-device regression checklist was still pending when Phase 3 was opened. Phase 3.1 is deliberately additive and does not change the existing runtime UI. Before any launcher switch or behaviour-changing migration, the latest Phase 2 APK baseline must be device-accepted.

## Current batch status

- [x] Phase 3 branch created from the Phase 2 working branch.
- [ ] Phase 3.1 Compose Gradle configuration.
- [ ] Phase 3.1 theme foundation.
- [ ] Fresh CI APK build for the Phase 3.1 source.
- [ ] User device regression confirmation.
