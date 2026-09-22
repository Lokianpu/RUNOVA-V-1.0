package runova.com.data.model;

import java.util.Date;

/**
 * V2 - Joined Task + DailyLog data for UI display
 * Used in Targets and History screens to avoid multiple database queries
 * 
 * @version 2.0
 */
public class TaskWithLog {
    public long logId;
    public long taskId;
    public Date date;
    public TaskStatus status;
    public Date completedAt;
    public String taskName;
    public TaskType type;
    public int durationMinutes;
    public String scheduledTime;
    public boolean requiresTimer;
    
    // Constructor
    public TaskWithLog(long logId, long taskId, Date date, TaskStatus status, 
                       Date completedAt, String taskName, TaskType type, 
                       int durationMinutes, String scheduledTime, boolean requiresTimer) {
        this.logId = logId;
        this.taskId = taskId;
        this.date = date;
        this.status = status;
        this.completedAt = completedAt;
        this.taskName = taskName;
        this.type = type;
        this.durationMinutes = durationMinutes;
        this.scheduledTime = scheduledTime;
        this.requiresTimer = requiresTimer;
    }
}
