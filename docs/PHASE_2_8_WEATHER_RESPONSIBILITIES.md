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

### Batch 1 — Weather settings and domain model ownership
- Establish a weather-feature owner for the existing preference contract.
- Move weather data models out of the Android receiver into the weather domain model package.
- Update imports/callers without changing persisted preference names or JSON/API field meanings.
- No network, alarm, Telecom, UI, or spoken-message behaviour changes.

### Batch 2 — Open-Meteo data access
- Extract HTTP transport, geocoding and forecast retrieval into the weather data layer.
- Preserve endpoints, query parameters, timeouts, response handling and current fallback/error semantics.
- Keep Android receiver APIs and current consumers stable while migrating.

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
