package runova.com.util;

import java.util.ArrayList;
import java.util.List;

import runova.com.data.database.AppDatabase;
import runova.com.data.entity.Routine;
import runova.com.data.entity.Task;
import runova.com.data.model.Level;

/**
 * V1 - Routine generator. Writes the content tables from RoutineTemplate_v1 into Room.
 *
 * Idempotent: generateDefaultRoutines replaces any existing active routine for the
 * level, and ensureRoutineForLevel only writes when nothing is active. Both entry
 * points leave the database with exactly one active routine per level.
 *
 * Must be called from the database executor, never from the main thread.
 *
 * @version 2.0
 */
public class RoutineGenerator_v1 {

    private RoutineGenerator_v1() {
    }

    /**
     * Replace the active routine for a level with a freshly generated one.
     * Any earlier routine for the same level is removed, its tasks and logs
     * cascade with it, so no duplicate schedule can accumulate.
     *
     * @param db    database instance
     * @param level user fitness level
     * @return id of the new routine
     */
    public static long generateDefaultRoutines(AppDatabase db, Level level) {
        Level target = level != null ? level : Level.BEGINNER;

        // Remove previous routines for this level so regeneration stays idempotent
        List<Routine> existing = db.routineDao().getAllRoutines();
        for (Routine routine : existing) {
            if (routine.getLevel() == target) {
                db.routineDao().delete(routine);
            }
        }

        RoutineTemplate_v1.RoutineSpec spec = RoutineTemplate_v1.forLevel(target);
        Routine routine = new Routine(target, spec.name, spec.description, true);
        long routineId = db.routineDao().insert(routine);

        List<Task> tasks = new ArrayList<Task>();
        for (RoutineTemplate_v1.TaskSpec taskSpec : spec.tasks) {
            tasks.add(new Task(
                routineId,
                taskSpec.type,
                taskSpec.name,
                taskSpec.durationMinutes,
                taskSpec.scheduledTime,
                taskSpec.dayOfWeek,
                taskSpec.requiresTimer
            ));
        }
        db.taskDao().insertAll(tasks);

        return routineId;
    }

    /**
     * Guarantee an active routine exists for a level.
     * Used as a self-heal step by every screen that renders tasks.
     *
     * @param db    database instance
     * @param level user fitness level
     * @return id of the active routine, existing or newly written
     */
    public static long ensureRoutineForLevel(AppDatabase db, Level level) {
        Level target = level != null ? level : Level.BEGINNER;

        List<Routine> existing = db.routineDao().getActiveRoutinesByLevel(target);
        if (!existing.isEmpty()) {
            return existing.get(0).getId();
        }
        return generateDefaultRoutines(db, target);
    }
}
