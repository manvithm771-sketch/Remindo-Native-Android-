# Phase 2.8 — Weather responsibility separation

## Baseline audit

Branch: `native-architecture-foundation`

The current native weather implementation is concentrated in `WeatherAlarmReceiver.kt`. That class currently combines several different responsibilities:

- Android broadcast handling, including boot recovery.
- Reading weather automation preferences.
- Starting asynchronous work with `goAsync()`.
- Open-Meteo city geocoding and forecast HTTP requests.
- JSON response parsing and time conversion.
- Weather-code interpretation and hourly summary generation.
- Daily spoken weather report composition and advice thresholds.
- Creation of the incoming Telecom call and notification.

Other weather responsibilities are already separated:

- `platform/alarm/WeatherAlarmScheduler.kt` owns the daily 08:00 local alarm and its existing PendingIntent identity.
- `platform/telecom/ReminderCallContract.kt` owns the stable incoming-call Bundle keys.
- `MainActivity.RemindoBridge` currently reads and writes the weather SharedPreferences directly and invokes the weather test-call entry point.
- The React weather screens and service remain under `src/features/weather/`; this phase is focused on the Kotlin/native boundary and does not redesign the frontend.

## Existing contracts to preserve

- Receiver component: `.WeatherAlarmReceiver` (manifest identity unchanged).
- Preferences file: `call_reminder_weather`.
- Preference keys: `weather_city`, `weather_language`, `weather_enabled`.
- Scheduled alarm action: `com.pixel.callreminderprototype.WEATHER_CALL`.
- Scheduled alarm request code: `8021`.
- Daily schedule: 08:00 device-local time.
- Weather call title and caller label: `Weather`.
- Incoming call is created through `ReminderCallContract.createExtras()`.
- Weather notification is shown before requesting the incoming call.
- Tomorrow's alarm is scheduled before network work begins, so a network failure does not stop future reports.
- City selection for scheduled weather uses the explicitly saved city; the receiver does not read device location.
- Existing rain advice threshold is 60%; temperature advice bands and current spoken wording are preserved during extraction.

## Migration sequence

### Batch 1 — Weather domain model ownership (completed)
- Added `features/weather/domain/model/HourlyWeatherSlot.kt`.
- Added `features/weather/domain/model/DetailedWeather.kt`.
- Removed the nested model declarations from `WeatherAlarmReceiver` and imported the domain models.
- Preserved every model field, type, unit and ordering; no response parsing or caller behaviour changed.
- Weather settings ownership remains scheduled for the later settings-boundary batch; no preference names or values were changed in this batch.
- No network, alarm, Telecom, UI, or spoken-message behaviour changes.

Source verification: both model files exist, the receiver imports both domain models, the old nested declarations are absent, and `fetchDetailedWeather()` still returns `DetailedWeather`.

### Batch 2 — Open-Meteo data access (in progress)
- Added `features/weather/data/remote/OpenMeteoHttpClient.kt` and moved the existing HTTP GET/JSON transport out of the Android receiver.
- Preserved GET method, 15-second connect/read timeouts, Accept header, non-2xx exception semantics, JSON decoding and connection disconnection.
- `WeatherAlarmReceiver` now delegates HTTP transport to the data-layer client.
- Remaining in this batch: move Open-Meteo endpoint construction, geocoding/forecast request methods and response-to-model parsing into a weather data repository. Keep all existing endpoints, query parameters, timeouts and error semantics.

### Batch 3 — Weather domain/report policy
- Separate weather-code interpretation, time conversion, hourly summary and spoken advice/report composition from Android APIs.
- Preserve existing thresholds and exact current output wording unless a separate product change is explicitly approved.

### Batch 4 — Thin Android receiver and integration
- Reduce `WeatherAlarmReceiver` to broadcast orchestration and delivery coordination.
- Keep boot recovery, `goAsync()` completion, notification and Telecom call behaviour intact.
- Keep `WeatherAlarmScheduler` as the sole owner of weather alarm scheduling.

### Batch 5 — MainActivity boundary cleanup
- Route weather settings reads/writes through the weather feature owner.
- Keep the JavaScript bridge method names and serialized response shape unchanged.
- Keep the test-weather-call bridge method working.

## Explicit non-goals

- No Compose migration or frontend redesign.
- No change to weather thresholds, spoken copy, default city, language behaviour, notification text or schedule.
- No new location permission or automatic location lookup for scheduled weather.
- No changes to manifest components, alarm identity, PendingIntent flags, Telecom keys or notification identity.
- No removal of existing weather APIs or data fields merely because a current caller is not obvious.

## Verification gates

Each code batch requires source-level reference and contract checks. Device verification is required after the integrated receiver/data-flow changes. Do not mark Phase 2.8 complete until the user has tested the APK and confirmed scheduled weather, manual test calls, settings persistence and boot rescheduling.
