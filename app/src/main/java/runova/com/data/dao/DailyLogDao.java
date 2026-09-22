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
    
    // V2 - Get tasks with log data by status and date (for Targets screen)
    @Query("SELECT dl.id as logId, dl.task_id as taskId, dl.date, dl.status, " +
           "dl.completed_at as completedAt, t.name as taskName, t.type, " +
           "t.duration_minutes as durationMinutes, t.scheduled_time as scheduledTime, " +
           "t.requires_timer as requiresTimer " +
           "FROM daily_logs dl " +
           "INNER JOIN tasks t ON dl.task_id = t.id " +
           "WHERE dl.status = :status AND dl.date = :date " +
           "ORDER BY t.scheduled_time ASC")
    List<runova.com.data.model.TaskWithLog> getTasksWithLogByStatusAndDate(TaskStatus status, Date date);
    
    // V2 - Get all tasks with log data for date range (for History screen)
    @Query("SELECT dl.id as logId, dl.task_id as taskId, dl.date, dl.status, " +
           "dl.completed_at as completedAt, t.name as taskName, t.type, " +
           "t.duration_minutes as durationMinutes, t.scheduled_time as scheduledTime, " +
           "t.requires_timer as requiresTimer " +
           "FROM daily_logs dl " +
           "INNER JOIN tasks t ON dl.task_id = t.id " +
           "WHERE dl.date BETWEEN :startDate AND :endDate " +
           "ORDER BY dl.date DESC, t.scheduled_time ASC")
    List<runova.com.data.model.TaskWithLog> getHistoryTasksWithLog(Date startDate, Date endDate);
    
    // V2 - Get summary counts for date range (for History screen)
    @Query("SELECT " +
           "(SELECT COUNT(*) FROM daily_logs WHERE status = 'FINISHED' AND date BETWEEN :startDate AND :endDate) as completed, " +
           "(SELECT COUNT(*) FROM daily_logs WHERE status = 'PENDING' AND date BETWEEN :startDate AND :endDate) as pending, " +
           "(SELECT COUNT(*) FROM daily_logs WHERE status = 'MISSED' AND date BETWEEN :startDate AND :endDate) as missed")
    runova.com.data.model.HistorySummary getHistorySummary(Date startDate, Date endDate);
    
    // V2 - Delete old logs beyond retention period (for History cleanup)
    @Query("DELETE FROM daily_logs WHERE date < :cutoffDate")
    int deleteOldLogs(Date cutoffDate);
    
    // V3 - Delete daily logs by routine notes marker (for test data cleanup)
    @Query("DELETE FROM daily_logs WHERE task_id IN (SELECT id FROM tasks WHERE routine_id IN (SELECT id FROM routines WHERE notes = :marker))")
    int deleteByRoutineNotesMarker(String marker);
}
