package runova.com.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import runova.com.data.entity.Routine;
import runova.com.data.model.Level;

/**
 * V1 - Routine data access object
 * Provides basic CRUD operations for Routine entity
 * 
 * Expandable: Add routine filtering, sorting, search later
 * @version 1.0
 */
@Dao
public interface RoutineDao {
    
    // V1 - Insert new routine
    @Insert
    long insert(Routine routine);
    
    // V1 - Update existing routine
    @Update
    void update(Routine routine);
    
    // V1 - Delete routine
    @Delete
    void delete(Routine routine);
    
    // V1 - Get active routines by level
    @Query("SELECT * FROM routines WHERE level = :level AND is_active = 1")
    List<Routine> getActiveRoutinesByLevel(Level level);
    
    // V1 - Get routine by ID
    @Query("SELECT * FROM routines WHERE id = :routineId")
    Routine getRoutineById(long routineId);
    
    // V1 - Get all routines
    @Query("SELECT * FROM routines")
    List<Routine> getAllRoutines();
    
    // V1 - Delete all routines (for testing/reset)
    @Query("DELETE FROM routines")
    void deleteAll();
    
    // V3 - Delete routines by notes marker (for test data cleanup)
    @Query("DELETE FROM routines WHERE notes = :marker")
    int deleteByNotesMarker(String marker);
}
