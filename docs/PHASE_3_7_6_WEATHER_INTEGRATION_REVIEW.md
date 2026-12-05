# Phase 3.7.6 — Weather integration and compatibility review

## Objective

Complete a source-level integration review of the native Weather destination and verify that existing weather alarms, boot rescheduling, forecast retrieval, report policy, Telecom delivery and production WebView entry points remain intact.

This is an integration/compatibility review, not a redesign or a replacement of the established Android platform services.

## Integration findings

### Native presentation and navigation

- `RemindoDestination.Weather` is connected to `WeatherScreen` in `RemindoNavHost`.
- Weather is included in the shared bottom-navigation destination list; the user can reach it from the standard navigation bar after entering the native Automation/Weather navigation flow.
- The Weather route is excluded from the generic destination-placeholder loop.
- `WeatherViewModelFactory` creates the ViewModel using the application context and the data-layer repository adapter.
- The screen observes ViewModel state and sends user actions to the ViewModel; it does not directly call SharedPreferences, HTTP, AlarmManager, receivers or Telecom.
- The debug-only Native Preview remains the test entry point. The production launcher is not switched to Compose.

### Settings and scheduling compatibility

- Existing preference file remains `call_reminder_weather`.
- Existing keys remain `weather_city`, `weather_language` and `weather_enabled`.
- Existing defaults remain empty city, `en` language and disabled reminder.
- Saving settings continues through `WeatherSettingsStore`.
- Enabling with a nonblank city schedules the established daily 08:00 local alarm; disabling or saving a blank city cancels it.
- Existing alarm action remains `com.pixel.callreminderprototype.WEATHER_CALL`.
- Existing PendingIntent request code remains `8021`.
- The alarm remains owned by `WeatherAlarmScheduler`; Compose and ViewModel code do not own AlarmManager.

### Receiver and boot behaviour

- `WeatherAlarmReceiver` remains registered in the main manifest for `BOOT_COMPLETED`.
- On boot it delegates to `WeatherAlarmScheduler.scheduleNext`.
- On a weather alarm it checks the saved enabled flag and nonblank city, schedules the next occurrence before network delivery, then uses `goAsync()` while the established coordinator fetches and delivers the report.
- The receiver and manifest declarations are unchanged by the native screen integration.
- The separate Auto/Tablets/Hydration automation scheduler remains in `AutomationStore` and `AutomationAlarmReceiver`; a Weather-type automation delegates to the same `WeatherAlarmReceiver.fetchAndCall` / `WeatherCallCoordinator` delivery path. The Weather settings alarm and a Weather-type automation retain their distinct existing alarm identities.

### Forecast and spoken-report compatibility

- Native forecast retrieval continues through `OpenMeteoWeatherDataSource` and `DetailedWeatherMapper`.
- Existing forecast timezone handling and units remain in the data source.
- `WeatherReportPolicy` remains the owner of spoken-report interpretation and wording, including the 60% rain threshold and existing temperature-advice bands.
- `WeatherCallCoordinator` remains the owner of weather call delivery.
- The Telecom payload continues to use the existing contract and the visible call label remains `Weather`.
- No receiver, service, alarm identity, call contract or spoken-report wording was changed in this review.

### Production WebView compatibility

- `MainActivity` still creates and loads the bundled WebView frontend.
- The React weather screen and JavaScript bridge remain available.
- The native Weather screen is only reached through the debug Native Preview navigation flow.
- No production launcher, application identity, manifest component identity or legacy data path was changed.

## Existing language behaviour — explicitly noted

The saved `weather_language` preference is loaded and saved by the native settings screen and passed by `WeatherAlarmReceiver` into `WeatherCallCoordinator`. However, the existing coordinator currently places the literal `en` into `ReminderCallContract.createExtras` instead of using its `language` argument.

This is a pre-existing behaviour in the established call-delivery path, not a regression introduced by the Compose migration. This review deliberately preserves it rather than changing spoken-call behaviour without a separate decision and device test. Therefore, changing the saved language setting does not currently change the language supplied to the weather call's TTS payload.

## Validation status

- [x] Source-level native Weather navigation integration reviewed.
- [x] Corrected the 3.7.5 retry action to invoke suspend forecast loading inside `viewModelScope`; the first CI attempt had identified this compile error.
- [x] Settings keys/defaults and alarm scheduling identity reviewed.
- [x] Weather receiver and boot-rescheduling path reviewed.
- [x] Open-Meteo source, report policy and Telecom call contract reviewed.
- [x] Production MainActivity/WebView launcher and manifest declarations reviewed.
- [ ] Integrated debug APK build succeeds with 3.7.5 and 3.7.6 documentation.
- [ ] Owner tests native Weather settings, forecast loading/retry and persistence on device.
- [ ] Owner confirms daily alarm, boot rescheduling and spoken Weather call behaviour on device.
- [ ] Owner confirms existing WebView Weather path and Automation screens remain functional.

## Guardrails

- Do not modify the original Remindo Android repository.
- Do not modify destination `main`, merge PR #8 or change the production launcher.
- Do not remove React screens, JavaScript bridge methods, receivers or compatibility code.
- Keep visual fidelity work deferred until the functional migration is complete.
- Treat CI success and owner device acceptance as separate gates.
