# Phase 4.3.14 — Native Reminder Call Payload and Completion Parity

## Objective

Carry reminder identity and occurrence time from the frontend scheduler through the Android JavaScript bridge and Telecom request, then complete the exact reminder occurrence when the user answers or declines/ends the call.

## Changes

### Payload propagation

- The frontend `App.tsx` now passes four arguments to `RemindoNative.requestIncomingCall`: title, spoken message, reminder ID and occurrence timestamp.
- Reminder ID and timestamp are passed only when the scheduler payload includes an occurrence timestamp. Automation and weather calls pass an empty ID and zero timestamp, so they cannot be interpreted as normal reminder occurrences.
- `RemindoJavascriptBridge`, `MainActivity` and `TelecomAccountCoordinator` forward the new fields.
- `TelecomAccountCoordinator` adds the reminder ID and occurrence timestamp to the existing `ReminderCallContract` extras only when they are valid.
- Existing Telecom extra key strings and the PhoneAccount identity remain unchanged.

### Completion lifecycle

- `ReminderConnectionService` now marks the reminder occurrence completed when Telecom reports that the call was answered.
- Declining/rejecting the call also marks the occurrence completed.
- The disconnect callback remains a fallback for answered calls, guarded by a per-connection completion flag.
- Aborted calls do not mark the reminder completed.
- The one-second post-answer speech delay and TTS lifecycle are unchanged.

### Persistence idempotency

- Added `ReminderCompletionPolicy` to accept only positive occurrence timestamps newer than the stored completion timestamp.
- `ReminderStore.markOccurrenceCompleted` now ignores duplicate timestamps and late callbacks for older occurrences.
- Added five JVM tests covering first completion, duplicate completion, stale callback, newer occurrence and invalid timestamps.

## Files changed

- `src/app/App.tsx`
- `app/src/main/java/com/pixel/callreminderprototype/RemindoJavascriptBridge.kt`
- `app/src/main/java/com/pixel/callreminderprototype/MainActivity.kt`
- `app/src/main/java/com/pixel/callreminderprototype/platform/telecom/TelecomAccountCoordinator.kt`
- `app/src/main/java/com/pixel/callreminderprototype/ReminderConnectionService.kt`
- `app/src/main/java/com/pixel/callreminderprototype/features/reminders/data/ReminderStore.kt`
- `app/src/main/java/com/pixel/callreminderprototype/features/reminders/domain/ReminderCompletionPolicy.kt`
- `app/src/test/java/com/pixel/callreminderprototype/features/reminders/domain/ReminderCompletionPolicyTest.kt`

## Validation status

Implementation and source-level review are complete. Automated CI results must be checked before calling the implementation validated. Physical-device acceptance is still required for:

1. Answering a reminder call and confirming the exact occurrence is completed.
2. Declining a reminder call and confirming the exact occurrence is completed.
3. Ending an answered call and confirming completion is not applied twice.
4. Confirming automation/weather calls do not update normal reminders.
5. Confirming the spoken reminder still starts after the existing one-second delay.
6. Confirming an aborted/failed call does not complete a reminder.

## Scope boundaries

- No Telecom PhoneAccount identity or manifest registration changed.
- No alarm scheduling identity or recurrence policy changed.
- No TTS voice, speech message, audio focus, or one-second delay changed.
- No React, TypeScript, WebView, JavaScript bundle or image asset was removed.
- No release launcher cutover, PR merge, or destination `main` change was made.
- Original `RemindoX` remains untouched and out of scope.
