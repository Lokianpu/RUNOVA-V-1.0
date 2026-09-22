# RULES — Android Coding Rules

> **Purpose:** Specify Android-specific coding rules, architecture guidelines, and design principles. Tier-3 rules for this app.

> **Note:** This file extends the shared rules found in `../shared/SHARED_RULES.md`.

_Last updated: 2026_

---

## 1. Core Language & Architecture Defaults

- **Read Shared Rules First:** All principles in `../shared/SHARED_RULES.md` (Kotlin strictness, naming, SOLID, DRY/KISS, function design, function-object boundary, barrel files) apply here.
- **Kotlin Synthetic vs ViewBinding:** Use ViewBinding (`<layout>` → generated `BindingClass`) over synthetic imports (`import kotlinx.android.synthetic.*`). *Rationale: ViewBinding provides compile-time safety, eliminates NullPointerException from view lookups, and is the AndroidX standard since AGP 3.6+.*
- **DOM & Event Handling:** Not applicable (this is Android, not web). Use Android synthetic events via `setOnClickListener`, `setOnLongClickListener`, `setOnTouchListener`. Never mutate View trees directly during `onSaveInstanceState`/`onRestoreInstanceState` lifecycle passes. *Rationale: Direct View tree mutation breaks Android's layout recursion and causes ANRs on main thread.*

---

## 2. State Management Rules

- **State Boundaries & Categorization:**
  - **Local UI State (`mutableStateOf` / `stateOf` + Compose, or `onSaveInstanceState` / ViewModel SavedState):** Modal toggles, form inputs within a single screen. Keep local to the component unless multiple non-nested screens require it. Never over-globalize transient UI state.
  - **ViewModel State (`ViewModel` + `StateFlow` / `LiveData`):** UI-wide persistence across configuration changes (screen rotations). Holds UI-relevant data (current screen, text input values, selection states). Never store domain models directly in ViewModel — use separate Repository layer.
  - **Repository Pattern:** API/data source layer (even if offline-first, define interface for User/Routine/Task data). Abstracts SQLite (`Room`) or local file storage. Keeps routine logic, UI, and data storage cleanly separated — matters since the app has several moving parts (questionnaire, routines, timers, analytics).
  - **SQLite / Room:** Local database for fully offline mode. All user data, routines, and history must live on the device (`@Database(entities = [User::class, Routine::class, Task::class, DailyLog::class], version = 1)`). Needed since the app is **fully offline** — all user data, routines, and history must live on the device.
  - **URL / Route State (`savedInstanceState Bundle`):** Active filters, search queries, pagination, tab selection. *Rationale: Storing view state in Bundle keeps the state restoreable, recreatable, and preserves user context across config changes.*
- **Selective Subscriptions & Selectors:** Always use fine-grained selectors (e.g., `viewModel.getData().collect { if (it.isToday ...) ... }`) to prevent unnecessary re-renders when unrelated properties change.
- **No Derived State Duplication:** Never store values that can be calculated on the fly from existing state (e.g., `totalCompleted = sum(completedList)` — calculate from list rather than store duplicate).
- **Immutability:** Always create new object/array references when updating state. Never mutate `StateFlow` values directly — use `copy()` with modified fields.
- **Scoped Context API:** Use ViewModel Scopes (`viewModelScope`) only for low-frequency global values (e.g., Theme, Auth profile). Use focused `LifecycleOwner` scopes to avoid full component tree re-renders.

---

## 3. Validation Strategy

- **Boundary Validation:** Validate all external inputs (API request bodies, URL params, form submissions) at system boundaries using schema validators (e.g., custom `validateUserInput()` function, or `Realm/Room` schema constraints). *Rationale: Kotlin types are erased at runtime; schema validators provide actual boundary protection against malformed payloads.*
- **Typed Data Repositories:** Standardize data access using Repository pattern with explicit return types (`Result.success<User>()`, `Result.failure<Error>()`) with explicit error boundary and loading state handling.

---

## 4. Error Handling & Security Practices

- **Exceptions over Error Codes:** Use `try/catch` and keep error-handling logic separated from normal execution flow.
- **Repository Error Mapping:** Map SQLite exceptions (`SQLiteConstraintException`, `SQLiteException`) to domain errors (`DuplicateRoutineNameError`, `RoutineNotFoundError`) at the Repository layer. Surface user-friendly messages via Snackbar/Toast.
- **React Error Boundaries (Android equivalent):** Wrap feature-level Fragments in try/catch blocks and `ViewModel.onCleared()` cleanup logic to prevent a single Fragment crash from bringing down the entire Activity.
- **Zero-Trust Security & Data Sanitization:** Sanitize all user inputs before storing in SQLite (Room entities). Never trust data from questionnaire responses, SQLite queries, or intent extras — sanitize at boundary before rendering.
- **Browser Storage Security:** Not applicable (offline Android). Equivalent: Never store sensitive tokens or user PII in unencrypted SharedPreferences. *Rationale: SharedPreferences are accessible to any app component with the right permission, making them vulnerable to data leakage.*
- **Cookie Security:** Not applicable (offline, no HTTP stack). Equivalent: Use `FLAG_GRANT_READ_URI_PERMISSION` / `FLAG_GRANT_WRITE_URI_PERMISSION` selectively for ContentProvider operations.
- **Headers & Security:** Not applicable. Equivalent: Ensure `AndroidManifest.xml` uses `android:exported=false` for components not meant to be exposed, and proper `android:permission` for sensitive operations.
- **No Secrets in Code:** Never hardcode secret keys, API tokens, or credentials in source code. Load from `res/raw/` encrypted resources or `BuildConfig` constants (generated at build time, not hardcoded).

---

## 5. Testing & Verification Conventions

- **Test Placement:** Place unit tests adjacent to source files (e.g., `UserRepository.kt` → `UserRepositoryTest.kt`) or in a `androidTest/` directory.
- **Tiered Android Testing Strategy:**
  - **Unit Tests (JUnit / KotlinTest):** Verify isolated utility functions, custom views, and business logic (e.g., `RoutineGenerator.calculateVariedSchedule()`).
  - **Integration Tests (JUnit + Rule):** Verify Repository layer interacts correctly with Room database (insert/query/delete entities, migration flows).
  - **UI Tests (Espresso / UI Automator):** Verify component rendering, user event interactions, and across-activity navigation. Test behavior, not implementation details.
    - **Accessibility Testing (Espresso-Testroid / AccessibilitySuite):** Automate accessibility compliance checking in UI tests (TalkBack focus order, contentDescription presence, contrast ratio simulation).
    - **Espresso-IDlingResource:** Use idling resources to synchronize test execution with background threads (WorkManager, coroutines, SQLite transactions).
  - **End-to-End (Espresso):** Automate critical user paths (questionnaire completion → routine generation → task marking → analytics view) running against real device instances.
  - **SSR Hydration:** Not applicable (offline Android). Equivalent: Ensure `onSaveInstanceState` / `onRestoreInstanceState` produce identical UI state across configuration changes (screen rotation, multi-window).
- **Performance Testing:** Verify `ANR` freedom — main thread should not block >5ms per frame. Profile `CPU` time & `Memory` leaks via Android Profiler during task timer operations.

---

## 6. Commit & PR Conventions

- **Workspace Progress Analysis:** When summarizing session progress or analyzing workspace changes, apply `prompts/01-progress-report.md` to produce a structured `report-result.md`.
- **Commit Message Generation:** Follow Conventional Commits formatted via `prompts/02-commit-message-generator.md` (`git commit -m` with human-readable generalized bullets).
- **PR Description Generation:** Generate pull request descriptions structured via `prompts/03-pr-description-generator.md` (Title, Summary, Changes, Testing, Risk/Rollback).
- **Branch Naming:** `feature/short-description`, `fix/issue-description`.
- **Database Migration:** When schema changes (Room `version++`), always provide `Migration` callback. Never delete user data on migration — always ADD new columns/tables and populate from old data.

---

## 7. Android-Specific Anti-Patterns (Prevent AP Codes)

| AP Code | Pattern | Mechanism |
|---|---|---|
| **AP-1** | Vague task ("make it better") | Demands explicit design read before code assembly. Map to one of: form validation, navigation, animation, data binding. |
| **AP-4** | Over-permissive agent | Hard-blocks modifying production code directly. All code changes must route through `ViewModel` → `Repository` → `Room` / SQLite flow. |
| **AP-18** | Unstructured output | Enforces strict output format: always emit `(ui_changes, data_changes, motion_spec)` triple, never plain prose. |
| **AP-26** | No scope boundary | Limits execution to designated sub-skills (e.g., "calendar only", "form only", "motion only"). |
| **AP-44** | Unlocked filesystem | Asks before modifying `AndroidManifest.xml`, `build.gradle`, `proguard-rules.pro`. |
| **AP-45** | Unstructured binary | All drawable assets must be named conventions (`ic_< purpose >_< state >.xml`), no loose `png/jpg` files in `res/` without YAML token registration. |

---

## 8. Versioning & Changelog

- **Version:** 2.0.1
- **Changelog:**
  - `2.0.1` : Added anti-pattern compliance table (AP-1, AP-4, AP-18, AP-26, AP-44, AP-45).
  - `2.0.0` : Standardized entry RULES.md per enterprise skill standard. Migrated from synthetic imports to ViewBinding.

## 9. Portability Matrix

| Runtime | Status | Notes |
|---|---|---|
| Claude Code | verified | Android workspace setup template. |
| Cursor | verified | Android rules integration. |
| Copilot | verified | In-line suggestion tool. |
| Windsurf | verified | Android setup flow. |
| Kiro | verified | Android config runner. |
| Cline | verified | Direct execution in workspace. |
| Raw API | verified | Portable template directory. |

## 10. Examples

**Input:** "Add a new task completion animation to the home screen."
**Output:** 
1. Read `RULES.md` — AP-4 blocks direct code modification; route through ViewModel.
2. Read `DESIGN.md` — primary CTA color, calendar grid token mapping.
3. Add animator resource (`res/animator/task_complete.xml`) with `objectAnimator` of `translationY` + `alpha`.
4. In ViewModel, expose `taskCompletedLiveData` → UI observes and starts animator.
5. Run `./gradlew test` + `./gradlew connectedAndroidTest` to verify no regressions.