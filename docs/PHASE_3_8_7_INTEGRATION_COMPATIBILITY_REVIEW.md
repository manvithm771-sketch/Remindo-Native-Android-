# Phase 3.8.7 — Profile and Onboarding Integration / Compatibility Review

## Review scope

Review the integrated Phase 3.8 profile and onboarding path across local persistence, legacy migration, ViewModel validation, Compose navigation, Android permissions, Telecom account registration, application identity and the existing production WebView host.

This phase does not redesign screens or retire the WebView.

## Integration findings and actions

### 1. Install identity and local profile data

- Application ID and namespace remain `com.pixel.callreminderprototype`.
- The existing per-install identity remains `remindo-install.json` in app-private no-backup storage.
- The profile repository continues to use the existing `DurableJsonStore` logical record `user-account`; it does not create a second profile database or cloud account.
- Existing durable JSON keys remain `firstName`, `phoneNumber`, `email`, `city`, and `createdAt`.
- Legacy SharedPreferences migration continues to read `call_reminder_user_account` and its original keys. The legacy record has no city, so the migrated city remains blank and account setup asks the user to provide it.
- Durable data remains authoritative when the durable file already exists. The adapter does not silently replace a malformed or incomplete durable record with stale SharedPreferences data.
- Profile edits preserve a positive original `createdAt`; a new profile receives a creation timestamp on save.
- Profile values remain local to the Android app sandbox.

### 2. Onboarding navigation

- The native preview graph starts at the onboarding gate.
- No profile or a profile with blank city routes to account setup.
- Saving account setup routes to the permission screen.
- A complete existing profile routes to Reminders only when all four required permission/calling-account checks pass.
- A profile with missing permissions routes to permission setup.
- Completing first-run permissions clears the onboarding back stack and enters Reminders.
- The manual Profile → Review permissions path returns to Profile after Continue.
- The gate and onboarding screens do not add a separate onboarding-completed preference.

### 3. Permission and Telecom compatibility

The native adapter delegates to the same existing platform coordinators and retains:

- Notification runtime permission request code `913`.
- Phone-state runtime permission request code `914`.
- Existing exact-alarm Settings action.
- Existing calling-account registration and Android Calling Accounts Settings flow.
- Existing `ReminderConnectionService` component and PhoneAccount ID `call_reminder_managed_account`.
- Existing notification-prompt-attempt preference `remindo_permission_setup/notification_prompt_attempted`.

The four onboarding status fields are notifications, exact alarms, phone state and calling account. The Continue action remains disabled until all four are reported complete. Android-version checks in the existing coordinator continue to treat unavailable runtime/special access on older supported versions as satisfied.

### 4. Native preview host lifecycle parity

The integration review found that the debug-only NativePreviewActivity did not yet mirror several startup responsibilities performed by production MainActivity. This could make native preview tests misleading for existing reminders and scheduled automations.

Corrective action in this phase:

- Initialize the same install identity before native feature data is read.
- Warm the existing reminder TTS engine using ReminderTtsPreloader.
- Create the existing reminder notification channel.
- Re-run ReminderStore.scheduleAll and AutomationStore.scheduleAll on Activity resume, matching the production host's alarm-restoration safety net.

No new scheduler, notification channel, TTS engine, preference key or alarm identity is introduced.

### 5. Production host and hybrid compatibility

- Production MainActivity remains the launcher in the main manifest and continues to host the bundled React/WebView app.
- NativePreviewActivity remains in the debug-only manifest and is excluded from release variants.
- MainActivity, RemindoJavascriptBridge, the 23-method bridge contract, WebView factory, existing JavaScript storage contracts and original RemindoX repository are not modified by this review.
- Existing location permission request flow (request code `915`) and CityLocationCoordinator remain owned by the WebView bridge. Native account setup currently accepts a manually entered city; no duplicate location permission flow is added.
- Existing reminder notification tap intent still opens MainActivity during the hybrid migration period. This intentionally preserves the production notification entry point; native notification routing is a later release-integration decision.

## Compatibility matrix

| Area | Existing contract | Review result |
|---|---|---|
| App identity | `com.pixel.callreminderprototype` | Preserved |
| Install identity | `remindo-install.json` | Shared by both debug and production hosts |
| Profile durable record | `user-account` | Preserved |
| Legacy profile preferences | `call_reminder_user_account` | Preserved |
| Profile timestamp | `createdAt` | Preserved on edits |
| Reminder data and alarm IDs | Existing ReminderStore / scheduler | Unchanged |
| Automation data and alarm IDs | Existing AutomationStore / scheduler | Unchanged |
| Notification permission request | Code 913 | Reused |
| Phone-state permission request | Code 914 | Reused |
| Location permission request | Code 915 | Existing WebView path unchanged |
| Telecom service | ReminderConnectionService | Unchanged |
| Telecom account ID | `call_reminder_managed_account` | Reused |
| Production launcher | MainActivity / WebView | Unchanged |
| Native preview launcher | Debug-only NativePreviewActivity | Debug-only |

## Validation still required

### CI / build
- Build the integrated debug APK from the Phase 3.8.7 branch.
- Confirm the debug-only NativePreviewActivity is present in the debug variant.
- Confirm the release manifest does not include NativePreviewActivity.
- Confirm the production MainActivity remains the release launcher.

### Physical-device regression
1. Install/update the integrated debug APK without clearing app data.
2. Confirm the existing Remindo launcher still opens the WebView app.
3. Open Remindo Native Preview and confirm an existing profile is loaded.
4. Edit profile fields and save; confirm city and original creation timestamp remain correct.
5. Test a legacy profile with blank city and complete the account form.
6. Verify each permission action and its status after returning from Android Settings.
7. Verify the calling account is still associated with the same Remindo PhoneAccount.
8. Verify existing reminders and automations remain present and their alarms are restored when the native preview resumes.
9. Verify the reminder notification channel remains the existing channel.
10. Relaunch Native Preview and confirm completed onboarding routes directly to Reminders.
11. Confirm the Profile → Review permissions path returns to Profile.

## Acceptance rule

Phase 3.8.7 is implementation/build complete only after CI succeeds. Physical-device compatibility remains pending until the project owner completes the regression checklist. No PR is merged and no production WebView retirement is performed in this phase.
