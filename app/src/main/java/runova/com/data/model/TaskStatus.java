package runova.com.data.model;

/**
 * V1 - Task completion status enumeration
 * Tracks the state of each daily task
 * 
 * Expandable: Add SKIPPED, PARTIAL, IN_PROGRESS states later
 * @version 1.0
 */
public enum TaskStatus {
    PENDING,    // Task not yet completed for the day
    FINISHED,   // Task successfully completed
    MISSED      // Task was not completed and deadline passed
}
