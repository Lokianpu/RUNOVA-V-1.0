package runova.com.data.database;

import androidx.room.TypeConverter;

import java.util.Date;

import runova.com.data.model.Level;
import runova.com.data.model.TaskStatus;
import runova.com.data.model.TaskType;

/**
 * V1 - Room type converters for Date and Enum types
 * SQLite doesn't natively support Date or Enum types, so we convert them
 * 
 * Expandable: Add converters for custom objects, lists, etc. later
 * @version 1.0
 */
public class Converters {
    
    // Date converters - V1
    @TypeConverter
    public static Date fromTimestamp(Long value) {
        return value == null ? null : new Date(value);
    }
    
    @TypeConverter
    public static Long dateToTimestamp(Date date) {
        return date == null ? null : date.getTime();
    }
    
    // Level enum converters - V1
    @TypeConverter
    public static Level fromLevelString(String value) {
        return value == null ? null : Level.valueOf(value);
    }
    
    @TypeConverter
    public static String levelToString(Level level) {
        return level == null ? null : level.name();
    }
    
    // TaskType enum converters - V1
    @TypeConverter
    public static TaskType fromTaskTypeString(String value) {
        return value == null ? null : TaskType.valueOf(value);
    }
    
    @TypeConverter
    public static String taskTypeToString(TaskType type) {
        return type == null ? null : type.name();
    }
    
    // TaskStatus enum converters - V1
    @TypeConverter
    public static TaskStatus fromTaskStatusString(String value) {
        return value == null ? null : TaskStatus.valueOf(value);
    }
    
    @TypeConverter
    public static String taskStatusToString(TaskStatus status) {
        return status == null ? null : status.name();
    }
}
