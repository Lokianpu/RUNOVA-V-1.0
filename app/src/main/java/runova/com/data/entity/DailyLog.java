package runova.com.data.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.util.Date;

import runova.com.data.model.TaskStatus;

/**
 * V1 - Task completion record entity
 * Tracks daily task completion status
 * 
 * Expandable: Add timer duration, location, weather data, mood tracking later
 * @version 1.0
 */
@Entity(
    tableName = "daily_logs",
    foreignKeys = @ForeignKey(
        entity = Task.class,
        parentColumns = "id",
        childColumns = "task_id",
        onDelete = ForeignKey.CASCADE
    ),
    indices = {
        @Index("task_id"),
        @Index("date") // Critical for calendar queries
    }
)
public class DailyLog {
    
    @PrimaryKey(autoGenerate = true)
    private long id;
    
    @ColumnInfo(name = "task_id")
    private long taskId;
    
    @NonNull
    @ColumnInfo(name = "date")
    private Date date; // Date normalized to midnight
    
    @NonNull
    @ColumnInfo(name = "status")
    private TaskStatus status;
    
    @ColumnInfo(name = "completed_at")
    private Date completedAt; // Null if not finished
    
    @ColumnInfo(name = "notes")
    private String notes; // Optional user notes
    
    // V1 - Basic constructor
    public DailyLog(long taskId, @NonNull Date date, @NonNull TaskStatus status, 
                    Date completedAt, String notes) {
        this.taskId = taskId;
        this.date = date;
        this.status = status;
        this.completedAt = completedAt;
        this.notes = notes;
    }
    
    // Getters
    public long getId() {
        return id;
    }
    
    public long getTaskId() {
        return taskId;
    }
    
    @NonNull
    public Date getDate() {
        return date;
    }
    
    @NonNull
    public TaskStatus getStatus() {
        return status;
    }
    
    public Date getCompletedAt() {
        return completedAt;
    }
    
    public String getNotes() {
        return notes;
    }
    
    // Setters
    public void setId(long id) {
        this.id = id;
    }
    
    public void setTaskId(long taskId) {
        this.taskId = taskId;
    }
    
    public void setDate(@NonNull Date date) {
        this.date = date;
    }
    
    public void setStatus(@NonNull TaskStatus status) {
        this.status = status;
    }
    
    public void setCompletedAt(Date completedAt) {
        this.completedAt = completedAt;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
}
