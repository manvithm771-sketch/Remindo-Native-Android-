# Phase 3 — Jetpack Compose Foundation and Native UI Migration

Date started: 2026-12-05  
Base branch: `native-architecture-foundation`  
Phase 3 working branch: `phase-3-compose-foundation`  
Phase 3.3 work branch: `phase-3.3-native-app-shell`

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

### 3.1 — Compose toolchain and design-system theme
- [x] Kotlin Compose compiler plugin compatible with Kotlin 2.0.21.
- [x] Compose enabled in the Android app module.
- [x] Controlled Compose BOM and foundation dependencies.
- [x] Initial Remindo Material 3 colour/theme tokens.
- [x] Existing WebView launcher retained.
- [x] CI APK build passed as part of Phase 3.2 verification.
- [x] User confirmed successful device testing of the Phase 3.2 APK, which includes this foundation.

### 3.2 — Reusable design-system components
- [x] Buttons, cards, fields, top bars, dialogs, loading/empty states and spacing/shape tokens.
- [x] Compose preview coverage for foundational components.
- [x] Components independent of feature data and Android service APIs.
- [x] Existing frontend brand colours inspected; components use MaterialTheme roles.
- [x] Fresh GitHub Actions APK build succeeded (run 47503186984).
- [x] User confirmed the APK worked on device before Phase 3.3 began.

Implementation record: [PHASE_3_2_DESIGN_SYSTEM_COMPONENTS.md](PHASE_3_2_DESIGN_SYSTEM_COMPONENTS.md).

### 3.3 — Native app shell and navigation
- [x] Typed destination definitions and centralized navigation ownership.
- [x] Isolated Compose app shell with top app bar and top-level navigation.
- [x] Native destination graph with explicit placeholders for future feature migrations.
- [x] Keep WebView launcher as active runtime and fallback/reference.
- [ ] Fresh GitHub Actions APK build succeeds.
- [ ] Inspect Compose preview and complete device regression checks.

Implementation record: [PHASE_3_3_NATIVE_APP_SHELL.md](PHASE_3_3_NATIVE_APP_SHELL.md).

### 3.4 — UI state and ViewModel conventions
- Establish lifecycle-aware state collection, one-off event handling, saved-state rules and ViewModel construction.
- Keep domain and data layers independent from Compose.

### 3.5 — To-do native migration
- Migrate the To-do UI first as a relatively low-risk feature.
- Reuse existing TodoItem/TodoStore persistence and preserve JSON compatibility.
- Compare add/edit/complete/delete/clear-completed and restart persistence against WebView implementation.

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

## Phase 2 prerequisite / acceptance note

Phase 2 implementation and CI build passed. Its full physical-device regression acceptance remains a separate baseline record; Phase 3 does not change its data or platform contracts.

## Current batch status

- [x] Phase 3.1 Compose toolchain and theme.
- [x] Phase 3.2 reusable design-system components.
- [x] Phase 3.2 CI and user device acceptance.
- [x] Phase 3.3 native shell and navigation implementation committed to its isolated work branch.
- [ ] Phase 3.3 CI APK build and device regression acceptance.
