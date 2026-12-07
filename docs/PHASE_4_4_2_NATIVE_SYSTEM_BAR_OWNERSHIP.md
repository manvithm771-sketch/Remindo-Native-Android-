# Phase 4.4.2 — Native System-Bar Ownership

## Status

Implementation committed on `phase-4.2-native-host-parity`. This subphase establishes a single owner for status-bar appearance inside the native Compose host. It does not change the release WebView host or retire its JavaScript bridge.

- Repository: `manvithm771-sketch/Remindo-Native-Android-`
- Pull request: #28 (draft, open, unmerged)
- Scope: native Compose host only
- Release launcher: unchanged (`MainActivity` / WebView)
- Legacy `setStatusBarBackground` bridge contract: unchanged

## Changes

### 1. Activity owns navigation-bar setup only

`NativeComposeHostActivity` no longer assigns `window.statusBarColor` or `isAppearanceLightStatusBars`. It continues to set the native host's tan navigation-bar colour and light navigation-bar icons.

This avoids competing status-bar writes between Activity startup defaults and the destination-aware Compose policy.

### 2. Compose owns status-bar appearance

`RemindoAppShell` already observes the active Navigation Compose route and calls `ApplyNativeSystemBarStyle(route)`. That composable applies both status-bar colour and icon contrast using `SideEffect` whenever the current route changes.

The policy now references the canonical `RemindoDestination` route constants rather than duplicating route strings.

| Native destination | Status bar | Status icons |
|---|---|---|
| Reminder Calendar | `#080809` | Light |
| To-do Calendar | `#080809` | Light |
| Automation Editor | `#D9F0E5` | Dark |
| Weather | `#F5FAF7` | Dark |
| All other declared destinations | `#FADFB6` | Dark |
| Unknown / null route | `#FADFB6` | Dark |

Navigation-bar styling remains separate and is not inferred from the status-bar policy.

### 3. Route coverage tests

Expanded `NativeSystemBarPolicyTest` to assert expected style for every entry in `RemindoDestination.all`, plus unknown and null route fallback. Special calendar, automation editor and weather styles have explicit assertions.

## Validation

- [x] Existing Compose shell calls the policy using the active navigation route.
- [x] Activity no longer writes status-bar colour or status-icon appearance.
- [x] Canonical route constants are used by the policy.
- [x] Unit tests cover every declared destination and fallback.
- [ ] CI debug unit tests and APK build for this commit.
- [ ] CI instrumentation suite for this commit.
- [ ] Visual acceptance on a physical Android device, including route transitions and system-bar icon contrast.

The previous Phase 4.4.1 CI run built the React frontend, passed Android debug unit tests, passed the instrumentation step itself, and produced a debug APK, but the workflow's final enforcement step reported the captured instrumentation outcome as failure. That run is not counted as a green workflow and does not validate this commit.

## Explicitly unchanged

- No changes to `MainActivity`, `RemindoJavascriptBridge`, React `setStatusBarBackground` callers or WebView event contracts.
- No launcher or manifest cutover.
- No TypeScript/React/JavaScript/WebView deletion.
- No persistence, alarm, Telecom, permission, TTS, asset or image changes.
- No merge to destination `main`; original `RemindoX` remains untouched.

## Acceptance

4.4.2 is implementation-complete when this policy and Activity ownership split are committed. It remains validation-pending until the new CI run and physical-device visual acceptance are complete.
