package runova.com.util;

import java.util.Date;

import runova.com.data.database.AppDatabase;
import runova.com.data.entity.DailyLog;
import runova.com.data.model.TaskStatus;

/**
 * V1 - Single writer for daily task state.
 *
 * Enforces one log row per (task, date). Both the DONE button and the timer
 * route through here, so a completed task can never be duplicated or flipped
 * back to MISSED.
 *
 * Must be called from the database executor, never from the main thread.
 *
 * @version 1.0
 */
public class DailyTaskStateWriter_v1 {

    private DailyTaskStateWriter_v1() {
    }

    /**
     * Mark a task FINISHED for the given day.
     * Updates the existing row when present, otherwise inserts one.
     *
     * @return true when the stored state changed
     */
    public static boolean markFinished(AppDatabase db, long taskId, Date day, String note) {
        Date now = new Date();
        DailyLog existing = db.dailyLogDao().getLogByTaskAndDate(taskId, day);

        if (existing != null) {
            if (existing.getStatus() == TaskStatus.FINISHED) {
                return false;
            }
            existing.setStatus(TaskStatus.FINISHED);
            existing.setCompletedAt(now);
            if (note != null) {
                existing.setNotes(note);
            }
            db.dailyLogDao().update(existing);
            return true;
        }

        db.dailyLogDao().insert(new DailyLog(taskId, day, TaskStatus.FINISHED, now, note));
        return true;
    }

    /**
     * Mark a task MISSED for the given day, but only when no row exists yet.
     * Never overwrites FINISHED and never overwrites an in-progress PENDING row.
     *
     * @return true when a MISSED row was written
     */
    public static boolean markMissedIfAbsent(AppDatabase db, long taskId, Date day) {
        DailyLog existing = db.dailyLogDao().getLogByTaskAndDate(taskId, day);
        if (existing != null) {
            return false;
        }
        db.dailyLogDao().insert(new DailyLog(
            taskId,
            day,
            TaskStatus.MISSED,
            null,
            "Auto-marked missed"
        ));
        return true;
    }
}