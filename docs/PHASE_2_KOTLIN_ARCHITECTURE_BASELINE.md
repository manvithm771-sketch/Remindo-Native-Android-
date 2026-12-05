# Phase 2.1 — Kotlin Architecture Baseline

**Repository:** `manvithm771-sketch/Remindo-Native-Android-`  
**Branch:** `native-architecture-foundation`  
**Inspected head:** `900a0ad798f535dd0f69be31b2a7f4538a762bcb`  
**Scope:** Establish the Kotlin source baseline, package ownership, dependency rules and safe migration boundaries. This document does not move production source files or change runtime behavior.

## 1. Current Kotlin source inventory

At the Phase 2.1 inspection baseline, all 13 Kotlin source files resided in:

```
app/src/main/java/com/pixel/callreminderprototype/
```

| Current file | Approx. source lines | Current responsibility |
|---|---:|---|
| `MainActivity.kt` | 953 | Activity lifecycle, WebView setup, JavaScript bridge, permissions, location, account operations, Telecom setup and Web Speech/TTS bridge |
| `WeatherAlarmReceiver.kt` | 378 | Weather alarm scheduling/recovery, HTTP retrieval, weather interpretation, report generation and call delivery |
| `ReminderConnectionService.kt` | 304 | Telecom connection lifecycle, answer/reject/disconnect handling, TTS setup/playback and cleanup |
| `AutomationStore.kt` | 209 | Automation model, JSON persistence, CRUD, enable/disable and daily alarm scheduling |
| `ReminderStore.kt` | 178 | Reminder model, JSON persistence, CRUD, occurrence state and reminder alarm scheduling |
| `ReminderTtsPreloader.kt` | 165 | Prepares/configures a reminder TextToSpeech engine |
| `MotivationQuotes.kt` | 129 | Motivation quote data and selection helper |
| `TodoStore.kt` | 133 | To-do model, JSON persistence and task state operations |
| `InstallIdentity.kt` | 121 | Per-install identity creation, version metadata and durable persistence |
| `AutomationAlarmReceiver.kt` | 125 | Automation alarm delivery and schedule recovery |
| `ReminderAlarmReceiver.kt` | 90 | Reminder alarm delivery and boot recovery |
| `ReminderNotification.kt` | 72 | Notification channel creation and reminder notification display |
| `data/local/DurableJsonStore.kt` | 55 | Atomic JSON file read/write helper; moved in Phase 2.2 |

Line counts are approximate and are intended to show relative responsibility concentration, not to establish file-size limits.

## 2. Existing Android platform contract

The Android namespace and application ID are both:

```
com.pixel.callreminderprototype
```

The manifest currently resolves these application components by relative class name:

- `.MainActivity`
- `.ReminderConnectionService`
- `.ReminderAlarmReceiver`
- `.AutomationAlarmReceiver`
- `.WeatherAlarmReceiver`

**Compatibility rule:** Keep the namespace, application ID, component class identities, exported settings, permissions, intent filters, action strings, extras, PendingIntent request codes/flags and scheduling triggers unchanged during architecture work. If a class is eventually moved to a subpackage, update its Kotlin package/imports and its manifest component name in the same reviewed change. Do not rename an Android component as a side effect of moving a file.

The existing JavaScript bridge exposes 23 methods. Keep every method name, parameter meaning and return contract stable until the frontend is migrated and a separate bridge-removal plan is approved.

## 3. Target package baseline

The target package root remains `com.pixel.callreminderprototype`. The earlier `com.remindo.app` example is not the migration target and must not be used because it would change the namespace/package identity.

```
com.pixel.callreminderprototype/
│
├── MainActivity.kt
│
├── core/
│   ├── common/
│   ├── navigation/
│   └── designsystem/
│       ├── theme/
│       └── components/
│
├── features/
│   ├── reminders/
│   │   ├── domain/
│   │   └── data/
│   ├── automation/
│   │   ├── domain/
│   │   └── data/
│   ├── todo/
│   │   ├── domain/
│   │   └── data/
│   ├── weather/
│   │   ├── domain/
│   │   └── data/
│   ├── voice/
│   ├── onboarding/
│   ├── tablets/
│   ├── auto/
│   └── hydration/
│
├── data/
│   ├── local/
│   └── identity/
│
└── platform/
    ├── webview/
    ├── bridge/
    ├── alarm/
    │   └── receiver/
    ├── telecom/
    ├── notification/
    ├── tts/
    ├── permission/
    └── location/
```

This is a package ownership plan, not a list of directories to create immediately. Create a package only when a real implementation is ready to move into it. Do not add empty packages, placeholder classes or unused abstractions.

## 4. File-to-package ownership plan

| Current source | Eventual owner | Responsibility after separation |
|---|---|---|
| `MainActivity.kt` | Root package, then thin Activity | Android entry point and top-level host only |
| WebView setup currently in `MainActivity` | `platform/webview` | WebView creation, asset loading and lifecycle integration |
| JavaScript interface currently nested in `MainActivity` | `platform/bridge` | Stable, typed bridge adapter; no feature business rules |
| Permission operations currently in `MainActivity` | `platform/permission` | Android permission state and permission requests |
| City/location operations currently in `MainActivity` | `platform/location` | Android location retrieval and result delivery |
| Speech bridge operations currently in `MainActivity` | `platform/tts` plus `features/voice` | Engine operations in platform; speech intent/message policy in voice |
| `ReminderStore.kt` | `features/reminders/domain` and `features/reminders/data`, with scheduling delegated to platform | Reminder model/rules and persistence separated from Android alarm APIs |
| `AutomationStore.kt` | `features/automation/domain` and `features/automation/data`, with scheduling delegated to platform | Automation model/rules and persistence separated from Android alarm APIs |
| `TodoStore.kt` | `features/todo/domain` and `features/todo/data` | To-do model, task rules and persistence |
| `DurableJsonStore.kt` | `data/local` | Shared atomic local-file persistence primitive |
| `InstallIdentity.kt` | `data/identity` | Installation identity persistence and retrieval |
| `ReminderAlarmReceiver.kt` | `platform/alarm/receiver` | Android broadcast entry point; delegates delivery to reminder/platform coordinators |
| `AutomationAlarmReceiver.kt` | `platform/alarm/receiver` | Android broadcast entry point; delegates delivery to automation/platform coordinators |
| `WeatherAlarmReceiver.kt` | `platform/alarm/receiver` as a thin entry point; weather logic in `features/weather` | Receiver delegates to weather scheduling, retrieval and reporting collaborators |
| `ReminderConnectionService.kt` | `platform/telecom` | Android Telecom lifecycle and connection management |
| `ReminderTtsPreloader.kt` | `platform/tts` | TTS engine preparation and platform-specific voice configuration |
| `ReminderNotification.kt` | `platform/notification` | Notification channel and notification operations |
| `MotivationQuotes.kt` | `features/todo/data` after parity check | One canonical motivation-quote source; compare with frontend data before moving |

The current `tablets`, `auto`, `hydration` and `onboarding` native packages do not yet have corresponding Kotlin feature implementations. Their existing frontend behavior remains in place until the native feature migration reaches them.

## 5. Dependency direction

The intended dependency direction is:

```
Compose UI / Activity
        ↓
Feature presentation and coordination
        ↓
Feature domain rules and contracts
        ↓
Feature data implementations
        ↓
Shared local data / Android platform adapters
```

More precise rules:

1. Feature domain code must not depend on Activity, WebView, Android View, Telecom, AlarmManager or TextToSpeech classes.
2. Feature data code may depend on the shared local persistence primitive, but feature models and JSON contracts must remain stable.
3. Android platform adapters may call feature-facing interfaces to deliver events; feature domain code must not import concrete Android receivers or services.
4. Receivers are operating-system entry points. Keep them thin and delegate work to an owner with a testable responsibility.
5. Telecom connection lifecycle belongs to the platform boundary. Spoken message construction and reminder-specific voice policy belong to the voice/feature boundary.
6. TTS engine lifecycle, initialization, audio focus and cleanup belong to the platform TTS boundary.
7. Weather retrieval/report policy belongs to the weather feature. The weather receiver should not own HTTP parsing and all report rules.
8. `MainActivity` is a composition/hosting boundary, not the permanent home for feature logic.
9. Avoid introducing dependency injection, repositories, use cases or ViewModels without a concrete need and a clear ownership benefit. Add abstractions incrementally, not ceremonially.
10. No feature should directly reach into another feature's private implementation. Cross-feature communication must use a narrow contract or a shared owner.

## 6. Persistence and bridge invariants

The following storage and bridge behavior must survive all package moves:

- Keep existing durable JSON file names and JSON key names.
- Keep missing optional fields backward-compatible.
- Preserve `ReminderItem.startAt`, `AutomationItem.startAt` and `TodoItem.missed` as already implemented.
- Keep user-account persistence and install-identity persistence separate from feature stores.
- Preserve current automation daily scheduling behavior; this architecture phase does not add weekday scheduling.
- Preserve existing reminder occurrence completion and hidden-from-home state.
- Preserve all 23 JavaScript bridge methods and their current contracts.
- Do not change the frontend's storage ownership or WebView asset packaging as part of Kotlin package organisation.

Device round-trip verification of the three approved data fields remains a separate required build/device gate. Source implementation alone is not runtime proof.

## 7. Safe implementation order

The package baseline is established before moving files. Production changes should follow this order:

1. **Persistence foundation:** inspect and test current JSON filenames, schemas and atomic-write behavior; then isolate the shared JSON helper.
2. **Reminder data/domain:** separate reminder model and data operations from alarm scheduling without changing serialized records.
3. **Automation data/domain:** apply the same separation while preserving daily scheduling semantics.
4. **To-do data/domain:** isolate task persistence and state rules, including the `missed` flag.
5. **Alarm infrastructure:** move receivers and scheduling adapters as a coordinated change; update manifest names atomically if package paths change.
6. **Telecom and voice:** separate Telecom lifecycle, message policy, TTS engine lifecycle and notification responsibilities.
7. **Weather:** extract retrieval, interpretation/report construction and call delivery from the receiver.
8. **MainActivity reduction:** extract WebView, bridge, permission, location and speech integration in small independent steps.
9. **Dependency wiring:** add explicit construction/wiring only when the new boundaries require it.
10. **Compose foundation:** defer Compose UI work until the Kotlin platform and feature boundaries are stable.

Every production batch must include source review, a successful APK build, manifest/component review and focused physical-device checks for the affected behavior. A compile does not prove alarm delivery, Telecom, permissions or persistence compatibility.

## 8. Explicit non-goals for Phase 2.1

- No Jetpack Compose UI implementation.
- No visual redesign or frontend screen changes.
- No change to app ID, namespace, manifest behavior, permissions or OS component identities.
- No change to alarm timing, action strings, request codes, PendingIntent flags or recovery triggers.
- No JSON schema redesign or storage filename change.
- No deletion of the WebView/React frontend.
- No large refactor of `MainActivity` in one step.
- No empty package scaffolding or speculative framework setup.

## 9. Phase 2.1 completion criteria

- [x] Confirm the current branch head before inspection.
- [x] Inventory all current Kotlin source files.
- [x] Inspect Activity, persistence, feature stores, receivers, Telecom, TTS and notification responsibilities.
- [x] Verify namespace, application ID and manifest component identities.
- [x] Define target package ownership using the existing namespace.
- [x] Define dependency direction and compatibility invariants.
- [x] Define a dependency-safe migration sequence.
- [ ] User review of this baseline.
- [ ] Begin Phase 2.2 only after the baseline is accepted.

**Status:** Architecture baseline documented. No production Kotlin source files have been moved or modified by Phase 2.1.


## 10. Phase 2.2 update — shared persistence helper move

The first Phase 2 source move was completed in commit `3f1c53b`.

- `DurableJsonStore.kt` now declares package `com.pixel.callreminderprototype.data.local`.
- The file now resides at `app/src/main/java/com/pixel/callreminderprototype/data/local/DurableJsonStore.kt`.
- Imports were updated in `MainActivity.kt`, `ReminderStore.kt`, `AutomationStore.kt` and `TodoStore.kt`.
- The original root-package file was removed in the same commit.

No persistence implementation, file path, JSON key, fallback value, migration rule, lock, or AtomicFile write sequence was intentionally changed. APK compilation and device verification are still required before calling the move runtime-verified.
