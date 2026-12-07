# Phase 4.3.5 — Native Weather Settings Repository Orchestration

## Objective

Remove weather-settings persistence and daily alarm coordination from the JavaScript compatibility bridge. Route the existing bridge contract through the established Kotlin `WeatherRepository`.

## Implemented

- Added a lazily-created `WeatherRepositoryImpl` dependency to `RemindoJavascriptBridge`.
- `getWeatherSettings()` now reads the domain `WeatherSettings` through `WeatherRepository.getSettings()`.
- `saveWeatherSettings(raw)` parses the existing JSON contract into `WeatherSettings` and delegates persistence and alarm updates to `WeatherRepository.saveSettings()`.
- Preserved the existing bridge methods, JSON keys (`city`, `language`, `enabled`), default values and error-object behavior.
- Removed direct bridge dependencies on `WeatherSettingsStore` and `WeatherAlarmScheduler`.
- Added instrumentation tests for defaults, existing preference reads, city normalization and the existing preference keys.

## Compatibility boundaries

- SharedPreferences file and keys are unchanged: `call_reminder_weather`, `weather_city`, `weather_language`, and `weather_enabled`.
- The repository retains the existing alarm rule: schedule the daily alarm only when enabled and city is non-blank; otherwise cancel it.
- The Open-Meteo forecast path is unchanged.
- The WebView bridge remains as a compatibility adapter. No TypeScript, React, JavaScript bundle, WebView or image asset was removed.
- No changes were made to original RemindoX, destination `main`, PR merge state or release launcher.

## Validation

Implementation and regression-test source are committed. CI compilation and instrumentation results remain to be confirmed. Physical-device acceptance has not been performed.

## Next

Continue migrating the next bounded bridge-owned service contract into its native Kotlin owner while retaining compatibility until full native-host acceptance and release cutover.
