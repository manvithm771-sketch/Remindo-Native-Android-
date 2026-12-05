# Phase 3.4 — ViewModels and UI State Architecture

## Objective

Establish one predictable state-management convention for upcoming Jetpack Compose feature migrations. This phase adds reusable presentation primitives only; it does not replace the active WebView UI or connect a native screen to production data.

## Implemented foundation

- `core/presentation/state/RemindoUiState.kt`
  - `Loading`, `Success<T>` and `Error` states.
  - An empty list is represented as `Success(emptyList())`; the screen decides how to render its empty state.
  - UI state carries display-safe messages, not Throwable or Android framework objects.
- `core/presentation/state/RemindoViewModel.kt`
  - Exposes immutable `StateFlow<State>` for observable screen state.
  - Exposes a buffered, one-time `Flow<Event>` for transient UI effects.
  - Restricts mutation to protected ViewModel methods.
  - Does not own repositories, persistence, alarms, permissions, Telecom or TTS.

## State ownership rules

1. Compose collects state with `collectAsStateWithLifecycle()`; composables do not read stores or Android services directly.
2. User actions call ViewModel methods. The ViewModel coordinates a use case/repository and publishes the resulting state.
3. Screen state is immutable from the UI's perspective. Replace state values instead of mutating collections in place.
4. One-time effects (for example, a confirmation message) use the event stream; durable screen content stays in StateFlow.
5. Navigation remains owned by the app shell. A future feature can emit a navigation intent, but the navigation controller is not stored in a ViewModel.
6. `SavedStateHandle` is reserved for small transient UI inputs that should survive process recreation (such as a search query or selected tab). It is not a replacement for feature persistence.
7. Reminder, to-do and automation records remain in their existing data stores/repositories. Never serialize the complete feature database into a ViewModel or saved-state bundle.
8. ViewModels must not retain Activity, View, Composable, or other short-lived UI references.
9. Android platform work remains behind platform adapters/use cases. Do not move AlarmManager, Telecom, permissions, location or TextToSpeech calls into a ViewModel.
10. Feature-specific validation and business rules belong in domain/use-case code, not composables.

## Dependency additions

- Lifecycle ViewModel Compose 2.8.7.
- Lifecycle Runtime Compose 2.8.7.

These provide lifecycle-aware ViewModel integration and state collection for later screen migrations. No dependency-injection framework is introduced in this phase; construction will be selected when the first real feature ViewModel is integrated.

## Explicitly unchanged

- MainActivity remains the WebView host.
- React/Vite frontend and JavaScript bridge remain active and unchanged.
- No feature ViewModels are wired to the production app shell yet.
- Reminder, to-do and automation stores and JSON formats remain unchanged.
- No alarm, receiver, notification, Telecom, permission, location or TTS behaviour changes.
- No manifest or application ID changes.

## Verification

- GitHub Actions must build the complete APK on this branch.
- Review dependency boundaries and confirm the new presentation package does not import feature data stores or platform APIs.
- The owner must install the generated APK and confirm existing WebView-based behaviour remains intact before Phase 3.4 is accepted.
