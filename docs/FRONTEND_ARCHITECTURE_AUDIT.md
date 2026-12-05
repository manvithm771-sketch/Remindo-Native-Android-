# Frontend Architecture Audit

Branch: `native-architecture-foundation`

This document records the remaining frontend/repository findings after Batches 1–12. It distinguishes verified structure from proposed cleanup; no cleanup below should be considered implemented unless a later batch records it.

## Current frontend structure

- App composition and app-level state: `src/app/`
- Feature-owned screens, services, types and data: `src/features/{reminders,automation,weather,todo,onboarding}/`
- Shared UI, inputs, navigation and services: `src/shared/`
- Global CSS: `src/styles/`
- Entry point: `src/main.tsx`
- Compatibility type barrel: `src/types/reminder.ts`

No root-level `src/components/`, `src/hooks/`, `src/services/` or `src/data/` directories remain. The compatibility barrel is intentionally retained until all consumers are verified and the compiler gate passes.

## Verified remaining import cleanup

Batch 12 found that `src/shared/services/soundEffects.ts` still imported `TabId` through `src/types/reminder.ts`. It now imports directly from `src/shared/navigation/types.ts`. This is a dependency-direction cleanup only; runtime logic is unchanged.

## Build and repository hygiene findings

| Finding | Evidence | Risk | Planned treatment |
|---|---|---|---|
| `.gitignore` added in Batch 13.1 | Root ignore file now excludes Gradle caches/build output, Android local/native intermediates, Node/Vite output, IDE metadata, local environment files and logs | New local generated files are less likely to enter source history; previously tracked files remain tracked until explicitly removed | Batch 13.2 will remove only verified tracked Gradle cache files after build verification |
| Gradle cache is tracked | `.gradle/9.3.1/**` files exist in Git | Machine-specific generated state pollutes source history | First prove clean CI build; then remove tracked cache files and ignore `.gradle/` |
| Generated WebView bundle is tracked | `app/src/main/assets/www/**` includes hashed JS/CSS output | Source and generated artifacts can drift | Decide whether to keep generated assets committed; verify clean build and packaging before changing policy |
| Asset copy does not clean destination | `app/build.gradle.kts` uses Gradle `Copy` from `dist` into Android assets | Old hashed bundles may remain after newer builds | Replace with deterministic sync/clean strategy in a separately tested change |
| Pull-request path filter omits public assets | Push filter includes `public/**`; pull-request filter does not | A PR changing only public assets may not trigger APK build | Align filters and test workflow triggers |
| No Gradle wrapper | No `gradlew` or `gradle/wrapper/` files in tree | Local/CI Gradle version depends on environment setup | Consider adding wrapper with a pinned compatible Gradle version after validating current AGP setup |
| Legacy project identifiers remain | Root project name and Android namespace/applicationId retain CallReminderPrototype/callreminderprototype identifiers | Renaming could affect install identity and integrations | Preserve until a deliberate migration decision; not a cosmetic cleanup |
| Web fonts use external Google Fonts | `index.html` references fonts.googleapis.com | Font loading depends on network availability | Decide whether offline font packaging is required; no change in this batch |

## Android frontend packaging boundary

The APK currently packages a Vite-built React application in `app/src/main/assets/www/`. Gradle's `preBuild` depends on the frontend-copy task. The React source remains authoritative; bundled files are generated output. Keep this boundary intact until the native Compose replacement is complete and tested.

## Batch 13.1 — Ignore rules

Added a root `.gitignore` with explicit rules for Gradle state/build output, Android local configuration and native intermediates, Node/Vite output, IDE metadata, OS files, local environment files and logs. The existing `app/src/main/assets/www/` directory is deliberately not ignored or removed: it remains part of the current WebView APK pipeline until deterministic packaging is implemented and verified. Adding ignore rules does not untrack existing `.gradle/` files; that is a separate next step.

## Explicitly not done in Batch 12

- No Kotlin source moves or package changes.
- No manifest, application ID, namespace or permission changes.
- No Compose plugin/dependencies.
- No UI or business-logic changes.
- No generated asset/cache deletion.
- No workflow or Gradle build-pipeline changes.

## Completion gates

1. Repository-wide search confirms only intentional compatibility imports remain.
2. TypeScript build and lint are run and any existing warnings/errors are recorded.
3. Build output packaging is made deterministic and verified from a clean checkout.
4. Git ignores and generated-file policy are implemented without losing required source assets.
5. APK workflow succeeds and a physical-device smoke test passes.
