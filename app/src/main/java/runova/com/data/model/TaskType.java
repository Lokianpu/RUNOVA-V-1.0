package runova.com.data.model;

/**
 * V1 - Task type enumeration
 * Defines the core categories of daily tasks
 * 
 * V2 - Added EXERCISE, HYDRATION, STRENGTH for routine generator compatibility
 * Expandable: Add more types (STRETCHING, CARDIO, NUTRITION, etc.) later
 * @version 2.0
 */
public enum TaskType {
    MEAL,
    WATER,
    WORKOUT,
    MEDITATION,
    SLEEP,
    EXERCISE,      // V2 - Physical exercise activities (running, jogging)
    HYDRATION,     // V2 - Water intake tracking (alias for WATER concept)
    STRENGTH       // V2 - Strength training workouts
}
