package runova.com.data.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.util.Date;

/**
 * V1 - Cached analytics data entity
 * Stores pre-computed analytics summaries to improve performance
 * 
 * Expandable: Add streak counts, category breakdowns, trends, predictions later
 * @version 1.0
 */
@Entity(tableName = "analytics_summary")
public class AnalyticsSummary {
    
    @PrimaryKey(autoGenerate = true)
    private long id;
    
    @NonNull
    @ColumnInfo(name = "date_range_start")
    private Date dateRangeStart;
    
    @NonNull
    @ColumnInfo(name = "date_range_end")
    private Date dateRangeEnd;
    
    @ColumnInfo(name = "completion_rate")
    private float completionRate; // 0.0 to 1.0
    
    @ColumnInfo(name = "total_tasks")
    private int totalTasks;
    
    @ColumnInfo(name = "finished_count")
    private int finishedCount;
    
    @ColumnInfo(name = "missed_count")
    private int missedCount;
    
    // V1 - Basic constructor
    public AnalyticsSummary(@NonNull Date dateRangeStart, @NonNull Date dateRangeEnd, 
                           float completionRate, int totalTasks, int finishedCount, int missedCount) {
        this.dateRangeStart = dateRangeStart;
        this.dateRangeEnd = dateRangeEnd;
        this.completionRate = completionRate;
        this.totalTasks = totalTasks;
        this.finishedCount = finishedCount;
        this.missedCount = missedCount;
    }
    
    // Getters
    public long getId() {
        return id;
    }
    
    @NonNull
    public Date getDateRangeStart() {
        return dateRangeStart;
    }
    
    @NonNull
    public Date getDateRangeEnd() {
        return dateRangeEnd;
    }
    
    public float getCompletionRate() {
        return completionRate;
    }
    
    public int getTotalTasks() {
        return totalTasks;
    }
    
    public int getFinishedCount() {
        return finishedCount;
    }
    
    public int getMissedCount() {
        return missedCount;
    }
    
    // Setters
    public void setId(long id) {
        this.id = id;
    }
    
    public void setDateRangeStart(@NonNull Date dateRangeStart) {
        this.dateRangeStart = dateRangeStart;
    }
    
    public void setDateRangeEnd(@NonNull Date dateRangeEnd) {
        this.dateRangeEnd = dateRangeEnd;
    }
    
    public void setCompletionRate(float completionRate) {
        this.completionRate = completionRate;
    }
    
    public void setTotalTasks(int totalTasks) {
        this.totalTasks = totalTasks;
    }
    
    public void setFinishedCount(int finishedCount) {
        this.finishedCount = finishedCount;
    }
    
    public void setMissedCount(int missedCount) {
        this.missedCount = missedCount;
    }
}
