# Phase 3.1 — Jetpack Compose Toolchain and Theme Foundation

## Scope

This batch adds the Compose compiler plugin, enables Compose compilation in the Android app module, adds the initial Material 3 dependency set and defines shared native theme tokens.

## Implemented changes

- Kotlin Compose compiler plugin: `org.jetbrains.kotlin.plugin.compose` version `2.0.21`, matching the existing Kotlin plugin version.
- Compose build feature enabled in `app/build.gradle.kts`.
- Compose BOM: `2024.12.01`.
- Runtime dependencies: Activity Compose `1.10.0`, Compose UI, UI tooling preview and Material 3.
- Debug-only dependency: Compose UI tooling.
- New theme files:
  - `core/designsystem/theme/RemindoColors.kt`
  - `core/designsystem/theme/RemindoTheme.kt`

## Visual token origin

The initial native palette uses the existing Android host's established colours:
- Background: `#0F0F10`
- Primary tan: `#FADFB6`

Other neutral surface/text values are supporting design tokens for new Compose surfaces, not a redesign of existing screens. Feature-level styling must be based on inspection of the existing Remindo UI before migration.

## Runtime safety

- MainActivity is unchanged.
- The launcher Activity and manifest are unchanged.
- The WebView, React/Vite frontend, JavaScript bridge and asset URL remain active.
- No Compose content is installed into the current application UI in this batch.
- No persistence, alarm, permission, location, voice or Telecom code is changed.

## Acceptance criteria

- [ ] GitHub Actions React build succeeds.
- [ ] Gradle resolves the Compose compiler and Material 3 dependencies.
- [ ] Android debug APK compiles and uploads.
- [ ] User installs the APK and confirms the existing UI and native integrations still work.

Phase 3.1 is not complete until the fresh build succeeds. The batch is additive and deliberately does not switch the launcher to Compose.
