package runova.com.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.List;

import runova.com.data.model.Level;
import runova.com.data.model.TaskType;

/**
 * V1 - Content tests for the routine templates.
 *
 * The central guarantee: every level has tasks on every single weekday, so no
 * user can ever open the app to an empty board.
 *
 * @version 1.0
 */
public class RoutineTemplate_v1Test {

    private static final Level[] ALL_LEVELS = {
        Level.BEGINNER, Level.INTERMEDIATE, Level.PRO
    };

    @Test
    public void test_EveryLevelHasTaskOnEveryWeekday() {
        for (Level level : ALL_LEVELS) {
            for (int day = 1; day <= 7; day++) {
                int count = RoutineTemplate_v1.dailyTaskCount(level, day);
                assertTrue("Level " + level + " has no tasks on weekday " + day, count > 0);
            }
        }
    }

    @Test
    public void test_EveryLevelHasAtLeastSixTasksEveryDay() {
        for (Level level : ALL_LEVELS) {
            for (int day = 1; day <= 7; day++) {
                int count = RoutineTemplate_v1.dailyTaskCount(level, day);
                assertTrue("Level " + level + " weekday " + day + " only has " + count,
                    count >= 6);
            }
        }
    }

    @Test
    public void test_EveryLevelHasMovementOnEveryWeekday() {
        for (Level level : ALL_LEVELS) {
            for (int day = 1; day <= 7; day++) {
                assertTrue("Level " + level + " has no training on weekday " + day,
                    hasMovement(level, day));
            }
        }
    }

    @Test
    public void test_HabitStackRunsEveryDayOnAllLevels() {
        for (Level level : ALL_LEVELS) {
            RoutineTemplate_v1.RoutineSpec spec = RoutineTemplate_v1.forLevel(level);
            assertTrue("Level " + level + " missing a daily meal",
                hasDaily(spec, TaskType.MEAL));
            assertTrue("Level " + level + " missing a daily hydration task",
                hasDaily(spec, TaskType.HYDRATION));
            assertTrue("Level " + level + " missing a daily meditation task",
                hasDaily(spec, TaskType.MEDITATION));
            assertTrue("Level " + level + " missing a daily sleep task",
                hasDaily(spec, TaskType.SLEEP));
        }
    }

    @Test
    public void test_EveryScheduledTimeIsValidTwentyFourHour() {
        for (Level level : ALL_LEVELS) {
            for (RoutineTemplate_v1.TaskSpec spec : RoutineTemplate_v1.forLevel(level).tasks) {
                assertNotNull("Invalid time on " + level + " task " + spec.name + ": "
                    + spec.scheduledTime,
                    TaskTimeUtils_v1.parseStorageTime(spec.scheduledTime));
            }
        }
    }

    @Test
    public void test_TimedTasksRequireATimer() {
        for (Level level : ALL_LEVELS) {
            for (RoutineTemplate_v1.TaskSpec spec : RoutineTemplate_v1.forLevel(level).tasks) {
                if (spec.durationMinutes > 0) {
                    assertTrue("Timed task without timer: " + spec.name, spec.requiresTimer);
                }
            }
        }
    }

    @Test
    public void test_NullLevelFallsBackToBeginner() {
        RoutineTemplate_v1.RoutineSpec fallback = RoutineTemplate_v1.forLevel(null);
        assertNotNull(fallback);
        assertEquals(Level.BEGINNER, fallback.level);
    }

    @Test
    public void test_RoutineSpecsHaveNamesAndDescriptions() {
        for (Level level : ALL_LEVELS) {
            RoutineTemplate_v1.RoutineSpec spec = RoutineTemplate_v1.forLevel(level);
            assertNotNull(spec.name);
            assertTrue(spec.name.length() > 0);
            assertNotNull(spec.description);
            assertTrue(spec.description.length() > 0);
            assertTrue(spec.tasks.size() > 0);
        }
    }

    private boolean hasMovement(Level level, int day) {
        for (RoutineTemplate_v1.TaskSpec spec : RoutineTemplate_v1.forLevel(level).tasks) {
            boolean onDay = spec.dayOfWeek == 0 || spec.dayOfWeek == day;
            boolean isTraining = spec.type == TaskType.EXERCISE
                || spec.type == TaskType.STRENGTH
                || spec.type == TaskType.WORKOUT;
            if (onDay && isTraining) {
                return true;
            }
        }
        return false;
    }

    private boolean hasDaily(RoutineTemplate_v1.RoutineSpec spec, TaskType type) {
        for (RoutineTemplate_v1.TaskSpec task : spec.tasks) {
            if (task.type == type && task.dayOfWeek == 0) {
                return true;
            }
        }
        return false;
    }
}