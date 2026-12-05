# Remindo — Controlled Migration Sequence

**Status:** Proposed execution plan; this document does not move source files.  
**Repository:** manvithm771-sketch/Remindo-Native-Android-  
**Branch:** native-architecture-foundation  
**Source baseline commit:** 018323ab88aca60bf0b6b02842a0d1afa3697813  
**Audit branch HEAD before this documentation update:** 36caf322226303f7b987b35790bb3ff002e34b80

## 1. Objective

Transform the existing working Remindo project into a highly systematic, maintainable project first. Only after the project is organised and responsibilities are clear should we establish clean Kotlin architecture and then introduce Jetpack Compose.

The order is deliberate:

1. Understand the existing system.
2. Organise the existing system without changing behaviour.
3. Establish native Kotlin architecture.
4. Establish Jetpack Compose foundations.
5. Migrate features individually.
6. Remove legacy hybrid infrastructure only after verified replacement.

This is not a rewrite-first plan. The existing application is the behavioural reference and must remain recoverable.

## 2. Non-negotiable safeguards

- Keep original repository Remindo-Android- untouched as backup/reference.
- Work only in Remindo-Native-Android- and the approved working branch.
- Preserve application ID and namespace com.pixel.callreminderprototype.
- Preserve existing data, install identity, reminder IDs, alarm intent contracts, permissions and call behaviour.
- Do not change UI or user-visible behaviour during structural organisation unless explicitly approved.
- Do not delete code because it appears unused until references and runtime entry points are checked.
- Do not move tightly coupled files in an unreviewed bulk operation.
- Every batch must be small, documented, buildable and reversible.
- A successful APK build is not proof of device-level correctness.
- Explain each change before implementation; the user participates in learning and implementation.
- Keep voice as a separately planned subsystem; do not implement new voice behaviour during project organisation.

## 3. Phase 0 — Establish and protect the baseline

Purpose: ensure every later change can be compared against a known-good state.

Tasks:
1. Confirm exact branch and commit before each batch.
2. Confirm original repository remains unchanged.
3. Record current build workflow and last successful APK run/artifact.
4. Record package/application ID, SDK levels, Gradle/AGP/Kotlin versions and manifest components.
5. Record current behaviour on physical Android device for critical flows.
6. Save screenshots or concise test notes for current UI and permission/onboarding flows.
7. Record representative data fixtures without exposing personal data.

Acceptance:
- [ ] Baseline commit is recorded.
- [ ] APK build passes.
- [ ] User can install and open baseline APK.
- [ ] Critical reminder, automation, to-do, permission and call flows have baseline notes.
- [ ] Package/application identity is documented.

## 4. Phase 1 — Complete architecture audit and organisation plan

Purpose: know every file, responsibility and dependency before changing the tree.

### Step 1.1 — File inventory and ownership
- Verify all tracked paths and file counts.
- Classify each path as source, configuration, resource, generated output, cache, documentation or metadata.
- Record responsibility and current owner for every source file.
- Propose a target destination for every retained file.
- Flag unknown or potentially unused files rather than guessing.

Deliverable: docs/FILE_OWNERSHIP_MAP.md.

### Step 1.2 — Dependency graph
- Capture TypeScript imports and dynamic references.
- Trace Kotlin callers, constructors, intents, broadcasts and manifest declarations.
- Map JavaScript bridge methods in both directions.
- Trace storage keys and JSON schemas.
- Trace alarm scheduling/cancellation/rescheduling and Telecom lifecycle.
- Trace asset paths and generated bundle references.
- Mark confirmed versus unverified relationships.

Deliverable: docs/DEPENDENCY_MAP.md.

### Step 1.3 — Ordered migration plan
- Identify high-risk dependency hubs.
- Group moves by dependency boundary.
- Determine which moves can be mechanical and which require code changes.
- Define rollback checkpoints and build/device test gates.
- Assign completion conditions to each batch.

Deliverable: docs/MIGRATION_SEQUENCE.md.

### Step 1.4 — Review and freeze target structure
- Review ownership and dependency maps together.
- Resolve duplicate responsibility questions.
- Agree naming and package conventions.
- Confirm proposed folder tree.
- Do not move files until the user has reviewed and approved the plan.

Acceptance:
- [x] Tracked inventory verified: 183 files across 40 directories; 33 TypeScript/TSX files plus CSS entry inventoried, with asset-reference exceptions documented.
- [x] Every executable source file has a current responsibility in the ownership map.
- [x] Every executable source file has a proposed owner/destination or explicit unresolved note.
- [x] Five manifest components and all 23 Kotlin JavaScript bridge methods are mapped; one TypeScript declaration mismatch is documented.
- [x] Core data schemas, legacy migration paths and scheduling contracts are recorded; startAt/missed field mismatches remain open decisions.
- [ ] Target tree and move order are approved.

### Phase 1 verified risks to resolve before approving moves

1. Bridge drift: MainActivity has 23 annotated methods; the TypeScript bridge type omits requestCityLocation(), which the account screen calls through a local cast. Decide whether to add it to the shared bridge contract before bridge extraction.
2. Data-model drift: optional startAt is used in frontend reminder/automation state but omitted from native JSON serialization. Optional TodoItem.missed is also absent from the native model/serialization. Trace actual UI behaviour and persisted records; preserve or intentionally retire these fields only with an explicit compatibility decision.
3. Manifest boundary: five registered components must remain resolvable after Kotlin package moves. Preserve receiver/service registration, exported flags, intent actions/extras and PendingIntent identity.
4. Generated bundle integrity: app/src/main/assets/www contains historical hashed JS/CSS files and does not currently contain the referenced Create_account.png source asset. Gradle copy does not explicitly clean its destination. Establish clean, deterministic output and verify every referenced asset before removing old bundle files.
5. Repository hygiene: 14 .gradle cache files are tracked and no .gitignore is present. Verify a clean build before removing cache files or introducing ignore rules.
6. Automation semantics: native AutomationStore intentionally ignores saved weekday restrictions and schedules daily. This is current behaviour and must not change as a side effect of model or package organisation.

## 5. Phase 2 — Systematic repository and source organisation

Purpose: make the existing project predictable without rewriting behaviour.

### Batch 2A — Repository hygiene

Candidate work:
- Review and remove tracked Gradle caches from version control.
- Add/correct .gitignore for Gradle, Android build output, Node modules and Vite output.
- Decide whether generated app/src/main/assets/www remains tracked during hybrid stage.
- Make Gradle asset-copy task deterministic so obsolete hashed bundles are not retained.
- Keep original assets in clearly defined source locations where feasible.
- Check references before removing duplicates.
- Document generated directories and never edit generated files manually.

Gate:
- Frontend build and Android APK build pass.
- WebView loads entry HTML and all images/styles/scripts.
- App icon and splash remain correct.
- No user-visible UI change.

### Batch 2B — TypeScript feature organisation

Candidate grouping:
- Feature UI by domain: reminders, automation, weather, to-do and account/onboarding.
- Shared UI primitives: navigation, time picker, swipe controls and common decorative components.
- Feature-specific hooks/services placed beside their owning feature where justified.
- Shared models separated from feature-only types.
- Storage split by entity and bridge adapter, preserving keys and JSON shape.

Rules:
- Preserve import semantics and React behaviour.
- Avoid rewriting large components during a file move.
- Do not create one-file wrappers that add no useful boundary.
- Keep React buildable until native migration is complete.

Gate:
- TypeScript build/type-check and lint (where configured) pass.
- APK builds.
- Every screen and navigation route is checked on device.

### Batch 2C — Kotlin package organisation while hybrid remains

Create packages under the existing namespace:
- core
- domain
- data
- platform
- features
- di only when dependency construction requires it

Move files in dependency-safe batches. Update package declarations/imports, manifest class names, intent/component references, PendingIntent identity/receiver references, reflection/string-based references if present, tests and build configuration.

Do not change implementation logic in the same commit as a package move unless required to preserve compilation.

Gate:
- Gradle build passes.
- All manifest components resolve.
- Existing alarm delivery and reminder-call flow are tested on device.
- Existing data remains readable.

### Batch 2D — Responsibility extraction

Only after files are organised:
- Extract platform APIs from MainActivity.
- Separate storage from scheduling in stores.
- Separate weather network retrieval from report/domain calculations.
- Separate voice message construction from playback/engine lifecycle.
- Consolidate duplicate models/rules after parity checks.

This is refactoring, not merely moving. Each extraction needs focused tests and rollback plan.

Gate:
- Build passes.
- Targeted behaviour matches baseline.
- No duplicate scheduler or conflicting persistence owner is introduced.

## 6. Phase 3 — Clean Kotlin application architecture

Purpose: create native architecture boundaries before replacing UI.

Recommended package baseline:

com.pixel.callreminderprototype/
  MainActivity.kt
  core/
    common/
    navigation/
    designsystem/
      theme/
      components/
      icons/
  features/
    dashboard/
    reminders/
    automation/
    tablets/
    auto/
    hydration/
    weather/
    calendar/
    todo/
    account/
    settings/
    voice/
  domain/
    model/
    repository/
    usecase/
  data/
    local/
    preferences/
    repository/
  platform/
    alarm/
    notification/
    permission/
    telecom/
    tts/
    location/
    background/
  di/

Package names are a proposal. Finalise feature boundaries from Phase 1; avoid empty packages created only to match a diagram.

Tasks:
1. Define domain models and repository contracts.
2. Define data repository implementations preserving current JSON formats.
3. Define alarm scheduling interfaces and Android implementations.
4. Isolate Telecom, notification, permission, location and TTS adapters.
5. Make receivers thin entry points that delegate to application operations.
6. Define explicit state/use-case ownership for each feature.
7. Add unit tests for domain rules and serialization compatibility.

Acceptance:
- Domain code does not depend on Android UI/framework classes.
- Feature UI cannot directly access AlarmManager, Telecom, file persistence or TTS.
- One authoritative scheduling policy exists.
- Existing persisted data remains compatible.
- APK builds and critical platform flows pass device testing.

## 7. Phase 4 — Jetpack Compose foundation

Purpose: establish native UI system before migrating full feature screens.

Tasks:
1. Add Compose dependencies and compiler/plugin configuration compatible with current Kotlin/AGP toolchain.
2. Establish theme, colors, typography, shapes and spacing from existing Remindo design.
3. Create reusable buttons, fields, cards, dialogs, time controls and navigation components.
4. Establish navigation routes and screen-state conventions.
5. Establish ViewModel/state-holder conventions and lifecycle-safe state collection.
6. Add Compose previews and UI tests where practical.
7. Keep existing WebView path available during first Compose integration.

Acceptance:
- Compose foundation builds.
- Existing WebView app remains usable.
- Native test screen renders correctly.
- Design tokens/components are documented.
- No production screen is removed prematurely.

## 8. Phase 5 — Feature-by-feature native migration

Migrate one feature at a time. Each feature follows this sequence:
1. Document existing behaviour and edge cases.
2. Identify current UI, models, persistence and platform dependencies.
3. Define native state and use cases.
4. Build Compose UI using design system.
5. Connect repository/platform interfaces.
6. Test existing data compatibility.
7. Build APK.
8. Test on physical device.
9. Compare against baseline.
10. Mark migrated only after acceptance criteria pass.

Suggested order, subject to dependency review:

| Order | Feature | Main risks/checks |
|---:|---|---|
| 1 | Design system and navigation shell | Back navigation, system bars and visual consistency |
| 2 | Dashboard and normal reminders | CRUD, repeat rules, occurrence completion and exact alarms |
| 3 | Automation foundation | Shared schedule semantics and subtype dispatch |
| 4 | Tablets | Meal/time settings and reminder content |
| 5 | Auto reminders | User-authored reminder text and repeat behaviour |
| 6 | Hydration | Quantity validation and schedule behaviour |
| 7 | Weather | City settings, network failure, report rules, schedule and call delivery |
| 8 | Calendar | Date navigation, filtering and links to feature records |
| 9 | To-do | Due dates, future-task restrictions, completion/missed state and progress |
| 10 | Account/onboarding | Registration, one-time account flow and data persistence |
| 11 | Permissions/settings | Permission state, denied/revoked permissions and re-entry |
| 12 | Voice | Message generation, voice settings, TTS engine and lifecycle; separately owned |

The order is a proposal, not a commitment to implement all screens in one pass. Phase 1 findings may change it.

## 9. Phase 6 — Hybrid retirement and final stabilisation

Only after all required features have native replacements:
- Confirm no required React screen or JavaScript bridge method remains.
- Confirm no production flow depends on WebView assets.
- Remove WebView and frontend build steps in a separate reviewed change.
- Remove obsolete frontend dependencies/source only after clean native build and device test.
- Confirm app data upgrade compatibility from previous installed build.
- Verify alarms across app restart and device reboot where applicable.
- Verify notification, exact-alarm, phone and calling-account permissions.
- Verify Telecom lifecycle and answer-time speech.
- Verify offline behaviour and network-dependent weather fallback.
- Run regression tests and install release candidate on user's device.

Acceptance:
- [ ] All required screens are native Compose.
- [ ] Android integrations have isolated owners.
- [ ] Existing user data is preserved or migrated safely.
- [ ] No obsolete hybrid runtime is required.
- [ ] APK builds reproducibly.
- [ ] Physical-device regression checklist passes.

## 10. Verification gates

| Gate | Required evidence |
|---|---|
| File move | Updated import/reference map and successful build |
| Resource move | Verified runtime loading and visual check |
| Kotlin package move | Compile success, manifest resolution and alarm/call smoke test |
| Storage refactor | Existing JSON fixtures load/save without loss |
| Scheduler refactor | Duplicate prevention, scheduling/cancellation and recurrence checks |
| Compose screen | UI test or structured manual test plus device APK |
| Feature migration | Baseline comparison and feature-specific device test |
| Legacy removal | Search proving no references plus clean build and full regression test |

## 11. Rollback strategy

- Use one branch and small commits for each batch.
- Never combine unrelated cleanup, logic refactor and UI redesign in one commit.
- Record current commit SHA before a batch.
- If build/test fails, stop and diagnose; do not stack changes.
- Revert the specific batch if failure cannot be safely corrected.
- Preserve a known-good APK artifact for each major milestone.
- Do not update original backup repository as part of migration.

## 12. Learning and collaboration workflow

Every phase must include:
1. Learn: explain concept, relevant files and why change is needed.
2. Plan: show exact current paths, target paths, dependency impact and risk.
3. Implement: make one small reviewable batch with user participation.
4. Inspect: review diffs and missed references.
5. Build: run appropriate frontend/Android build.
6. Test: user installs APK and checks relevant behaviour.
7. Record: update ownership/dependency docs and acceptance criteria.

Do not skip learning or silently make broad changes. The user is building the ability to maintain the application independently.

## 13. Immediate next action

Continue Phase 1 by finishing the file-by-file TypeScript import/caller matrix and exact public/native asset-reference matrix. Then reconcile the remaining dependency checklist, confirm the open startAt/missed data decisions, and present the final target tree plus dependency-safe move batches for user review. No production source file should be moved until the user reviews and approves the final structure and migration sequence.


## 8. Live execution status — 2026-12-05

### Phase 1 structure approval

The target frontend folder structure and migration sequence have been approved. The original `Remindo-Android-` repository remains the untouched reference; all structural work is confined to `Remindo-Native-Android-` on `native-architecture-foundation`.

### Phase 2B — Frontend organisation progress

| Batch | Scope | Source migration | APK gate |
|---|---|---|---|
| 1 | Global styles | Complete | User confirmed success |
| 2 | App composition root | Complete | User confirmed success |
| 3 | Reminder screens | Complete | User confirmed success |
| 4 | Automation screens | Complete | User confirmed success |
| 5 | To-do screens/components | Complete | User confirmed success |
| 6 | Weather screens | Complete | User confirmed success |
| 7 | Onboarding screens | Complete | User confirmed success |
| 8 | Shared UI components, inputs and navigation | Complete | Pending user confirmation after latest run |
| 9 | App-level scheduler hook | Complete | Pending user confirmation after latest run |
| 10 | App, shared and feature services | Source migration committed; build verification pending | Pending user APK workflow/device test |

Batch 10 was committed in two source commits, followed by this documentation update. Its move-only changes preserve existing implementations and contracts. The next work is not Kotlin or Compose yet: first verify Batch 10 with the APK workflow, then continue remaining frontend type/data organisation and a complete dependency/import audit.

### Not started

- Kotlin package architecture/refactoring.
- Jetpack Compose foundation.
- Feature-by-feature Compose migration.
- Removal of React/WebView hybrid infrastructure.

Do not mark any of these complete until implemented and verified.


## 9. Live execution status — Batch 11 update

### Phase 2B — Frontend organisation

| Batch | Scope | Source migration | APK gate |
|---|---|---|---|
| 1–7 | Styles, app root, feature screens and onboarding | Complete | User confirmed success for each batch |
| 8 | Shared UI components, inputs and navigation | Complete | Pending explicit confirmation |
| 9 | App-level scheduler hook | Complete | Pending explicit confirmation |
| 10 | Application, shared and feature services | Complete; imports audited | Pending APK/device verification |
| 11 | Feature-owned TypeScript models and To-do static data | Complete; imports audited | Pending APK/device verification |

Batch 11 creates canonical feature model owners and keeps `src/types/reminder.ts` as a compatibility re-export barrel. Existing model fields and optionality were copied unchanged. Motivation quote data/helper moved unchanged into the To-do feature. No Kotlin contract, persistence key, JSON schema or UI behaviour was intentionally changed.

Before starting the next batch, run the frontend/Android build workflow and test the APK. Phase 2B is not complete yet: the remaining frontend source, generated assets/build hygiene and full dependency audit still need their own controlled work. Kotlin package architecture and Compose have not started.


## 10. Batch 12 — Remaining frontend architecture audit

Batch 12 is an audit and boundary-cleanup checkpoint, not a large code rewrite. It confirms the frontend feature structure is in place and records build/repository hygiene work separately. One remaining import of `TabId` through the compatibility barrel was redirected to the canonical shared navigation model.

Next steps should address build reproducibility and repository hygiene in isolation: add ignore rules, stop tracking generated Gradle cache state, make Android web-asset packaging deterministic, align workflow path filters, and consider adding a Gradle wrapper. Each change needs its own review and APK workflow verification. Do not combine these with Kotlin package moves.

The frontend organisation stage is structurally near completion, but do not mark it fully complete until the remaining compatibility imports are searched, the TypeScript build passes, generated web assets are deterministic, and a clean CI build succeeds.


## 11. Batch 13 — Repository hygiene and build reproducibility

This phase is split into independently reviewable changes. Keep generated WebView assets tracked until deterministic packaging is implemented and a clean build verifies the result.

| Sub-batch | Scope | Status |
|---|---|---|
| 13.1 | Add explicit .gitignore rules; retain tracked WebView assets | Complete; user confirmed APK success |
| 13.2 | Remove only the 14 tracked Gradle cache files under .gradle/ | Committed; fresh APK verification pending |
| 13.3 | Make Gradle WebView asset packaging deterministic using `Sync` | Implemented; clean APK and device verification pending |
| 13.4 | Align push and pull-request workflow path filters | Complete; source verified; trigger behaviour awaits a matching PR test |
| 13.5 | Generate and verify official Gradle 8.9 Wrapper, then switch CI to `./gradlew` | Bootstrap workflow committed; Wrapper files and correct-commit workflow run not yet verified |

Batch 13.2 removes generated local Gradle state only. It does not remove app/src/main/assets/www/, alter the Gradle build scripts, or change application behaviour. The required next gate is a successful APK build from the updated branch.


Batch 13.4 changes only the pull-request path filter in `.github/workflows/build-apk.yml`: `public/**` is now included, matching the push filter. Build execution steps are unchanged. Validate the path-trigger behaviour separately with a public-assets-only PR; `workflow_dispatch` is not a substitute for that test.


### Batch 13.3 — Deterministic WebView asset packaging

Changed `copyReactWebApp` from Gradle `Copy` to `Sync`, preserving its task name, `dist/` source, `app/src/main/assets/www/` destination and `preBuild` dependency. This ensures the Android assets directory is synchronised to the latest Vite output and stale hashed bundles are removed during builds. No WebView path, application source, UI, business logic, dependencies or workflow commands changed. Generated assets remain tracked until the clean APK and device checks pass.


### Batch 13.5 — Gradle Wrapper bootstrap

The build workflow contains a one-time `workflow_dispatch` bootstrap step. It runs the official Gradle 8.9 `wrapper` task, supplies the official distribution SHA-256, verifies the generated wrapper JAR against Gradle's published wrapper-JAR SHA-256, and commits the four wrapper files to the selected branch. The current APK build continues using the installed Gradle 8.9 during this bootstrap run. After the user runs this workflow, verify the committed files and checksum, then remove the temporary bootstrap step and change the build command to `./gradlew`. Root path filters now include `gradlew` and `gradlew.bat`.

Compatibility basis: Android Gradle Plugin 8.7 requires Gradle 8.9; this project uses AGP 8.7.3. The Kotlin plugin remains unchanged at 2.0.21.


## 15. Phase 1 final audit addendum

The current source, dependency, manifest, asset and compatibility audit is recorded in `docs/PHASE_1_FINAL_AUDIT.md`. Use that document as the current post-migration audit; older baseline paths and inventory counts above are historical.

Phase 1 audit findings are documented. Formal closure remains gated on:
- User approval of the native compatibility treatment for ReminderItem.startAt, AutomationItem.startAt and TodoItem.missed.
- User approval of the final Kotlin package map.
- A verified Gradle Wrapper bootstrap and subsequent APK run using `./gradlew`.

No production Kotlin, TypeScript, manifest or persistence code was changed in the final audit.
