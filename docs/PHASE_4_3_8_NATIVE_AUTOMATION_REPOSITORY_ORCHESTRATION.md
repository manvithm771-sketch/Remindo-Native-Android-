# Phase 4.3.8 — Native Automation Repository Orchestration

## Objective

Move automation collection reads and full-collection reconciliation from the JavaScript compatibility bridge into the existing Kotlin `AutomationRepository`.

## Implemented

- Extended `AutomationRepository` with `replaceAll(items)`.
- Implemented replacement in `AutomationRepositoryImpl` on `Dispatchers.IO`.
- Repository reconciliation reads the previous collection, deletes records absent from the incoming IDs, and saves every incoming item through `AutomationStore`.
- Deletion and save operations continue to use `AutomationStore`, preserving its validation, durable JSON compatibility, daily normalization, alarm cancellation and alarm scheduling.
- Updated `RemindoJavascriptBridge.getAutomations()` to read through the repository.
- Updated `replaceAutomations(raw)` to strictly decode the established JSON contract and delegate replacement to the repository.
- Removed direct `AutomationStore` access from the automation bridge collection methods.
- Added instrumentation coverage for automation-field persistence, daily schedule normalization, removal of omitted records, and empty-collection clearing.

## Compatibility boundaries

- Bridge method names and JSON serialization remain unchanged.
- Automation IDs, alarm request-code identities, action strings and delivery behavior are unchanged.
- Existing store validation remains authoritative.
- Legacy SharedPreferences migration and durable filename remain unchanged.
- Existing `days` normalization remains store-owned; daily automation behavior is preserved.
- No TypeScript, React, WebView, JavaScript bundle or image asset was removed.
- Original RemindoX, destination `main`, PR merge state and release launcher were not changed.

## Validation

Implementation and instrumentation-test source are committed. CI build and emulator instrumentation results must be checked before marking this milestone validated. Physical-device acceptance remains outstanding.
