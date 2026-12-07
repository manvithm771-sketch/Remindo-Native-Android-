# Remindo Android Architecture

## Source sets
- `app/src/main/java`: production Kotlin application.
- `app/src/test/java`: local JVM unit tests.
- `app/src/androidTest/java`: Android device/emulator tests.

All three intentionally use the same package root. They are separate Gradle
source sets, not duplicate production code. Kotlin files correctly use Android's
conventional `java` source directory.

## Production package map
- `application`: process startup, composition root, dependency construction,
  cross-feature workflows and feature navigation graphs.
- `core/common`: genuinely cross-feature shared values.
- `core/data/local`: shared local persistence primitives.
- `core/designsystem`: reusable Compose components, theme and tokens.
- `core/navigation`: route identifiers and generic navigation primitives only.
- `core/presentation`: shared UI state/event primitives.
- `features/<name>/domain`: models, policies, use cases, repository and capability contracts.
- `features/<name>/data`: repositories, local/remote sources and mappers/codecs.
- `features/<name>/presentation`: Compose screens, UI state, ViewModels and factories.
- `platform`: thin Android adapters for alarms, Telecom, notifications, permissions,
  identity, location, lifecycle, host windows and text-to-speech.

## Dependency direction
```text
Feature presentation -> feature domain <- feature data
Application -> feature contracts + concrete implementations
Platform -> application services + feature-owned domain contracts
Core -> no feature, application or platform dependencies
```

Feature domain code must not depend on Android, AndroidX, JSON parsing, data
implementations, presentation or platform adapters. Platform entry points must
not import feature data or presentation implementations. Core must not import
features, application or platform. Features must not import another feature's
implementation. Cross-feature workflows and feature route registration belong
in application orchestration, not in core or platform receivers.

## Ownership and naming
Each feature owns its domain, data, presentation and tests. Shared code belongs
in core only when genuinely cross-feature. Hydration and tablet workflows are
currently represented as categories within Automation. Their speech and meal-timing policies are separated under
`automation/domain/policy/{hydration,tablets}`; their dedicated quantity and meal
controls live under `automation/presentation/{hydration,tablets}`. The shared editor,
record model and persistence remain owned by Automation. A full
ownership split would require a persistence migration and regression tests.
Use PascalCase types, camelCase members, UPPER_SNAKE_CASE constants and
role-based names such as `<Feature>RepositoryImpl`,
`<Feature>LocalDataSource`, `<Feature>JsonCodec` and
`<Feature>ViewModel`. Keep policies in `domain/policy`, use cases in
`domain/usecase`, mapping in `data/mapper`, persistence in `data/local`,
and repository implementations in `data/repository`.

## Automated enforcement
CI checks native integration contracts, feature boundaries, and Kotlin
architecture contracts. The architecture checker verifies package-to-directory
consistency across all three source sets, pure feature-domain dependencies,
platform-to-feature implementation boundaries, and the rule that core cannot
depend on feature, application or platform code.

## Remaining architectural work
Hydration and tablet still share Automation's generic record model, repository,
storage and category screens. They are not yet independent feature slices.
Extracting them safely requires dedicated feature contracts, adapters, migration
coverage and UI regression checks; moving directories alone would be cosmetic.

All refactors must preserve persisted filenames/keys, legacy migrations,
reminder scheduling, notification routes, Telecom payloads, speech scripts and
the existing Compose UI. Changes to those contracts require targeted tests.
