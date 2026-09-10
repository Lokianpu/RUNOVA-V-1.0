package runova.com.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.Date;
import java.util.List;

import runova.com.data.entity.AnalyticsSummary;

/**
 * V1 - Analytics summary data access object
 * Provides CRUD operations for cached analytics data
 * 
 * Expandable: Add complex aggregations, multi-dimensional analysis later
 * @version 1.0
 */
@Dao
public interface AnalyticsDao {
    
    // V1 - Insert new summary
    @Insert
    long insert(AnalyticsSummary summary);
    
    // V1 - Update existing summary
    @Update
    void update(AnalyticsSummary summary);
    
    // V1 - Delete summary
    @Delete
    void delete(AnalyticsSummary summary);
    
    // V1 - Get summary by date range
    @Query("SELECT * FROM analytics_summary WHERE date_range_start = :startDate AND date_range_end = :endDate LIMIT 1")
    AnalyticsSummary getSummaryByDateRange(Date startDate, Date endDate);
    
    // V1 - Get recent summaries
    @Query("SELECT * FROM analytics_summary ORDER BY date_range_end DESC LIMIT :limit")
    List<AnalyticsSummary> getRecentSummaries(int limit);
    
    // V1 - Get all summaries
    @Query("SELECT * FROM analytics_summary ORDER BY date_range_start ASC")
    List<AnalyticsSummary> getAllSummaries();
    
    // V1 - Delete all summaries (for recalculation)
    @Query("DELETE FROM analytics_summary")
    void deleteAll();
}
