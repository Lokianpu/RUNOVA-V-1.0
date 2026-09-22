package runova.com.data.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import runova.com.data.model.TaskType;

/**
 * V1 - Task definition entity
 * Defines individual tasks that belong to a routine
 * 
 * Expandable: Add reminder settings, custom sounds, notes, icons later
 * @version 1.0
 */
@Entity(
    tableName = "tasks",
    foreignKeys = @ForeignKey(
        entity = Routine.class,
        parentColumns = "id",
        childColumns = "routine_id",
        onDelete = ForeignKey.CASCADE
    ),
    indices = {@Index("routine_id")}
)
public class Task {
    
    @PrimaryKey(autoGenerate = true)
    private long id;
    
    @ColumnInfo(name = "routine_id")
    private long routineId;
    
    @NonNull
    @ColumnInfo(name = "type")
    private TaskType type;
    
    @NonNull
    @ColumnInfo(name = "name")
    private String name;
    
    @ColumnInfo(name = "duration_minutes")
    private int durationMinutes; // 0 if not timed
    
    @ColumnInfo(name = "scheduled_time")
    private String scheduledTime; // Format: "HH:mm" (e.g., "07:00")
    
    @ColumnInfo(name = "day_of_week")
    private int dayOfWeek; // 1=Monday, 7=Sunday, 0=all days
    
    @ColumnInfo(name = "requires_timer")
    private boolean requiresTimer;
    
    // V3 - Notes field for test data marking
    @ColumnInfo(name = "notes")
    private String notes;
    
    // V1 - Basic constructor
    public Task(long routineId, @NonNull TaskType type, @NonNull String name, 
                int durationMinutes, String scheduledTime, int dayOfWeek, boolean requiresTimer) {
        this.routineId = routineId;
        this.type = type;
        this.name = name;
        this.durationMinutes = durationMinutes;
        this.scheduledTime = scheduledTime;
        this.dayOfWeek = dayOfWeek;
        this.requiresTimer = requiresTimer;
    }
    
    // Getters
    public long getId() {
        return id;
    }
    
    public long getRoutineId() {
        return routineId;
    }
    
    @NonNull
    public TaskType getType() {
        return type;
    }
    
    @NonNull
    public String getName() {
        return name;
    }
    
    public int getDurationMinutes() {
        return durationMinutes;
    }
    
    public String getScheduledTime() {
        return scheduledTime;
    }
    
    public int getDayOfWeek() {
        return dayOfWeek;
    }
    
    public boolean isRequiresTimer() {
        return requiresTimer;
    }
    
    // Setters
    public void setId(long id) {
        this.id = id;
    }
    
    public void setRoutineId(long routineId) {
        this.routineId = routineId;
    }
    
    public void setType(@NonNull TaskType type) {
        this.type = type;
    }
    
    public void setName(@NonNull String name) {
        this.name = name;
    }
    
    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }
    
    public void setScheduledTime(String scheduledTime) {
        this.scheduledTime = scheduledTime;
    }
    
    public void setDayOfWeek(int dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }
    
    public void setRequiresTimer(boolean requiresTimer) {
        this.requiresTimer = requiresTimer;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
}
