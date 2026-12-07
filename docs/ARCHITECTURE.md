# Remindo Android Architecture

## Current implementation

The Android application is now launched by a native Kotlin Activity:

- `NativeComposeHostActivity` is the production launcher.
- Jetpack Compose owns the application UI and navigation.
- Feature screens, ViewModels, repositories and domain models are implemented in Kotlin.
- Android alarms, notifications, Telecom, permissions, location and TextToSpeech are handled by native platform components.
- Feature data is stored locally; the app does not require a cloud database for core reminder data.
- The legacy React/TypeScript source, JavaScript bundles, WebView host, JavaScript bridge and WebView build dependency have been retired from the active repository.

The application ID and namespace remain `com.pixel.callreminderprototype`. Do not change either without a separate compatibility review.

## Package architecture

```
com.pixel.callreminderprototype/
  core/
    designsystem/
      components/
      theme/
      tokens/
    navigation/
    presentation/
    session/
  data/
    local/
  features/
    automation/
      data/
      domain/
      presentation/
    onboarding/
      domain/
      presentation/
    profile/
      data/
      domain/
      presentation/
    reminders/
      data/
      domain/
      presentation/
    todo/
      data/
      domain/
      presentation/
    weather/
      data/
      domain/
      presentation/
  platform/
    alarm/
    host/
    lifecycle/
    location/
    notification/
    permission/
    telecom/
    tts/
  *AlarmReceiver.kt
  ReminderConnectionService.kt
  ReminderNotification.kt
  InstallIdentity.kt
```

## Ownership rules

- Compose screens render state and forward user actions. They do not own low-level persistence, AlarmManager, Telecom or TTS lifecycle.
- Feature ViewModels own presentation state and coordinate feature operations.
- Domain models and policies express product rules without depending on Compose UI.
- Repositories and data implementations own local persistence and serialization.
- Platform components encapsulate Android APIs.
- Reminder, automation and weather alarm delivery share native scheduling and Telecom boundaries.
- Speech message composition is separate from TextToSpeech playback.
- Navigation destinations and back-stack policy belong to `core/navigation`.

## Native application requirements

1. Keep 100% of application UI and application logic in Kotlin.
2. Keep all visible UI in Jetpack Compose.
3. Keep React, TypeScript, JavaScript, WebView and JS bridge out of the application runtime and build pipeline.
4. Preserve reminder, automation, weather, tablets, auto reminder, hydration, To-do, profile, onboarding, permissions, notifications, alarms, Telecom and speech behavior.
5. Preserve existing local user data and installation identity.
6. Keep Android-specific APIs behind platform-facing classes.
7. Verify the debug and unsigned release builds, unit tests, emulator instrumentation and physical-device behavior.
8. Audit image/resource references before removing any retained image assets.

## Compatibility and safety boundaries

- The original RemindoX repository remains untouched.
- The application ID and namespace must remain unchanged.
- Existing persisted JSON contracts, SharedPreferences migration paths, alarm identities, PendingIntent identities and Telecom account identity must remain compatible.
- A green build does not by itself prove UI or device-level parity.
- Do not remove retained PNG/JPG assets until every native screen and resource reference has been audited.
