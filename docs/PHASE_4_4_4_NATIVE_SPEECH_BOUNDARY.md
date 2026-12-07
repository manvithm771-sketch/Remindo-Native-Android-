# Phase 4.4.4 — Native Speech Boundary

## Status
Implementation committed on `phase-4.2-native-host-parity`. Native Compose now has a typed Android speech host and an Android TextToSpeech coordinator that has no WebView or JavaScript dependency.

## Changes
- Added `NativeSpeechHost`, a typed contract for native speak/stop operations.
- Added `NativeSpeechCoordinator`, which owns Android TextToSpeech initialization, pending-request handling, utterance lifecycle events, voice selection, and release.
- Added `NativeSpeechRequestPolicy` to trim/bound text, clamp rate/pitch, reject blank requests, and normalize utterance IDs.
- `NativeComposeHostActivity` owns the coordinator and implements the native host contract.
- The existing Telecom reminder speech path remains on `ReminderSpeechController`; its prewarm, one-second post-answer delay, completion and release behavior are unchanged.
- The existing `MainActivity` Web Speech adapter and JavaScript bridge remain as a compatibility path for the still-active React/WebView host. This phase does not claim those callers have been retired.

## Tests
Four JVM tests cover blank input, trimming, text/ID bounds, rate/pitch clamping and generated IDs.

## Compatibility and scope
- Existing React/WebView speech bridge is unchanged.
- Existing Telecom call speech controller is unchanged.
- Existing reminder voice selection and speech timing are unchanged.
- No feature UI, reminder scheduling, data schema, manifest launcher or production host changed.
- No React, TypeScript, JavaScript, WebView or image assets deleted.
- Original `RemindoX` and destination `main` remain untouched.

## Validation
- [x] Native speech host contract and Android coordinator added.
- [x] Request normalization tests added.
- [ ] CI unit tests and debug APK build.
- [ ] API 35 instrumentation suite.
- [ ] Physical-device verification of native speech, utterance callbacks, stop behavior and installed offline voice availability.

Implementation is committed; automated and device validation are pending.
