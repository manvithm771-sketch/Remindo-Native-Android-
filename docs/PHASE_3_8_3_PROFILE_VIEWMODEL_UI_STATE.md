# Phase 3.8.3 — Profile ViewModel and UI state

## Scope delivered

- Added immutable `ProfileFeatureState` for the loaded profile, editable form
  values and save-in-progress state.
- Added one-time events for user messages and successful profile saves.
- Added `ProfileViewModel` to load, edit and save profile data through the
  `ProfileRepository` contract only.
- Added `ProfileViewModelFactory` to construct the ViewModel with
  `ProfileRepositoryImpl` and application context.

## Validation rules

- Name is required.
- Phone number must contain exactly 10 numeric digits.
- Email must match a basic address pattern with a domain suffix.
- City is required for a new or edited profile.

The phone rule matches the existing Remindo account setup requirement.
The repository remains responsible for persistence normalization and
compatibility.

## Data and architecture boundaries

- The ViewModel has no Android Context, SharedPreferences, JSON, file path,
  AtomicFile, AlarmManager, Telecom or network dependency.
- All durable reads and writes go through `ProfileRepository`.
- The existing profile creation timestamp is retained on edits.
- The ViewModel reads the saved record after a successful write so its state
  reflects the repository's authoritative timestamp and normalized values.
- Loading and saving errors are exposed as safe UI state/events; exception
  objects are not exposed to the UI.
- No Compose screen, onboarding navigation, MainActivity, WebView bridge,
  production launcher or original RemindoX source is changed.

## Validation remaining

- Confirm GitHub Actions builds the complete branch.
- Test load with no existing profile.
- Test load and edit of an existing profile while preserving `createdAt`.
- Test required-field, 10-digit phone and email validation.
- Test successful save and reload on the physical device.
