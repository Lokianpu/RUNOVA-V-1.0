package runova.com;

import java.util.Date;

import runova.com.data.model.TaskStatus;
import runova.com.data.model.TaskType;

/**
 * V1 - Task card display model with section support
 * Represents a single task card in the TasksActivity RecyclerView
 * 
 * Expandable: Add priority levels, custom colors, reminders in V2
 * @version 1.0
 */
public class TaskCardItem_v1 {
    
    // Core task data
    private long taskId;
    private String taskName;
    private TaskType taskType;
    private int durationMinutes;
    private String scheduledTime;      // "07:00 AM" format
    private boolean requiresTimer;
    private TaskStatus status;
    private int iconResId;
    
    // Section-specific data
    private Date scheduledDateTime;    // For sorting and missed detection
    private Date completedAt;          // For completed section display
    private String completedTimeText;  // "Completed at 07:45 AM"
    private boolean hasMissedDeadline; // Cached missed status
    
    // V1 - Empty constructor
    public TaskCardItem_v1() {
    }
    
    // V1 - Full constructor
    public TaskCardItem_v1(long taskId, String taskName, TaskType taskType, 
                          int durationMinutes, String scheduledTime, boolean requiresTimer,
                          TaskStatus status, int iconResId, Date scheduledDateTime) {
        this.taskId = taskId;
        this.taskName = taskName;
        this.taskType = taskType;
        this.durationMinutes = durationMinutes;
        this.scheduledTime = scheduledTime;
        this.requiresTimer = requiresTimer;
        this.status = status;
        this.iconResId = iconResId;
        this.scheduledDateTime = scheduledDateTime;
    }
    
    /**
     * V1 - Check if task deadline has passed (for missed detection)
     */
    public boolean isMissed() {
        if (status == TaskStatus.PENDING && scheduledDateTime != null) {
            return scheduledDateTime.before(new Date());
        }
        return false;
    }
    
    // Getters
    public long getTaskId() {
        return taskId;
    }
    
    public String getTaskName() {
        return taskName;
    }
    
    public TaskType getTaskType() {
        return taskType;
    }
    
    public int getDurationMinutes() {
        return durationMinutes;
    }
    
    public String getScheduledTime() {
        return scheduledTime;
    }
    
    public boolean isRequiresTimer() {
        return requiresTimer;
    }
    
    public TaskStatus getStatus() {
        return status;
    }
    
    public int getIconResId() {
        return iconResId;
    }
    
    public Date getScheduledDateTime() {
        return scheduledDateTime;
    }
    
    public Date getCompletedAt() {
        return completedAt;
    }
    
    public String getCompletedTimeText() {
        return completedTimeText;
    }
    
    public boolean isHasMissedDeadline() {
        return hasMissedDeadline;
    }
    
    // Setters
    public void setTaskId(long taskId) {
        this.taskId = taskId;
    }
    
    public void setTaskName(String taskName) {
        this.taskName = taskName;
    }
    
    public void setTaskType(TaskType taskType) {
        this.taskType = taskType;
    }
    
    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }
    
    public void setScheduledTime(String scheduledTime) {
        this.scheduledTime = scheduledTime;
    }
    
    public void setRequiresTimer(boolean requiresTimer) {
        this.requiresTimer = requiresTimer;
    }
    
    public void setStatus(TaskStatus status) {
        this.status = status;
    }
    
    public void setIconResId(int iconResId) {
        this.iconResId = iconResId;
    }
    
    public void setScheduledDateTime(Date scheduledDateTime) {
        this.scheduledDateTime = scheduledDateTime;
    }
    
    public void setCompletedAt(Date completedAt) {
        this.completedAt = completedAt;
    }
    
    public void setCompletedTimeText(String completedTimeText) {
        this.completedTimeText = completedTimeText;
    }
    
    public void setHasMissedDeadline(boolean hasMissedDeadline) {
        this.hasMissedDeadline = hasMissedDeadline;
    }
}
