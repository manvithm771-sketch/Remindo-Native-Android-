# Phase 2.7 — Telecom and voice separation

## Batch 1 — Speech policy boundary
- Moved the application-scoped `ReminderTtsPreloader` into `platform/tts/`.
- Added `ReminderSpeechMessageFactory` to build the greeting and spoken body independently of Telecom and the TTS engine.
- Preserved greeting windows: 05:00–11:59, 12:00–15:29, 16:30–20:29; no greeting in the existing gaps.
- Preserved the one-second post-answer delay and the six Telecom extra key strings.

## Batch 2 — Per-connection voice lifecycle
- Added `platform/tts/ReminderSpeechController.kt`.
- Moved per-connection TTS attachment, utterance callbacks, fallback-engine setup, speech submission, audio focus, media-volume adjustment/restoration and release into the controller.
- `ReminderConnectionService` now coordinates call state and delegates speech lifecycle to the controller.
- The application-scoped warm engine remains owned by `ReminderTtsPreloader`.
- Preserved shared-engine/fallback behaviour, male-English voice selection in the preloader, fallback locale/pitch/rate, speech rate/pitch, utterance ID format, audio focus request type, maximum media-volume behaviour and cleanup on speech completion/error/stop or call termination.
- Preserved call answer/reject/disconnect/abort semantics, reminder completion tracking, Telecom component identity and the one-second post-answer delay.

## Batch 3 — Telecom payload contract
- Added `platform/telecom/ReminderCallContract.kt` as the canonical owner of the six existing extra keys and Bundle construction.
- All incoming-call producers use the shared contract builder.
- `ReminderConnectionService` retains constant aliases for source compatibility; the literal key values remain unchanged.
- Optional caller name, reminder ID and occurrence timestamp are omitted when not supplied, matching the prior producer-specific payloads.

## Preserved platform contract
- Service component remains `.ReminderConnectionService` with the same manifest registration.
- Existing key strings remain:
  - `extra_reminder_title`
  - `extra_caller_name`
  - `extra_speech_language`
  - `extra_spoken_message`
  - `extra_reminder_id`
  - `extra_occurrence_time`
- No receiver class, permission, notification, PendingIntent, alarm action/request code, or scheduling behaviour was changed.

## Verification checklist
Source-level verification is recorded after the final Phase 2.7 integration review. APK build and device verification are required before Phase 2.7 is considered device-verified.
