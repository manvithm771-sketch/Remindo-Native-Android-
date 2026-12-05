# Phase 3.7.4 — Weather repository and settings boundary

## Objective

Introduce a domain-facing WeatherRepository and an Android data adapter so future Compose/ViewModel code can load weather settings and detailed forecasts without depending directly on Context, SharedPreferences, JSON or HTTP APIs.

## Files added

1. `features/weather/domain/model/WeatherSettings.kt`
   - Immutable domain representation of city, language and enabled state.
   - Defaults match the established persisted settings: empty city, English and disabled.

2. `features/weather/domain/repository/WeatherRepository.kt`
   - `getSettings()`
   - `saveSettings(settings)`
   - `getDetailedWeather(city)`
   - Exposes domain models only; no Android or transport types.

3. `features/weather/data/WeatherRepositoryImpl.kt`
   - Reads/writes the existing `WeatherSettingsStore`.
   - Uses the existing `OpenMeteoWeatherDataSource` and `DetailedWeatherMapper`.
   - Dispatches preference and blocking HTTP work through `Dispatchers.IO`.
   - Applies the established weather alarm rule after settings are saved: schedule the next daily alarm only when enabled and the trimmed city is nonblank; otherwise cancel the scheduled alarm.

## Preserved compatibility

- SharedPreferences file: `call_reminder_weather`.
- Keys: `weather_city`, `weather_language`, `weather_enabled`.
- Existing defaults: empty city, `en`, disabled.
- City is trimmed before saving, matching the existing JavaScript bridge.
- Open-Meteo geocoding/forecast URL construction, request parameters, units, time-zone handling and response mapping remain in the existing data-source and mapper classes.
- `DetailedWeather`, `HourlyWeatherSlot` and `WeatherReportPolicy` are unchanged.
- Daily alarm identity remains owned by `WeatherAlarmScheduler`; its action, request code and 08:00 local-time scheduling rule are unchanged.
- Existing WeatherAlarmReceiver, WeatherCallCoordinator, Telecom call label/payload, spoken report and WebView JavaScript bridge remain unchanged.
- The original repository and destination `main` branch are untouched.

## Architecture boundary

`Weather ViewModel (future 3.7.5) → WeatherRepository → WeatherRepositoryImpl → WeatherSettingsStore / OpenMeteoWeatherDataSource / WeatherAlarmScheduler`

The ViewModel will not receive Context, SharedPreferences, JSONObject, HttpURLConnection or AlarmManager dependencies.

## Validation

- [x] Weather settings domain model added.
- [x] Weather repository contract added.
- [x] IO-backed Android repository adapter added.
- [x] Existing weather alarm update rule retained in the repository adapter.
- [ ] Integrated GitHub Actions debug APK build succeeds.
- [ ] Owner confirms Automation and existing WebView regression behaviour on device.
- [ ] Native Weather ViewModel/screen work remains a separate Phase 3.7.5 batch.

Do not merge PR #8 or modify destination `main` as part of this phase.
