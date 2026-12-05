# Phase 3.7 — Native Automation and Weather Migration

## Objective

Migrate the existing daily automation and weather experiences into Kotlin and Jetpack Compose while preserving all current data, alarm, weather-fetch, call-delivery, voice and preference contracts.

This phase follows the feature-by-feature migration rule. The production WebView launcher and React implementations remain available until native device acceptance.

## Scope and order

### 3.7.1 — Automation contract and repository boundary
- Audit the existing Auto, Tablets and Hydration automation records and their legacy JavaScript bridge operations.
- Add an automation repository contract and IO-backed adapter around the existing AutomationStore.
- Preserve JSON file name, legacy SharedPreferences migration, field names, IDs, daily recurrence, validation and alarm PendingIntent identity.
- Keep Android AlarmManager access in the existing platform scheduler.

### 3.7.2 — Automation ViewModel and UI state
- Add immutable automation feature state, user actions and one-time events.
- Keep Context, JSON, AlarmManager and receiver APIs out of Compose and ViewModel code.
- Preserve the current category-specific fields and enabled/disabled semantics.

### 3.7.3 — Native Automation overview and editor
- Implement the native Automation overview and dedicated Auto, Tablets and Hydration category lists.
- Add category-specific create/edit/delete flows using the existing AutomationViewModel and repository.
- Preserve Auto title/note mapping, Tablets meal timing windows, Hydration quantity values, language, enabled state and optional startAt.
- Keep daily scheduling and all persistence/alarm side effects inside the existing AutomationStore.

### 3.7.4 — Weather repository and settings boundary
- Add weather repository contracts around the existing Open-Meteo data source and weather settings.
- Preserve preference file and keys, city/language/enabled defaults, forecast units, time-zone handling and error semantics.
- Keep network work off the main thread.

### 3.7.5 — Weather ViewModel and native screen
- Add immutable weather UI state and loading/error/retry handling.
- Display existing current conditions, daily high/low, humidity, wind, rain chance, sunrise/sunset and hourly summary data.
- Preserve the existing weather report policy and spoken message wording.

### 3.7.6 — Native navigation and integration
- Connect Automation and Weather destinations to their native feature screens.
- Keep weather and automation call delivery in existing platform coordinators/receivers.
- Preserve call labels, language, speech payload, alarm scheduling and boot/reschedule behaviour.
- Keep production MainActivity/WebView unchanged.

### 3.7.7 — Build and acceptance
- Build a fresh integrated debug APK after each behaviour-changing batch.
- Verify the existing WebView app still launches and existing data is visible in native preview.
- Owner device acceptance is required for each completed feature group before proceeding.
- Do not remove React screens, JavaScript bridge methods, receivers or compatibility code in this phase.

## Audited existing contracts

- Automation persistence: `pixel_daily_automations` legacy preferences, `items` key, durable JSON file `automations`.
- Automation records: `AutomationItem` with id, type, title, city, hour, minute, language, enabled, category, subtitle, mealTiming and optional startAt. Existing daily records ignore legacy weekday restrictions.
- Automation alarms: `AutomationAlarmScheduler`; action `com.pixel.callreminderprototype.AUTOMATION_<id>`; request code derived from the existing ID hash.
- Weather preferences: `call_reminder_weather`; keys `weather_city`, `weather_language`, `weather_enabled`.
- Weather retrieval: existing Open-Meteo geocoding and forecast data source and mapper.
- Weather interpretation: existing `WeatherReportPolicy`; retain the 60% rain threshold and current temperature-advice wording exactly.
- Weather call delivery: existing `WeatherCallCoordinator`, Weather call label and Telecom contract remain platform-owned.
- Native destinations for Automation, Weather, Tablets, Auto Reminder and Hydration already exist in the navigation destination registry.

## Guardrails

1. Do not change the original Remindo Android repository.
2. Do not change destination `main`, merge a PR or change the production launcher.
3. Do not alter persisted schemas, preference keys, alarm action/request-code identities, receiver/service declarations, Telecom account identity or spoken-message content.
4. Do not move Android platform APIs into Compose screens or ViewModels.
5. Do not redesign the UI in this phase; visual fidelity work is a later dedicated phase.
6. Keep each feature migration isolated, buildable and device-testable.
7. Phase 3.6 device acceptance is a prerequisite before behaviour-changing Phase 3.7 implementation batches.

## Phase 3.7.3 implementation record

See [PHASE_3_7_3_AUTOMATION_NATIVE_UI.md](PHASE_3_7_3_AUTOMATION_NATIVE_UI.md).

Implementation includes native category overview, category-specific lists and forms, existing tablet meal-time windows, hydration quantity choices and navigation-scoped ViewModel reuse. Integrated debug APK build succeeded in Actions run 47543606776; owner device acceptance remains pending.

## Phase 3.7.4 implementation record

See [PHASE_3_7_4_WEATHER_REPOSITORY.md](PHASE_3_7_4_WEATHER_REPOSITORY.md).

Added the WeatherSettings domain model, WeatherRepository contract and IO-backed WeatherRepositoryImpl. Existing preference keys/defaults, Open-Meteo source/mapper and daily alarm rule are preserved. The 3.7.4 integrated APK build and device acceptance are pending.

## Phase 3.7.6 integration review

See [PHASE_3_7_6_WEATHER_INTEGRATION_REVIEW.md](PHASE_3_7_6_WEATHER_INTEGRATION_REVIEW.md).

The source-level review confirms native Weather navigation is connected while the production WebView launcher, existing weather preferences, daily alarm identity, boot receiver, Open-Meteo source, spoken-report policy and Telecom delivery path remain in place. The review also records a pre-existing language limitation: the weather call coordinator receives the saved language but continues to send the literal `en` TTS language value. This was not changed as part of compatibility review.

CI build and owner device acceptance remain pending. Automation and Weather device regression tests are still required before Phase 3.7 can be accepted.

## Acceptance checklist

- [ ] Existing automation records load without data loss.
- [ ] Auto, Tablets and Hydration records can be created and edited.
- [ ] Daily automation scheduling, pause/resume and deletion remain correct.
- [ ] Automation data survives app restart.
- [ ] Weather settings load and save with the existing preference keys.
- [ ] Weather fetch, loading, error and retry states work.
- [ ] Weather values and spoken report retain existing policy and wording.
- [ ] Weather call label and delivery remain unchanged.
- [ ] Existing WebView launcher and all legacy feature paths remain available.
- [ ] Owner confirms native preview regression tests on device.
