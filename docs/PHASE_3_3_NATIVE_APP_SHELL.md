# Phase 3.3 — Native App Shell and Navigation

## Objective

Create an isolated, reusable Jetpack Compose app shell and a centralized native destination graph. The shell is groundwork for later feature migrations; it is not the active launcher UI.

## Implemented structure

- `core/navigation/RemindoDestination.kt`: sealed destination types define route identity and labels for Home, Reminders, To-do, Automation, Weather, Tablets, Auto Reminder, Hydration and Profile. The bottom bar exposes the five top-level destinations.
- `core/navigation/RemindoNavigation.kt`: centralizes navigation actions and back-stack policy; callers pass destination objects.
- `core/navigation/RemindoNavHost.kt`: owns the destination graph and uses explicit placeholders until each feature is migrated.
- `core/navigation/RemindoAppShell.kt`: composes the shared theme, top app bar, bottom navigation and destination host; owns the NavController.
- `core/navigation/preview/RemindoAppShellPreview.kt`: provides a Compose preview entry point.

## Navigation rules

- Route strings are defined only by destination declarations.
- UI navigation actions accept `RemindoDestination` values.
- Navigation state is owned by the app shell and graph, not by feature stores or Android platform services.
- Top-level navigation uses single-top behavior and saves/restores destination state.
- Placeholder screens contain no feature logic or persistence.

## Runtime compatibility guardrails

- `MainActivity` is unchanged and continues to launch the existing bundled WebView UI.
- AndroidManifest and launcher activity declarations are unchanged.
- The JavaScript bridge, WebView factory and packaged React assets are unchanged.
- No feature data is read or written by the shell.
- No alarm, Telecom, permission, location, TTS or notification APIs are called.
- No application ID, namespace, storage key, JSON format or alarm identity is changed.
- The Compose shell is not connected to the production launcher. It becomes the native host only after required feature migrations and acceptance gates.

## Verification

- React/Vite build and Android debug APK build must pass in CI.
- Inspect the app-shell Compose preview.
- Existing launcher app remains WebView-hosted and must pass the established device regression checklist.
- The native shell navigation is isolated from existing user data and runtime integrations.
