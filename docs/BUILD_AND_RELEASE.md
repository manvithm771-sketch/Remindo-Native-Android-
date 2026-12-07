# Build and Release

## Native-only Android build

The repository now builds the Android application directly with Kotlin, Gradle and Jetpack Compose. The React/Vite frontend build, npm installation, TypeScript compilation, WebView asset-copy task and WebView dependency have been removed.

GitHub Actions workflow: `.github/workflows/build-apk.yml`

The workflow is responsible for:

1. Checking out the repository.
2. Setting up JDK 17 and Gradle 8.9.
3. Installing Android SDK platform 35 and build tools 35.0.0.
4. Verifying native application source and manifest contracts.
5. Running Android unit tests.
6. Running Android instrumentation tests on an API 35 emulator.
7. Building the debug APK.
8. Building an unsigned release APK and verifying its merged launcher manifest.
9. Uploading APKs and test reports as workflow artifacts.

## Validation policy

A successful Gradle build proves compilation and packaging, not complete runtime correctness. Device-level verification is still required for:

- Reminder creation, editing, recurrence and completion
- Exact alarm scheduling and restoration after reboot/time changes
- Automation scheduling for Tablets, Auto Reminder, Hydration and Weather
- Telecom account setup and incoming reminder calls
- One-second answer-to-speech delay and spoken message correctness
- Weather retrieval and offline behavior
- Profile onboarding, city selection and permission refresh
- Local persistence and migration of existing user data
- Compose navigation, page styling, scrolling and touch interactions

Record the exact commit SHA and workflow run for every APK. Do not claim physical-device acceptance from emulator results alone.

## Release safety

- The production launcher is `NativeComposeHostActivity`.
- The legacy WebView launcher and JavaScript bridge have been removed.
- The unsigned release APK is a verification artifact, not a signed Play Store release.
- Do not publish, sign or change Play Store tracks without separate explicit authorization.
- Keep the original RemindoX repository untouched.
