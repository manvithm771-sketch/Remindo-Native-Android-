# Coding Rules

1. Use Kotlin for native application code and Jetpack Compose for migrated UI.
2. Keep feature code grouped by feature; keep shared Android integrations in the platform layer.
3. Keep Compose UI declarative. Do not put AlarmManager, Telecom, file persistence, or TTS engine lifecycle code directly in composables.
4. Keep UI state explicit and observable. Use ViewModels for screen-level state and actions.
5. Keep voice message text generation separate from TTS playback, voice selection, and engine lifecycle.
6. Avoid duplicating reminder scheduling or reminder business rules across features.
7. Preserve existing user-visible behavior unless a specific behavior change is requested.
8. Preserve persisted data formats during migration. Any schema change requires an explicit migration plan.
9. Do not rename the application ID, package namespace, exported Android components, or manifest actions casually.
10. Do not delete or replace a legacy implementation until the new implementation has been tested against it.
11. Prefer small, reviewable changes. Migrate one feature at a time.
12. Keep generated build output and machine-local caches out of source control.
13. Document non-obvious platform constraints and compatibility decisions.
14. Every migration step must be followed by a successful APK build and focused device testing.
