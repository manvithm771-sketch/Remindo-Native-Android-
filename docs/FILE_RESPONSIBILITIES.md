# File Responsibilities

## Current Android Kotlin files

Most current Kotlin files are under `app/src/main/java/com/pixel/callreminderprototype/`. The shared JSON helper now resides under `app/src/main/java/com/pixel/callreminderprototype/data/local/`.

| File | Current responsibility |
|---|---|
| `MainActivity.kt` | Android entry point, WebView setup, JavaScript bridge, window/insets behavior, app integration entry points |
| `ReminderStore.kt` | Reminder records, persistence-facing operations, enable/delete/hide/complete behavior, reminder alarm scheduling |
| `ReminderAlarmReceiver.kt` | Receives scheduled reminder alarms and presents reminder calls |
| `ReminderConnectionService.kt` | Android Telecom connection and answered-call speech lifecycle |
| `ReminderTtsPreloader.kt` | Prepares and configures the reminder TextToSpeech engine |
| `ReminderNotification.kt` | Creates notification channel and displays reminder notifications |
| `AutomationStore.kt` | Automation records and scheduling operations |
| `AutomationAlarmReceiver.kt` | Receives automation alarms and delivers automation reminders |
| `WeatherAlarmReceiver.kt` | Weather reminder scheduling, weather data retrieval, and spoken weather report construction |
| `TodoStore.kt` | To-do item persistence and task state operations |
| `data/local/DurableJsonStore.kt` | Durable JSON file read/write helper |
| `InstallIdentity.kt` | Per-install identity initialization and persistence |
| `MotivationQuotes.kt` | Native motivation quote data/helper |

These descriptions are based on the current source audit. Confirm call sites and dependencies before moving or splitting any implementation.

## Current React/TypeScript files

The visible UI is currently implemented in `src/`.

- `src/App.tsx`: top-level web application composition.
- `src/components/`: screen and reusable UI components for reminders, automation, weather, calendar, to-do, onboarding, and navigation.
- `src/hooks/useCallScheduler.ts`: frontend reminder/call scheduling coordination.
- `src/services/`: frontend storage, speech, weather, and sound-effect integrations.
- `src/types/reminder.ts`: frontend reminder types.
- `src/data/motivationQuotes.ts`: frontend motivation quote data.
- `src/main.tsx` and `src/index.css`: frontend bootstrap and global styling.

## Target ownership

- `features/<feature>/ui`: Compose screens and feature-specific UI components.
- `features/<feature>/viewmodel`: screen state and user-action coordination.
- `features/<feature>/domain`: feature rules/use cases where they are not shared.
- `features/voice`: voice message building, voice settings, and voice orchestration.
- `domain/model`: shared application models.
- `domain/repository`: repository contracts.
- `data`: persistence and repository implementations.
- `platform`: Android API integrations.
- `core/designsystem`: shared theme and reusable visual components.
- `core/navigation`: app navigation destinations and navigation setup.

Do not create duplicate owners for the same business rule. Each rule must have one authoritative implementation.
