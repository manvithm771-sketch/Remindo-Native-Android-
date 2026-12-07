# Phase 4.4.5 — Native Telecom and Scheduling Reconciliation

## Status
Implementation committed on `phase-4.2-native-host-parity`. Native incoming-call producers now share one Telecom identity and submission gateway. The Android alarm path remains authoritative inside the Android host.

## Source audit findings
- React `useCallScheduler` explicitly returns immediately when `window.RemindoNative` exists. Browser interval scheduling is therefore not active in the Android WebView host.
- Android reminders are scheduled through `ReminderStore` and `ReminderAlarmScheduler`.
- Daily automations are scheduled through `AutomationStore` and `AutomationAlarmScheduler`.
- Weather settings use `WeatherAlarmScheduler`; weather automations are delivered by `AutomationAlarmReceiver` and `WeatherCallCoordinator`.
- `NativeAlarmCoordinator.reconcileAll` restores reminder, automation and weather alarm families together on native host resume.
- Boot, time change, time-zone change and package-replacement restoration remains owned by the existing receivers.
- This phase does not merge distinct weather settings and user-configured weather automation schedules; their product semantics are retained.

## Changes
- Added `ReminderTelecomGateway` as the single native owner of the managed PhoneAccount identity and `TelecomManager.addNewIncomingCall` submission.
- Reused the gateway account handle in both WebView and native Compose onboarding permission controllers, eliminating separately hard-coded account identities.\n- Centralized the existing PhoneAccount ID `call_reminder_managed_account` and label `Call Reminder - Reminder Alerts` without changing either value.
- Routed normal reminder, daily automation, weather, and WebView-originated compatibility requests through the shared gateway.
- Centralized incoming-call payload normalization in `ReminderCallPayloadPolicy`.
- Reminder ID and occurrence timestamp are attached only as a valid pair; automation/weather calls cannot accidentally carry reminder-completion metadata.
- Preserved all existing `ReminderCallContract` extra keys, request codes, PendingIntent identities, alarm actions, recurrence policy, notifications, Telecom service component and one-second post-answer TTS delay.

## Scheduling ownership
- No browser timer or React scheduling behavior was added. The existing Android-host guard in `useCallScheduler` remains unchanged.
- Existing stores continue to schedule/cancel alarms after persistence updates.
- Native host resume continues to reconcile all three alarm families.
- Receivers continue to reschedule recurring alarms and restore alarms after boot, time changes, time-zone changes and app replacement.
- No alarm request codes, action strings, schedule times or recurrence rules were changed.

## Tests
Five JVM tests cover the existing managed PhoneAccount ID/label, reminder occurrence metadata, automation/weather metadata isolation, invalid timestamps and stable payload defaults.

## Scope
- No MainActivity/WebView/React/TypeScript/JavaScript retirement.
- No launcher or manifest changes.
- No call UI or speech behavior changes.
- No persistence/schema changes.
- No asset deletion.
- Original `RemindoX`, destination `main`, and PR merge state remain untouched.

## Validation
- [x] Shared Telecom gateway and identity added.
- [x] Native call producers routed through the gateway.
- [x] Payload normalization tests added.
- [ ] CI unit tests and debug APK build.
- [ ] API 35 instrumentation suite.
- [ ] Physical-device verification of reminder, automation and weather call delivery, including reboot/time/time-zone restoration.
