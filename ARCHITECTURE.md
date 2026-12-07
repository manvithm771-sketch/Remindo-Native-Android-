# Remindo Android Architecture

## Source sets
- `app/src/main/java`: production Kotlin application.
- `app/src/test/java`: local JVM unit tests.
- `app/src/androidTest/java`: Android device/emulator tests.

All three intentionally use the same package root. They are separate Gradle
source sets, not duplicate production code. Kotlin files correctly use Android's
conventional `java` source directory.

## Production package map
- `application`: process startup, cross-feature workflows and composition orchestration.
- `core/common`: genuinely cross-feature shared values.
- `core/data/local`: shared local persistence primitives.
- `core/designsystem`: reusable Compose components, theme and tokens.
- `core/navigation`: application shell, destinations and feature navigation.
- `core/presentation`: shared UI state/event primitives.
- `core/di`: composition root and manual dependency construction.
- `features/<name>/domain`: models, policies, repository and capability contracts.
- `features/<name>/data`: repositories, local/remote sources and mappers/codecs.
- `features/<name>/presentation`: Compose screens, UI state, ViewModels and factories.
- `platform`: thin Android adapters for alarms, Telecom, notifications, permissions,
  identity, location, lifecycle, host windows and text-to-speech.

## Dependency direction
```text
Presentation -> Domain <- Data
Application -> feature contracts + concrete implementations
Platform -> application services + feature-owned domain contracts
Core -> no feature-specific dependencies
```

Feature domain code must not depend on Android, AndroidX, JSON parsing, data
implementations, presentation or platform adapters. Platform entry points must
not import feature data or presentation implementations. Features must not
import another feature's implementation. Cross-feature workflows belong in
application orchestration, not in platform receivers or UI code.

## Ownership and naming
Each feature owns its domain, data, presentation and tests. Shared code belongs
in core only when genuinely cross-feature. Hydration and tablet workflows are
currently represented inside Automation; this remains a known ownership debt.
Use PascalCase types, camelCase members, UPPER_SNAKE_CASE constants and role-based
names such as `<Feature>RepositoryImpl`, `<Feature>LocalDataSource`,
`<Feature>JsonCodec` and `<Feature>ViewModel`. Keep pure policies in
`domain/policy`, use cases in `domain/usecase`, mapping in `data/mapper`,
persistence in `data/local`, and repository implementations in
`data/repository`.

## Automated enforcement
CI checks native integration contracts, feature boundaries, and Kotlin
architecture contracts. The architecture checker verifies package-to-directory
consistency across all three source sets, pure feature-domain dependencies, and
the rule that platform code cannot import feature data/presentation layers.

## Remaining architectural work
Hydration and tablet are still categories within the Automation feature and
share its record model, storage contract and presentation flow. Separating them
requires an explicit ownership and persistence migration plan; moving folders
alone would create misleading boundaries and risks changing existing user data.
That work is not declared complete.

All refactors must preserve persisted filenames/keys, legacy migrations,
reminder scheduling, notification routes, Telecom payloads, speech scripts and
the existing Compose UI. Changes to those contracts require targeted tests.
