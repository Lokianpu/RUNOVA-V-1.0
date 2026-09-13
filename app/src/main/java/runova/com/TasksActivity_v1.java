package runova.com;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import runova.com.data.dao.DailyLogDao;
import runova.com.data.dao.RoutineDao;
import runova.com.data.dao.TaskDao;
import runova.com.data.dao.UserDao;
import runova.com.data.database.AppDatabase;
import runova.com.data.entity.DailyLog;
import runova.com.data.entity.Routine;
import runova.com.data.entity.Task;
import runova.com.data.model.Level;
import runova.com.data.model.TaskStatus;
import runova.com.data.model.TaskType;
import runova.com.data.util.DateUtils;

/**
 * V1 - Daily tasks/activities screen with 3 sections (PENDING/COMPLETED/MISSED)
 * Accessible from: Navigation bar "Targets" OR MainActivity "view all" button
 * 
 * Features:
 * - Displays today's tasks filtered by user's level and day of week
 * - Organizes tasks into expandable sections by status
 * - Handles START button (launches timer) and DONE button (marks complete)
 * - Auto-detects and marks missed tasks
 * - Empty state when no tasks scheduled
 * 
 * Database Integration:
 * - Queries: UserDao, RoutineDao, TaskDao, DailyLogDao
 * - Writes: DailyLogDao (on task completion and missed detection)
 * 
 * Expandable: Add filtering, search, custom sorting in V2
 * @version 1.0
 */
public class TasksActivity_v1 extends AppCompatActivity implements TaskCardAdapter_v1.OnTaskActionListener {
    
    // UI Components
    private RecyclerView recyclerView;
    private TaskCardAdapter_v1 adapter;
    private TextView tvDate;
    private TextView tvEmptyState;
    private ImageButton btnSettings;
    
    // Database
    private AppDatabase db;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tasks_v1);
        
        // Setup window insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_scroll_v1), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        
        // Initialize database
        db = AppDatabase.getInstance(this);
        
        // Setup UI
        setupViews();
        setupRecyclerView();
        loadTodayTasks();
        
        // Setup navigation
        NavigationBar.setup(this);
    }
    
    /**
     * V1 - Initialize UI components
     */
    private void setupViews() {
        tvDate = findViewById(R.id.tv_date_v1);
        tvEmptyState = findViewById(R.id.tv_empty_state_v1);
        recyclerView = findViewById(R.id.rv_tasks_v1);
        btnSettings = findViewById(R.id.btn_settings_v1);
        
        // Set today's date
        SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault());
        tvDate.setText(dateFormat.format(new Date()));
        
        // Settings button
        btnSettings.setOnClickListener(v -> {
            Intent intent = new Intent(this, Settings.class);
            startActivity(intent);
        });
    }
    
    /**
     * V1 - Setup RecyclerView with adapter
     */
    private void setupRecyclerView() {
        adapter = new TaskCardAdapter_v1(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }
    
    /**
     * V1 - Load today's tasks from database
     * 
     * Flow:
     * 1. Get today's date
     * 2. Get user's level
     * 3. Get active routines for level
     * 4. Get tasks for routines
     * 5. Filter by day of week
     * 6. Get existing logs
     * 7. Create TaskCardItems
     * 8. Check for missed tasks
     * 9. Organize into sections
     * 10. Display in RecyclerView
     */
    private void loadTodayTasks() {
        AppDatabase.getDatabaseExecutor().execute(() -> {
            try {
                // 1. Get today's date (normalized to midnight)
                Date today = DateUtils.getToday();
                
                // 2. Get user's level
                UserDao userDao = db.userDao();
                Level userLevel = userDao.getUserLevel();
                
                if (userLevel == null) {
                    // No user profile exists yet
                    runOnUiThread(() -> {
                        showEmptyState("No user profile found.\nPlease complete the questionnaire first.");
                    });
                    return;
                }
                
                // 3. Get active routines for user's level
                RoutineDao routineDao = db.routineDao();
                List<Routine> routines = routineDao.getActiveRoutinesByLevel(userLevel);
                
                if (routines.isEmpty()) {
                    runOnUiThread(() -> {
                        showEmptyState("No routines assigned.\nRoutines will be generated based on your level.");
                    });
                    return;
                }
                
                // 4. Get all tasks for these routines
                TaskDao taskDao = db.taskDao();
                List<Task> allTasks = new ArrayList<>();
                for (Routine routine : routines) {
                    allTasks.addAll(taskDao.getTasksByRoutineId(routine.getId()));
                }
                
                // 5. Filter tasks by today's day of week
                List<Task> todayTasks = filterTasksByDay(allTasks, today);
                
                // V2 TODO: Apply routine variation algorithm here
                // todayTasks = TaskSectionManager_v1.filterTasksByAlgorithm(todayTasks);
                
                if (todayTasks.isEmpty()) {
                    runOnUiThread(() -> {
                        showEmptyState("No tasks scheduled for today.\nCheck back tomorrow!");
                    });
                    return;
                }
                
                // 6. Get today's logs
                DailyLogDao logDao = db.dailyLogDao();
                List<DailyLog> todayLogs = logDao.getLogsByDate(today);
                
                // 7. Create TaskCardItems
                List<TaskCardItem_v1> taskCards = createTaskCards(todayTasks, todayLogs, today);
                
                // 8. Check and update missed tasks
                checkAndUpdateMissedTasks(taskCards, logDao, today);
                
                // 9. Organize into sections
                List<TaskSection_v1> sections = TaskSectionManager_v1.organizeTasks(taskCards);
                
                // 10. Flatten sections + tasks for adapter
                List<Object> adapterItems = flattenSections(sections);
                
                // Update UI on main thread
                runOnUiThread(() -> {
                    if (adapterItems.isEmpty()) {
                        showEmptyState("No tasks scheduled for today.\nCheck back tomorrow!");
                    } else {
                        hideEmptyState();
                        adapter.updateItems(adapterItems);
                    }
                });
                
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    Toast.makeText(this, "Error loading tasks: " + e.getMessage(), 
                        Toast.LENGTH_LONG).show();
                    showEmptyState("Error loading tasks.\nPlease try again.");
                });
            }
        });
    }
    
    /**
     * V1 - Filter tasks by day of week
     * Task.dayOfWeek: 0 = daily, 1-7 = specific day (Monday-Sunday)
     */
    private List<Task> filterTasksByDay(List<Task> tasks, Date date) {
        int todayDayOfWeek = DateUtils.getDayOfWeek(date);
        List<Task> filtered = new ArrayList<>();
        
        for (Task task : tasks) {
            // Include if daily (0) or matches today
            if (task.getDayOfWeek() == 0 || task.getDayOfWeek() == todayDayOfWeek) {
                filtered.add(task);
            }
        }
        
        return filtered;
    }
    
    /**
     * V1 - Create TaskCardItem from Task + optional DailyLog
     */
    private List<TaskCardItem_v1> createTaskCards(List<Task> tasks, List<DailyLog> logs, Date today) {
        List<TaskCardItem_v1> cards = new ArrayList<>();
        
        for (Task task : tasks) {
            // Find matching log for this task
            DailyLog log = findLogForTask(task.getId(), logs);
            
            TaskCardItem_v1 card = new TaskCardItem_v1();
            card.setTaskId(task.getId());
            card.setTaskName(task.getName());
            card.setTaskType(task.getType());
            card.setDurationMinutes(task.getDurationMinutes());
            card.setScheduledTime(task.getScheduledTime());
            card.setRequiresTimer(task.isRequiresTimer());
            card.setIconResId(getIconForTaskType(task.getType()));
            
            // Parse scheduled time to full Date for sorting/missed detection
            card.setScheduledDateTime(parseScheduledDateTime(today, task.getScheduledTime()));
            
            // Set status from log or default to PENDING
            if (log != null) {
                card.setStatus(log.getStatus());
                card.setCompletedAt(log.getCompletedAt());
                
                if (log.getStatus() == TaskStatus.FINISHED && log.getCompletedAt() != null) {
                    SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());
                    card.setCompletedTimeText("Completed at " + timeFormat.format(log.getCompletedAt()));
                }
            } else {
                card.setStatus(TaskStatus.PENDING);
            }
            
            cards.add(card);
        }
        
        return cards;
    }
    
    /**
     * V1 - Find DailyLog for specific task
     */
    private DailyLog findLogForTask(long taskId, List<DailyLog> logs) {
        for (DailyLog log : logs) {
            if (log.getTaskId() == taskId) {
                return log;
            }
        }
        return null;
    }
    
    /**
     * V1 - Check if pending tasks have missed their deadline
     * Auto-inserts MISSED logs for past-due tasks
     */
    private void checkAndUpdateMissedTasks(List<TaskCardItem_v1> tasks, DailyLogDao logDao, Date today) {
        Date now = new Date();
        
        for (TaskCardItem_v1 task : tasks) {
            if (task.getStatus() == TaskStatus.PENDING && task.isMissed()) {
                // Mark as missed in database
                DailyLog missedLog = new DailyLog(
                    task.getTaskId(),
                    today,
                    TaskStatus.MISSED,
                    null,
                    "Auto-marked missed"
                );
                
                logDao.insert(missedLog);
                
                // Update card status
                task.setStatus(TaskStatus.MISSED);
            }
        }
    }
    
    /**
     * V1 - Parse scheduled time string to full Date
     * Combines today's date with scheduled time (e.g., "07:00 AM")
     */
    private Date parseScheduledDateTime(Date today, String scheduledTime) {
        try {
            SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());
            Date time = timeFormat.parse(scheduledTime);
            
            if (time == null) return today;
            
            Calendar todayCal = Calendar.getInstance();
            todayCal.setTime(today);
            
            Calendar timeCal = Calendar.getInstance();
            timeCal.setTime(time);
            
            todayCal.set(Calendar.HOUR_OF_DAY, timeCal.get(Calendar.HOUR_OF_DAY));
            todayCal.set(Calendar.MINUTE, timeCal.get(Calendar.MINUTE));
            todayCal.set(Calendar.SECOND, 0);
            todayCal.set(Calendar.MILLISECOND, 0);
            
            return todayCal.getTime();
        } catch (Exception e) {
            e.printStackTrace();
            return today;
        }
    }
    
    /**
     * V1 - Get icon resource ID for task type
     */
    private int getIconForTaskType(TaskType type) {
        switch (type) {
            case WORKOUT:
                return R.drawable.dumbbell;
            case MEAL:
                return R.drawable.utensils;
            case WATER:
                return R.drawable.water;
            case MEDITATION:
                return R.drawable.meditation;
            case SLEEP:
            default:
                return R.drawable.jogging;
        }
    }
    
    /**
     * V1 - Flatten sections into single list for adapter
     * Format: [Section1, Task1, Task2, Section2, Task3, ...]
     */
    private List<Object> flattenSections(List<TaskSection_v1> sections) {
        List<Object> flattened = new ArrayList<>();
        
        for (TaskSection_v1 section : sections) {
            // Add section header
            flattened.add(section);
            
            // Add tasks if section is expanded
            if (section.isExpanded()) {
                flattened.addAll(section.getTasks());
            }
        }
        
        return flattened;
    }
    
    /**
     * V1 - Show empty state message
     */
    private void showEmptyState(String message) {
        recyclerView.setVisibility(View.GONE);
        tvEmptyState.setVisibility(View.VISIBLE);
        if (message != null) {
            tvEmptyState.setText(message);
        }
    }
    
    /**
     * V1 - Hide empty state, show RecyclerView
     */
    private void hideEmptyState() {
        recyclerView.setVisibility(View.VISIBLE);
        tvEmptyState.setVisibility(View.GONE);
    }
    
    // ========== TaskCardAdapter Callbacks ==========
    
    /**
     * V1 - Handle START button click (launch timer)
     */
    @Override
    public void onStartActivity(TaskCardItem_v1 task) {
        // Check if there's existing partial progress
        AppDatabase.getDatabaseExecutor().execute(() -> {
            DailyLog existingLog = db.dailyLogDao().getLogByTaskAndDate(
                task.getTaskId(), 
                DateUtils.getToday()
            );
            
            runOnUiThread(() -> {
                Intent intent = new Intent(this, ActivityTimerActivity_v1.class);
                intent.putExtra("TASK_ID", task.getTaskId());
                intent.putExtra("TASK_NAME", task.getTaskName());
                intent.putExtra("DURATION_MINUTES", task.getDurationMinutes());
                
                // Pass partial progress if exists
                if (existingLog != null && existingLog.getNotes() != null) {
                    intent.putExtra("TIMER_STATE_JSON", existingLog.getNotes());
                }
                
                startActivity(intent);
            });
        });
    }
    
    /**
     * V1 - Handle DONE button click (mark task complete)
     */
    @Override
    public void onMarkDone(TaskCardItem_v1 task) {
        AppDatabase.getDatabaseExecutor().execute(() -> {
            DailyLog log = new DailyLog(
                task.getTaskId(),
                DateUtils.getToday(),
                TaskStatus.FINISHED,
                new Date(),
                null
            );
            
            db.dailyLogDao().insert(log);
            
            runOnUiThread(() -> {
                Toast.makeText(this, task.getTaskName() + " completed!", 
                    Toast.LENGTH_SHORT).show();
                loadTodayTasks(); // Refresh list
            });
        });
    }
    
    /**
     * V1 - Handle section header click (expand/collapse)
     */
    @Override
    public void onSectionToggle(TaskSection_v1 section, int position) {
        section.setExpanded(!section.isExpanded());
        
        // Rebuild flattened list
        List<Object> currentItems = new ArrayList<>();
        TaskSection_v1 currentSection = null;
        
        for (Object item : adapter.getItems()) {
            if (item instanceof TaskSection_v1) {
                currentSection = (TaskSection_v1) item;
                currentItems.add(currentSection);
            } else if (currentSection != null && currentSection.isExpanded()) {
                currentItems.add(item);
            }
        }
        
        adapter.updateItems(currentItems);
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Reload tasks when returning from timer activity
        loadTodayTasks();
    }
}
