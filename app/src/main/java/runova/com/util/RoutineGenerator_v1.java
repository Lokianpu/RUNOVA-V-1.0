package runova.com.util;

import java.util.ArrayList;
import java.util.List;

import runova.com.data.database.AppDatabase;
import runova.com.data.entity.Routine;
import runova.com.data.entity.Task;
import runova.com.data.model.Level;
import runova.com.data.model.TaskType;

/**
 * V1 - Routine generator for default onboarding templates
 * Generates level-specific routines with tasks per brief specification
 * 
 * @version 1.0
 */
public class RoutineGenerator_v1 {
    
    /**
     * Generate default routines based on user's selected fitness level
     * 
     * @param db AppDatabase instance
     * @param level User's fitness level (BEGINNER, INTERMEDIATE, PRO)
     */
    public static void generateDefaultRoutines(AppDatabase db, Level level) {
        switch (level) {
            case BEGINNER:
                generateBeginnerRoutine(db);
                break;
            case INTERMEDIATE:
                generateIntermediateRoutine(db);
                break;
            case PRO:
                generateProRoutine(db);
                break;
        }
    }
    
    /**
     * Generate Beginner routine: 3 walk/jog sessions + 4 daily habits
     */
    private static void generateBeginnerRoutine(AppDatabase db) {
        // Create routine
        Routine routine = new Routine(
            Level.BEGINNER,
            "Beginner Fitness Plan",
            "A gentle introduction to running and healthy habits",
            true
        );
        long routineId = db.routineDao().insert(routine);
        
        // Create tasks
        List<Task> tasks = new ArrayList<>();
        
        // Walk/Jog 30min — Mon/Wed/Fri 7:00 AM
        tasks.add(createTask(routineId, TaskType.EXERCISE, "Walk/Jog 30min", 30, "07:00", 1, true)); // Monday
        tasks.add(createTask(routineId, TaskType.EXERCISE, "Walk/Jog 30min", 30, "07:00", 3, true)); // Wednesday
        tasks.add(createTask(routineId, TaskType.EXERCISE, "Walk/Jog 30min", 30, "07:00", 5, true)); // Friday
        
        // Breakfast — daily 8:00 AM
        tasks.add(createTask(routineId, TaskType.MEAL, "Breakfast", 0, "08:00", 0, false)); // 0 = all days
        
        // Hydration Check — daily 10:00 AM
        tasks.add(createTask(routineId, TaskType.HYDRATION, "Hydration Check", 0, "10:00", 0, false));
        
        // Meditation 10min — daily 7:00 PM
        tasks.add(createTask(routineId, TaskType.MEDITATION, "Meditation 10min", 10, "19:00", 0, true));
        
        // Sleep — daily 10:00 PM
        tasks.add(createTask(routineId, TaskType.SLEEP, "Sleep", 0, "22:00", 0, false));
        
        db.taskDao().insertAll(tasks);
    }
    
    /**
     * Generate Intermediate routine: 4 runs + 2 strength + 4 habits
     */
    private static void generateIntermediateRoutine(AppDatabase db) {
        Routine routine = new Routine(
            Level.INTERMEDIATE,
            "Intermediate Training Plan",
            "Build endurance with structured running and strength training",
            true
        );
        long routineId = db.routineDao().insert(routine);
        
        List<Task> tasks = new ArrayList<>();
        
        // Run 45min — Mon/Wed/Fri/Sat 6:30 AM
        tasks.add(createTask(routineId, TaskType.EXERCISE, "Run 45min", 45, "06:30", 1, true)); // Mon
        tasks.add(createTask(routineId, TaskType.EXERCISE, "Run 45min", 45, "06:30", 3, true)); // Wed
        tasks.add(createTask(routineId, TaskType.EXERCISE, "Run 45min", 45, "06:30", 5, true)); // Fri
        tasks.add(createTask(routineId, TaskType.EXERCISE, "Run 45min", 45, "06:30", 6, true)); // Sat
        
        // Strength Training 30min — Tue/Thu 6:00 PM
        tasks.add(createTask(routineId, TaskType.STRENGTH, "Strength Training 30min", 30, "18:00", 2, true)); // Tue
        tasks.add(createTask(routineId, TaskType.STRENGTH, "Strength Training 30min", 30, "18:00", 4, true)); // Thu
        
        // Breakfast — daily 8:00 AM
        tasks.add(createTask(routineId, TaskType.MEAL, "Breakfast", 0, "08:00", 0, false));
        
        // Hydration Check — daily 10:00 AM
        tasks.add(createTask(routineId, TaskType.HYDRATION, "Hydration Check", 0, "10:00", 0, false));
        
        // Meditation — daily 7:00 PM
        tasks.add(createTask(routineId, TaskType.MEDITATION, "Meditation", 10, "19:00", 0, true));
        
        // Sleep — daily 10:00 PM
        tasks.add(createTask(routineId, TaskType.SLEEP, "Sleep", 0, "22:00", 0, false));
        
        db.taskDao().insertAll(tasks);
    }
    
    /**
     * Generate Pro routine: 6 runs + 2 strength + 7 habits
     */
    private static void generateProRoutine(AppDatabase db) {
        Routine routine = new Routine(
            Level.PRO,
            "Pro Athlete Plan",
            "Intensive training for experienced runners and athletes",
            true
        );
        long routineId = db.routineDao().insert(routine);
        
        List<Task> tasks = new ArrayList<>();
        
        // Run 60min — Mon-Sat 6:00 AM
        for (int day = 1; day <= 6; day++) {
            tasks.add(createTask(routineId, TaskType.EXERCISE, "Run 60min", 60, "06:00", day, true));
        }
        
        // Strength Training 45min — Tue/Thu 6:00 PM
        tasks.add(createTask(routineId, TaskType.STRENGTH, "Strength Training 45min", 45, "18:00", 2, true));
        tasks.add(createTask(routineId, TaskType.STRENGTH, "Strength Training 45min", 45, "18:00", 4, true));
        
        // Breakfast — daily 7:30 AM
        tasks.add(createTask(routineId, TaskType.MEAL, "Breakfast", 0, "07:30", 0, false));
        
        // Lunch — daily 12:00 PM
        tasks.add(createTask(routineId, TaskType.MEAL, "Lunch", 0, "12:00", 0, false));
        
        // Hydration Check — 10:00 AM + 3:00 PM
        tasks.add(createTask(routineId, TaskType.HYDRATION, "Hydration Check", 0, "10:00", 0, false));
        tasks.add(createTask(routineId, TaskType.HYDRATION, "Hydration Check", 0, "15:00", 0, false));
        
        // Meditation — daily 8:00 PM
        tasks.add(createTask(routineId, TaskType.MEDITATION, "Meditation", 15, "20:00", 0, true));
        
        // Sleep — daily 9:30 PM
        tasks.add(createTask(routineId, TaskType.SLEEP, "Sleep", 0, "21:30", 0, false));
        
        db.taskDao().insertAll(tasks);
    }
    
    /**
     * Helper method to create Task object
     */
    private static Task createTask(long routineId, TaskType type, String name, 
                                   int durationMinutes, String scheduledTime, 
                                   int dayOfWeek, boolean requiresTimer) {
        return new Task(routineId, type, name, durationMinutes, scheduledTime, dayOfWeek, requiresTimer);
    }
}
