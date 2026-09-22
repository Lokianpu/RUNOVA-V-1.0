package runova.com.util;

import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import runova.com.data.database.AppDatabase;
import runova.com.data.entity.DailyLog;
import runova.com.data.model.TaskStatus;
import runova.com.data.util.DateUtils;

/**
 * V1 - Shared daily statistics used by the home dashboard and the analytics screen.
 *
 * Counts are derived from daily logs on read and never persisted, per RULES.md section 2.
 *
 * Must be called from the database executor, never from the main thread.
 *
 * @version 1.0
 */
public class DailyStats_v1 {

    private DailyStats_v1() {
    }

    /**
     * Completed task count per day, keyed by midnight milliseconds.
     *
     * @param db        database instance
     * @param daysBack  window length in days, including today
     * @return map of midnight millis to completed count
     */
    public static Map<Long, Integer> completedCountsByDay(AppDatabase db, int daysBack) {
        Map<Long, Integer> counts = new HashMap<>();

        Calendar start = Calendar.getInstance();
        start.add(Calendar.DAY_OF_YEAR, -(daysBack - 1));

        Date from = DateUtils.normalizeToMidnight(start.getTime());
        Date to = DateUtils.getToday();

        List<DailyLog> logs = db.dailyLogDao().getLogsByDateRange(from, to);
        if (logs == null) {
            return counts;
        }

        for (DailyLog log : logs) {
            if (log.getStatus() != TaskStatus.FINISHED) {
                continue;
            }
            Long key = DateUtils.normalizeToMidnight(log.getDate()).getTime();
            Integer current = counts.get(key);
            counts.put(key, current == null ? 1 : current + 1);
        }
        return counts;
    }

    /**
     * Ordered midnight keys for the last daysBack days, oldest first.
     *
     * @param daysBack window length in days, including today
     * @return list of midnight timestamps
     */
    public static List<Long> dayKeys(int daysBack) {
        List<Long> keys = new java.util.ArrayList<>();
        Calendar day = Calendar.getInstance();
        day.add(Calendar.DAY_OF_YEAR, -(daysBack - 1));

        for (int i = 0; i < daysBack; i++) {
            keys.add(DateUtils.normalizeToMidnight(day.getTime()).getTime());
            day.add(Calendar.DAY_OF_YEAR, 1);
        }
        return keys;
    }
}