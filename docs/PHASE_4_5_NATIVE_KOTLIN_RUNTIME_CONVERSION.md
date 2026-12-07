# Phase 4.5 — Native Kotlin Runtime Conversion

Date: 2026-12-07
Branch: `main`

## Changes implemented

1. Registered `NativeComposeHostActivity` as the production Android launcher.
2. Routed reminder notification taps to the native Compose host.
3. Removed the legacy `MainActivity` WebView host.
4. Removed `RemindoJavascriptBridge`, `RemindoWebViewFactory`, `WebSpeechCoordinator` and the legacy permission coordinator.
5. Removed the WebView dependency and React/Vite asset-copy task from the Android Gradle build.
6. Removed the Node/npm/React frontend build steps from GitHub Actions.
7. Removed all tracked TypeScript, TSX, JavaScript and generated web bundle source files.
8. Updated architecture and build documentation for the native-only implementation.
9. Added source-contract checks that fail if TypeScript/JavaScript files, Node package manifests, WebView host code or the legacy launcher return.

## Source inventory at the migration checkpoint

- Production Kotlin files under `app/src/main`: 130
- Kotlin source bytes under `app/src/main`: 429,971
- Java source files under `app/src/main`: 0
- TypeScript/TSX source files in the repository: 0
- JavaScript/JSX source files in the repository: 0

This means the Android application source implementation is Kotlin-only. It does not mean the entire repository consists exclusively of Kotlin: Gradle Kotlin DSL, XML manifests/resources, Python verification scripts, Markdown documentation and retained image resources remain.

## Preserved compatibility

- Application ID and namespace remain `com.pixel.callreminderprototype`.
- Reminder, automation, weather, To-do and profile repositories remain Kotlin-owned.
- Native alarm receivers, Telecom connection service, notification delivery, permission host, location host and TextToSpeech host remain registered.
- Existing local persistence and legacy SharedPreferences import paths were not deleted.
- The original RemindoX repository was not modified.

## Validation status

The last fully successful baseline before the production launcher conversion passed Kotlin compilation, unit tests, API 35 emulator instrumentation and debug APK packaging.

A new native-only CI workflow now runs unit tests, emulator instrumentation, debug APK packaging, unsigned release APK packaging and merged release-manifest verification. The first run for the native-only source tree is pending; its result must be checked before calling this conversion validated.

No physical-device test has been performed in this phase.

## Deferred work

- Audit retained PNG/JPG assets and resource references before deleting any images.
- Verify all screens and interactions on the user's Android device.
- Validate reminder calls, exact alarms, reboot/time-change recovery, profile migration, weather and speech on-device.
- Review the unsigned release APK before any signed or Play Store release.

## Acceptance boundary

TypeScript/JavaScript application source and the WebView runtime/build path have been removed from the active repository. Native-only build and device acceptance remain separate validation gates.
