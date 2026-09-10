package runova.com.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.Date;
import java.util.List;

import runova.com.data.entity.DailyLog;
import runova.com.data.model.TaskStatus;

/**
 * V1 - DailyLog data access object (most complex queries)
 * Provides CRUD operations and analytics queries for daily task completion tracking
 * 
 * Expandable: Add complex aggregations, streak calculations, trend analysis later
 * @version 1.0
 */
@Dao
public interface DailyLogDao {
    
    // V1 - Insert new log
    @Insert
    long insert(DailyLog log);
    
    // V1 - Update existing log
    @Update
    void update(DailyLog log);
    
    // V1 - Delete log
    @Delete
    void delete(DailyLog log);
    
    // V1 - Get logs for a specific date
    @Query("SELECT * FROM daily_logs WHERE date = :date")
    List<DailyLog> getLogsByDate(Date date);
    
    // V1 - Get logs for a date range (for calendar/analytics)
    @Query("SELECT * FROM daily_logs WHERE date BETWEEN :startDate AND :endDate ORDER BY date ASC")
    List<DailyLog> getLogsByDateRange(Date startDate, Date endDate);
    
    // V1 - Get log for specific task on specific date
    @Query("SELECT * FROM daily_logs WHERE task_id = :taskId AND date = :date LIMIT 1")
    DailyLog getLogByTaskAndDate(long taskId, Date date);
    
    // V1 - Analytics: Get total log count for date range
    @Query("SELECT COUNT(*) FROM daily_logs WHERE date BETWEEN :startDate AND :endDate")
    int getTotalLogCount(Date startDate, Date endDate);
    
    // V1 - Analytics: Get log count by status for date range
    @Query("SELECT COUNT(*) FROM daily_logs WHERE status = :status AND date BETWEEN :startDate AND :endDate")
    int getLogCountByStatus(TaskStatus status, Date startDate, Date endDate);
    
    // V1 - Get recent completed logs
    @Query("SELECT * FROM daily_logs WHERE status = 'FINISHED' ORDER BY completed_at DESC LIMIT :limit")
    List<DailyLog> getRecentCompletedLogs(int limit);
    
    // V1 - Get logs by task ID
    @Query("SELECT * FROM daily_logs WHERE task_id = :taskId ORDER BY date DESC")
    List<DailyLog> getLogsByTaskId(long taskId);
    
    // V1 - Get logs by status
    @Query("SELECT * FROM daily_logs WHERE status = :status ORDER BY date DESC")
    List<DailyLog> getLogsByStatus(TaskStatus status);
    
    // V1 - Delete all logs (for testing/reset)
    @Query("DELETE FROM daily_logs")
    void deleteAll();
}
