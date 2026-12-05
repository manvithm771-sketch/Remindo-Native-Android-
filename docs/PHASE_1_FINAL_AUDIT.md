# Remindo — Phase 1 Final Architecture Audit

**Audit date:** 2026-12-05  
**Repository:** `manvithm771-sketch/Remindo-Native-Android-`  
**Branch:** `native-architecture-foundation`  
**Audited branch head:** `a0f414aa4f9da48dedc890d7580045f76b04d8b0`  
**Purpose:** Close the remaining Phase 1 source, dependency, compatibility and migration-plan audit before further Kotlin architecture changes.

> This is an audit and planning document. It does not move production files, change schemas, alter UI, or introduce Compose. The original `Remindo-Android-` repository remains the untouched reference.

## 1. Executive result

The current project structure and major platform dependencies are understood well enough to plan the next native organisation work. The earlier frontend folder migration is complete as a source-organisation task. The remaining Phase 1 work is concentrated in three areas:

1. Confirm canonical data contracts where TypeScript and Kotlin currently disagree.
2. Approve the final Kotlin package ownership map and dependency-safe move order.
3. Close build-tool reproducibility evidence by verifying that the Gradle Wrapper is actually present and used.

No Kotlin package moves, storage schema changes, bridge changes or Compose changes are authorised by this audit alone.

## 2. Current repository inventory

The recursive Git tree at the audited commit was not truncated.

| Area | Current count / state |
|---|---:|
| Total tracked files | 178 |
| Directories | 42 |
| TypeScript / TSX files under `src/` | 40 |
| Frontend CSS files | 1 |
| Kotlin source files | 13 |
| Files under `public/` | 35 |
| Tracked generated WebView files | 38 |
| Documentation files | 8 |
| Tracked Gradle cache files | 0 |
| Gradle Wrapper files | 0 |

Top-level tracked-file counts:

| Top-level path | Files |
|---|---:|
| `.github/` | 1 |
| `.gitignore` | 1 |
| `app/` | 82 |
| `docs/` | 8 |
| `public/` | 35 |
| `src/` | 41 |
| Other root configuration and metadata | 10 |

The original ownership map's 183-file / 40-directory count describes the initial baseline, not the current tree. The current inventory above supersedes it.

## 3. Current frontend ownership map

| Current path | Responsibility |
|---|---|
| `src/main.tsx` | React entry point |
| `src/app/App.tsx` | Application composition, screen selection and cross-feature state coordination |
| `src/app/types.ts` | Application-level screen state |
| `src/app/hooks/useCallScheduler.ts` | Browser fallback scheduler; disabled when native Android bridge is present |
| `src/app/services/storage.ts` | Transitional cross-feature storage facade and native bridge adapter |
| `src/features/reminders/` | Reminder screens, reminder models and reminder speech service |
| `src/features/automation/` | Automation screens and automation model |
| `src/features/weather/` | Weather screens, model and weather data/report service |
| `src/features/todo/` | To-do screens, task card, task model and motivation quote data |
| `src/features/onboarding/` | Account and permission onboarding |
| `src/shared/components/` | BrushStrokeRow, IncomingCallOverlay and swipe controls |
| `src/shared/inputs/` | TimePickerField and WaterQuantityField |
| `src/shared/navigation/` | BottomNav and TabId |
| `src/shared/services/soundEffects.ts` | Shared interaction sound effects |
| `src/styles/index.css` | Global styling |
| `src/types/reminder.ts` | Compatibility re-export barrel |

The compatibility barrel is not the canonical model owner. No direct imports from it were found in the reviewed current source import declarations. Retain it until a complete repository search and TypeScript build confirm safe removal.

## 4. Frontend dependency graph and boundary review

### 4.1 Main dependency relationships

| Source | Direct dependency | Architectural meaning |
|---|---|---|
| `src/app/App.tsx` | Feature screens, stores, scheduler, navigation and call overlay | Expected composition-root fan-out |
| `src/app/hooks/useCallScheduler.ts` | App storage and weather report service | Browser-only fallback scheduling |
| `src/app/services/storage.ts` | Reminder, automation, to-do, onboarding and weather types | Cross-feature persistence facade |
| Automation screens | Automation types, app storage, shared inputs/components and weather service | Automation UI currently reaches across app and weather boundaries |
| Reminder calendar | Reminder and AutomationItem models | Calendar combines normal reminders and automations |
| Weather screens | Weather service/model, AutomationItem model and app storage | Weather schedule records are currently represented by the automation model |
| Onboarding permission screen | App storage/permission bridge facade | Permission UI depends on an app-level service |
| IncomingCallOverlay | Reminder call payload and reminder speech service | Reminder-specific UI is currently located under shared components |
| To-do screens | To-do model, task card and quote data | Relatively cohesive feature boundary |

### 4.2 Cross-feature and layer-boundary findings

1. `AutomationView` imports `fetchWeatherSnapshot` from the weather service. Weather retrieval should eventually be exposed through a weather provider/use-case boundary rather than treated as a UI dependency.
2. `RemindersCalendarView` and `WeatherReportView` consume `AutomationItem`. Keep one canonical scheduled-automation model; do not create duplicate weather/reminder schedule records.
3. `IncomingCallOverlay` is under `shared/components` but imports reminder-specific payload and speech code. It is not feature-neutral. Its eventual owner should be the reminder/call presentation boundary.
4. `AutomationEditorView`, `WeatherReportView` and `PermissionsOnboardingView` import from `src/app/services/storage.ts`. Feature screens should eventually depend on feature-facing repository/use-case contracts, not the app composition layer.
5. `WaterQuantityField` currently has a narrow automation-editor consumer; `SwipeRightButton` currently has a narrow reminder-detail consumer. Their shared placement should be revisited only when the final feature boundaries are approved.
6. The storage facade is a high-risk hub. Split it by entity and bridge adapter only after the exact JSON schemas, migration behaviour and caller contracts are covered by tests.

No direct runtime import cycle was identified in the reviewed import declarations. This is a static source review, not a compiler-generated dependency graph. The confirmed problem is architectural back-dependency, not a proven runtime cycle.

## 5. Data-contract compatibility audit

### 5.1 ReminderItem.startAt

- Frontend model: optional `startAt`.
- Consumer: `RemindersCalendarView.tsx` uses it as the original occurrence anchor, falling back to `timeMillis`.
- Native model/bridge: Kotlin `ReminderItem`, `MainActivity.getReminders()` and `replaceReminders()` omit it.
- Current fallback: storage normalisation sets `startAt` from `timeMillis` when absent.

**Assessment:** The current fallback may preserve the anchor while `timeMillis` remains unchanged, but the shared contract is asymmetric. Confirm whether `startAt` is a first-class persisted field or merely a frontend-derived alias. Do not silently change either side.

### 5.2 AutomationItem.startAt

- Frontend model: optional `startAt`.
- Consumer: `RemindersCalendarView.tsx` uses it to determine when an automation began.
- Frontend normalisation: if neither `startAt` nor legacy `createdAt` exists, it assigns `Date.now()` and persists the normalised object.
- Native model/bridge: `AutomationItem`, `MainActivity.getAutomations()`, `replaceAutomations()` and `AutomationStore.persist()` omit it.

**Confirmed consequence:** On Android, the bridge returns no stable `startAt`. The frontend assigns a new timestamp, sends it back, and the native serializer drops it again. Repeated reads can therefore change the automation's calendar origin.

**Recommendation:** Persist `startAt` through the Kotlin model, bridge JSON and durable automation store. Existing records without the field need a one-time migration that assigns a timestamp once and then retains it. This must be a dedicated compatibility change with a fixture test.

### 5.3 TodoItem.missed

- Frontend model: optional `missed`.
- Frontend behaviour: `TodoStore.markMissed()` sets `missed: true`; `TodoListView` filters manually missed items from the active list.
- Progress view: separately derives overdue/missed grouping from `dueAt ?? createdAt`.
- Native bridge: `MainActivity.replaceTodos()` does not copy `missed`; `getTodos()` does not return it.
- Native model: Kotlin `TodoItem` does not contain the field.

**Confirmed consequence:** The native round-trip loses the manually marked flag. The progress view may still classify the task as missed from its timestamp, while the active list sees `missed` as false and can show it again.

**Recommendation:** Preserve `missed` through the native model, bridge serializer and durable store, unless the product explicitly chooses to replace the flag with one consistent derived-state rule. The minimal compatibility-preserving option is to persist the boolean.

### 5.4 Other contracts

- Automation `days` exists in the TypeScript model and legacy records, but native AutomationStore intentionally normalises it to an empty list and schedules daily. This is the current product behaviour for the four daily automation templates. Preserve it.
- Reminder fields `completedOccurrenceAt` and `hiddenFromHome` are represented on both sides.
- To-do `dueAt`, `createdAt`, `completed`, `id` and `title` are represented on both sides.
- User-account and installation-identity storage have separate native persistence paths and migration rules; do not combine them with feature-store migrations.

## 6. JavaScript bridge contract

Kotlin MainActivity currently exposes 23 `@JavascriptInterface` methods.

The shared TypeScript `Window.RemindoNative` declaration omits `requestCityLocation()`. The account onboarding screen calls the implemented Kotlin method through a local narrow type cast.

**Recommended contract-only correction:** add `requestCityLocation(): string` (matching the actual Kotlin return type) to the shared bridge declaration and remove the local cast in a separate, reviewable change. Do not rename or remove any bridge method during package moves.

The `testWeatherCall()` bridge method has no direct caller in the reviewed TypeScript/TSX source. Treat it as a possibly useful diagnostic hook, not as dead code to delete without checking runtime/debug use.

## 7. Android component and platform contract map

### Manifest components

| Component | Registered role | Important contract |
|---|---|---|
| `MainActivity` | Launcher Activity | WebView host and JS bridge |
| `ReminderConnectionService` | Telecom ConnectionService | Protected by `BIND_TELECOM_CONNECTION_SERVICE` |
| `ReminderAlarmReceiver` | Reminder alarm and boot recovery | Reminder intent fields and reminder action identity |
| `AutomationAlarmReceiver` | Daily automation delivery and schedule recovery | Automation ID extra and time-change triggers |
| `WeatherAlarmReceiver` | Weather schedule and boot recovery | Fixed weather action/request identity |

All five components are currently registered with explicit exported settings. Keep class resolution, exported flags, permissions and intent filters intact during package moves.

### Alarm and Telecom identities

- Reminder action: `com.pixel.callreminderprototype.REMINDER_<id>`; request code `id.hashCode()`; immutable/update-current PendingIntent flags.
- Automation action: `com.pixel.callreminderprototype.AUTOMATION_<id>`; request code `id.hashCode()`; receiver extra `automation_id`.
- Weather action: `com.pixel.callreminderprototype.WEATHER_CALL`; fixed request code 8021; scheduled at 08:00 local device time.
- Telecom extras: `extra_reminder_title`, `extra_caller_name`, `extra_speech_language`, `extra_spoken_message`, `extra_reminder_id`, `extra_occurrence_time`.
- Reminder alarms recover after boot. Automation alarms recover after boot, time change, time-zone change and package replacement. Weather alarms recover after boot.
- ReminderConnectionService owns answer/reject/disconnect lifecycle and TTS cleanup. Speech begins one second after answer once TTS is ready.

These are persisted OS integration contracts, not disposable internal names. Package moves must update declarations, constructors, cancellation sites and receiver registrations together.

## 8. Asset and WebView dependency matrix

### Source assets

| Source path | Use / status |
|---|---|
| `public/assets/aistudio/Create_account.png` | Referenced by account onboarding |
| `public/automation-assets/weather-sun-cloud.png` | Weather automation/report UI |
| `public/automation-assets/tablets-only.png` | Tablet automation UI |
| `public/automation-assets/auto-reminder-gear.png` | Auto reminder UI |
| `public/automation-assets/hydration-drop.png` | Hydration UI |
| `public/remindo-wordmark.png` | Reminder home branding |
| `public/brush-strokes/brush-1..8.png` | Dynamically selected decorative assets |
| `public/brush-strokes/circle-1..8.png` | Dynamically selected decorative assets |
| Other aistudio screenshots, Internet_connection.png, medicine-bottle.png, pill-icon.png and automation-nodes-icon.png | No direct use found in the reviewed TSX static-reference scan; retain pending full visual/runtime reference review |

The generated `app/src/main/assets/www/` directory has 38 tracked snapshot files. The tracked snapshot lacks the referenced Create_account.png, while the source asset exists under public. Batch 13.3 changed Gradle packaging from Copy to Sync so the build output mirrors current Vite `dist/`. The user confirmed a successful APK after that change, but individual image/offline-font checks have not been recorded as a structured test result. Do not delete source assets or untrack generated assets yet.

The CSS entry has no direct `url()` asset references. The root HTML references Google Fonts externally; custom font availability can therefore depend on network access unless fonts are later packaged locally.

## 9. Kotlin ownership and recommended target map

Current 13 Kotlin files remain in `com.pixel.callreminderprototype`. Keep the namespace and application ID unchanged.

| Current file | Current responsibility | Recommended eventual owner |
|---|---|---|
| `MainActivity.kt` | Activity, WebView, JS bridge, permissions, location, speech bridge and Telecom setup | Keep a small root Activity; extract WebView host, bridge, permission, location and speech controllers |
| `ReminderStore.kt` | Reminder model, JSON persistence, CRUD and alarm scheduling | Split reminder domain/data from platform alarm scheduling |
| `ReminderAlarmReceiver.kt` | Reminder alarm delivery and boot recovery | `platform/alarm/receiver` |
| `ReminderConnectionService.kt` | Telecom lifecycle and answer-time speech | `platform/telecom`, coordinated with voice abstractions |
| `ReminderTtsPreloader.kt` | TTS engine preparation | `platform/tts` |
| `ReminderNotification.kt` | Notification channel and notification operations | `platform/notification` |
| `AutomationStore.kt` | Automation model, persistence and daily alarm scheduling | Split automation data/domain from platform alarm scheduling |
| `AutomationAlarmReceiver.kt` | Automation delivery and recovery | `platform/alarm/receiver` |
| `WeatherAlarmReceiver.kt` | Weather alarm, HTTP retrieval, report construction and call delivery | Keep receiver thin; extract weather provider/report policy and call orchestration |
| `TodoStore.kt` | To-do model, JSON persistence and state operations | To-do feature data/domain |
| `DurableJsonStore.kt` | Atomic JSON file persistence | `data/local` |
| `InstallIdentity.kt` | Per-install identity and AtomicFile persistence | `platform/identity` or `data/identity`, based on final API boundary |
| `MotivationQuotes.kt` | Native quote data/helper | To-do data owner after comparing with TypeScript quote data |

### Proposed package baseline for approval

```text
com.pixel.callreminderprototype/
  MainActivity.kt
  core/
    common/
    navigation/
    designsystem/
      theme/
      components/
  features/
    reminders/
      domain/
      data/
    automation/
      domain/
      data/
    tablets/
    auto/
    hydration/
    weather/
      domain/
      data/
    todo/
      domain/
      data/
    onboarding/
    voice/
  data/
    local/
    identity/
  platform/
    webview/
    bridge/
    alarm/
      receiver/
    telecom/
    notification/
    tts/
    permission/
    location/
```

This is a proposed package map, not a claim that these folders exist. Add a dependency-injection package only when construction/wiring needs it; do not create empty packages. Keep voice message policy separate from TTS engine lifecycle. Keep automation scheduling shared while allowing tablets, auto and hydration to own their subtype-specific rules.

## 10. Safe Kotlin organisation sequence

No production Kotlin moves should begin until the data-contract decisions and package map are approved.

1. **Contract alignment:** add the missing city-location TypeScript declaration; decide and test ReminderItem.startAt, AutomationItem.startAt and TodoItem.missed compatibility.
2. **Persistence foundation:** define tests/fixtures for DurableJsonStore and current JSON migration paths; then move the shared helper without changing file names or JSON.
3. **Feature data ownership:** separate reminder, automation and to-do models/data operations from Android alarm APIs. Preserve storage filenames, JSON keys and migration behaviour.
4. **Platform alarm boundary:** move receivers and scheduling adapters as one dependency-aware group; preserve manifest names, action strings, request codes, flags and extras.
5. **Telecom and voice boundary:** separate call lifecycle, message construction, TTS preload/playback and notification responsibilities.
6. **Weather decomposition:** split HTTP retrieval, weather interpretation/report generation and alarm/call delivery; retain the current receiver contract until parity is tested.
7. **MainActivity reduction:** extract WebView, JS bridge, permissions, location and speech operations one at a time. Keep all 23 bridge methods available until frontend migration is complete.
8. **Dependency wiring:** introduce explicit construction only after interfaces and owners are stable.
9. **Compose foundation:** only after the Kotlin architecture is stable and tested.

Each step requires a build, manifest/component verification and targeted device tests. A successful compile alone does not prove alarm, Telecom, permission or data compatibility.

## 11. Build reproducibility and Gradle Wrapper status

The project currently uses:
- Android Gradle Plugin 8.7.3.
- Kotlin Android plugin 2.0.21.
- Gradle 8.9 in the current GitHub Actions setup.
- JDK 17.
- Android compile/target SDK 35 and min SDK 26.

AGP 8.7 requires at least Gradle 8.9, so the selected Gradle version is compatible. <https://developer.android.com/build/releases/about-agp>

The branch head audited here contains the temporary Wrapper bootstrap workflow change but still has no `gradlew`, `gradlew.bat`, `gradle-wrapper.jar` or `gradle-wrapper.properties`.

Repository API evidence at audit time:
- Latest visible workflow run: `47475840254`.
- That run used head commit `b1b7216ec179a3b819ae653776e52f32373c0ae9`.
- Its job steps used the installed Gradle 8.9 and did not include the Wrapper bootstrap step.
- No workflow run was returned for bootstrap commit `a0f414aa4f9da48dedc890d7580045f76b04d8b0`.

Therefore the reported successful APK is acknowledged, but it does not yet prove the Wrapper bootstrap ran. Re-run the workflow on `native-architecture-foundation` after the bootstrap commit, verify the four Wrapper files appear, verify the JAR/distribution checksums, then remove the temporary bootstrap step and switch CI to `./gradlew`. Gradle recommends checking in the Wrapper files and using the Wrapper for consistent builds; setup-gradle v4 validates the Wrapper JAR. <https://docs.gradle.org/current/userguide/gradle_wrapper.html>

## 12. Phase 1 exit checklist

| Requirement | Status |
|---|---|
| Current file inventory verified | Complete |
| Current TypeScript/Kotlin ownership mapped | Complete at responsibility level |
| Current frontend import relationships reviewed | Complete; architectural back-edges documented |
| Direct runtime import cycles | None identified in reviewed declarations; compiler graph not generated |
| Manifest components and platform contracts mapped | Complete |
| Alarm/Telecom/PendingIntent contracts mapped | Complete |
| Asset source/runtime boundary mapped | Complete; physical resource checklist not fully recorded |
| TypeScript/native schema differences traced | Complete; three approved fields now implemented; device round-trip verification pending |
| Frontend target tree and mechanical move sequence | Approved and executed |
| Final Kotlin package map | Awaiting user approval |
| Gradle Wrapper bootstrap and wrapper-based APK run | Awaiting correct-commit workflow evidence |

**Phase 1 conclusion:** the audit work is now documented. Formal Phase 1 closure still requires the user to approve the three data-contract decisions and the Kotlin package map, plus the Wrapper build gate. No production source code was changed by this audit.


## 13. Approved native data-contract alignment (commit `2bae677` and follow-up)

The user approved preserving the three optional frontend fields across native Kotlin models, durable JSON storage and the JavaScript bridge. Implementation is recorded in `docs/DATA_CONTRACT_ALIGNMENT.md`. This supersedes the earlier statement in Section 10 that the three decisions were still pending. The implementation has been committed on `native-architecture-foundation`; it is not yet considered device-verified. The remaining proof is a clean APK build plus on-device create/read/update/restart round-trip checks for each field.
