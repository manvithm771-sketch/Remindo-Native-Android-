# Phase 4.3.13 — Native Incoming-Call Lifecycle Parity Audit

## Objective

Trace the existing browser-preview incoming-call behavior against Android Telecom, reminder persistence, and native speech. Identify concrete parity gaps before changing call lifecycle behavior.

## Inspected components

- `src/shared/components/IncomingCallOverlay.tsx`
- `src/app/App.tsx`
- `src/features/reminders/services/speech.ts`
- `src/features/reminders/types.ts`
- `app/src/main/java/com/pixel/callreminderprototype/RemindoJavascriptBridge.kt`
- `app/src/main/java/com/pixel/callreminderprototype/MainActivity.kt`
- `app/src/main/java/com/pixel/callreminderprototype/ReminderConnectionService.kt`
- `app/src/main/java/com/pixel/callreminderprototype/platform/telecom/ReminderCallContract.kt`
- `app/src/main/java/com/pixel/callreminderprototype/platform/telecom/TelecomAccountCoordinator.kt`
- `app/src/main/java/com/pixel/callreminderprototype/platform/tts/ReminderSpeechController.kt`
- `docs/PHASE_2_7_TELECOM_VOICE.md`

## Existing behavior confirmed

### Browser-preview flow

- `IncomingCallOverlay` owns preview-only incoming/active call presentation.
- Answer stops the ringtone, changes the overlay to active, and invokes `onAnswered`.
- The overlay schedules speech one second after answer.
- Decline/end stops ringtone and speech, invokes `onEnded`, then closes the overlay.
- `App.tsx` marks the matching reminder occurrence completed from both answer and end callbacks.
- Android builds use `window.RemindoNative.requestIncomingCall(title, spokenMessage)` instead of rendering the browser overlay.

### Android Telecom flow

- Android Telecom owns the real incoming-call UI through the existing `ReminderConnectionService`.
- `ReminderConnectionService` warms TTS before ringing, activates the call on answer, and starts speech after a one-second delay once TTS is ready.
- `ReminderSpeechController` owns per-call speech playback, audio focus, volume restoration and release.
- The shared `ReminderCallContract` already defines optional reminder ID and occurrence timestamp extras.
- The service reads those extras and attempts to mark the matching occurrence completed on reject or answered-call disconnect.

## Confirmed parity gap

The current JavaScript bridge method accepts only `title` and `spokenMessage`. `MainActivity` and `TelecomAccountCoordinator` also forward only those two values. Consequently, normal reminder calls created through the production WebView path do not populate `EXTRA_REMINDER_ID` or `EXTRA_OCCURRENCE_TIME`.

The Telecom service therefore receives a blank reminder ID for these calls. Its completion helper returns without updating the reminder store. The one-second speech timing is present, but the browser-preview completion behavior is not fully carried through the production Android call path.

## Required next implementation

Phase 4.3.14 should thread reminder identity and occurrence time through the complete request path:

1. Extend the native bridge call request to accept optional reminder ID and occurrence timestamp.
2. Pass the two fields from the legacy scheduler payload for normal reminder calls.
3. Preserve optionality for automation and weather calls, which must not accidentally complete a normal reminder with a coincidentally matching identifier.
4. Keep all six existing Telecom extra key strings unchanged.
5. Align native completion timing with the established preview contract: mark the reminder occurrence completed on answer and on decline/end, with an idempotent guard so repeated Telecom callbacks cannot apply duplicate completion work.
6. Keep abort/failed-connection behavior distinct from user decline.
7. Add tests for contract payload propagation and completion decision/idempotency.
8. Run frontend build, Android unit tests, debug APK build and instrumentation tests; then request physical-device verification of answer, decline, end and speech timing.

## Scope and safety

- This phase is a read-only parity audit plus a written implementation specification. No runtime source was changed.
- No Telecom component identity, manifest registration, alarm identity, permission, notification, TTS voice configuration or speech timing was changed.
- No TypeScript, React, WebView, JavaScript bridge, generated bundle or image asset was removed.
- No release launcher cutover, PR merge or destination `main` change was made.
- Original `RemindoX` remains out of scope.

## Validation status

Source inspection completed. This is not a runtime validation result. Android build, automated test execution and physical-device call testing remain required after the follow-on implementation.
