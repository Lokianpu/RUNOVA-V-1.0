package runova.com.data.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import runova.com.data.model.Level;

/**
 * V1 - Routine template entity
 * Stores routine definitions per fitness level
 * 
 * Expandable: Add duration, difficulty rating, tags, creator info later
 * @version 1.0
 */
@Entity(tableName = "routines")
public class Routine {
    
    @PrimaryKey(autoGenerate = true)
    private long id;
    
    @NonNull
    @ColumnInfo(name = "level")
    private Level level;
    
    @NonNull
    @ColumnInfo(name = "name")
    private String name;
    
    @ColumnInfo(name = "description")
    private String description;
    
    @ColumnInfo(name = "is_active")
    private boolean isActive; // For future: multiple routines per level
    
    // V3 - Notes field for test data marking
    @ColumnInfo(name = "notes")
    private String notes;
    
    // V1 - Basic constructor
    public Routine(@NonNull Level level, @NonNull String name, String description, boolean isActive) {
        this.level = level;
        this.name = name;
        this.description = description;
        this.isActive = isActive;
    }
    
    // Getters
    public long getId() {
        return id;
    }
    
    @NonNull
    public Level getLevel() {
        return level;
    }
    
    @NonNull
    public String getName() {
        return name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public boolean isActive() {
        return isActive;
    }
    
    // Setters
    public void setId(long id) {
        this.id = id;
    }
    
    public void setLevel(@NonNull Level level) {
        this.level = level;
    }
    
    public void setName(@NonNull String name) {
        this.name = name;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public void setActive(boolean active) {
        isActive = active;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
}
