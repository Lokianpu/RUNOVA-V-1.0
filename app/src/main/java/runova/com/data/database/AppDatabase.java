package runova.com.data.database;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import runova.com.data.dao.DailyLogDao;
import runova.com.data.dao.RoutineDao;
import runova.com.data.dao.TaskDao;
import runova.com.data.dao.UserDao;
import runova.com.data.entity.DailyLog;
import runova.com.data.entity.Routine;
import runova.com.data.entity.Task;
import runova.com.data.entity.User;

/**
 * V1 - Room database singleton with basic ExecutorService
 * Central database class that ties all entities and DAOs together
 * V2 - Added migration for User entity onboarding fields
 * V4 - Dropped the unused analytics_summary table
 *
 * Expandable: Replace executor with coroutines/RxJava, add more migrations later
 * @version 4.0
 */
@Database(
    entities = {
        User.class,
        Routine.class,
        Task.class,
        DailyLog.class
    },
    version = 4,
    exportSchema = false // V1: disable schema export
)
@TypeConverters({Converters.class})
public abstract class AppDatabase extends RoomDatabase {
    
    private static final String DATABASE_NAME = "runova_db";
    private static volatile AppDatabase INSTANCE;
    
    // V1 - Basic single-thread executor for background database operations
    // Expandable: Replace with coroutines dispatcher or RxJava scheduler later
    private static final ExecutorService databaseExecutor = Executors.newSingleThreadExecutor();
    
    // V2 - Migration from version 1 to 2: Add onboarding fields to users table
    static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            // Add 9 new columns to users table with default values
            database.execSQL("ALTER TABLE users ADD COLUMN first_name TEXT DEFAULT ''");
            database.execSQL("ALTER TABLE users ADD COLUMN last_name TEXT DEFAULT ''");
            database.execSQL("ALTER TABLE users ADD COLUMN date_of_birth INTEGER");
            database.execSQL("ALTER TABLE users ADD COLUMN gender TEXT DEFAULT ''");
            database.execSQL("ALTER TABLE users ADD COLUMN height_cm INTEGER DEFAULT 0");
            database.execSQL("ALTER TABLE users ADD COLUMN weight_kg INTEGER DEFAULT 0");
            database.execSQL("ALTER TABLE users ADD COLUMN running_experience TEXT DEFAULT ''");
            database.execSQL("ALTER TABLE users ADD COLUMN weekly_availability TEXT DEFAULT ''");
            database.execSQL("ALTER TABLE users ADD COLUMN primary_goal TEXT DEFAULT ''");
        }
    };
    
    // V3 - Migration from version 2 to 3: Add notes field for test data marking
    static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            // Add notes column to users, routines, and tasks tables
            database.execSQL("ALTER TABLE users ADD COLUMN notes TEXT");
            database.execSQL("ALTER TABLE routines ADD COLUMN notes TEXT");
            database.execSQL("ALTER TABLE tasks ADD COLUMN notes TEXT");
        }
    };
    
    // V4 - Migration from version 3 to 4: Drop the unused analytics_summary table
    static final Migration MIGRATION_3_4 = new Migration(3, 4) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("DROP TABLE IF EXISTS analytics_summary");
        }
    };

    // Abstract DAO methods - Room will generate implementations
    public abstract UserDao userDao();
    public abstract RoutineDao routineDao();
    public abstract TaskDao taskDao();
    public abstract DailyLogDao dailyLogDao();
    
    /**
     * V1 - Get singleton database instance
     * Thread-safe double-checked locking pattern
     * 
     * @param context Application context
     * @return AppDatabase singleton instance
     */
    public static AppDatabase getInstance(@NonNull Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                        context.getApplicationContext(),
                        AppDatabase.class,
                        DATABASE_NAME
                    )
                    .addCallback(new DatabaseCallback()) // V1 callback hooks
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4) // V2 + V3 + V4 migrations
                    .build();
                }
            }
        }
        return INSTANCE;
    }
    
    /**
     * V1 - Get executor for background database operations
     * Activities should use this to run database operations off main thread
     * 
     * Example usage:
     * AppDatabase.getDatabaseExecutor().execute(() -> {
     *     // Database operation here
     *     User user = db.userDao().getUser();
     *     
     *     // Update UI on main thread
     *     runOnUiThread(() -> {
     *         // Update UI with user data
     *     });
     * });
     * 
     * @return Single-thread executor service
     */
    public static ExecutorService getDatabaseExecutor() {
        return databaseExecutor;
    }
    
    /**
     * V1 - Close database instance (for testing/debugging only)
     * WARNING: Should rarely be used in production code
     */
    public static void closeInstance() {
        if (INSTANCE != null) {
            INSTANCE.close();
            INSTANCE = null;
        }
    }
}
