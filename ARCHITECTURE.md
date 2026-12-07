# Remindo Android Architecture

## Architectural rules

Remindo is a single Android application organized as a modular-by-feature codebase. Package boundaries are enforced even while Gradle uses one application module.

### Production source layout

`app/src/main/java/com/pixel/callreminderprototype/`

- `application/`: application-wide orchestration that coordinates multiple features. It must not own feature UI or feature persistence.
- `core/common/`: platform-independent shared values and utilities used by multiple features.
- `core/data/local/`: reusable low-level persistence infrastructure. Feature-specific records stay inside their owning feature.
- `core/designsystem/components/`: reusable Compose components. Feature-specific screens do not belong here.
- `core/designsystem/theme/` and `tokens/`: theme and design tokens.
- `core/di/`: application composition root and dependency construction.
- `core/navigation/`: route registry, NavHost composition, and feature destination registration. Navigation must not own feature business rules.
- `core/presentation/`: reusable presentation primitives and UI event infrastructure.
- `features/<feature>/domain/`: feature-owned models, repository contracts, policies, and scheduling contracts. No Android framework dependencies.
- `features/<feature>/data/local/`: feature-owned local persistence adapters and storage codecs.
- `features/<feature>/data/remote/`: remote data sources and transport clients.
- `features/<feature>/data/mapper/`: data-to-domain mapping.
- `features/<feature>/presentation/`: Compose screens, feature state, ViewModels, and factories.
- `platform/<capability>/`: Android framework integrations such as alarm, host, identity, lifecycle, location, notification, permission, telecom, and TTS.

### Test source layout

- `app/src/test/java/`: fast local JVM tests. Mirror production package ownership.
- `app/src/androidTest/java/`: Android-dependent integration and migration tests. Mirror production package ownership.
- Test names end in `Test` or `InstrumentedTest`; test class names describe the behaviour or owner being verified.

## Kotlin naming standard

- Packages: lowercase, one responsibility per package.
- Types: PascalCase; names express a domain concept or technical role.
- Compose UI: `<Feature><Purpose>Screen` for route-level screens; reusable visual elements use `<Purpose>Component` or a precise noun.
- ViewModels: `<Feature>ViewModel`; factories: `<Feature>ViewModelFactory`.
- Repository contracts: `<Feature>Repository`; implementations: `<Feature>RepositoryImpl`.
- Local persistence adapters: `<Feature>LocalDataSource` or a more precise name when the adapter has a narrower responsibility.
- Remote adapters: `<Provider><Feature>DataSource` or `<Provider>Client`.
- Policies: `<Concept>Policy`; coordinators: `<Capability>Coordinator`; Android adapters: prefix with `Android` only when it distinguishes the platform implementation from a contract.
- Kotlin source filenames match their primary top-level declaration. Files containing multiple top-level declarations are allowed only when those declarations form one cohesive unit; otherwise split them by responsibility.
- Avoid generic names such as `Utils`, `Helper`, `Manager`, and `Common` unless the type's responsibility is genuinely broad and precisely documented.

## Dependency direction

1. Presentation depends on its feature's domain contracts and models.
2. Feature data implements its feature's domain contracts.
3. Feature domain does not depend on presentation, data, Android framework APIs, or another feature.
4. Platform adapters implement feature-owned platform contracts; feature code does not instantiate Android platform services.
5. Cross-feature coordination is explicit and application-owned. Features exchange narrow contracts or immutable projections, not each other's ViewModels or data implementations.
6. The composition root wires implementations. Screens and navigation do not construct repositories or data sources.

## Compatibility and change safety

- Preserve SharedPreferences names and keys, durable JSON filenames and schemas, alarm actions/request codes/PendingIntent identity, manifest component names, and notification/Telecom payload contracts unless a separately reviewed migration explicitly changes them.
- File moves and symbol renames must update imports, reflection/manifest references, scripts, tests, and documentation in the same change.
- Do not mix architecture-only changes with UI redesign or product behaviour changes.
- Every architecture phase must pass source-contract checks, JVM tests, instrumentation tests, and debug/release build verification. A failed emulator launch is reported separately from test assertion failures.
