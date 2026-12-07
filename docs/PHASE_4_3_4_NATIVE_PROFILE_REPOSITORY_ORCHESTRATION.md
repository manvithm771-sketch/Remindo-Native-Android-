# Phase 4.3.4 — Native Profile Repository Orchestration

## Objective

Remove the duplicate account persistence and legacy migration implementation from the JavaScript compatibility bridge. Route the existing bridge contract through the established Kotlin `ProfileRepository` abstraction.

## Implemented

- `RemindoJavascriptBridge.getUserAccount()` now reads through `ProfileRepositoryImpl.getProfile()`.
- `RemindoJavascriptBridge.saveUserAccount(raw)` parses the legacy bridge payload into the Kotlin `UserProfile` domain model and delegates persistence to `ProfileRepositoryImpl.saveProfile()`.
- Added a bridge JSON mapper preserving the legacy keys: `firstName`, `phoneNumber`, `email`, `city`, and `createdAt`.
- The bridge keeps its existing method names and return contracts: empty string for an absent/unreadable account, JSON object for a successful read, and an error JSON object for a failed save.
- Removed duplicate SharedPreferences migration, JSON persistence, normalization and AtomicFile orchestration from the bridge. Those responsibilities now have one Kotlin owner in the profile repository.
- Added instrumentation regression tests for normalized save/read, timestamp preservation, and missing-city rejection.

## Compatibility boundaries

- Existing durable filename `user-account` and SharedPreferences name/keys are unchanged.
- Legacy migration remains one-time and does not invent a city for older records.
- Account field names and bridge method signatures are unchanged.
- Save still requires name, phone number, email and city.
- The WebView/JavaScript bridge remains active as a compatibility adapter; no TypeScript, React, WebView or asset files were removed.
- No changes were made to the original RemindoX repository, destination main branch, PR merge state, or release launcher.

## Validation

Implementation and test source have been committed. CI compilation and instrumentation results are not yet confirmed. Physical-device acceptance has not been performed.

## Next

Continue moving one bounded bridge-owned service contract at a time into native Kotlin repositories/use cases, retaining the bridge adapter until the native host has passed parity and release acceptance.
