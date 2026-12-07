# Phase 3.2 — Reusable Compose Design-System Components

## Objective

Create a small, reusable Compose component foundation before any Remindo screen is migrated. Components remain presentation-only: feature state, persistence, Android services and navigation stay outside this package.

## Existing visual references inspected

- The React frontend root uses the warm tan brand background `#FADFB6` and dark text `#19191D`.
- The Android host uses a near-black chrome colour `#0F0F10`.
- Existing screens use different visual treatments by feature and context. Therefore, these components use MaterialTheme colour roles rather than hard-coding one global screen background.
- This phase does not redesign or replace any existing screen.

## Implemented files

### Shared tokens

- `core/designsystem/tokens/RemindoSpacing.kt`: shared spacing scale and screen insets.
- `core/designsystem/tokens/RemindoShapes.kt`: shared small, medium, large, extra-large and pill shapes.

### Components

- `RemindoButton.kt`: primary, secondary, tonal, text and destructive action styles; optional leading icon.
- `RemindoCard.kt`: reusable content surface with configurable container/content colours, padding and border.
- `RemindoTextField.kt`: controlled text input with label, placeholder, supporting text, error state, keyboard options and icon slots.
- `RemindoTopAppBar.kt`: shared Material 3 top bar with caller-owned navigation and action slots.
- `RemindoConfirmDialog.kt`: reusable confirmation dialog; the caller owns confirm/dismiss behaviour.
- `RemindoContentStates.kt`: loading and empty states with optional caller-provided action.
- `components/preview/RemindoComponentPreviews.kt`: Android Studio Compose preview covering the foundational components.

## Dependency rules

- Components depend only on Compose UI/Material 3 and design-system tokens.
- No component imports feature models, feature stores, repositories, ViewModels, Android services, AlarmManager, Telecom or TextToSpeech.
- Inputs are controlled: the calling screen/ViewModel owns the value and receives changes.
- Actions are callbacks supplied by the caller; components do not perform feature side effects.

## Explicitly unchanged

- `MainActivity`, launcher and Android manifest.
- Existing React/Vite frontend, WebView, JavaScript bridge and packaged web assets.
- Reminder, automation, to-do and weather business logic.
- JSON persistence, SharedPreferences and install identity.
- Alarm scheduling, receivers, Telecom, permissions, location and TTS.
- Application ID, namespace and existing screen appearance.

## Verification

- [ ] React/Vite build succeeds.
- [ ] Kotlin/Compose compilation succeeds.
- [ ] Debug APK is uploaded by GitHub Actions.
- [ ] Existing WebView application still launches unchanged on device.
- [ ] New components are inspected in Android Studio Compose Preview when available.

This phase provides reusable primitives only. Feature-specific styling and screen composition will be decided during each feature migration after comparing against the existing screen.
