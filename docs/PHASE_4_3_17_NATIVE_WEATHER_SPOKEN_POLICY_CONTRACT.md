# Phase 4.3.17 — Native Weather Spoken-Policy Contract

## Scope
Lock the native daily weather-call report to the established Remindo business rules without changing the report wording or network contract.

## Reconciliation
- The native weather alarm calls `WeatherCallCoordinator`, which fetches the one-day Open-Meteo forecast and delegates spoken text to `WeatherReportPolicy`.
- The native policy retains the 60% precipitation-probability threshold.
- The temperature-advice bands remain: below 23°C; 24–30°C; and 32–35°C. The intentional gaps at 23°C, 31°C and above 35°C remain unchanged.
- Current temperature and daily high/low remain integer-truncated for this daily spoken report; sunrise and sunset remain formatted in 12-hour time.
- No network request, API endpoint, weather settings schema, call title, or spoken copy was changed.

## Tests added
- Rain threshold at 60% versus 59%.
- Lower, middle and upper temperature advice bands.
- Intentional temperature gaps at 23°C, 31°C and 36°C.
- Current temperature, daily high/low, sunrise and sunset formatting.

## Validation
The tests are committed for the branch CI run. This report does not claim CI, emulator, or physical-device success.

## Safety boundary
No release launcher cutover, PR merge, destination main change, legacy source deletion, asset deletion, signing or publishing. Original `RemindoX` was not accessed.
