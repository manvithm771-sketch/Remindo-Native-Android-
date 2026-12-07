# Phase 3.9.2 — Shared Native Application Host and Lifecycle

## Status

- [x] Existing host responsibilities inspected.
- [x] Shared ownership design documented.
- [x] Context-only lifecycle coordinator implemented.
- [x] MainActivity and NativePreviewActivity delegate shared startup and resume work.
- [x] Activity-bound responsibilities remain in their existing hosts.
- [x] Production launcher, main manifest and notification destination unchanged.
- [ ] Integrated debug APK build succeeds on the implementation branch.
- [ ] Owner device-tests both launcher entries and persisted alarm behaviour.

## Objective

Use one reusable lifecycle coordinator so the production WebView Activity and debug-only Compose Activity cannot drift in shared app startup and resume responsibilities. This is not the production Compose cutover.

## Implemented coordinator

File: `app/src/main/java/com/pixel/callreminderprototype/platform/lifecycle/RemindoHostLifecycle.kt`

- `initialize(context)` immediately normalizes to `applicationContext`, then initializes the existing install identity, warms the existing shared TTS engine and creates the existing notification channel.
- `onHostResumed(context)` normalizes to `applicationContext`, then restores reminder and automation alarms through the existing feature stores.
- The coordinator is a stateless Kotlin object. It retains no Activity, View, Window, navigation controller or Activity Result launcher.
- No new repository, store, scheduler, receiver, PendingIntent, notification channel or Telecom account was introduced.

## Host integration

### MainActivity

- Calls `RemindoHostLifecycle.initialize(this)` immediately after `super.onCreate`.
- Calls `RemindoHostLifecycle.onHostResumed(this)` on every resume.
- Keeps TelecomManager/PhoneAccountHandle setup, Window/insets, WebView creation, JavaScript bridge, WebSpeech, file chooser, location and permission-result dispatch in MainActivity.
- Keeps the existing delayed WebView permission-refresh events on resume.

### NativePreviewActivity

- Calls the same shared initialize method before Compose content is installed.
- Calls the same shared resume method on every resume.
- Keeps only Compose window configuration and `RemindoAppShell` setup locally.

## Compatibility invariants

- Application ID and namespace unchanged.
- `InstallIdentity` still uses `remindo-install.json`.
- TTS still uses the existing `ReminderTtsPreloader`; no second engine is created.
- Notification channel remains `remindo_reminder_alerts`.
- Reminder and automation JSON files, SharedPreferences migration keys, stores, alarm schedulers, receiver classes, actions and request-code identities are unchanged.
- Telecom component remains `ReminderConnectionService`; account ID remains `call_reminder_managed_account`.
- Permission request codes remain 913, 914 and 915.
- Notification taps still target `MainActivity`.
- Production MainActivity remains the only launcher in `src/main/AndroidManifest.xml`; the Compose preview remains debug-only.
- Original RemindoX repository is untouched.

## Explicit non-goals

- No Application subclass or process-startup migration.
- No production Compose launcher switch.
- No notification/deep-link destination change.
- No WebView, React asset, JavaScript bridge or location compatibility removal.
- No UI redesign or feature behaviour change.

## Validation checklist

- [x] Source diff confirms duplicated lifecycle calls are centralized.
- [x] MainActivity still owns WebView-only and Activity-bound work.
- [x] NativePreviewActivity still remains debug-only.
- [x] Main manifest and notification target are unchanged.
- [ ] CI debug APK build passes.
- [ ] Device test: original Remindo launcher opens as before.
- [ ] Device test: Native Preview opens the Compose app shell.
- [ ] Device test: existing reminders and automations survive host switches and are restored on resume.
- [ ] Device test: permissions, Telecom reminder calls and TTS remain functional.
