package runova.com.util;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import runova.com.TaskCardItem_v1;
import runova.com.TaskSectionManager_v1;
import runova.com.TaskSection_v1;
import runova.com.TodayBoard_v1;
import runova.com.data.database.AppDatabase;
import runova.com.data.entity.DailyLog;
import runova.com.data.entity.Routine;
import runova.com.data.entity.Task;
import runova.com.data.model.Level;
import runova.com.data.model.TaskStatus;
import runova.com.data.util.DateUtils;

/**
 * V1 - Resolves the daily board and the weekly plan for the task screens.
 *
 * Miss policy: STRICT. A pending task becomes MISSED the moment its scheduled
 * time passes, and the MISSED row is written once. A task that already has an
 * in-progress PENDING row stays actionable, so the timer keeps working.
 *
 * Self-heal: when a level has no active routine the generator runs on the spot,
 * so no screen can render an empty board.
 *
 * Must be called from the database executor, never from the main thread.
 *
 * @version 1.0
 */
public class TodayBoardResolver_v1 {

    private TodayBoardResolver_v1() {
    }

    /**
     * Resolve today's board for the stored user.
     *
     * @param db  database instance
     * @param now current instant
     * @return resolved board, or null when no user profile exists
     */
    public static TodayBoard_v1 resolveToday(AppDatabase db, Date now) {
        Level level = db.userDao().getUserLevel();
        if (level == null) {
            return null;
        }

        List<Task> allTasks = loadTasks(db, level);
        Date today = DateUtils.getToday();
        List<Task> todayTasks = filterByDay(allTasks, today);
        List<DailyLog> todayLogs = db.dailyLogDao().getLogsByDate(today);

        List<TaskCardItem_v1> cards = buildCards(todayTasks, todayLogs, today, now);
        applyMissPolicy(db, cards, today, now);

        int completed = countByStatus(cards, TaskStatus.FINISHED);
        int missed = countByStatus(cards, TaskStatus.MISSED);
        int pending = countByStatus(cards, TaskStatus.PENDING);
        int total = cards.size();

        TodayBoard_v1 board = new TodayBoard_v1();
        board.setLevel(level);
        board.setLevelLabel(levelLabel(level));
        board.setDateLabel(DateLabels_v1.dayAndDate(today));
        board.setCompletedCount(completed);
        board.setPendingCount(pending);
        board.setMissedCount(missed);
        board.setTotalCount(total);
        board.setProgressPercent(percent(completed, total));
        board.setSummaryLine(summary(completed, total, missed));
        board.setSections(TaskSectionManager_v1.organizeTasks(cards));

        return board;
    }

    /**
     * Resolve this week's plan, Monday through Sunday, one section per day.
     * Today's section opens and carries live statuses. Other days are a preview.
     *
     * @param db  database instance
     * @param now current instant
     * @return one section per weekday, empty when no user profile exists
     */
    public static List<TaskSection_v1> resolveWeek(AppDatabase db, Date now) {
        List<TaskSection_v1> sections = new ArrayList<TaskSection_v1>();

        Level level = db.userDao().getUserLevel();
        if (level == null) {
            return sections;
        }

        List<Task> allTasks = loadTasks(db, level);
        Date today = DateUtils.getToday();

        for (Date day : weekDates(today)) {
            List<Task> dayTasks = filterByDay(allTasks, day);
            List<DailyLog> dayLogs = db.dailyLogDao().getLogsByDate(day);
            List<TaskCardItem_v1> cards = buildCards(dayTasks, dayLogs, day, now);

            // Only today and earlier days are subject to the miss policy.
            if (!day.after(today)) {
                applyMissPolicy(db, cards, day, now);
            }

            boolean isToday = DateUtils.isSameDay(day, today);
            String title = (isToday ? "Today \u00b7 " : "") + DateLabels_v1.dayShort(day);
            sections.add(new TaskSection_v1(title, cards.size(), isToday, cards));
        }

        return sections;
    }

    /**
     * Load every task for a level, generating the routine when absent.
     */
    private static List<Task> loadTasks(AppDatabase db, Level level) {
        List<Routine> routines = db.routineDao().getActiveRoutinesByLevel(level);
        if (routines.isEmpty()) {
            RoutineGenerator_v1.ensureRoutineForLevel(db, level);
            routines = db.routineDao().getActiveRoutinesByLevel(level);
        }

        List<Long> routineIds = new ArrayList<Long>();
        for (Routine routine : routines) {
            routineIds.add(routine.getId());
        }
        if (routineIds.isEmpty()) {
            return new ArrayList<Task>();
        }
        return db.taskDao().getTasksByRoutineIds(routineIds);
    }

    /**
     * Build display cards from task definitions plus any stored log.
     */
    public static List<TaskCardItem_v1> buildCards(List<Task> tasks, List<DailyLog> logs,
                                                   Date day, Date now) {
        List<TaskCardItem_v1> cards = new ArrayList<TaskCardItem_v1>();

        for (Task task : tasks) {
            DailyLog log = findLogForTask(task.getId(), logs);

            TaskCardItem_v1 card = new TaskCardItem_v1();
            card.setTaskId(task.getId());
            card.setTaskName(task.getName());
            card.setTaskType(task.getType());
            card.setDurationMinutes(task.getDurationMinutes());
            card.setScheduledTime(task.getScheduledTime());
            card.setRequiresTimer(task.isRequiresTimer());
            card.setIconResId(TaskIcon_v1.forType(task.getType()));
            card.setScheduledDateTime(
                TaskTimeUtils_v1.combineDateAndTime(day, task.getScheduledTime()));

            if (log != null) {
                card.setStatus(log.getStatus());
                card.setCompletedAt(log.getCompletedAt());
                card.setHasMissedDeadline(log.getStatus() == TaskStatus.MISSED);
                if (log.getStatus() == TaskStatus.FINISHED && log.getCompletedAt() != null) {
                    card.setCompletedTimeText(
                        "Completed at " + DateLabels_v1.timeOfDay(log.getCompletedAt()));
                }
            } else {
                card.setStatus(TaskStatus.PENDING);
            }

            cards.add(card);
        }

        return cards;
    }

    /**
     * STRICT miss policy. A past due task with no row gets one MISSED row.
     * A task that already has a row keeps it: FINISHED is terminal, and an
     * in-progress PENDING row keeps the timer usable.
     */
    private static void applyMissPolicy(AppDatabase db, List<TaskCardItem_v1> cards,
                                        Date day, Date now) {
        for (TaskCardItem_v1 card : cards) {
            if (card.getStatus() != TaskStatus.PENDING) {
                continue;
            }
            if (!TaskTimeUtils_v1.hasPassed(card.getScheduledDateTime(), now)) {
                continue;
            }
            DailyTaskStateWriter_v1.markMissedIfAbsent(db, card.getTaskId(), day);
            card.setStatus(TaskStatus.MISSED);
            card.setHasMissedDeadline(true);
        }
    }

    private static DailyLog findLogForTask(long taskId, List<DailyLog> logs) {
        if (logs == null) {
            return null;
        }
        for (DailyLog log : logs) {
            if (log.getTaskId() == taskId) {
                return log;
            }
        }
        return null;
    }

    private static List<Task> filterByDay(List<Task> tasks, Date date) {
        int dayOfWeek = DateUtils.getDayOfWeek(date);
        List<Task> filtered = new ArrayList<Task>();
        for (Task task : tasks) {
            if (task.getDayOfWeek() == 0 || task.getDayOfWeek() == dayOfWeek) {
                filtered.add(task);
            }
        }
        return filtered;
    }

    private static List<Date> weekDates(Date today) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(today);
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);

        List<Date> dates = new ArrayList<Date>();
        for (int i = 0; i < 7; i++) {
            dates.add(DateUtils.normalizeToMidnight(calendar.getTime()));
            calendar.add(Calendar.DAY_OF_MONTH, 1);
        }
        return dates;
    }

    private static int countByStatus(List<TaskCardItem_v1> cards, TaskStatus status) {
        int count = 0;
        for (TaskCardItem_v1 card : cards) {
            if (card.getStatus() == status) {
                count++;
            }
        }
        return count;
    }

    private static int percent(int completed, int total) {
        if (total <= 0) {
            return 0;
        }
        return Math.round((completed * 100f) / total);
    }

    private static String summary(int completed, int total, int missed) {
        StringBuilder text = new StringBuilder();
        text.append(completed).append(" of ").append(total).append(" complete");
        if (missed > 0) {
            text.append(" \u00b7 ").append(missed).append(" missed");
        }
        return text.toString();
    }

    /** Display label for a level, for example "Beginner". */
    public static String levelLabel(Level level) {
        if (level == null) {
            return "";
        }
        String name = level.name().toLowerCase(Locale.US);
        return Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }
}