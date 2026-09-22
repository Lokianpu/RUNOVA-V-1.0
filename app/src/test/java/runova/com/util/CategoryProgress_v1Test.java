package runova.com.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import runova.com.TaskCardItem_v1;
import runova.com.TaskSection_v1;
import runova.com.TodayBoard_v1;
import runova.com.data.model.TaskStatus;
import runova.com.data.model.TaskType;

/**
 * V1 - Unit tests for the home progress card bucketing.
 *
 * Verifies the three dashboard buckets (Activity, Food & Water combined, Sleep)
 * and that missed tasks and empty boards produce sane percentages.
 *
 * @version 1.0
 */
public class CategoryProgress_v1Test {

    private TodayBoard_v1 boardWith(TaskCardItem_v1... cards) {
        TaskSection_v1 section = new TaskSection_v1();
        section.setTasks(Arrays.asList(cards));
        TodayBoard_v1 board = new TodayBoard_v1();
        board.getSections().add(section);
        return board;
    }

    private TaskCardItem_v1 card(TaskType type, TaskStatus status) {
        TaskCardItem_v1 card = new TaskCardItem_v1();
        card.setTaskType(type);
        card.setStatus(status);
        return card;
    }

    @Test
    public void test_NullBoardYieldsAllZeros() {
        List<Integer> result = CategoryProgress_v1.todayPercentages(null);
        assertEquals(3, result.size());
        assertEquals(Integer.valueOf(0), result.get(CategoryProgress_v1.INDEX_ACTIVITY));
        assertEquals(Integer.valueOf(0), result.get(CategoryProgress_v1.INDEX_FOOD_WATER));
        assertEquals(Integer.valueOf(0), result.get(CategoryProgress_v1.INDEX_SLEEP));
    }

    @Test
    public void test_AllFinishedYieldsOneHundred() {
        TodayBoard_v1 board = boardWith(
            card(TaskType.EXERCISE, TaskStatus.FINISHED),
            card(TaskType.MEAL, TaskStatus.FINISHED),
            card(TaskType.WATER, TaskStatus.FINISHED),
            card(TaskType.SLEEP, TaskStatus.FINISHED));

        List<Integer> result = CategoryProgress_v1.todayPercentages(board);
        assertEquals(Integer.valueOf(100), result.get(CategoryProgress_v1.INDEX_ACTIVITY));
        assertEquals(Integer.valueOf(100), result.get(CategoryProgress_v1.INDEX_FOOD_WATER));
        assertEquals(Integer.valueOf(100), result.get(CategoryProgress_v1.INDEX_SLEEP));
    }

    @Test
    public void test_FoodAndWaterCombineIntoOneBar() {
        TodayBoard_v1 board = boardWith(
            card(TaskType.MEAL, TaskStatus.FINISHED),
            card(TaskType.WATER, TaskStatus.PENDING),
            card(TaskType.HYDRATION, TaskStatus.PENDING));

        List<Integer> result = CategoryProgress_v1.todayPercentages(board);
        // 1 of 3 combined food/water tasks finished
        assertEquals(Integer.valueOf(33), result.get(CategoryProgress_v1.INDEX_FOOD_WATER));
        assertEquals(Integer.valueOf(0), result.get(CategoryProgress_v1.INDEX_ACTIVITY));
        assertEquals(Integer.valueOf(0), result.get(CategoryProgress_v1.INDEX_SLEEP));
    }

    @Test
    public void test_MeditationCountsAsActivity() {
        TodayBoard_v1 board = boardWith(
            card(TaskType.MEDITATION, TaskStatus.FINISHED));

        List<Integer> result = CategoryProgress_v1.todayPercentages(board);
        assertEquals(Integer.valueOf(100), result.get(CategoryProgress_v1.INDEX_ACTIVITY));
    }

    @Test
    public void test_MissedTasksExcludedFromTotals() {
        TodayBoard_v1 board = boardWith(
            card(TaskType.EXERCISE, TaskStatus.MISSED),
            card(TaskType.MEAL, TaskStatus.MISSED));

        List<Integer> result = CategoryProgress_v1.todayPercentages(board);
        assertEquals(Integer.valueOf(0), result.get(CategoryProgress_v1.INDEX_ACTIVITY));
        assertEquals(Integer.valueOf(0), result.get(CategoryProgress_v1.INDEX_FOOD_WATER));
    }
}
