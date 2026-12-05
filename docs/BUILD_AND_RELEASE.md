# Build and Release

## Current APK workflow

The repository currently builds a debug APK through GitHub Actions using `.github/workflows/build-apk.yml`.

The workflow:

1. Checks out the repository.
2. Installs Node.js dependencies.
3. Builds the React frontend with `npm run build`.
4. Sets up JDK 17 and Gradle 8.9.
5. Installs Android SDK platform 35 and build tools 35.0.0.
6. Runs `gradle --no-daemon --stacktrace assembleDebug`.
7. Uploads `app/build/outputs/apk/debug/app-debug.apk` as the `Remindo-debug-apk` artifact.

The workflow supports manual dispatch and relevant source pushes to `main`.

## Baseline

A successful debug APK build was confirmed on 2026-12-04 before native architecture changes began.

A successful build proves compilation and packaging, not complete runtime correctness. Physical-device tests are still required for reminder calls, alarms, permissions, TTS, persistence, and UI behavior.

## Migration build policy

- Keep the existing workflow working while the hybrid app remains in use.
- Do not remove Node/Vite build steps until the React frontend is no longer required by the Android app.
- When Compose is introduced, retain a buildable APK at every migration checkpoint.
- Record the commit SHA and workflow run for each test APK.
- Test the APK on a physical Android device before considering a feature migrated.
- Do not describe a feature as verified based only on a successful Gradle build.
