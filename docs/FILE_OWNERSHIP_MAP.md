# Remindo — File Ownership Map

**Status:** Baseline audit document; Phase 1 input, not an implementation change.  
**Repository:** manvithm771-sketch/Remindo-Native-Android-  
**Branch audited:** native-architecture-foundation  
**Audited source baseline:** 018323ab88aca60bf0b6b02842a0d1afa3697813  
**Audit branch HEAD before this documentation update:** 36caf322226303f7b987b35790bb3ff002e34b80  
**Inventory:** 183 tracked files across 40 directories; recursive Git tree was not truncated. Frontend source comprises 33 TypeScript/TSX files plus `src/index.css` (34 files total).

> This map describes the current repository and proposes ownership for the eventual native architecture. Proposed folders are not claimed to exist. Destinations remain provisional until Phase 1 confirms imports, callers, data formats, manifest registration and runtime behaviour.

## 1. Ownership rules

1. Every production responsibility has one authoritative owner.
2. A feature owns its user-facing workflow and feature-specific state coordination.
3. Shared UI belongs in the design system; shared business rules belong in domain/use-case code.
4. Android APIs belong behind platform-facing components, not inside UI.
5. Persistence implementations belong in data; repository contracts belong in domain.
6. Generated files and caches are not hand-maintained source.
7. Do not move or delete a file until its callers, references, data compatibility and build impact are recorded.
8. During the hybrid period, TypeScript and Kotlin may both contain adapters for the same capability. Distinguish authoritative business rules from platform-specific execution.

## 2. Current top-level repository ownership

| Current path | Current role | Long-term ownership / action |
|---|---|---|
| .github/workflows/build-apk.yml | CI workflow builds frontend and Android debug APK | Keep in GitHub Actions; update gates without breaking APK delivery |
| .gradle/** (14 files) | Local Gradle cache/execution metadata, not application source | Remove from version control after checking ignore rules and confirming no required source is stored there |
| app/ | Android Gradle application module | Keep as Android application module |
| build.gradle.kts | Root Gradle plugin/build configuration | Keep at repository root |
| settings.gradle.kts | Gradle project/module inclusion and root project name | Keep at repository root |
| gradle.properties | Gradle build properties | Keep at repository root |
| package.json and package-lock.json | React/Vite dependency manifest and lockfile | Retain while React/WebView remains |
| vite.config.ts, tsconfig.json, eslint.config.js | Frontend build, type-checking and lint configuration | Keep grouped as frontend tooling |
| index.html | Vite frontend entry HTML | Retain during hybrid stage; not Android manifest |
| metadata.json | Project/tooling metadata; exact consumer unconfirmed | Inspect references before deciding |
| public/ | Original frontend static assets copied by Vite | Source assets during hybrid stage; classify before deduplication |
| src/ | React/TypeScript source | Retain during hybrid stage; eventually replaced after native parity |
| docs/ | Architecture, coding, build and migration documentation | Keep engineering documentation here |

## 3. Current TypeScript source ownership

### Application composition

| Current file | Current responsibility | Proposed owner |
|---|---|---|
| src/main.tsx | Frontend bootstrap and React root mount | Legacy frontend bootstrap; remove only after React migration |
| src/App.tsx | Main application composition, screen routing/state, feature coordination, stores and native bridge calls | Transitional composition root; future core/navigation plus feature ViewModels/state holders |
| src/index.css | Global frontend styles and visual tokens | Legacy styling; translate design tokens into core/designsystem during Compose work |

### Feature UI components

| Current file | Current responsibility | Proposed owner |
|---|---|---|
| src/components/ReminderHomeView.tsx | Reminder home/dashboard view | features/dashboard/ui or features/reminders/ui; confirm ownership |
| src/components/RemindersListView.tsx | Reminder list | features/reminders/ui |
| src/components/ReminderDetailView.tsx | Reminder detail | features/reminders/ui |
| src/components/ReminderEditorView.tsx | Create/edit normal reminder UI and editor logic | features/reminders/ui; validation rules belong in domain/use cases |
| src/components/RemindersCalendarView.tsx | Reminder calendar | features/calendar/ui or reminder sub-screen; decide shared ownership |
| src/components/AutomationView.tsx | Automation overview and presentation | features/automation/ui |
| src/components/AutomationEditorView.tsx | Automation collection/editor navigation | features/automation/ui |
| src/components/AutomationItemEditorView.tsx | Create/edit automation item and subtype inputs | features/automation/ui; split subtype editors only if justified |
| src/components/WeatherReportView.tsx | Weather report display and settings interaction | features/weather/ui |
| src/components/AddWeatherView.tsx | Weather automation setup | features/weather/ui or automation setup; confirm data ownership |
| src/components/TodoListView.tsx | To-do list | features/todo/ui |
| src/components/TodoEditorView.tsx | To-do create/edit | features/todo/ui |
| src/components/TodoCalendarView.tsx | To-do calendar | features/todo/ui with shared calendar primitives if appropriate |
| src/components/TodoProgressView.tsx | To-do progress | features/todo/ui |
| src/components/TodoTaskCard.tsx | Reusable to-do task card | features/todo/ui/components |
| src/components/OnboardingAccountView.tsx | Account registration UI and registration request | features/account/ui; separate network operation from UI |
| src/components/PermissionsOnboardingView.tsx | Required-permission onboarding UI | features/onboarding/ui or features/account/ui; actual permission operations belong to platform/permission |
| src/components/IncomingCallOverlay.tsx | Incoming-call presentation and speech fallback interaction | Transitional call UI; decide native call UX ownership with Telecom |
| src/components/BottomNav.tsx | Bottom navigation | core/navigation |
| src/components/TimePickerField.tsx | Shared time-picker UI | core/designsystem/components if genuinely shared |
| src/components/WaterQuantityField.tsx | Water quantity input | features/hydration/ui/components |
| src/components/BrushStrokeRow.tsx | Decorative/presentation row | core/designsystem/components if shared |
| src/components/SwipeDeleteButton.tsx | Swipe/delete interaction | core/designsystem/components if shared; otherwise feature-local |
| src/components/SwipeRightButton.tsx | Swipe/right interaction | core/designsystem/components if shared; otherwise feature-local |

### TypeScript hooks, services, data and types

| Current file | Current responsibility | Proposed owner |
|---|---|---|
| src/hooks/useCallScheduler.ts | Frontend timer-based reminder/automation/weather scheduling coordination | Transitional adapter; final scheduling authority must be Android platform alarm service |
| src/services/storage.ts | Multiple frontend stores, localStorage/native bridge persistence, normalisation and some entity rules | Split by entity into domain contracts/models, data repositories and bridge adapter |
| src/services/speech.ts | Web speech, native speech bridge, announcement text and ringtone playback | Split between features/voice message policy and platform/tts playback adapter; audio feedback separate |
| src/services/weather.ts | Geocoding, forecast retrieval, weather calculations, summaries and spoken report construction | Split weather domain calculations from data/remote provider; voice wording has separate ownership |
| src/services/soundEffects.ts | UI sound-effect/audio helpers | Shared interaction feedback/audio owner after usage audit |
| src/data/motivationQuotes.ts | Frontend motivational quote data and selection helper | One authoritative quote source; compare with Kotlin copy |
| src/types/reminder.ts | Frontend reminder, automation, to-do, weather, account, navigation and call types | Split into feature/domain models and shared domain models; preserve JSON compatibility |

## 4. Current Kotlin source ownership

All Kotlin files currently use the root package com.pixel.callreminderprototype. Preserve namespace and application ID during organisation.

| Current file | Current responsibility observed | Proposed destination |
|---|---|---|
| MainActivity.kt | Activity, WebView host, JavaScript bridge, WebView speech engine, Telecom account setup, call request, permissions, location, data bridge and system-bar integration | Keep a small MainActivity at root; extract WebView host/bridge, permissions, location, speech and Telecom operations |
| ReminderStore.kt | Reminder model, JSON persistence-facing CRUD/state operations and alarm scheduling | Split model to domain/model, contract to domain/repository, persistence to data/local, scheduling to platform/alarm |
| ReminderAlarmReceiver.kt | Receives reminder alarm broadcasts and starts reminder-call flow | platform/alarm/receiver |
| ReminderConnectionService.kt | Android Telecom connection and answered-call speech lifecycle | platform/telecom; speech coordination depends on voice abstraction |
| ReminderTtsPreloader.kt | Prepares/configures Android TextToSpeech engine | platform/tts |
| ReminderNotification.kt | Notification channel and notification operations | platform/notification |
| AutomationStore.kt | Automation model, persistence-facing operations and alarm scheduling | Split automation model/repository, data implementation and platform alarm scheduler |
| AutomationAlarmReceiver.kt | Receives automation alarms and triggers delivery | platform/alarm/receiver with automation use-case coordination |
| WeatherAlarmReceiver.kt | Weather scheduling, HTTP retrieval, report construction and call triggering | Split alarm receiver, weather provider, domain/report builder and voice/call orchestration |
| TodoStore.kt | To-do model, JSON persistence and task state operations | features/todo domain plus data/local repository |
| DurableJsonStore.kt | Shared durable JSON read/write helper | data/local |
| InstallIdentity.kt | Per-install identity creation and persistence | data/preferences or platform/identity; decide from Android API dependencies |
| MotivationQuotes.kt | Native motivational quote data/helper | Consolidate with authoritative quote source after comparing TypeScript version |

## 5. Android manifest and resources

| Current path | Current role | Ownership rule |
|---|---|---|
| app/src/main/AndroidManifest.xml | Declares permissions, one Activity, one Telecom service and three broadcast receivers (five registered components total) | Android application/platform integration; update declarations when classes move |
| app/src/main/res/values/strings.xml | Android string resources | Android resources; native UI strings belong here when migrated |
| app/src/main/res/values/styles.xml | Base Android styles | Android theme/window configuration |
| app/src/main/res/values-v31/styles.xml | API 31+ styles | Android theme/window configuration |
| app/src/main/res/drawable/remindo_app_icon.png | App icon | Android launcher branding |
| app/src/main/res/drawable/remindo_splash_icon.xml | Splash icon drawable | Android splash presentation |
| app/src/main/res/drawable/auto_*.png | Automation icons | Native feature/design-system assets; verify frontend equivalents |
| app/src/main/res/drawable/brush_*.png | Brush/circle decorative assets | Native design-system assets; verify references |
| app/src/main/res/raw/automation_nodes_icon_base64.txt | Raw encoded automation icon | Check references before retaining/removing duplicate encoding |
| app/src/main/res/raw/remindo_wordmark_base64.txt | Raw encoded wordmark | Check references and source-of-truth asset |
| app/src/main/res/drawable/.gitkeep | Keeps empty directory tracked | Remove only when no longer needed |

## 6. Frontend original asset inventory

All files under public/ are frontend source assets unless reference analysis proves otherwise.

| Current path | Inventory | Proposed ownership |
|---|---|---|
| public/assets/aistudio/ | 11 PNG/JPG files including Create_account.png, Internet_connection.png, screenshots and generated reference images | Feature-owned source imagery; inspect each import/URL before renaming |
| public/automation-assets/ | 6 icons: auto, hydration, medicine, pill, tablets and weather | Automation subtype assets |
| public/brush-strokes/ | 16 brush/circle images | Shared visual assets/design system |
| public/automation-nodes-icon.png | Automation icon | Automation feature asset |
| public/remindo-wordmark.png | Wordmark | Shared brand asset |

Do not assume similarly named assets in public/, Android drawable resources and generated WebView assets are safe duplicates. Confirm exact references, visual equality and runtime loading path.

## 6A. Confirmed frontend asset references

The 33 TypeScript/TSX files were checked for imports. The principal asset URL references found in feature components are:

| Source file | Referenced asset path | Source-of-truth location |
|---|---|---|
| src/components/OnboardingAccountView.tsx | ./assets/aistudio/Create_account.png | public/assets/aistudio/Create_account.png |
| src/components/AutomationView.tsx | ./automation-assets/weather-sun-cloud.png | public/automation-assets/weather-sun-cloud.png |
| src/components/AutomationView.tsx | ./automation-assets/tablets-only.png | public/automation-assets/tablets-only.png |
| src/components/AutomationView.tsx | ./automation-assets/auto-reminder-gear.png | public/automation-assets/auto-reminder-gear.png |
| src/components/AutomationView.tsx | ./automation-assets/hydration-drop.png | public/automation-assets/hydration-drop.png |
| src/components/WeatherReportView.tsx | ./automation-assets/weather-sun-cloud.png | public/automation-assets/weather-sun-cloud.png |
| src/components/ReminderHomeView.tsx | ./remindo-wordmark.png | public/remindo-wordmark.png |
| src/components/BrushStrokeRow.tsx | Dynamic ./brush-strokes/brush-{1..8}.png and ./brush-strokes/circle-{1..8}.png | public/brush-strokes/ |

The tracked WebView bundle snapshot does not include Create_account.png, although the source references it. The Vite build should copy public assets into dist; the Gradle copy step then packages dist. Verify the freshly built dist and APK contents before treating the tracked snapshot as runtime truth. The frontend CSS entry imports Tailwind and contains no direct url() asset references. No direct TSX reference was found for public/assets/aistudio/Internet_connection.png, the other aistudio reference/screenshot files, public/automation-assets/medicine-bottle.png, public/automation-assets/pill-icon.png or public/automation-nodes-icon.png. Keep these assets until their intended use is confirmed; do not delete based only on the current static-reference scan.

## 7. Generated Android WebView bundle inventory

app/src/main/assets/www/ is the generated copy of frontend build output, not primary source.

| Current path group | Contents | Ownership |
|---|---|---|
| app/src/main/assets/www/index.html | Generated Vite HTML entry referencing hashed JS/CSS | Build output generated from root index.html |
| app/src/main/assets/www/assets/index-*.js | Hashed JavaScript bundles; multiple historical hashes are tracked | Generated output; never edit manually |
| app/src/main/assets/www/assets/index-*.css | Hashed CSS bundles; multiple historical hashes are tracked | Generated output; never edit manually |
| app/src/main/assets/www/assets/aistudio/* | Copied static images | Generated copies of public assets |
| app/src/main/assets/www/automation-assets/* | Copied automation icons | Generated copies of public assets |
| app/src/main/assets/www/brush-strokes/* | Copied brush/circle images | Generated copies of public assets |
| app/src/main/assets/www/remindo-wordmark.png | Copied wordmark | Generated copy of public asset |

Audit finding: this directory has 38 tracked files, including three hashed JS bundles and three hashed CSS bundles. The workflow runs npm run build before Gradle, but the Gradle Copy task does not explicitly clean the destination. The current tracked bundle does not contain public/assets/aistudio/Create_account.png even though OnboardingAccountView.tsx references it; it also contains an aistudio file not present in public/. Treat this as a likely stale/incomplete generated bundle and verify the clean build output before changing runtime assets. Do not delete these files manually as a first step.

## 8. Build and tooling ownership

| File | Responsibility | Owner |
|---|---|---|
| build.gradle.kts | Root Gradle plugins | Android build |
| settings.gradle.kts | Gradle project name and modules | Android build |
| gradle.properties | Gradle settings | Android build |
| app/build.gradle.kts | Android app plugin, SDK levels, namespace, dependencies and frontend asset-copy integration | Android app build |
| package.json | Frontend scripts and dependencies | Frontend tooling |
| package-lock.json | Locked npm dependency graph | Frontend tooling |
| vite.config.ts | Vite/React/Tailwind build configuration | Frontend tooling |
| tsconfig.json | TypeScript compiler configuration | Frontend tooling |
| eslint.config.js | JavaScript/TypeScript lint rules | Frontend tooling |
| index.html | Frontend HTML template | Frontend tooling |
| metadata.json | Tool/project metadata; exact consumer unconfirmed | Ownership pending reference search |
| .github/workflows/build-apk.yml | Automated APK build and artifact upload | CI/release engineering |

## 9. Proposed target feature ownership

| Native feature/package | Owns |
|---|---|
| features/dashboard | Dashboard composition and summary state |
| features/reminders | Normal reminder creation, editing, list/detail and reminder rules |
| features/automation | Automation collection and subtype coordination |
| features/tablets | Tablet-specific configuration/presentation if independent rules justify it |
| features/auto | Existing generic auto-reminder configuration |
| features/hydration | Water quantity and hydration-specific rules |
| features/weather | Weather settings, report presentation and weather policy |
| features/calendar | Shared calendar presentation/navigation if used by multiple features |
| features/todo | To-do creation, due dates, completion/missed state and progress |
| features/account | Account data and registration workflow |
| features/settings | User preferences and settings screens |
| features/voice | Message construction, voice preferences and speech orchestration; no low-level engine ownership |
| core/navigation | Navigation graph, destinations and route policy |
| core/designsystem | Theme, typography, colors, spacing, icons and reusable UI |
| domain | Platform-independent models, repository contracts and use cases |
| data | Local storage, preferences and repository implementations |
| platform | AlarmManager, Telecom, TTS, notifications, permissions, location and background Android APIs |
| di | Dependency construction/wiring |

## 10. Phase 1 verified compatibility notes

- The Kotlin MainActivity exposes 23 methods annotated with @JavascriptInterface. The TypeScript Window.RemindoNative declaration describes 22 methods (including two optional account methods) and omits requestCityLocation(). OnboardingAccountView.tsx calls requestCityLocation() through a separate narrow cast. Keep this contract explicit until the TypeScript interface is corrected in an approved change.
- The manifest has five registered Android components: MainActivity, ReminderConnectionService, ReminderAlarmReceiver, AutomationAlarmReceiver and WeatherAlarmReceiver. Preserve class names/component registration and PendingIntent identity when reorganising packages.
- Reminder and automation frontend models include optional startAt metadata, but native JSON read/write paths do not include startAt. TodoItem has optional missed in TypeScript, while native TodoItem serialization has no missed field. These are confirmed model/serialization mismatches; determine whether the fields are required before defining canonical native models.
- AutomationStore intentionally ignores legacy weekday restrictions and treats the four automation templates as daily. Preserve this current behaviour unless the user explicitly approves a behaviour change.
- Public source assets: 35 files (11 under public/assets/aistudio, 6 under public/automation-assets, 16 under public/brush-strokes, plus automation-nodes-icon.png and remindo-wordmark.png). Android drawable/raw resources are a separate 29-file inventory and must not be assumed interchangeable. The app icon and splash drawable are referenced by the manifest/theme XML; direct Kotlin/XML references to the remaining automation/brush drawables and raw base64 text files were not found in the inspected source.
- The 38-file generated WebView bundle includes historical hashed JS/CSS outputs. It does not currently mirror all public assets; source asset references must be checked against a fresh Vite build and clean copy before any asset cleanup.
- Repository hygiene: 14 tracked .gradle cache files; no tracked .gitignore was found. Verify reproducible clean CI build before removing caches and adding ignore rules.

## 10. Open ownership decisions for Remaining Phase 1

- Is calendar a shared core capability or embedded in reminder/to-do features?
- Is automation one feature with subtypes or several independently owned features?
- Is incoming-call UI an application overlay or fully native Telecom UI?
- Which quote source is authoritative, and do the datasets differ?
- Which persistence implementation is authoritative for each entity during hybrid operation?
- Which weather report rules are domain rules versus voice wording?
- Which public/native assets are true duplicates versus separately required?
- Is metadata.json consumed by a build tool?
- Should generated assets/www remain tracked during the hybrid stage or be generated only in CI?

## 11. Completion checklist

- [ ] Every tracked path is classified as source, resource, generated output, cache, configuration, documentation or metadata.
- [ ] Every executable source file has confirmed responsibility and caller list.
- [ ] Every manifest component has a matching Kotlin class and destination.
- [ ] Every asset reference has a known source and runtime path.
- [ ] Every duplicated model/rule has one declared authority.
- [ ] Every proposed move has a verified destination and import/reference update plan.
- [ ] Map is updated after each approved reorganisation batch.


## 7. Verified post-migration ownership update — Batch 10

The following paths are now implemented on `native-architecture-foundation`. Earlier tables above describe the original audit baseline; use this addendum for the current TypeScript tree.

| Current path | Current owner / responsibility |
|---|---|
| `src/app/App.tsx` | Application composition root |
| `src/app/hooks/useCallScheduler.ts` | Browser-only scheduling adapter; native Android remains authoritative in APK |
| `src/app/services/storage.ts` | Cross-feature persistence/store facade and native/browser storage adapter |
| `src/shared/services/soundEffects.ts` | Shared interaction sound effects |
| `src/features/weather/services/weather.ts` | Weather retrieval, forecast interpretation and report generation |
| `src/features/reminders/services/speech.ts` | Reminder speech, native speech bridge fallback and ringtone behaviour |
| `src/shared/components/` | BrushStrokeRow, swipe controls and incoming-call overlay |
| `src/shared/inputs/` | TimePickerField and WaterQuantityField |
| `src/shared/navigation/` | BottomNav |
| `src/features/{reminders,automation,weather,todo,onboarding}/` | Feature-owned screens and components |

Batch 10 moved existing service files and updated imports only. It did not intentionally change service logic, persistence keys, bridge methods, scheduling semantics or UI.


## 8. Verified type and static-data ownership update — Batch 11

The current TypeScript model owners are now:

| Current path | Owned model/data |
|---|---|
| `src/features/reminders/types.ts` | `ReminderItem`, `RepeatMode`, `IncomingCallPayload` |
| `src/features/automation/types.ts` | `AutomationItem`, `AutomationType` |
| `src/features/weather/types.ts` | `WeatherSettings` |
| `src/features/todo/types.ts` | `TodoItem` |
| `src/features/onboarding/types.ts` | `UserAccount` |
| `src/shared/navigation/types.ts` | `TabId` |
| `src/app/types.ts` | `ActiveScreen`, the application-level screen state union |
| `src/features/todo/data/motivationQuotes.ts` | To-do motivation quote records and quote selection helper |

The previous `src/types/reminder.ts` remains as a compatibility barrel that re-exports the canonical types. New code should import from the owning feature/shared/app file. This avoids a flag-day migration and gives future refactors a stable transition point.


## 9. Frontend structure audit — Batch 12

The frontend tree now has no remaining root-level `src/components/`, `src/hooks/`, `src/services/`, or `src/data/` directories. Feature screens, feature services, feature-owned models, shared UI/services, app coordination and styles have explicit locations.

The remaining `src/types/reminder.ts` is an intentional compatibility re-export barrel, not the canonical model owner. Batch 12 found and corrected a remaining shared sound-effects dependency that imported `TabId` through this legacy barrel; it now imports directly from `src/shared/navigation/types.ts`.

Configuration, build output and native platform files are not being mixed into feature moves. Their outstanding hygiene work is recorded in `docs/FRONTEND_ARCHITECTURE_AUDIT.md` and must be handled in dedicated, build-verified steps.
