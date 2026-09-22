package runova.com.util;

import runova.com.R;
import runova.com.data.model.TaskType;

/**
 * V1 - Single owner of the task type to drawable mapping.
 * Used by every list that renders a task icon so all screens stay consistent.
 *
 * @version 1.0
 */
public class TaskIcon_v1 {

    private TaskIcon_v1() {
    }

    /**
     * Resolve the drawable for a task type.
     *
     * @param type task type, may be null
     * @return drawable resource id
     */
    public static int forType(TaskType type) {
        if (type == null) {
            return R.drawable.jogging;
        }
        switch (type) {
            case MEAL:
                return R.drawable.eat;
            case WATER:
            case HYDRATION:
                return R.drawable.water;
            case WORKOUT:
            case EXERCISE:
                return R.drawable.jogging;
            case STRENGTH:
                return R.drawable.dumbbell;
            case MEDITATION:
                return R.drawable.meditation;
            case SLEEP:
                return R.drawable.ic_sleep;
            default:
                return R.drawable.jogging;
        }
    }
}
