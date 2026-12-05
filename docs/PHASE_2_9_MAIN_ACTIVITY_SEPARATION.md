# Phase 2.9 — MainActivity responsibility separation

Branch: `native-architecture-foundation`

## Objective

Reduce `MainActivity` to the Android application host by moving platform integration behind focused owners. This is a responsibility migration, not a UI rewrite or Compose migration.

## Contracts that must remain stable

- WebView JavaScript interface name: `RemindoNative`.
- All existing `@JavascriptInterface` method names, argument types and serialized response shapes.
- WebView settings: JavaScript, DOM storage, file/content access, popup/multiple-window restrictions.
- Asset loader path: `/assets/`; bundled app URL: `https://appassets.androidplatform.net/assets/www/index.html`.
- External HTTP/HTTPS navigation continues to open through Android's external activity handler.
- File chooser request code: `7401`; existing callback cancellation and result handling.
- Permission request codes: notification `913`, phone state `914`, location `915`.
- Location provider selection, district-first geocoder fallback and existing UI event names.
- Web speech voice selection, language fallback, audio attributes, utterance callbacks and lifecycle cleanup.
- Telecom PhoneAccount component and account ID: `call_reminder_managed_account`.
- Reminder/automation rescheduling on resume and delayed permission refresh events.
- Existing window/status/navigation-bar appearance and edge-to-edge insets.

## Batch sequence

### Batch 1 — WebView construction and configuration (completed)
- Added `platform/webview/RemindoWebViewFactory.kt` to own WebView creation, settings, WebViewAssetLoader, WebChromeClient and WebViewClient.
- MainActivity supplies its existing `RemindoBridge` instance to the factory.
- File chooser Activity Result state and request code `7401` remain in MainActivity through a callback.
- The bundled URL and root/inset layout remain in MainActivity unchanged.

### Batch 2 — JavaScript bridge boundary
- Move the bridge implementation and feature-facing delegation out of MainActivity.
- Preserve every bridge method and its exact contract.
- Avoid moving persistence, alarm or feature logic into a new generic bridge god-class.

### Batch 3 — Permission management
- Extract permission status queries, request flows and settings intents.
- Preserve request codes, preference key, permission checks and event dispatch behaviour.

### Batch 4 — Location detection
- Extract location provider and reverse-geocoding work.
- Preserve permission gate, district-first field selection, error messages and event payloads.

### Batch 5 — Web speech lifecycle
- Extract Web Speech TTS engine setup, voice selection, queueing and cleanup.
- Preserve all existing voice selection and utterance semantics.

### Batch 6 — Telecom account setup and host integration
- Separate PhoneAccount registration/setup from Activity.
- Keep existing account component/ID and call extras.
- Reduce MainActivity to lifecycle coordination and verify dependency boundaries.

## Verification policy

Every batch requires source-level checks and a focused diff review. Run the APK workflow and device tests after integration. Do not declare Phase 2.9 complete until the user verifies launch, file chooser, permissions, city detection, web speech, incoming calls and existing reminder/automation behaviour.

## Explicit non-goals

- No React/frontend UI redesign.
- No Jetpack Compose migration.
- No bridge method renaming or response schema changes.
- No manifest component, permission, Telecom identity or alarm contract changes.
- No broad refactor of reminder, automation, todo or weather feature logic.
