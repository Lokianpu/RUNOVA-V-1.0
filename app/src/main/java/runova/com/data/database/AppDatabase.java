package runova.com.data.database;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import runova.com.data.dao.AnalyticsDao;
import runova.com.data.dao.DailyLogDao;
import runova.com.data.dao.RoutineDao;
import runova.com.data.dao.TaskDao;
import runova.com.data.dao.UserDao;
import runova.com.data.entity.AnalyticsSummary;
import runova.com.data.entity.DailyLog;
import runova.com.data.entity.Routine;
import runova.com.data.entity.Task;
import runova.com.data.entity.User;

/**
 * V1 - Room database singleton with basic ExecutorService
 * Central database class that ties all entities and DAOs together
 * 
 * Expandable: Replace executor with coroutines/RxJava, add migrations later
 * @version 1.0
 */
@Database(
    entities = {
        User.class,
        Routine.class,
        Task.class,
        DailyLog.class,
        AnalyticsSummary.class
    },
    version = 1,
    exportSchema = false // V1: disable schema export
)
@TypeConverters({Converters.class})
public abstract class AppDatabase extends RoomDatabase {
    
    private static final String DATABASE_NAME = "runova_db";
    private static volatile AppDatabase INSTANCE;
    
    // V1 - Basic single-thread executor for background database operations
    // Expandable: Replace with coroutines dispatcher or RxJava scheduler later
    private static final ExecutorService databaseExecutor = Executors.newSingleThreadExecutor();
    
    // Abstract DAO methods - Room will generate implementations
    public abstract UserDao userDao();
    public abstract RoutineDao routineDao();
    public abstract TaskDao taskDao();
    public abstract DailyLogDao dailyLogDao();
    public abstract AnalyticsDao analyticsDao();
    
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
