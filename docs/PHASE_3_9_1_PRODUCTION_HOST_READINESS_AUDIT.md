# Phase 3.9.1 — Production Host Readiness Audit

## Status

- Source inspection: complete.
- Production launcher changes: none.
- WebView/React retirement: not performed.
- Build validation: required after this audit record is committed.
- Device validation: no runtime behaviour changed in this subphase.

## Objective

Establish the exact production-host dependencies and migration blockers before the native Compose application can replace the WebView-hosted React application. This is an architecture and compatibility audit, not the production cutover.

## Verified current production topology

### Production entry point

- The main manifest declares `.MainActivity` as the exported MAIN/LAUNCHER activity.
- `MainActivity` extends Android `Activity`, constructs the WebView through `RemindoWebViewFactory`, attaches `RemindoJavascriptBridge` under the name `RemindoNative`, and loads the bundled asset URL `https://appassets.androidplatform.net/assets/www/index.html`.
- `app/build.gradle.kts` runs the React/Vite build output sync into `app/src/main/assets/www` as a prerequisite of Android `preBuild`.
- The Compose application shell is currently launched only by debug-only `NativePreviewActivity`; it is not the production launcher.
- The release manifest therefore continues to use MainActivity. No launcher or manifest changes are included here.

### Native Compose topology

- `RemindoAppShell` owns a Compose Navigation controller and renders `RemindoNavHost`.
- `RemindoNavHost` starts at `OnboardingGate` and provides native destinations for Reminders, To-do, Automation, Weather, Profile, Account Setup and Permissions.
- Feature ViewModels use repository abstractions and existing local stores/platform adapters.
- The debug preview Activity initializes install identity, warms reminder TTS, creates the existing notification channel, and restores reminder/automation alarms on resume.

### WebView / React compatibility surface

- `RemindoWebViewFactory` configures JavaScript, DOM storage, asset loading, file chooser integration, URL handling and the `RemindoNative` JavaScript interface.
- `RemindoJavascriptBridge` is not merely a UI adapter. It still owns compatibility operations for:
  - reminder read/replace and scheduling/cancellation;
  - To-do read/replace;
  - automation read/replace and scheduling;
  - weather settings and weather alarm scheduling;
  - profile read/write and legacy profile migration;
  - permission status and permission actions;
  - location permission and city lookup;
  - install identity;
  - Web Speech and incoming Telecom call requests.
- Removing the WebView without replacing or deliberately retiring these contracts would remove functionality even if Compose screens appear complete.

## Production cutover blockers

1. **No production Compose host:** MainActivity still creates and hosts WebView; NativePreviewActivity is debug-only.
2. **Bridge responsibilities are not fully retired:** the JavaScript bridge still directly calls feature stores and platform coordinators. Each capability needs an explicit native owner and parity decision before bridge deletion.
3. **Location path remains WebView-coupled:** request code 915 and CityLocationCoordinator dispatch city results through the WebView contract. Native account setup currently relies on manual city entry.
4. **Speech parity is split:** native reminder-call speech uses the existing Android TTS path, while WebView speech remains exposed through WebSpeechCoordinator. The production Compose host needs a documented decision for each speech use case.
5. **Notification/deep-link routing:** the Phase 3.8.7 review records that existing reminder notification taps still launch MainActivity. A native production host needs equivalent intent routing and back-stack behaviour before cutover.
6. **Lifecycle and platform startup parity:** production MainActivity and debug NativePreviewActivity currently have separate host implementations. Their install identity, notification, alarm restoration, Telecom, permission-result, activity-result and speech lifecycle responsibilities must be reconciled without duplicate initialization.
7. **Build pipeline still requires React:** Gradle preBuild synchronizes the Vite dist directory into Android assets. Removing the frontend requires a deliberate build workflow change, not simply deleting the WebView class.
8. **Rollback and data compatibility:** the current local JSON, SharedPreferences migration, alarm PendingIntent identities, PhoneAccount identity, manifest components and install identity must remain stable across any host transition.

## Required migration sequence

| Subphase | Scope | Exit condition |
|---|---|---|
| 3.9.1 | Production host and WebView dependency audit | This inventory reviewed and accepted |
| 3.9.2 | Shared native application host/startup lifecycle design | One explicit owner for startup, lifecycle and platform coordinators; no launcher switch |
| 3.9.3 | Native notification/deep-link and permission/location routing parity | Existing entry points route correctly in native preview |
| 3.9.4 | Bridge capability retirement matrix and data ownership review | Every bridge method has a native replacement, intentional retirement decision, or documented retained dependency |
| 3.9.5 | Production Compose host implementation behind a reversible debug/test entry | Debug build and device regression pass; production launcher unchanged |
| 3.9.6 | Release-manifest and build-pipeline readiness review | Release variant proves Compose host can be selected without removing rollback assets |
| 3.9.7 | Controlled production launcher cutover proposal | Separate explicit owner approval after APK/device validation |

Subphase numbering is a work plan, not permission to skip acceptance gates. If a blocker is found, split it into a narrowly scoped task rather than combining unrelated changes.

## Non-negotiable compatibility constraints

- Do not modify the original RemindoX repository.
- Do not merge any PR or change destination `main` without explicit approval.
- Do not change application ID/namespace, local data filenames or schemas, SharedPreferences keys, install identity, alarm actions/request codes, receiver/service identities, permission request codes, Telecom PhoneAccount component/ID, call payloads or reminder wording as part of host migration.
- Do not remove React assets, WebView, JavaScript bridge or the existing MainActivity launcher until every dependent capability has a tested replacement and the user explicitly approves the cutover.
- Keep an independently installable rollback build until release acceptance.
- Every behaviour-changing subphase must produce a fresh APK and wait for the user's device-test result before proceeding, unless the user explicitly authorizes parallel progression.

## Acceptance checklist for this audit

- [x] Main manifest production launcher identified.
- [x] MainActivity WebView construction and bundled asset URL identified.
- [x] React/Vite-to-Android asset build dependency identified.
- [x] Native Compose navigation graph and debug-only entry identified.
- [x] JavaScript bridge capability inventory identified.
- [x] Location, speech, notification intent and lifecycle parity blockers recorded.
- [x] No production launcher, manifest, WebView, bridge, data or platform contract changed.
- [ ] Integrated debug APK build succeeds for the audit branch.
