package runova.com.data.database;

import androidx.annotation.NonNull;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

/**
 * V1 - Database lifecycle callbacks
 * Provides hooks for database creation and opening events
 * 
 * Expandable: Add seed data, pre-population, migrations later
 * @version 1.0
 */
public class DatabaseCallback extends RoomDatabase.Callback {
    
    /**
     * V1 - Called when the database is created for the first time
     * 
     * Expandable: Add initial routine templates, default settings here later
     * 
     * @param db The database
     */
    @Override
    public void onCreate(@NonNull SupportSQLiteDatabase db) {
        super.onCreate(db);
        
        // V1: Database created successfully, no seed data
        // All tables are empty and ready for data
        
        // Future: Uncomment to add seed data
        // AppDatabase.getDatabaseExecutor().execute(() -> {
        //     // Insert default routines, settings, etc.
        // });
    }
    
    /**
     * V1 - Called when the database is opened
     * 
     * Expandable: Add cleanup, integrity checks, analytics logging later
     * 
     * @param db The database
     */
    @Override
    public void onOpen(@NonNull SupportSQLiteDatabase db) {
        super.onOpen(db);
        
        // V1: Database opened successfully
        // Can add database integrity checks here later
    }
}
