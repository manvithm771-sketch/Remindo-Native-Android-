# Phase 4.3.12 — Native Shared Application UI Event Orchestration

## Objective

Move transient native UI message presentation out of individual navigation destinations and into the application shell, establishing one shared event path for native feature messages.

## Source findings

The legacy `src/app/App.tsx` owns a global toast string and a 2.6-second timeout. It also owns browser-preview incoming-call overlay state. The Android-native Compose shell already exists, while `RemindoNavHost.kt` independently displayed feature messages using Android Toast calls from reminder, to-do, automation, weather and profile/weather synchronization flows.

This phase addresses the duplicated native message presentation path only. It does not claim that the complete legacy App.tsx orchestration or incoming-call overlay has been migrated.

## Changes

- Added `core/presentation/events/NativeUiEventBus.kt`, a process-local shared Flow for short-lived UI messages.
- Added a single `SnackbarHostState` and `SnackbarHost` to `RemindoAppShell`.
- The app shell now collects shared UI messages and owns their presentation.
- Updated `RemindoNavHost` feature-event collectors to publish messages through the shared bus instead of creating Android Toasts.
- Updated profile-to-weather synchronization error handling to use the same shared message path.
- Removed all direct `Toast.makeText` calls from `RemindoNavHost.kt`.

## Behavior and boundaries

- Feature ViewModels and event types remain unchanged.
- Message text remains authored by the existing feature flows.
- Messages are trimmed; blank messages are ignored.
- The shared stream has a bounded buffer and drops the oldest queued message on overflow.
- Snackbar presentation is owned by the app shell, so navigation destinations do not create competing transient-message presenters.
- No persistent data format, scheduler, alarm identity, permissions, profile fields, screen layout, or navigation route was changed.

## Validation status

GitHub Actions was triggered for the implementation commits. The latest workflow runs were queued or in progress when this report was written; no successful build or test result is claimed here. Physical-device acceptance has not been performed.

## Not included

- Migration of the legacy browser-preview incoming-call overlay.
- Replacement of the production MainActivity/WebView launcher.
- Removal of TypeScript, React, JavaScript bundles, bridge methods, or image assets.
- Merge of PR #28 or changes to the destination main branch.
