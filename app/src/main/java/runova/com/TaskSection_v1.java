package runova.com;

import java.util.ArrayList;
import java.util.List;

/**
 * V1 - Section container for grouping tasks by status
 * Represents expandable/collapsible sections (PENDING/COMPLETED/MISSED)
 * 
 * Expandable: Add section icons, custom colors, sort order in V2
 * @version 1.0
 */
public class TaskSection_v1 {
    
    private String title;              // "PENDING TASKS", "COMPLETED", "MISSED"
    private int count;                 // Number of tasks in section
    private boolean isExpanded;        // Section visibility state
    private List<TaskCardItem_v1> tasks; // Tasks in this section
    
    // V1 - Empty constructor
    public TaskSection_v1() {
        this.tasks = new ArrayList<>();
    }
    
    // V1 - Full constructor
    public TaskSection_v1(String title, int count, boolean isExpanded, List<TaskCardItem_v1> tasks) {
        this.title = title;
        this.count = count;
        this.isExpanded = isExpanded;
        this.tasks = tasks != null ? tasks : new ArrayList<>();
    }
    
    // Getters
    public String getTitle() {
        return title;
    }
    
    public int getCount() {
        return count;
    }
    
    public boolean isExpanded() {
        return isExpanded;
    }
    
    public List<TaskCardItem_v1> getTasks() {
        return tasks;
    }
    
    // Setters
    public void setTitle(String title) {
        this.title = title;
    }
    
    public void setCount(int count) {
        this.count = count;
    }
    
    public void setExpanded(boolean expanded) {
        isExpanded = expanded;
    }
    
    public void setTasks(List<TaskCardItem_v1> tasks) {
        this.tasks = tasks;
    }
}
