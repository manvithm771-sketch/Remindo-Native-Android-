# Phase 3.7.5 — Weather ViewModel and native screen

## Implementation

Added native Weather presentation state, ViewModel, factory and Compose screen.

### Files

- `features/weather/presentation/WeatherFeatureState.kt`
  - Immutable settings and forecast states using the shared `RemindoUiState` contract.
  - One-time message event and save-in-progress state.
- `WeatherViewModel.kt`
  - Loads existing settings and forecast.
  - Saves city, language and enabled state through `WeatherRepository`.
  - Validates that an enabled daily weather reminder has a nonblank city.
  - Exposes forecast retry and loading/error/success states.
  - Contains no Context, SharedPreferences, JSON, HTTP, AlarmManager or Telecom dependencies.
- `WeatherViewModelFactory.kt`
  - Creates the ViewModel using the existing Android data adapter.
- `WeatherScreen.kt`
  - Native settings controls for city, speech language code and daily reminder enabled state.
  - Displays existing current conditions, feels-like temperature, high/low, rain chance, humidity, wind, sunrise/sunset and hourly slots.
  - Includes loading, empty-city/error and retry states.
- `core/navigation/RemindoNavHost.kt`
  - Replaces the Weather placeholder with the native Weather screen and event collection.

## Compatibility

- Settings continue through `WeatherRepositoryImpl` → existing `WeatherSettingsStore`.
- Forecast continues through the existing Open-Meteo data source and mapper.
- Daily alarm scheduling/cancellation remains in the repository adapter and existing `WeatherAlarmScheduler`.
- WeatherReportPolicy, spoken wording, call label, Telecom delivery and receiver are unchanged.
- Production MainActivity/WebView launcher and React weather screens remain available.
- UI fidelity work remains deferred.

## Validation status

- [x] Weather state and ViewModel implementation.
- [x] Weather ViewModel factory.
- [x] Native Weather settings and forecast screen.
- [x] Weather destination connected in native navigation.
- [ ] Integrated GitHub Actions debug APK build succeeds.
- [ ] Owner tests city settings, language setting, reminder toggle, forecast loading/retry and persistence on device.
- [ ] Owner confirms existing WebView weather calls and alarm delivery remain unchanged.

Phase 3.7.4 build validation is also still outstanding. Phase 3.7.3 device acceptance remains outstanding. Do not merge PR #8 or modify destination `main`.
