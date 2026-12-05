# Phase 3.8.2 — Profile persistence and legacy compatibility

## Implementation

Added `ProfileRepositoryImpl` as the data-layer implementation of the existing
`ProfileRepository` contract.

The adapter uses the existing `data.local.DurableJsonStore`; it does not create
a second storage mechanism or change that shared store.

## Verified original RemindoX format

- Durable document name: `user-account`
- Durable location: `filesDir/remindo-data/user-account.json`
- JSON fields: `firstName`, `phoneNumber`, `email`, `city`, `createdAt`
- Legacy SharedPreferences file: `call_reminder_user_account`
- Legacy keys: `first_name`, `phone_number`, `email`, `created_at`

## Compatibility behaviour implemented

- Existing durable JSON is authoritative.
- Legacy SharedPreferences are migrated only when the durable document does not
  exist, and only when name, phone number and email are present.
- The old migration did not contain a city value; migrated city remains blank.
- Reads require name, phone number and email, while allowing a blank city for
  legacy records, matching the original Android bridge.
- Writes require all four profile fields, trim whitespace, lowercase email
  using `Locale.ROOT`, and preserve a supplied positive `createdAt` value.
- When a new profile has no positive timestamp, the adapter records the current
  time.
- No Firebase, remote database, network call, new preference namespace, or
  second local file is introduced.

## Scope boundary

This phase adds the persistence adapter and preserves the creation timestamp
in the domain model. It does not connect the repository to a ViewModel, Compose
screen, onboarding navigation, WebView bridge, or MainActivity. Those remain
later integration work.

## Validation still required

- GitHub Actions build result.
- Device test covering a fresh profile save/read.
- Device test covering migration from the legacy SharedPreferences record.
- Device test confirming an existing durable profile is not overwritten by
  stale legacy preferences.
