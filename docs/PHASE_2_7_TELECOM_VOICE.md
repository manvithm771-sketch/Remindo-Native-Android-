# Phase 2.7 — Telecom and voice separation (batch 1)

## Changes
- Moved the application-scoped `ReminderTtsPreloader` into `platform/tts/`.
- Added `ReminderSpeechMessageFactory` to own spoken greeting/body composition independently of the Telecom service.
- Updated the Telecom service, reminder receiver and MainActivity imports to the new TTS package.
- ReminderConnectionService remains at its original class/package and manifest identity.

## Preserved speech policy
- Greeting windows remain 05:00–11:59, 12:00–15:29, 16:30–20:29, with no greeting in the existing gaps.
- Spoken text remains `Hello boss.`, optional greeting, then custom spoken message or reminder title.
- The one-second post-answer delay is unchanged.
- Shared TTS preloading, male-English voice selection, fallback engine, speech rate/pitch, audio focus/volume handling and cleanup logic are not redesigned in this batch.

## Preserved Telecom contract
- ReminderConnectionService class name and manifest registration unchanged.
- All six EXTRA_* keys unchanged.
- Incoming-call creation and answer/reject/disconnect/abort handling remain in the existing Connection implementation.
- No receiver, permission, notification, PendingIntent, or alarm changes.

## Remaining work in Phase 2.7
- Extract per-connection TTS playback/audio lifecycle from the Telecom Connection into a dedicated voice controller.
- Consolidate Telecom extras/call payload contract without changing key strings or callers.
- Verify all incoming-call entry points (normal reminder, automation, weather and test call) against the same contract.

## Verification
Source changes and reference updates committed. APK build and device verification are pending.
