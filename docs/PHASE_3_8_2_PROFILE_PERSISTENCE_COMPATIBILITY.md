# Phase 3.8.2 — Profile Persistence and Legacy-Data Compatibility

## Objective

Establish the exact existing profile persistence contract before implementing a native adapter. This phase must not create a second profile store or silently migrate users to a different schema.

## Confirmed domain contract from Phase 3.8.1

The native profile model contains the account fields:

- name
- phoneNumber
- email
- city

The repository contract exposes a nullable profile read and a profile save operation.

## Compatibility facts and unknowns

The historical Remindo account setup collected name, phone number, email and city. Registration details were also recorded in a Google Sheet workflow. That external registration record is distinct from the on-device profile store and is not changed by this phase.

The exact on-device persistence implementation has not yet been verified from the original repository source in this session. Therefore the following are intentionally marked unknown rather than guessed:

- storage mechanism and storage/file name
- exact serialized keys and value types
- whether registration timestamp is stored locally
- missing-field and default-value behaviour
- legacy SharedPreferences migration behaviour
- overwrite/update semantics and any profile versioning

The GitHub source-file retrieval attempt for the original repository did not return readable source content. No storage adapter or migration code is being fabricated in the absence of that evidence.

## Phase 3.8.2 implementation boundary

Until the original profile persistence source is available and inspected:

- Do not write to a new JSON file or SharedPreferences namespace.
- Do not rename legacy keys or change their value types.
- Do not assume the domain property names are legacy storage keys.
- Do not delete, reset, or rewrite existing user data.
- Do not change the WebView bridge, onboarding UI, MainActivity, or production launcher.
- Do not add Firebase or another cloud dependency.

## Required evidence to complete the adapter

Inspect the original source that reads and writes the account profile, including any JavaScript bridge methods and the underlying storage implementation. Record exact keys, serialization, defaults and migration behaviour. Then implement a thin data-layer adapter that delegates to that existing source of truth and add compatibility tests where the current project test setup permits.

## Status

Compatibility reconnaissance started. Adapter implementation is blocked on verified access to the original on-device profile persistence source. This is an intentional safety gate to prevent profile loss.
