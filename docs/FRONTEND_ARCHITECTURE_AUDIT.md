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
| Gradle cache cleanup completed in Batch 13.2 | The 14 tracked files under `.gradle/` were removed from Git; `.gitignore` excludes `.gradle/` and `**/.gradle/` | Gradle now regenerates local cache state on each clean environment; no machine-specific cache is part of source history | Verify fresh CI build after removal; retain ignore rule |
| Generated WebView bundle is tracked | `app/src/main/assets/www/**` includes hashed JS/CSS output | Source and generated artifacts can drift | Decide whether to keep generated assets committed; verify clean build and packaging before changing policy |
| Deterministic asset sync implemented in Batch 13.3 | `app/build.gradle.kts` now uses Gradle `Sync` from `dist` into Android assets | Stale files in the destination are removed during the build; source assets must still be present in `dist` | Verify APK packaging and runtime resource loading on a clean build; keep generated assets tracked for now |
| Pull-request path filter now includes public assets | Batch 13.4 adds `public/**` to the pull-request filter, matching the push filter | Public-asset-only PRs now match the configured path filter | Verify trigger behaviour with a PR that changes only a public asset |
| No Gradle wrapper | No `gradlew` or `gradle/wrapper/` files in tree | Local/CI Gradle version depends on environment setup | Consider adding wrapper with a pinned compatible Gradle version after validating current AGP setup |
| Legacy project identifiers remain | Root project name and Android namespace/applicationId retain CallReminderPrototype/callreminderprototype identifiers | Renaming could affect install identity and integrations | Preserve until a deliberate migration decision; not a cosmetic cleanup |
| Web fonts use external Google Fonts | `index.html` references fonts.googleapis.com | Font loading depends on network availability | Decide whether offline font packaging is required; no change in this batch |

## Android frontend packaging boundary

The APK currently packages a Vite-built React application in `app/src/main/assets/www/`. Gradle's `preBuild` depends on the frontend asset sync task. The React source remains authoritative; bundled files are generated output. Keep this boundary intact until the native Compose replacement is complete and tested.

## Batch 13.1 — Ignore rules

Added a root `.gitignore` with explicit rules for Gradle state/build output, Android local configuration and native intermediates, Node/Vite output, IDE metadata, OS files, local environment files and logs. The existing `app/src/main/assets/www/` directory is deliberately not ignored or removed: it remains part of the current WebView APK pipeline until deterministic packaging is implemented and verified. Adding ignore rules does not untrack existing `.gradle/` files; that is a separate next step.

## Batch 13.2 — Remove tracked Gradle cache

After the user confirmed the Batch 13.1 APK workflow succeeded, the 14 tracked files under `.gradle/` were removed from the working branch. These files were Gradle-generated checksums, execution history, file hashes, locks and build-output cleanup metadata; they are not application source or Gradle wrapper files. The root `.gitignore` already excludes `.gradle/` and `**/.gradle/`. The Gradle build regenerates cache state as needed. No Android source, Gradle build script, wrapper, or WebView asset was changed in this batch.

Acceptance gate: run the APK workflow from this commit to prove the build succeeds without the repository-tracked cache. Do not proceed to asset packaging changes until this clean-cache build passes.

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


## Batch 13.4 — Align workflow path filters

The pull-request trigger now includes `public/**`, matching the push trigger. This closes the prior gap where a pull request changing only public assets could be skipped by the APK workflow. No build commands, dependencies, Android source, or application behaviour changed. A manual workflow run validates the build but does not prove path-filter matching; trigger behaviour requires a PR whose changed files are limited to `public/**`.


## Batch 13.3 — Deterministic WebView asset packaging

The Gradle frontend task keeps its existing name, `copyReactWebApp`, and its existing source (`dist/`), destination (`app/src/main/assets/www/`) and `preBuild` dependency. Its task type is now Gradle `Sync` instead of `Copy`. `Sync` copies the current Vite build and removes destination files that are not present in the current `dist/`, preventing stale hashed JS/CSS bundles from accumulating across builds. The React/Vite build order and WebView asset URL remain unchanged.

Generated WebView assets remain tracked in Git during this validation stage. This change does not delete tracked asset files directly or change `.gitignore`. A successful clean APK build and physical-device checks of HTML, JS, CSS, images and offline loading are required before deciding whether generated assets should remain tracked or be untracked.


## Batch 13.5 — Gradle Wrapper bootstrap stage

The repository does not yet contain wrapper files. To avoid manually fabricating the executable wrapper JAR, the build workflow now has a one-time manual-dispatch bootstrap step. It uses the already configured Gradle 8.9 installation to run the official `wrapper` task, pins the official Gradle 8.9 binary distribution and its published SHA-256, verifies the generated wrapper JAR against Gradle's published 8.9 wrapper-JAR SHA-256, and commits the generated wrapper files to the selected working branch. The existing APK build in that same run continues using the installed Gradle 8.9; switching the build command to `./gradlew` is a separate follow-up after the wrapper commit is verified.

The wrapper launchers are also included in both push and pull-request path filters. This is an intentionally temporary bootstrap mechanism; remove it after the wrapper has been committed and switch CI to `./gradlew`.
