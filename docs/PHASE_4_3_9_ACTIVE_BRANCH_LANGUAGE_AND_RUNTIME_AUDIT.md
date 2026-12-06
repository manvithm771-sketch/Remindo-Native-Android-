# Phase 4.3.9 — Active Branch Language and Runtime Audit

## Audit scope

This is a read-only source and runtime audit of:
- Default branch: `main`, tree SHA `5bb107d7c559b6cd15eba4154594a37e3b0a43a0`
- Active migration branch: `phase-4.2-native-host-parity`, tree SHA `af60eaca2db75450d81f56100a799ae3561609c9`
- Draft PR: #28, still open and unmerged at audit time.

The counts below are calculated from Git tree blob sizes and file extensions. They are transparent source-byte estimates, not a reproduction of GitHub Linguist's exact classification algorithm. Generated Vite bundles, tests, debug-only sources, documentation, and image assets are reported separately rather than silently mixed into production source percentages.

## Executive result

**The active migration branch is not 100% Kotlin.** It still contains a complete React/TypeScript frontend, generated JavaScript bundles, a WebView release launcher, and a JavaScript bridge.

The migration branch has substantially more native Kotlin than `main`, but its native Compose host is not the production launcher. The 100% Kotlin / 100% Compose objective is therefore not complete.

## Language measurement

### Default branch (`main`)

| Measure | Files | Bytes |
|---|---:|---:|
| Kotlin (`.kt`) | 13 | 131,021 |
| TypeScript (`.ts` + `.tsx`) | 34 | 263,898 |
| Generated JavaScript bundles | 4 | 1,831,279 |

Kotlin share of Kotlin + TypeScript/TSX source bytes: **33.19%**. This is close to the GitHub language panel in the user's screenshot (Kotlin 32.8%, TypeScript 66.1%, Other 1.1%). GitHub's displayed classification may differ slightly due to Linguist rules.

### Active migration branch (`phase-4.2-native-host-parity`)

Production app source, excluding generated bundles, build/lint configuration, tests and debug-only source:

| Measure | Files | Bytes |
|---|---:|---:|
| Kotlin production source (`app/src/main/java`) | 124 | 447,974 |
| TypeScript/TSX frontend source (`src/`) | 40 | 265,589 |

Within this explicitly defined Kotlin + TypeScript/TSX production-source comparison:
- Kotlin: **62.78%**
- TypeScript/TSX: **37.22%**

Additional tracked source:
- Kotlin JVM and instrumentation tests: 27 files, 58,361 bytes.
- Kotlin debug-only source: 1 file, 407 bytes.
- TypeScript/JavaScript build configuration: 2 files (`vite.config.ts`, `eslint.config.js`).
- Generated JavaScript bundles under `app/src/main/assets/www/assets/`: 3 files, 1,830,502 bytes.

The earlier rough 66% TypeScript / 34% Kotlin figure described the old/default-branch snapshot, not the unmerged migration branch. The active branch has improved, but 37.22% of its measured production source bytes are still TypeScript/TSX.

## Remaining TypeScript/TSX responsibilities

The 40 frontend source files are grouped as follows:

| Area | Files | Responsibility still present |
|---|---:|---|
| App shell | 4 | `App.tsx`, root state, screen routing, scheduling hook, storage orchestration and shared app types |
| Reminders | 7 | Home, list, detail, editor, calendar, speech integration and reminder types |
| Automation | 4 | Automation screens/editors and automation types |
| To-do | 7 | List/editor/calendar/progress/task card, motivation data and To-do types |
| Weather | 4 | Weather report, city/settings screen, weather service and types |
| Onboarding | 3 | Account creation, permission gate and onboarding types |
| Shared UI/navigation | 8 | Bottom navigation, swipe controls, incoming-call overlay, time/water inputs, brush stroke and sound effects |
| Entry point/types | 3 | `main.tsx`, reminder type definitions and shared navigation types |

This inventory shows that the remaining frontend is not just configuration. It still contains the React application entry point, screen composition, user interactions, state, scheduling, persistence integration, speech/weather services and shared components.

## Runtime blockers to 100% Kotlin

### 1. Production launcher remains WebView

The main manifest registers `.MainActivity` as MAIN/LAUNCHER. `MainActivity.kt` creates a WebView, initializes the JavaScript bridge, and loads:

`https://appassets.androidplatform.net/assets/www/index.html`

Its own class documentation says visible product screens are rendered by the bundled web app.

### 2. Compose host is not release launcher

`NativeComposeHostActivity.kt` creates `RemindoAppShell` with Jetpack Compose, but its documentation explicitly says it is not registered as the release launcher. A debug-only preview activity subclasses it.

### 3. Gradle still packages React/Vite output

`app/build.gradle.kts` defines `copyReactWebApp`, copies root `dist/` into `app/src/main/assets/www`, and makes `preBuild` depend on that task. The build still depends on the frontend build output.

### 4. React/TypeScript toolchain remains active

`package.json` includes React, React DOM, TypeScript, Vite, the React Vite plugin and TypeScript lint tooling. Its build command runs `tsc -b && vite build`.

### 5. JavaScript bridge remains part of app behavior

`RemindoJavascriptBridge.kt` still exposes app operations to the WebView frontend. `MainActivity.kt` also dispatches browser events and invokes JavaScript for permission and city-location updates.

## Migration status by acceptance gate

| Acceptance gate | Audit result |
|---|---|
| Native Kotlin feature implementations exist | Partially complete |
| Native Compose screens exist | Partially complete |
| All production UI rendered by Compose | **Not complete** |
| React/TSX application source removed | **Not complete** |
| TypeScript/JavaScript app services removed | **Not complete** |
| Vite/React build removed from Android packaging | **Not complete** |
| WebView removed from production host | **Not complete** |
| JavaScript bridge removed | **Not complete** |
| Release MAIN/LAUNCHER is native Compose host | **Not complete** |
| Zero image assets | Not audited as a deletion task; assets remain tracked |
| Device parity and acceptance | Not established by this source audit |

## Recommended migration order

Do not delete the frontend or bundled assets now. First complete and validate native parity in coherent slices:

1. **App orchestration and state:** replace the root React state/screen coordinator with native navigation and shared ViewModels; map every legacy screen and state transition.
2. **Scheduling and persistence:** move the remaining scheduler and storage semantics into Kotlin repositories/use cases, retaining the exact local-data and alarm contracts.
3. **Feature UI parity:** complete all reminder, automation, To-do, weather and onboarding screens in Compose, including editor flows, calendars, swipe interactions, overlays, sounds and empty/error states.
4. **Platform integration:** replace browser events, WebView bridge callbacks, Web Speech and browser lifecycle behavior with native Android APIs and lifecycle-aware state.
5. **Parity and acceptance:** build, run JVM/instrumentation tests, compare every screen and workflow, and complete physical-device acceptance.
6. **Host cutover:** only after explicit approval, make the native Compose activity the release launcher and validate clean release packaging and rollback.
7. **Legacy retirement:** only after cutover is accepted, remove React/TS/Vite/WebView/bridge/bundles and then audit image assets for safe deletion.

## Safety and repository boundaries

- This audit does not change application source code or behavior.
- Original RemindoX was not accessed or changed.
- Destination `main` was not changed.
- PR #28 was not merged.
- No TypeScript, JavaScript, React, WebView, image asset or other legacy file was deleted.
- No release launcher or signing/publishing configuration was changed.

## Completion criterion

Do not report 100% Kotlin until the production application no longer depends on TypeScript, JavaScript, React, Vite output or WebView; all visible screens and app logic run in native Kotlin/Jetpack Compose; automated checks confirm no legacy app source/runtime remains; and physical-device acceptance is complete.
