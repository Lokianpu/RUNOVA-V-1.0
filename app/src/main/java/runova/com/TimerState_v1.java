package runova.com;

import com.google.gson.Gson;

/**
 * V1 - Timer state for saving/restoring partial progress
 * Serialized to JSON and stored in DailyLog.notes for persistence
 * 
 * Expandable: Add pause count, total pauses, heart rate data in V2
 * @version 1.0
 */
public class TimerState_v1 {
    
    private long taskId;
    private int totalMinutes;
    private int elapsedMinutes;
    private long pausedAtTimestamp;
    private boolean isCompleted;
    
    // V1 - Empty constructor for Gson
    public TimerState_v1() {
    }
    
    // V1 - Constructor for new timer
    public TimerState_v1(long taskId, int totalMinutes, int elapsedMinutes) {
        this.taskId = taskId;
        this.totalMinutes = totalMinutes;
        this.elapsedMinutes = elapsedMinutes;
        this.isCompleted = false;
    }
    
    /**
     * V1 - Serialize to JSON string for database storage
     */
    public String toJson() {
        Gson gson = new Gson();
        return gson.toJson(this);
    }
    
    /**
     * V1 - Deserialize from JSON string
     */
    public static TimerState_v1 fromJson(String json) {
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            Gson gson = new Gson();
            return gson.fromJson(json, TimerState_v1.class);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * V1 - Calculate remaining minutes
     */
    public int getRemainingMinutes() {
        return Math.max(0, totalMinutes - elapsedMinutes);
    }
    
    /**
     * V1 - Calculate completion percentage
     */
    public float getCompletionPercentage() {
        if (totalMinutes <= 0) return 0f;
        return ((float) elapsedMinutes / totalMinutes) * 100f;
    }
    
    // Getters
    public long getTaskId() {
        return taskId;
    }
    
    public int getTotalMinutes() {
        return totalMinutes;
    }
    
    public int getElapsedMinutes() {
        return elapsedMinutes;
    }
    
    public long getPausedAtTimestamp() {
        return pausedAtTimestamp;
    }
    
    public boolean isCompleted() {
        return isCompleted;
    }
    
    // Setters
    public void setTaskId(long taskId) {
        this.taskId = taskId;
    }
    
    public void setTotalMinutes(int totalMinutes) {
        this.totalMinutes = totalMinutes;
    }
    
    public void setElapsedMinutes(int elapsedMinutes) {
        this.elapsedMinutes = elapsedMinutes;
    }
    
    public void setPausedAtTimestamp(long pausedAtTimestamp) {
        this.pausedAtTimestamp = pausedAtTimestamp;
    }
    
    public void setCompleted(boolean completed) {
        isCompleted = completed;
    }
}
