package runova.com.util;

import java.util.ArrayList;
import java.util.List;

import runova.com.data.model.Level;
import runova.com.data.model.TaskType;

/**
 * V1 - Routine content tables per fitness level.
 *
 * Pure data. No database access and no Android dependency, so the content can be
 * reviewed and unit tested without a device.
 *
 * Design rule: every level runs a Core Habit Stack every single day
 * (dayOfWeek 0 = all days), so no weekday can ever render an empty board.
 * Movement sessions are layered on top of that stack.
 *
 * @version 1.0
 */
public class RoutineTemplate_v1 {

    private RoutineTemplate_v1() {
    }

    /** A single task row. dayOfWeek 0 means every day. */
    public static class TaskSpec {
        public final TaskType type;
        public final String name;
        public final int durationMinutes;
        public final String scheduledTime;
        public final boolean requiresTimer;
        public final int dayOfWeek;

        TaskSpec(TaskType type, String name, int durationMinutes,
                 String scheduledTime, boolean requiresTimer, int dayOfWeek) {
            this.type = type;
            this.name = name;
            this.durationMinutes = durationMinutes;
            this.scheduledTime = scheduledTime;
            this.requiresTimer = requiresTimer;
            this.dayOfWeek = dayOfWeek;
        }
    }

    /** A full routine definition for one level. */
    public static class RoutineSpec {
        public final Level level;
        public final String name;
        public final String description;
        public final List<TaskSpec> tasks = new ArrayList<TaskSpec>();

        RoutineSpec(Level level, String name, String description) {
            this.level = level;
            this.name = name;
            this.description = description;
        }

        void add(TaskType type, String name, int durationMinutes,
                 String scheduledTime, boolean requiresTimer, int dayOfWeek) {
            tasks.add(new TaskSpec(type, name, durationMinutes,
                scheduledTime, requiresTimer, dayOfWeek));
        }
    }

    /**
     * Resolve the routine definition for a level.
     *
     * @param level user fitness level
     * @return routine specification, never null
     */
    public static RoutineSpec forLevel(Level level) {
        if (level == null) {
            return beginner();
        }
        switch (level) {
            case INTERMEDIATE:
                return intermediate();
            case PRO:
                return pro();
            case BEGINNER:
            default:
                return beginner();
        }
    }

    /**
     * How many tasks this level schedules on a given weekday.
     *
     * @param level     fitness level
     * @param dayOfWeek 1 = Monday through 7 = Sunday
     * @return task count for that day
     */
    public static int dailyTaskCount(Level level, int dayOfWeek) {
        int count = 0;
        for (TaskSpec spec : forLevel(level).tasks) {
            if (spec.dayOfWeek == 0 || spec.dayOfWeek == dayOfWeek) {
                count++;
            }
        }
        return count;
    }

    /** Beginner - "Foundation". 6 tasks every day, one gentle session per day. */
    private static RoutineSpec beginner() {
        RoutineSpec spec = new RoutineSpec(Level.BEGINNER,
            "Foundation",
            "A gentle introduction to running and healthy habits");

        // Movement - one session every day, rotating walk and stretch
        spec.add(TaskType.EXERCISE, "Morning Walk 20min", 20, "07:00", true, 1);
        spec.add(TaskType.EXERCISE, "Morning Walk 20min", 20, "07:00", true, 3);
        spec.add(TaskType.EXERCISE, "Morning Walk 20min", 20, "07:00", true, 5);
        spec.add(TaskType.EXERCISE, "Morning Walk 20min", 20, "07:00", true, 6);
        spec.add(TaskType.EXERCISE, "Evening Stretch 10min", 10, "18:00", true, 2);
        spec.add(TaskType.EXERCISE, "Evening Stretch 10min", 10, "18:00", true, 4);
        spec.add(TaskType.EXERCISE, "Evening Stretch 10min", 10, "18:00", true, 7);

        // Core Habit Stack - every day
        spec.add(TaskType.MEAL, "Breakfast", 0, "07:30", false, 0);
        spec.add(TaskType.HYDRATION, "Hydration Check", 0, "10:00", false, 0);
        spec.add(TaskType.MEAL, "Lunch", 0, "12:30", false, 0);
        spec.add(TaskType.MEDITATION, "Meditation 10min", 10, "20:30", true, 0);
        spec.add(TaskType.SLEEP, "Sleep", 0, "22:00", false, 0);

        return spec;
    }

    /** Intermediate - "Build". 7 tasks every day, structured running plus strength. */
    private static RoutineSpec intermediate() {
        RoutineSpec spec = new RoutineSpec(Level.INTERMEDIATE,
            "Build",
            "Build endurance with structured running and strength training");

        // Movement
        spec.add(TaskType.EXERCISE, "Run 45min", 45, "06:30", true, 1);
        spec.add(TaskType.EXERCISE, "Run 45min", 45, "06:30", true, 2);
        spec.add(TaskType.EXERCISE, "Run 45min", 45, "06:30", true, 4);
        spec.add(TaskType.EXERCISE, "Run 45min", 45, "06:30", true, 5);
        spec.add(TaskType.STRENGTH, "Strength Training 30min", 30, "18:00", true, 3);
        spec.add(TaskType.EXERCISE, "Active Walk 30min", 30, "08:00", true, 6);
        spec.add(TaskType.EXERCISE, "Recovery Jog 25min", 25, "07:00", true, 7);

        // Core Habit Stack - every day
        spec.add(TaskType.MEAL, "Breakfast", 0, "07:30", false, 0);
        spec.add(TaskType.HYDRATION, "Hydration Check", 0, "10:00", false, 0);
        spec.add(TaskType.MEAL, "Lunch", 0, "12:30", false, 0);
        spec.add(TaskType.HYDRATION, "Hydration Check", 0, "16:00", false, 0);
        spec.add(TaskType.MEDITATION, "Meditation 10min", 10, "20:30", true, 0);
        spec.add(TaskType.SLEEP, "Sleep", 0, "22:00", false, 0);

        return spec;
    }

    /** Pro - "Performance". 8 to 9 tasks every day, intensive training load. */
    private static RoutineSpec pro() {
        RoutineSpec spec = new RoutineSpec(Level.PRO,
            "Performance",
            "Intensive training for experienced runners and athletes");

        // Movement
        for (int day = 1; day <= 6; day++) {
            spec.add(TaskType.EXERCISE, "Run 60min", 60, "06:00", true, day);
        }
        spec.add(TaskType.STRENGTH, "Strength Training 45min", 45, "18:00", true, 2);
        spec.add(TaskType.STRENGTH, "Strength Training 45min", 45, "18:00", true, 4);
        spec.add(TaskType.EXERCISE, "Recovery Jog 30min", 30, "07:00", true, 7);

        // Core Habit Stack - every day
        spec.add(TaskType.MEAL, "Breakfast", 0, "07:15", false, 0);
        spec.add(TaskType.HYDRATION, "Hydration Check", 0, "10:00", false, 0);
        spec.add(TaskType.MEAL, "Lunch", 0, "12:00", false, 0);
        spec.add(TaskType.HYDRATION, "Hydration Check", 0, "15:00", false, 0);
        spec.add(TaskType.MEAL, "Dinner", 0, "19:00", false, 0);
        spec.add(TaskType.MEDITATION, "Meditation 15min", 15, "20:30", true, 0);
        spec.add(TaskType.SLEEP, "Sleep", 0, "21:30", false, 0);

        return spec;
    }
}