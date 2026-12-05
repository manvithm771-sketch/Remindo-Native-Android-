# Phase 3.7.3 — Native Automation overview and editor

## Implementation

Added the native Automation overview and category-specific screens in
`features/automation/presentation/AutomationScreens.kt`.

### Screens and navigation

- Automation overview lists Auto Reminder, Tablets and Hydration and displays the saved/active totals.
- Each category has its own daily automation list, empty/loading/error states and add action.
- Existing records open the shared add/edit form; edit mode retains the record ID, language, enabled state and startAt value.
- The Automation ViewModel is scoped to the Automation navigation entry and shared by its category/editor destinations.
- The production MainActivity and WebView launcher are unchanged. These screens remain accessible only through the debug Native Preview shell.

### Preserved category rules

- Auto Reminder: requires a reminder name and note; stores the note in `subtitle`.
- Tablets: requires a tablet name. Meal timing choices match the existing time windows: Before/After Breakfast (05:00–11:59), Before/After Lunch (12:00–14:59), and Before/After Dinner (18:00–22:59). Outside those windows, no meal choice is shown and no mealTiming value is saved.
- Hydration: requires a quantity and uses the existing selectable range from 100 mL to 10 L in 50 mL increments. The selected quantity remains in the existing `title` field, as in the React implementation.
- All three categories use `type = REMINDER`, retain daily recurrence, and continue to persist through AutomationRepository → AutomationRepositoryImpl → AutomationStore.
- Time selection remains local device time. Past times are allowed, matching the existing daily automation editor.

### Compatibility safeguards

- No JSON schema, SharedPreferences key, alarm action/request code, receiver, TTS, Telecom or call payload was changed.
- No direct Context, JSON, SharedPreferences or AlarmManager access was added to Compose screens.
- Existing React automation screens and JavaScript bridge methods remain available.
- UI fidelity work remains deferred to the later dedicated visual-matching phase.

## Validation status

- [x] Native overview, category lists and editor implementation committed.
- [x] Automation destinations connected to the shared AutomationViewModel.
- [ ] Integrated GitHub Actions debug APK build succeeds.
- [ ] Owner installs and tests the APK on the physical device.
- [ ] Verify existing automation records, create/edit/delete, meal timing, hydration quantity and persistence after restart.

Do not merge PR #8 or change destination `main` as part of this phase.
