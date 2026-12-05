# Remindo Android Architecture

## Current baseline

This repository currently contains a hybrid Android application:

- React + TypeScript renders the user interface from `src/`.
- Vite builds the web application into `dist/`.
- The Android application packages that build into `app/src/main/assets/www/`.
- `MainActivity` hosts the bundled application in a WebView.
- Kotlin classes provide Android platform capabilities, including alarms, reminder calls, local persistence, notifications, weather scheduling, and text-to-speech.

The current Android application ID and Kotlin namespace are both `com.pixel.callreminderprototype`. Do not change either during the migration without an explicit, separately reviewed decision.

## Target architecture

The target is a native Kotlin + Jetpack Compose application. Feature UI and feature logic should be separated, while Android-specific integrations remain behind platform-facing services.

Proposed package layout:

```
com.pixel.callreminderprototype/
  MainActivity.kt
  core/
    common/
    navigation/
    designsystem/
      theme/
      components/
  features/
    reminders/
      domain/
      data/
    automation/
      domain/
      data/
    todo/
      domain/
      data/
    weather/
      domain/
      data/
    voice/
    onboarding/
    tablets/
    auto/
    hydration/
  data/
    local/
    identity/
  platform/
    webview/
    bridge/
    alarm/
      receiver/
    telecom/
    notification/
    tts/
    permission/
    location/
```

This is a target layout, not a claim that these packages already exist.

## Architectural boundaries

- Compose screens render state and forward user actions. They must not directly own alarm scheduling, Telecom, or low-level persistence.
- Feature ViewModels own screen state and coordinate feature use cases.
- Domain models and use cases express application rules without depending on Android UI classes.
- Repositories expose data operations to the domain layer.
- Data implementations own local persistence and serialization.
- Platform services encapsulate Android APIs such as AlarmManager, notifications, Telecom, permissions, and TextToSpeech.
- Voice message composition must be separate from speech playback and TTS engine lifecycle.
- Shared platform services must not be duplicated inside individual reminder features.

## Migration strategy

1. Audit and document the current implementation and establish a passing build baseline.
2. Add the native architecture foundation without changing current user-visible behavior.
3. Move shared Android infrastructure behind clear interfaces.
4. Introduce Compose theme, reusable components, and navigation.
5. Migrate one feature at a time, preserving behavior and stored data.
6. Integrate the voice feature through dedicated message-building and speech-engine components.
7. Verify alarms, reminder calls, permissions, storage, offline behavior, and UI on a physical Android device.
8. Remove the WebView/React runtime only after all required features have been migrated and verified.

## Non-negotiable compatibility rules

- Preserve the application ID and namespace `com.pixel.callreminderprototype`; the target package root remains unchanged.
- Preserve existing reminder records and install identity.
- Preserve alarm scheduling and rescheduling behavior.
- Preserve Telecom call presentation and answer-time speech behavior.
- Preserve permission requirements and onboarding behavior.
- Do not delete old implementations until their replacements pass feature-level tests.
- Keep the original Remindo repository untouched as the reference/backup.
