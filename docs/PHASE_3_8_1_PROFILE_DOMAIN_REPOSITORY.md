# Phase 3.8.1 — Profile Domain Model and Repository Contract

## Objective

Introduce the native domain representation and repository boundary for the single Remindo account profile without changing onboarding, UI, persistence, or production startup behaviour.

## Added files

- `features/profile/domain/model/UserProfile.kt`
- `features/profile/domain/repository/ProfileRepository.kt`

## Domain model

`UserProfile` currently models the four account fields collected by the existing Remindo account setup:

- `name`
- `phoneNumber`
- `email`
- `city`

No new account identifier, registration timestamp, authentication state, or cloud-specific field is introduced.

## Repository contract

- `getProfile(): UserProfile?` — returns the locally stored profile, or null when no profile exists.
- `saveProfile(profile)` — persists the supplied profile through the data-layer implementation.

The domain contract contains no Android Context, JSON, SharedPreferences, file paths, or platform APIs.

## Compatibility boundary

This subphase deliberately does not implement a persistence adapter. Before doing so, Phase 3.8.2 must inspect the original profile storage implementation and establish the exact storage location, serialization keys, defaults, validation rules, and legacy migration behaviour. The model property names are domain names; they must not be assumed to be legacy JSON or preference keys.

The existing profile/onboarding UI, WebView bridge, MainActivity, and production launcher are unchanged.

## Verification

- Source changes are isolated to the profile domain package and CI branch trigger.
- Build verification is required before marking this subphase implementation complete.
- No PR is merged and no default branch is modified.
