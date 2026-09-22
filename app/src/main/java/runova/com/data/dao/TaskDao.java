package runova.com.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import runova.com.data.entity.Task;
import runova.com.data.model.TaskType;

/**
 * V1 - Task data access object
 * Provides basic CRUD operations for Task entity with routine-based queries
 * 
 * Expandable: Add time-based filtering, day-specific queries, complex scheduling later
 * @version 1.0
 */
@Dao
public interface TaskDao {
    
    // V1 - Insert new task
    @Insert
    long insert(Task task);
    
    // V1 - Insert multiple tasks
    @Insert
    void insertAll(List<Task> tasks);
    
    // V1 - Update existing task
    @Update
    void update(Task task);
    
    // V1 - Delete task
    @Delete
    void delete(Task task);
    
    // V1 - Get tasks by routine ID
    @Query("SELECT * FROM tasks WHERE routine_id = :routineId")
    List<Task> getTasksByRoutineId(long routineId);

    // V2 - Get tasks for several routines in one query (avoids per-routine loops)
    @Query("SELECT * FROM tasks WHERE routine_id IN (:routineIds) ORDER BY scheduled_time ASC")
    List<Task> getTasksByRoutineIds(List<Long> routineIds);
    
    // V1 - Get task by ID
    @Query("SELECT * FROM tasks WHERE id = :taskId")
    Task getTaskById(long taskId);
    
    // V1 - Get all tasks for a routine (for day filtering in code)
    @Query("SELECT * FROM tasks WHERE routine_id = :routineId ORDER BY scheduled_time ASC")
    List<Task> getAllTasksForRoutine(long routineId);
    
    // V1 - Get tasks by type
    @Query("SELECT * FROM tasks WHERE type = :taskType")
    List<Task> getTasksByType(TaskType taskType);
    
    // V1 - Get tasks that require timer
    @Query("SELECT * FROM tasks WHERE requires_timer = 1")
    List<Task> getTimedTasks();
    
    // V1 - Delete all tasks (for testing/reset)
    @Query("DELETE FROM tasks")
    void deleteAll();
    
    // V3 - Delete tasks by routine notes marker (for test data cleanup)
    @Query("DELETE FROM tasks WHERE routine_id IN (SELECT id FROM routines WHERE notes = :marker)")
    int deleteByRoutineNotesMarker(String marker);
}
