# ARCHITECTURE — System Architecture (Android)

> **Purpose:** Define package boundaries, shared module interactions, activity navigation graph, and directory structures for this app.

> **Note:** This file is mandatory before adding dependencies or cross-package imports. Read before modifying data contracts or API types.

_Last updated: 2026_

---

## 0. Identity

- **Role:** Principal Architect & Module Owner.
- **Authority:** Normative root router for `spec/core/` and project-specific `context/ARCHITECTURE.md`.
- **Must not define:** Runtime application logic directly, database migration scripts, or raw SQL queries.
- **Normative base:** `core/decision-framework.md`, `shared/engineering/typescript-standards.md`, `shared/engineering/naming-conventions.md`, `shared/engineering/design-principles.md`, `shared/engineering/function-design.md`, `shared/engineering/module-organization.md`, `shared/writing/writing-rules.md`, `docs/anti-patterns.md`.

---

## 1. Package Structure

```
app/
├─ src/
│  └─ main/
│     ├─ java/
│     │  └─ runova/
│     │     ├─ com/
│     │     │  ├─ MainActivity.kt
│     │     ├─ AnalyticsActivity.kt
│     │ ├─ Model/
│     │ │  ├─ database/
│     │ │  │  ├─ AppDatabase.kt (Room @Database)
│     │ │  ├─ dao/
│     │ │  │  ├─ UserDao.kt
│     │ │  │  ├─ RoutineDao.kt
│     │ │  │  ├─ TaskDao.kt
│     │ │  │  └─ DailyLogDao.kt
│     │ │  ├─ entity/
│     │ │  │  ├─ UserEntity.kt
│     │ │  │  ├─ RoutineEntity.kt
│     │ │  │  ├─ TaskEntity.kt
│     │ │  │  └─ DailyLogEntity.kt
│     │ │  └─ model/
│     │ │     ├─ User.kt (data class with @SerializedName)
│     │ │     ├─ Routine.kt
│     │ │     ├─ Task.kt
│     │ │     └─ DailyLog.kt
│     │ ├─ ViewModel/
│     │ │  ├─ MainViewModel.kt
│     │ │  ├─ AnalyticsViewModel.kt
│     │ │  ├─ TargetsViewModel.kt
│     │ │  ├─ SettingsViewModel.kt
│     │ │  └─ ProfileViewModel.kt
│     │ ├─ UI/
│     │ │  ├─ adapter/
│     │ │  │  ├─ CalendarAdapter.kt
│     │ │  │  ├─ TaskAdapter.kt
│     │ │  │  └─ PricingAdapter.kt (if financial features added)
│     │ │  ├─ fragment/
│     │ │  │  ├─ HomeFragment.kt
│     │ │  │  ├─ CalendarFragment.kt
│     │ │  │  ├─ TargetsFragment.kt
│     │ │  │  ├─ AnalyticsFragment.kt
│     │ │  │  ├─ SettingsFragment.kt
│     │ │  │  └─ ProfileFragment.kt
│     │ │  ├─ activity/
│     │ │  │  ├─ MainActivity.kt
│     │ │  │  ├─ AnalyticsActivity.kt
│     │ │  │  ├─ TargetsActivity.kt
│     │ │  │  ├─ SettingsActivity.kt
│     │ │  │  └─ ProfileActivity.kt
│     │ │  └─ holder/
│     ││     └─ CalendarViewHolder.kt
│     │ ├─ repository/
│     │ │  ├─ UserRepositoryImpl.kt
│     │ │  ├─ RoutineRepositoryImpl.kt
│     │ │  ├─ TaskRepositoryImpl.kt
│     │ │  └─ DailyLogRepositoryImpl.kt
│     │ ├─ db/
│     │ │  └─ migration/
│     │ │     └─ RoomMigration_1_2.kt
│     │ └─ BuildConfig.java (generated, not hand-edited)
│     └─ res/
│        ├─ layout/ (all .xml files)
│        ├─ values/
│        │  ├─ colors.xml
│        │  ├─ strings.xml
│        │  ├─ dimens.xml
│        │  └─ fonts/ (custom .ttf/.otf)
│        ├─ drawable/ (vector assets, bg shapes)
│        ├─ mipmap/ (app icons)
│        └─ animator/ (property animations)
└─ Gradle config files (build.gradle.kts, settings.gradle.kts)
```

---

## 2. Module Boundaries & Dependency Flow

| Direction | Allowed | Rationale |
|---|---|---|
| **ViewModel ← Repository** | ✅ Always | ViewModel depends on Repository interface, not concrete implementation. |
| **Repository ← Database (Room)** | ✅ Always | Repository abstracts Room DAO operations. |
| **Database ← SQLite** | ✅ Always | Room generates SQLiteOpenHelper + queries. |
| **UI ← ViewModel** | ✅ Always | Fragments/Activities observe ViewModel `StateFlow`/`LiveData`. |
| **UI ← Repository** | ❌ Never | UI must never directly call Repository. Use ViewModel as single source of truth. |
| **UI ← Database** | ❌ Never | UI must never query Room Dao directly. Use ViewModel intermediation. |
| **Repository ← Network (if added later)** | ⚠️ Conditional | If online sync added later, Repository depends on Retrofit/OKHttp client. Keep behind interface for offline-first swappability. |
| **ViewModel ← ViewModel** | ⚠️ Conditional | Avoid cross-ViewModel dependencies. If needed, use `ViewModelProvider.NewInstanceFactory` or shared `ViewModelRepository`. |

---

## 3. Activity & Navigation Graph

### **Screen Flow (Single Activity Pattern recommended, but multi-Activity preserved):**

```
MainActivity
│
├─► HomeFragment (calendar, progress bar, activity stats)
│   ├─► Open Calendar Detail → CalendarFragment (14-day grid)
│   ├─► Open Targets → TargetsActivity (or TargetsFragment)
│   ├─► Open Analytics → AnalyticsActivity (or AnalyticsFragment)
│   ├─► Open Settings → SettingsActivity (or SettingsFragment)
│   └─► Open Profile → ProfileActivity (or ProfileFragment)
│
├─► AnalyticsActivity
│   ├─► ← Home (up button)
│   ├─► ← Targets (up button)
│   ├─► ← Settings (up button)
│   └─► ← Profile (up button)
│
├─► TargetsActivity
│   ├─► ← Home (up button)
│   ├─► ← Analytics (up button)
│   ├─► ← Settings (up button)
│   └─► ← Profile (up button)
│
├─► SettingsActivity
│   ├─► ← Home (up button)
│   ├─► ← Analytics (up button)
│   ├─► ← Targets (up button)
│   └─► ← Profile (up button)
│
└─► ProfileActivity
    ├─► ← Home (up button)
    ├─► ← Analytics (up button)
    ├─► ← Targets (up button)
    └─► ← Settings (up button)
```

### **Navigation Principles:**

- **Up Button:** Every screen has `android:parentActivityName` declared in `AndroidManifest.xml`. Pressing Back/Up returns to logical predecessor.
- **Task Affinity:** All activities share same task affinity (default). Pressing Home then recents returns to last-active screen.
- **Fragment Alternatives:** Consider migrating to single-Activity + Fragment pattern for future releases. Current multi-Activity pattern preserved for v1 offline-first scope.
- **Deep Links:** Not required for v1. If added later, configure `<intent-filter>` in `AndroidManifest.xml` for each activity.

---

## 4. Data Flow (Simplified):

```
1. User completes questionnaire → answers saved via Repository → Room(User)
2. App assigns a level → generates a routine → saved to Room(Routine)
3. Each day, Fragment shows today's tasks, pulled from Room(Task) via ViewModel
4. User interacts with tasks (tap "done") → ViewModel updates → Room(Task).update(status)
5. All logged results feed into AnalyticsFragment → ViewModel derives AnalyticsSummary
6. On config change (rotation), ViewModel.StateFlow restores UI state from Bundle + Room
```

---

## 5. High-Level Structure

- **Model** — data classes for User, Routine, Task, DailyLog, AnalyticsSummary; SQLite database helper classes (Room entities/Dao).
- **View** — Fragments for: Questionnaire, Home/Today's Routine, Calendar, Task interaction, Analytics/Stats.
- **Controller (ViewModel)** — Logic that (a) generates a routine from questionnaire answers + level, (b) tracks task status (Finished/Missed/Pending), (c) schedules notifications and alarms via WorkManager, (d) compiles analytics from logged history (Finished/Missed/Pended counts).

---

## 6. Data Flow (Complete):

1. **Questionnaire → Level Assignment:** User answers questionnaire → Repository saves `User` entity (level = Beginner/Intermediate/Pro based on answers) → Room.
2. **Level → Routine Generation:** ViewModel calls `RoutineGenerator.generate(level)` → creates varied (non-repeating) schedule for week/month → Repository saves `Routine` entity + 14 `Task` entities (one per day) → Room.
3. **Daily Task Interaction:** Each day, Fragment pulls today's tasks from `Routine` + `DailyLog` → ViewModel observes `Task` status changes (Finished/Missed/Pending) → Repository updates Room.
4. **Task Completion:** User taps "Done" → Fragment calls `ViewModel.markTaskDone(taskId)` → ViewModel updates `Task.status = Finished` → Repository writes to Room → UI reflects change (checkbox toggle, color shift).
5. **Notifications:** ViewModel triggers `WorkManager.enqueueUniquePeriodicTask()` for meal/water/workout/meditation/sleep reminders. PendingIntent triggers `NotificationChannel` with sound URI.
6. **Analytics Compilation:** Once there's real logged data (Finished/Missed/Pending counts accumulated over time), ViewModel calculates `completionRate = finishedCount / (finished + missed + pending)` → displayed in AnalyticsFragment.

---

## 6. Strengths & Risks (from Project Overview)

**Strengths**
- Fully offline design keeps scope contained — no backend server, API, or auth system needed for v1.
- Clear three-level structure (Beginner/Intermediate/Pro) makes routine generation easier to design and test.
- Task types map cleanly to Android features that already exist (Buttons, CountDownTimer, WorkManager, NotificationManager) — nothing exotic needs to be built from scratch.
- The Finished/Missed/Pending status model is simple and will be easy to turn into analytics later.

**Risks**
- **Timers & alarms while the app is closed or the phone is locked** — this needs a foreground service or reliable use of `WorkManager`/`AlarmManager`, or reminders may silently fail. Worth testing early.
- **Routine "randomization" logic is still loose** — the team needs to define more precisely what "varied but not repeating" means (e.g. how much rest time per week, how routines differ between levels) before the routine generator can be built with confidence.
- **Analytics approach isn't decided yet** — not knowing exactly how to calculate/display performance; this should be scoped out before building screen 8 (Analytics).
- **SQLite schema needs to support a month's worth of scheduled tasks per user cleanly** — worth designing the database tables carefully up front so the calendar and analytics can both query it easily later.
- **No cloud backup** — since it's fully offline, uninstalling the app or losing the phone means losing all history; worth deciding if that's acceptable for v1.

---

## 7. Deliverables Checklist (from Project Overview)

- [ ] Questionnaire screen + level-assignment logic
- [ ] Routine generator (Beginner / Intermediate / Pro templates)
- [ ] SQLite database (User, Routine, Task, DailyLog tables)
- [ ] Home/Today screen showing daily tasks
- [ ] "Mark as Done" interaction for simple tasks
- [ ] Timer feature for timed activities (running, gym)
- [ ] Sleep alarm feature
- [ ] Task status system (Finished / Missed / Pending)
- [ ] Notifications + sounds for reminders
- [ ] Integrated calendar view
- [ ] Analytics/performance tracking screen
- [ ] Full offline functionality confirmed (no internet dependency anywhere)