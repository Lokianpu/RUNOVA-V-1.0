# SCHEMA — Data Models & SQLite Schema (Android)

> **Purpose:** Define SQLite schema, Room entities, database relationships, column types, and migration strategies for this app.

> **Note:** This file is mandatory before modifying data contracts or database access patterns. Read before writing Room Dao methods or entity classes.

_Last updated: 2026_

---

## 0. Identity

- **Role:** Principal Database Architect & Schema Owner.
- **Authority:** Defines all Room entity classes, column types, relationships, and migration strategies.
- **Must not define:** UI logic, ViewModel business rules, or animation specifications.
- **Normative base:** `core/decision-framework.md`, `shared/engineering/typescript-standards.md`, `shared/engineering/naming-conventions.md`, `shared/engineering/design-principles.md`, `shared/engineering/function-design.md`, `shared/engineering/module-organization.md`, `shared/writing/writing-rules.md`, `docs/anti-patterns.md`.

---

## 1. Room Database Definition

```kotlin
@Database(entities = [
  UserEntity::class,
  RoutineEntity::class,
  TaskEntity::class,
  DailyLogEntity::class
], version = 1, exportSchemas = false)
abstract class AppDatabase : RoomDatabase() {
  companion object {
    @Volatile private var INSTANCE: AppDatabase? = null

    fun getInstance(context: Context): AppDatabase {
      // Initialize Room.inMemoryDatabaseBuilder for tests, otherwise normal builder
      return INSTANCE ?: Room.databaseBuilder(
        context.applicationContext,
        AppDatabase::class.java,
        "runova-db" // database file name in app private directory
      .build()
    }
  }
}
```

---

## 2. Entity Schemas

### **UserEntity** (Table: `user`)

| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | `INTEGER` | PRIMARY KEY, AUTOINCREMENT | Unique user identifier |
| `name` | `TEXT` | NOT NULL | User's display name |
| `email` | `TEXT` | UNIQUE, NOT NULL | User's email address |
| `level` | `INTEGER` | NOT NULL, DEFAULT 0 | 0=Beginner, 1=Intermediate, 2=Pro |
| `created_at` | `INTEGER` | NOT NULL | Unix epoch milliseconds |
| `updated_at` | `INTEGER` | NOT NULL | Unix epoch milliseconds |

### **RoutineEntity** (Table: `routine`)

| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | `INTEGER` | PRIMARY KEY, AUTOINCREMENT | Unique routine identifier |
| `user_id` | `INTEGER` | NOT NULL, FK → user.id | Owner of this routine |
| `level` | `INTEGER` | NOT NULL | 0=Beginner, 1=Intermediate, 2=Pro |
| `generated_at` | `INTEGER` | NOT NULL | Unix epoch milliseconds when generated |
| `valid_from` | `INTEGER` | NOT NULL | Unix epoch milliseconds start of validity |
| `valid_to` | `INTEGER` | NOT NULL | Unix epoch milliseconds end of validity |
| `is_default` | `INTEGER` | NOT NULL, DEFAULT 0 | 1 = default for level, 0 = custom user routine |

### **TaskEntity** (Table: `task`)

| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | `INTEGER` | PRIMARY KEY, AUTOINCREMENT | Unique task identifier |
| `routine_id` | `INTEGER` | NOT NULL, FK → routine.id | Parent routine this task belongs to |
| `day_of_week` | `INTEGER` | NOT NULL, DEFAULT 1 | 1=Monday, 2=Tuesday, … 7=Sunday |
| `task_type` | `INTEGER` | NOT NULL | 0=Simple (meal/water), 1=Timed (running/gym), 2=Sleep alarm |
| `description` | `TEXT` | NOT NULL | Human-readable task description (e.g., "30-min running", "Water glass") |
| `target_duration_minutes` | `INTEGER` | NOT NULL, DEFAULT 0 | For timed tasks: target duration in minutes |
| `status` | `INTEGER` | NOT NULL, DEFAULT 0 | 0=Pending, 1=Finished, 2=Missed |
| `completed_at` | `INTEGER` | | Unix epoch milliseconds when completed (null if Pending/Missed) |
| `created_at` | `INTEGER` | NOT NULL | Unix epoch milliseconds |

### **DailyLogEntity** (Table: `daily_log`)

| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | `INTEGER` | PRIMARY KEY, AUTOINCREMENT | Unique daily log identifier |
| `task_id` | `INTEGER` | NOT NULL, FK → task.id | Parent task this log entry belongs to |
| `log_date` | `INTEGER` | NOT NULL | Unix epoch milliseconds of the day (midnight UTC) |
| `status` | `INTEGER` | NOT NULL, DEFAULT 0 | 0=Pending, 1=Finished, 2=Missed |
| `actual_duration_minutes` | `INTEGER` | | For timed tasks: actual duration user completed (null if simple task) |
| `notes` | `TEXT` | | Optional user notes (e.g., "Felt strong today", "Skipped due to meeting") |
| `created_at` | `INTEGER` | NOT NULL | Unix epoch milliseconds |

---

## 3. DAO Interfaces

### **UserDao**

```kotlin
@Dao
interface UserDao {
  @Query("SELECT * FROM user WHERE level = :level")
  suspend fun getUsersByLevel(level: Int): List<UserEntity>

  @Query("SELECT * FROM user WHERE id = :id")
  suspend fun getUserById(id: Int): UserEntity?

  @Insert
  suspend fun insertUser(user: UserEntity): Unit

  @Query("UPDATE user SET level = :level, updated_at = :ts WHERE id = :id")
  suspend fun updateUserLevel(id: Int, level: Int, ts: Long): Unit

  @Query("DELETE FROM user WHERE id = :id")
  suspend fun deleteUser(id: Int): Unit
}
```

### **RoutineDao**

```kotlin
@Dao
interface RoutineDao {
  @Query("SELECT * FROM routine WHERE user_id = :user_id ORDER BY generated_at DESC LIMIT 1")
  suspend fun getLatestRoutineByUser(user_id: Int): RoutineEntity?

  @Query("SELECT * FROM routine WHERE level = :level AND is_default = 1 LIMIT 1")
  suspend fun getDefaultRoutineByLevel(level: Int): RoutineEntity?

  @Insert
  suspend fun insertRoutine(routine: RoutineEntity): Unit

  @Query("UPDATE routine SET valid_to = :ts WHERE id = :id")
  suspend fun updateRoutineValidTo(id: Int, ts: Long): Unit
```

### **TaskDao**

```kotlin
@Dao
interface TaskDao {
  @Query("SELECT * FROM task WHERE routine_id = :routine_id ORDER BY day_of_week ASC")
  suspend fun getTasksByRoutine(routine_id: Int): List<TaskEntity>

  @Query("SELECT * FROM task WHERE day_of_week = :dow AND routine_id = :routine_id")
  suspend fun getTaskByDay(routine_id: Int, dow: Int): TaskEntity?

  @Query("SELECT * FROM task WHERE id = :id")
  suspend fun getTaskById(id: Int): TaskEntity?

  @Insert
  suspend fun insertTask(task: TaskEntity): Unit

  @Query("UPDATE task SET status = :status, completed_at = :ts WHERE id = :id")
  suspend fun updateTaskStatus(id: Int, status: Int, ts: Long): Unit

  @Query("DELETE FROM task WHERE routine_id = :routine_id")
  suspend fun deleteTasksByRoutine(routine_id: Int): Unit
}
```

### **DailyLogDao**

```kotlin
@Dao
interface DailyLogDao {
  @Query("SELECT * FROM daily_log WHERE task_id = :task_id ORDER BY log_date DESC LIMIT 1")
  suspend fun getLatestLogByTask(task_id: Int): DailyLogEntity?

  @Query("SELECT * FROM daily_log WHERE log_date >= :start AND log_date <= :end ORDER BY log_date DESC")
  suspend fun getLogsByDateRange(start: Long, end: Long): List<DailyLogEntity>

  @Insert
  suspend fun insertDailyLog(dailyLog: DailyLogEntity): Unit

  @Query("UPDATE daily_log SET status = :status, actual_duration_minutes = :dur WHERE id = :id")
  suspend fun updateDailyLog(id: Int, status: Int, dur: Int): Unit
}
```

---

## 4. Relationships & Foreign Keys

| Parent | Child | On Delete Action |
|---|---|---|
| `user` (id) | `routine` (user_id) | `CASCADE` — delete all routines when user deleted |
| `routine` (id) | `task` (routine_id) | `CASCADE` — delete all tasks when routine deleted |
| `task` (id) | `daily_log` (task_id) | `SET NULL` — keep daily logs if task deleted (orphaned history preserved) |

**Foreign Key Implementation** (in Room `onCreate`):
```kotlin
override fun onCreate(db: SupportSQLiteDatabase) {
  db.execSQL("PRAGMA foreign_keys=ON")
  // Room automatically creates FK constraints per entity definitions
}
```

---

## 5. Migration Strategies

### **v1 → v2 Migration (example)**

```kotlin
val MIGRATION_1_2 = Migration(1, 2) { db ->
  // Add new column to task table: notification_sent
  db.execSQL("ALTER TABLE task ADD COLUMN notification_sent INTEGER NOT NULL DEFAULT 0")
  
  // Add new table: notification_preferences
  db.execSQL("""
    CREATE TABLE notification_preferences (
      user_id INTEGER NOT NULL,
      email_notifications INTEGER NOT NULL DEFAULT 1,
      push_notifications INTEGER NOT NULL DEFAULT 1,
      workout_reminder_time INTEGER NOT NULL DEFAULT 9,
      PRIMARY KEY (user_id),
      FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE
    )
  """)
}

::class.java.java.lang.Class.java
```

### **Room AutoMigration (AGP 3.27+)**

If `room.autoMigrationEnabled` = true and no destructive changes, Room generates migration automatically. For v1-first project, keep `exportSchemas = false` and manual migrations for safety.

---

## 6. Query Exposures (Read-Only Views, if needed)

If complex joins needed across 4 tables, consider `@RawQuery` or creating `@DatabaseView` (Room 2.40+). For v1, keep simple DAO methods as defined in Section 2.

---

## 7. DAO Best Practices

- **suspend functions:** All DAO methods must be `suspend` (Room runs on coroutine thread).
- **Single abstract method per interface:** Each DAO interface should have focused methods, not one massive method.
- **Parameterized queries:** Never concatenate strings in `@Query` — always use parameter binding (`:param`).
- **Return types:** Use `List<T>` for multiple results, `T?` for single result (may be null), `Unit` for insert/update/delete.
- **Null safety:** Always handle `null` returns from `getUserById()`, `getLatestRoutineByUser()`, etc.

---

## 8. Schema Validation

- Run `./gradlew assembleDebug` — Room generates compiler warnings for schema mismatches (column type changes, missing @PrimaryKey, etc.).
- If schema changes, update `version` in `@Database` annotation AND create migration in `migration/` directory.
- Never skip schema validation — data loss may occur from silent column drops.

---

## 9. Entity-Kotlin Mapping Quick Reference

| Kotlin Type | SQLite Type | Notes |
|---|---|---|
| `Int` | `INTEGER` | 32-bit signed integer |
| `Long` | `INTEGER` | 64-bit signed integer (epoch milliseconds) |
| `String` | `TEXT` | Limited to 2GB per cell |
| `Float` | `REAL` | Rarely used; prefer `Int` for counts |
| `Boolean` | `INTEGER` (0/1) | SQLite has no native Boolean |
| `UUID` | `TEXT` | Store as hex string, not binary |
| `Date / Calendar` | `INTEGER` (epoch ms) | Always store as `System.currentTimeMillis()` |

---

## 10. Deliverables Checklist (Schema)

- [ ] `AppDatabase.kt` defined with 4 entities (User, Routine, Task, DailyLog)
- [ ] `UserEntity.kt` with `id`, `name`, `email`, `level`, `created_at`, `updated_at`
- [ ] `RoutineEntity.kt` with `id`, `user_id`, `level`, `generated_at`, `valid_from`, `valid_to`, `is_default`
- [ ] `TaskEntity.kt` with `id`, `routine_id`, `day_of_week`, `task_type`, `description`, `target_duration_minutes`, `status`, `completed_at`, `created_at`
- [ ] `DailyLogEntity.kt` with `id`, `task_id`, `log_date`, `status`, `actual_duration_minutes`, `notes`, `created_at`
- [ ] All 4 Dao interfaces implemented (`UserDao`, `RoutineDao`, `TaskDao`, `DailyLogDao`)
- [ ] Foreign key constraints defined (`CASCADE` / `SET NULL`)
- [ ] Migration `v1→v2` prepared (even if not yet needed for schema stability)
- [ ] `./gradlew assembleDebug` passes with zero Room compiler warnings