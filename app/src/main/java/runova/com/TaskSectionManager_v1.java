package runova.com;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import runova.com.data.model.TaskStatus;

/**
 * V1 - Helper class to organize tasks into sections
 * Manages task grouping by status (PENDING/COMPLETED/MISSED)
 * 
 * Expandable: Add smart sorting, filtering algorithms, custom grouping in V2
 * @version 1.0
 */
public class TaskSectionManager_v1 {
    
    /**
     * V1 - Organize tasks by status into 3 sections
     * 
     * @param allTasks Complete list of today's tasks
     * @return List of 3 TaskSection objects (Pending, Completed, Missed)
     */
    public static List<TaskSection_v1> organizeTasks(List<TaskCardItem_v1> allTasks) {
        List<TaskSection_v1> sections = new ArrayList<>();
        
        // Filter by status
        List<TaskCardItem_v1> pending = filterByStatus(allTasks, TaskStatus.PENDING);
        List<TaskCardItem_v1> completed = filterByStatus(allTasks, TaskStatus.FINISHED);
        List<TaskCardItem_v1> missed = filterByStatus(allTasks, TaskStatus.MISSED);
        
        // Sort pending by scheduled time (chronological order)
        sortByScheduledTime(pending);
        
        // Sort completed by completion time (most recent first)
        sortByCompletedTime(completed);
        
        // Sort missed by scheduled time
        sortByScheduledTime(missed);
        
        // Create sections (PENDING starts expanded, others collapsed)
        sections.add(new TaskSection_v1("PENDING TASKS (" + pending.size() + ")", pending.size(), true, pending));
        sections.add(new TaskSection_v1("COMPLETED (" + completed.size() + ")", completed.size(), false, completed));
        sections.add(new TaskSection_v1("MISSED (" + missed.size() + ")", missed.size(), false, missed));
        
        return sections;
    }
    
    /**
     * V1 - Filter tasks by status
     */
    private static List<TaskCardItem_v1> filterByStatus(List<TaskCardItem_v1> tasks, TaskStatus status) {
        List<TaskCardItem_v1> filtered = new ArrayList<>();
        for (TaskCardItem_v1 task : tasks) {
            if (task.getStatus() == status) {
                filtered.add(task);
            }
        }
        return filtered;
    }
    
    /**
     * V1 - Sort tasks by scheduled time (earliest first)
     */
    private static void sortByScheduledTime(List<TaskCardItem_v1> tasks) {
        Collections.sort(tasks, new Comparator<TaskCardItem_v1>() {
            @Override
            public int compare(TaskCardItem_v1 t1, TaskCardItem_v1 t2) {
                if (t1.getScheduledDateTime() == null && t2.getScheduledDateTime() == null) {
                    return 0;
                }
                if (t1.getScheduledDateTime() == null) {
                    return 1;
                }
                if (t2.getScheduledDateTime() == null) {
                    return -1;
                }
                return t1.getScheduledDateTime().compareTo(t2.getScheduledDateTime());
            }
        });
    }
    
    /**
     * V1 - Sort completed tasks by completion time (most recent first)
     */
    private static void sortByCompletedTime(List<TaskCardItem_v1> tasks) {
        Collections.sort(tasks, new Comparator<TaskCardItem_v1>() {
            @Override
            public int compare(TaskCardItem_v1 t1, TaskCardItem_v1 t2) {
                if (t1.getCompletedAt() == null && t2.getCompletedAt() == null) {
                    return 0;
                }
                if (t1.getCompletedAt() == null) {
                    return 1;
                }
                if (t2.getCompletedAt() == null) {
                    return -1;
                }
                // Reverse order (most recent first)
                return t2.getCompletedAt().compareTo(t1.getCompletedAt());
            }
        });
    }
    
    /**
     * V2 - Placeholder for future routine variation algorithm
     * TODO: Implement smart scheduling to avoid daily repetition
     * 
     * Possible approaches:
     * - Rotation algorithm (cycle workout types)
     * - Progressive overload (increase intensity over time)
     * - Rest day scheduling based on completion rate
     * - AI-based recommendations
     * 
     * @param tasks Input task list
     * @return Filtered/varied task list
     */
    public static List<TaskCardItem_v1> filterTasksByAlgorithm(List<TaskCardItem_v1> tasks) {
        // V1: No filtering, return all tasks
        // V2: Implement variation logic here
        return tasks;
    }
}
