package runova.com.util;

import java.util.ArrayList;
import java.util.List;

import runova.com.TaskCardItem_v1;
import runova.com.TaskSection_v1;
import runova.com.TodayBoard_v1;
import runova.com.data.model.TaskStatus;
import runova.com.data.model.TaskType;

/**
 * V1 - Today's category progress for the home progress card.
 *
 * Groups today's tasks into the three dashboard buckets and derives a completion
 * percentage per bucket from the resolved board. Derived on read, never persisted,
 * per RULES.md section 2.
 *
 * Buckets:
 *   Activity   - EXERCISE, WORKOUT, STRENGTH, MEDITATION
 *   Food/Water - MEAL, WATER, HYDRATION (combined into one bar)
 *   Sleep      - SLEEP
 *
 * Must be called from the database executor, never from the main thread.
 *
 * @version 1.0
 */
public final class CategoryProgress_v1 {

    public static final int BUCKET_COUNT = 3;

    public static final int INDEX_ACTIVITY = 0;
    public static final int INDEX_FOOD_WATER = 1;
    public static final int INDEX_SLEEP = 2;

    private CategoryProgress_v1() {
    }

    /**
     * Completion percentage per bucket for today, ordered Activity, Food/Water, Sleep.
     * A bucket with no tasks today reports 0 rather than a misleading 100.
     * MISSED tasks are excluded so they do not drag a bucket down unfairly.
     *
     * @param board today's resolved board, may be null
     * @return fixed-size list of percentages 0..100
     */
    public static List<Integer> todayPercentages(TodayBoard_v1 board) {
        int[] done = new int[BUCKET_COUNT];
        int[] total = new int[BUCKET_COUNT];

        if (board != null) {
            for (TaskSection_v1 section : board.getSections()) {
                if (section == null || section.getTasks() == null) {
                    continue;
                }
                for (TaskCardItem_v1 card : section.getTasks()) {
                    if (card == null || card.getStatus() == TaskStatus.MISSED) {
                        continue;
                    }
                    int bucket = bucketFor(card.getTaskType());
                    if (bucket < 0) {
                        continue;
                    }
                    total[bucket]++;
                    if (card.getStatus() == TaskStatus.FINISHED) {
                        done[bucket]++;
                    }
                }
            }
        }

        List<Integer> percentages = new ArrayList<>(BUCKET_COUNT);
        for (int i = 0; i < BUCKET_COUNT; i++) {
            percentages.add(total[i] == 0 ? 0 : Math.round(done[i] * 100f / total[i]));
        }
        return percentages;
    }

    /** Map a task type to its dashboard bucket, or -1 when not represented. */
    private static int bucketFor(TaskType type) {
        if (type == null) {
            return -1;
        }
        switch (type) {
            case EXERCISE:
            case WORKOUT:
            case STRENGTH:
            case MEDITATION:
                return INDEX_ACTIVITY;
            case MEAL:
            case WATER:
            case HYDRATION:
                return INDEX_FOOD_WATER;
            case SLEEP:
                return INDEX_SLEEP;
            default:
                return -1;
        }
    }
}
