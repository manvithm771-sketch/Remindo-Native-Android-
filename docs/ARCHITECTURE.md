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

This is a target layout, not a claim that every package is complete.

## Architectural boundaries

- Compose screens render state and forward user actions. They must not directly own alarm scheduling, Telecom, or low-level persistence.
- Feature ViewModels own screen state and coordinate feature use cases.
- Domain models and use cases express application rules without depending on Android UI classes.
- Repositories expose data operations to the domain layer.
- Data implementations own local persistence and serialization.
- Platform services encapsulate Android APIs such as AlarmManager, notifications, Telecom, permissions, and TextToSpeech.
- Voice message composition must be separate from speech playback and TTS engine lifecycle.
- Shared platform services must not be duplicated inside individual reminder features.
- Navigation destinations and back-stack policy belong to `core/navigation`, not feature screens or platform services.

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

## Implemented Kotlin baseline after Phase 2 (2026-12-05)

The following structure exists in the current working branch. This is the implemented hybrid-stage baseline, not the final Compose target:

```
com.pixel.callreminderprototype/
  MainActivity.kt                         # Android host and lifecycle
  RemindoJavascriptBridge.kt              # stable 23-method JS bridge
  *AlarmReceiver.kt                       # Android broadcast entry points
  ReminderConnectionService.kt            # Telecom connection lifecycle
  data/local/DurableJsonStore.kt           # shared durable JSON persistence
  features/
    reminders/{domain/model,data}/         # reminder model and store
    automation/{domain/model,data}/        # automation model and store
    todo/{domain/model,data}/              # to-do model and store
    weather/{domain/model,domain,data}/    # weather models, policy, settings, HTTP and mapping
  core/
    navigation/                            # Compose destination graph and app shell (Phase 3.3)
    designsystem/                          # Compose theme and reusable components (Phase 3.1–3.2)
  platform/
    alarm/                                 # AlarmManager/PendingIntent adapters
    location/                              # device location and reverse geocoding
    permission/                            # permission status and settings coordination
    telecom/                               # call payload, account and weather call delivery
    tts/                                   # Web Speech and reminder-call speech components
    webview/                               # WebView construction and configuration
```

### Verified implementation boundaries

- React/Vite remains the visible UI; the APK packages the built web app in the Android assets directory.
- MainActivity creates the WebView, registers the bridge, owns Activity lifecycle/result callbacks and composes platform coordinators.
- The 23 JavaScript method names and the `RemindoNative` interface name remain compatibility contracts.
- Feature models and stores have feature-owned packages; shared durable JSON file operations remain in `data/local`.
- Android alarm mechanics, location, permission, Telecom account, Web Speech and WebView construction have dedicated platform components.
- Reminder-call message composition and TTS playback are separate; automation category speech composition is feature-owned.
- The Compose design system and navigation shell are additive. The shell is not installed in MainActivity and does not replace the WebView launcher.
- The Compose shell currently uses placeholder destinations only; feature data and platform integrations are not connected to it.

### Known transitional dependencies

See `PHASE_2_10_ARCHITECTURE_INTEGRATION.md` for the reviewed dependency map and explicitly accepted transitional edges. The main remaining targets are store-to-scheduler orchestration, weather report preparation versus Telecom delivery, and bridge-to-feature-store coupling. These should be addressed through small contracts/use cases in later phases, not by changing alarm identities or persistence formats.
