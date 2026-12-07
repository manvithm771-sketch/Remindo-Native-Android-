# Phase 4.1 — Legacy Frontend Retirement Readiness Audit

## Status

**Started — audit and planning only. No production code, launcher, bridge, React source, generated WebView bundle, or image asset has been removed.**

Branch: `phase-4.1-legacy-frontend-retirement-audit`  
Base: `phase-3.9.10-final-integration-acceptance`

Phase 4 is the controlled retirement of the legacy React/WebView implementation after the native Compose implementation has demonstrated equivalent product behaviour. It is not a bulk deletion phase.

## Current production boundary (verified)

- The main manifest registers `.MainActivity` as the only `MAIN/LAUNCHER` Activity.
- `MainActivity` creates a WebView through `RemindoWebViewFactory`, attaches `RemindoJavascriptBridge`, and loads `https://appassets.androidplatform.net/assets/www/index.html`.
- `app/build.gradle.kts` runs the Vite frontend build output sync into `app/src/main/assets/www/` as part of `preBuild`.
- `NativeComposeHostActivity` and `RemindoAppShell` provide the native Compose host, but the native host is not registered as the release launcher in the main manifest. It is exposed through the debug preview path.
- The WebView bridge currently exposes 23 methods. The existing bridge-retirement matrix records the method-level native owners and React callers.
- The native and React paths currently share existing persistence/platform owners during the hybrid stage. Do not introduce parallel storage or scheduling.

## Phase 4 work sequence

| Subphase | Objective | Allowed work | Exit evidence |
|---|---|---|---|
| 4.1 | Retirement readiness audit | Read-only source, host, bridge, asset and build dependency inventory; document keep/replace/retire decisions | Every active dependency has an owner, caller, parity status and evidence requirement |
| 4.2 | Close native host parity gaps | Implement and test native equivalents for remaining host contracts (including destination system-bar styling, any required file selection, and general Web Speech only if product flows still need it) | Native feature/host parity tests and owner device acceptance |
| 4.3 | Native-primary release candidate | Separately authorized launcher/notification routing proposal and reversible implementation; retain WebView compatibility for rollback | Explicit owner approval, release manifest verification, signed test candidate and rollback rehearsal |
| 4.4 | Bridge retirement | Remove bridge adapters only after all React callers are gone and native parity is accepted | Repository-wide caller search, source-contract tests and device regression |
| 4.5 | React/WebView retirement | Remove WebView host, React build dependency, generated `assets/www` output and frontend-only dependencies only after native release acceptance | Clean Android build, manifest audit, feature/device regression and rollback window acceptance |
| 4.6 | Image and resource cleanup | Re-audit PNG/JPG/WebP/XML references after frontend retirement; remove only proven unused files and duplicate copies | Resource-reference scan, clean build, APK inspection and screen regression |

Subphases 4.2–4.6 are gated. Their implementation must not be treated as authorized merely because Phase 4 has started.

## Initial dependency disposition

### Keep until React/WebView is retired

- `MainActivity` as the release launcher and compatibility host.
- `RemindoWebViewFactory` and WebView configuration.
- `RemindoJavascriptBridge` and the methods still used by React.
- `app/src/main/assets/www/` generated Vite output.
- `src/`, `public/`, `package.json`, Vite/TypeScript configuration and the React build workflow.
- Gradle's `copyReactWebApp` task and its `preBuild` dependency.

### Native parity still requiring explicit closure

- Screen/destination-specific status-bar styling currently requested by React through `setStatusBarBackground`.
- Arbitrary Web Speech playback and its start/done/error/stopped callback lifecycle. Native reminder-call TTS alone is not equivalent.
- File selection through the WebView `WebChromeClient` callback (request code 7401): establish whether a product flow uses it; if required, provide a native picker.
- End-to-end confirmation of every React feature caller against its native Compose replacement.
- Notification, permission, location, Telecom, alarm lifecycle, data migration and rollback acceptance on a physical device.

### Candidate for independent retirement

- `testWeatherCall` has no direct TypeScript/TSX caller in the existing audit, but its diagnostic/product purpose must be confirmed before any removal.

### Image assets

The current tree contains PNG/JPG files in `public/`, `app/src/main/assets/www/` and `app/src/main/res/drawable/`. Some files are mirrored across locations. This audit does not establish that all are unused. The image cleanup belongs in Phase 4.6 after source-of-truth and generated-output boundaries are settled. Do not bulk-delete image files.

## Phase 4.1 audit checklist

- [x] Confirm release launcher and manifest boundary.
- [x] Confirm WebView URL, bridge attachment and asset-loader path.
- [x] Confirm Vite-to-Android asset packaging dependency.
- [x] Carry forward the 23-method bridge inventory and its React caller audit.
- [x] Identify host contracts not represented by the 23 bridge methods.
- [x] Record the remaining owner/device/rollback acceptance gates.
- [x] Define staged, reversible retirement sequence.
- [ ] Run a fresh automated source-wide reference report for every bridge method, WebView host API, generated asset path and image reference on this branch.
- [ ] Record exact native parity evidence and owner acceptance for each active React flow.
- [ ] Complete Phase 3.9.10 CI acceptance and outstanding Phase 3 owner-controlled gates before any production cutover.

## Safety invariants

- Original `RemindoX` is strictly off-limits and must not be inspected or modified.
- Destination `main` remains untouched; this work is on a separate feature branch and draft PR.
- Do not change production launcher, release manifest, notification target, app ID, persistence schema, alarm/PendingIntent identity, receiver/service names, Telecom identity or permission request codes in this audit.
- Do not delete WebView, React, bridge, generated assets, image resources or compatibility code in Phase 4.1.
- Do not sign, publish or merge without separate explicit authorization.
- Phase 3.9.10 remains a separate prerequisite: its corrected CI run and the owner-controlled device, bridge and rollback acceptance gates must be closed before production cutover work.
