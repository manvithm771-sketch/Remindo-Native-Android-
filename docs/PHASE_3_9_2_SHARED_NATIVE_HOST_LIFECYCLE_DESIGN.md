# Phase 3.9.2 — Shared Native Application Host and Lifecycle Design

## Status

- Existing host responsibilities inspected: complete.
- Shared ownership design: complete.
- Production code changes: none.
- Production launcher / manifest: unchanged.
- Build validation: required for this branch.
- Device validation: no runtime behaviour changed in this design-only subphase.

## Objective

Define one reusable native host lifecycle contract so the current WebView production Activity and the debug-only Compose preview cannot drift in their shared startup and resume responsibilities. This is a design boundary, not the production Compose cutover.

## Existing responsibilities verified

### MainActivity.onCreate

- Warms the shared reminder TTS engine using `ReminderTtsPreloader.prepare`.
- Initializes the per-install identity using `InstallIdentity.initialize`.
- Creates the existing TelecomManager and PhoneAccountHandle using component `ReminderConnectionService` and ID `call_reminder_managed_account`.
- Creates the existing reminder notification channel.
- Initializes WebView-only `WebSpeechCoordinator`.
- Creates the WebView through `RemindoWebViewFactory` and attaches `RemindoJavascriptBridge`.
- Configures existing edge-to-edge/status/navigation bar behaviour and file chooser handling.

### MainActivity.onResume

- Calls `ReminderStore.scheduleAll`.
- Calls `AutomationStore.scheduleAll`.
- Dispatches permission status refresh events to the WebView after returning from system settings.

### NativePreviewActivity.onCreate

- Initializes the same install identity.
- Warms the same reminder TTS engine.
- Creates the same reminder notification channel.
- Installs the Compose `RemindoAppShell`.

### NativePreviewActivity.onResume

- Calls the same reminder and automation alarm restoration methods.

## Target ownership model

The shared lifecycle coordinator will be a small Android platform-layer component, tentatively named:

`platform/lifecycle/RemindoHostLifecycle.kt`

It will expose only context-based, host-neutral operations:

1. `initialize(context)`
   - Normalize to `applicationContext`.
   - Initialize `InstallIdentity`.
   - Call `ReminderTtsPreloader.prepare`.
   - Call `ReminderNotification.createChannel`.
2. `onHostResumed(context)`
   - Normalize to `applicationContext`.
   - Restore reminder alarms through the existing `ReminderStore.scheduleAll`.
   - Restore automation alarms through the existing `AutomationStore.scheduleAll`.

Both MainActivity and NativePreviewActivity will delegate these shared responsibilities to this coordinator when implementation is approved in a subsequent implementation task. The coordinator will not own a View, Activity, Window, navigation controller or Activity Result launcher.

## Responsibility boundaries

| Responsibility | Correct owner | Reason |
|---|---|---|
| Install identity initialization | Shared host lifecycle coordinator | Identical app-wide startup prerequisite |
| Reminder TTS warm-up | Shared host lifecycle coordinator | Existing application-scoped TTS engine |
| Notification channel creation | Shared host lifecycle coordinator | Context-based app-wide platform setup |
| Reminder/automation alarm restoration | Shared host lifecycle coordinator | Same persisted data and schedulers for both hosts |
| Compose content and navigation | Compose host Activity | UI and navigation lifecycle |
| Window insets/system bars | Each host Activity or shared window helper | Requires an Activity Window |
| Telecom PhoneAccountHandle and account settings | Activity-scoped Telecom coordinator | Requires Activity/settings interaction and exact existing component/ID |
| Runtime permission prompts/results | Activity-scoped permission coordinator/controller | Requires Activity request/result lifecycle |
| City lookup | Retain current coordinator until native location parity phase | Current result delivery is WebView-coupled |
| WebView speech bridge | MainActivity/WebView adapter only | Depends on WebView and JavaScript callbacks |
| File chooser | MainActivity/WebView adapter only | Depends on WebChromeClient callback |
| Notification tap/deep-link destination | Existing MainActivity until Phase 3.9.3 | Changing it before native routing parity risks breaking notifications |
| Reminder/automation persistence and scheduling algorithms | Existing feature stores and platform alarm schedulers | Host lifecycle must orchestrate, not duplicate domain/data logic |

## Initialization ordering contract

For both hosts:

1. Call shared `initialize(context)` before any host reads install identity or feature data.
2. Initialize host-specific dependencies.
3. Attach the selected UI host (WebView or Compose).
4. On every `onResume`, call shared `onHostResumed(context)` to restore persisted reminder and automation alarms.
5. Host-specific permission/settings refresh remains in the Activity that owns the relevant UI result channel.

The coordinator must use `applicationContext` and must not retain an Activity reference. It must not start a second TTS engine or introduce a second scheduler.

## Explicit non-goals

- Do not add an Application subclass or move all initialization into `Application.onCreate` in this phase. TTS initialization and scheduling currently have an established host lifecycle; moving them to process startup would change timing and needs separate evidence.
- Do not create a new repository, store, alarm receiver, PendingIntent, scheduler, notification channel or Telecom account.
- Do not change app ID, manifest declarations, alarm actions/request codes, receiver/service classes, PhoneAccount component/ID, JSON schemas, SharedPreferences names/keys, install identity file or permission request codes.
- Do not change notification PendingIntent target from MainActivity in this phase.
- Do not move Activity-bound coordinators into an application singleton.
- Do not remove WebView, React assets, JavaScript bridge or MainActivity.
- Do not alter UI, onboarding routing, reminder wording, TTS voice selection or permission prompts.

## Implementation sequence after design review

1. Add the context-only `RemindoHostLifecycle` coordinator.
2. Replace duplicated shared initialization in MainActivity and NativePreviewActivity with calls to the coordinator, preserving the current order relative to host-specific setup.
3. Replace duplicated resume alarm restoration with the shared resume method.
4. Keep permission refresh, Telecom setup, WebSpeech, location and file chooser in their existing Activity-specific owners.
5. Run the debug APK build and inspect the manifest/diff for accidental production changes.
6. User device-tests both launcher entries and verifies persisted alarms, profile, permissions and reminder-call behaviour before Phase 3.9.2 is accepted.

## Acceptance criteria

- [x] MainActivity and NativePreviewActivity shared lifecycle responsibilities inventoried.
- [x] Host-neutral vs Activity-bound responsibilities explicitly separated.
- [x] Initialization order and resume contract documented.
- [x] Existing identities, stores, schedulers and permission codes recorded as invariants.
- [x] No runtime code or production manifest changed in this design subphase.
- [ ] Integrated debug APK build succeeds on the design branch.
- [ ] Design accepted before implementing the coordinator.
