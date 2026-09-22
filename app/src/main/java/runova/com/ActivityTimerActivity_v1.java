package runova.com;

import android.app.AlertDialog;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Date;
import java.util.Locale;

import runova.com.data.database.AppDatabase;
import runova.com.data.entity.DailyLog;
import runova.com.data.model.TaskStatus;
import runova.com.data.util.DateUtils;

/**
 * V1 - Timer activity for timed tasks (Running, Gym, Meditation)
 * 
 * Features:
 * - Countdown timer with pause/resume/stop controls
 * - Partial progress save/restore on pause or app interruption
 * - Resume dialog when returning to incomplete timer
 * - Auto-completion when timer reaches 0:00
 * - Back button handling with save prompt
 * 
 * Database Integration:
 * - Reads: DailyLogDao (check for existing progress)
 * - Writes: DailyLogDao (save progress, mark complete)
 * 
 * Expandable: Add sound/vibration, notifications, foreground service in V2
 * @version 1.0
 */
public class ActivityTimerActivity_v1 extends AppCompatActivity {
    
    // Intent extras
    private long taskId;
    private String taskName;
    private int totalMinutes;
    
    // Timer state
    private TimerState_v1 timerState;
    private CountDownTimer countDownTimer;
    private boolean isPaused = false;
    private long millisRemaining;
    
    // UI Components
    private TextView tvActivityName;
    private TextView tvDurationLabel;
    private TextView tvTimerDisplay;
    private Button btnPause;
    private Button btnResume;
    private Button btnStop;
    private Button btnBack;
    
    // Database
    private AppDatabase db;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_timer_v1);
        
        // Initialize database
        db = AppDatabase.getInstance(this);
        
        // Get task data from intent
        taskId = getIntent().getLongExtra("TASK_ID", -1);
        taskName = getIntent().getStringExtra("TASK_NAME");
        totalMinutes = getIntent().getIntExtra("DURATION_MINUTES", 0);
        
        if (taskId == -1 || totalMinutes <= 0) {
            Toast.makeText(this, "Invalid task data", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        // Setup UI
        setupViews();
        
        // Setup back button handling
        setupBackPressedHandler();
        
        // Check for existing partial progress
        String timerStateJson = getIntent().getStringExtra("TIMER_STATE_JSON");
        if (timerStateJson != null && !timerStateJson.isEmpty()) {
            timerState = TimerState_v1.fromJson(timerStateJson);
            if (timerState != null && !timerState.isCompleted()) {
                showResumeDialog();
            } else {
                startNewTimer();
            }
        } else {
            startNewTimer();
        }
    }
    
    /**
     * V1 - Setup back button handler using OnBackPressedDispatcher
     */
    private void setupBackPressedHandler() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (countDownTimer != null) {
                    countDownTimer.cancel();
                }
                
                if (!timerState.isCompleted() && timerState.getElapsedMinutes() > 0) {
                    new AlertDialog.Builder(ActivityTimerActivity_v1.this)
                        .setTitle("Save Progress?")
                        .setMessage("Your progress will be saved. You can resume later from the tasks screen.")
                        .setPositiveButton("Save & Exit", (dialog, which) -> {
                            savePartialProgress();
                            Toast.makeText(ActivityTimerActivity_v1.this, "Progress saved", Toast.LENGTH_SHORT).show();
                            setEnabled(false);
                            ActivityTimerActivity_v1.this.finish();
                        })
                        .setNegativeButton("Discard", (dialog, which) -> {
                            setEnabled(false);
                            ActivityTimerActivity_v1.this.finish();
                        })
                        .show();
                } else {
                    setEnabled(false);
                    ActivityTimerActivity_v1.this.finish();
                }
            }
        });
    }
    
    /**
     * V1 - Initialize UI components
     */
    private void setupViews() {
        tvActivityName = findViewById(R.id.tv_activity_name_v1);
        tvDurationLabel = findViewById(R.id.tv_duration_label_v1);
        tvTimerDisplay = findViewById(R.id.tv_timer_display_v1);
        btnPause = findViewById(R.id.btn_pause_v1);
        btnResume = findViewById(R.id.btn_resume_v1);
        btnStop = findViewById(R.id.btn_stop_v1);
        btnBack = findViewById(R.id.btn_back_v1);
        
        // Set task info
        tvActivityName.setText(taskName);
        tvDurationLabel.setText("Duration: " + totalMinutes + " minutes");
        
        // Button listeners
        btnPause.setOnClickListener(v -> onPauseClicked());
        btnResume.setOnClickListener(v -> onResumeClicked());
        btnStop.setOnClickListener(v -> onStopClicked());
        btnBack.setOnClickListener(v -> onBackPressed());
    }
    
    /**
     * V1 - Start new timer from beginning
     */
    private void startNewTimer() {
        timerState = new TimerState_v1(taskId, totalMinutes, 0);
        startTimer(totalMinutes * 60 * 1000L); // Convert to milliseconds
    }
    
    /**
     * V1 - Show dialog to resume or restart timer
     */
    private void showResumeDialog() {
        int remaining = timerState.getRemainingMinutes();
        
        new AlertDialog.Builder(this)
            .setTitle("Resume Timer?")
            .setMessage("You have " + remaining + " minutes remaining from your last session.\n\nResume or restart?")
            .setPositiveButton("Resume", (dialog, which) -> {
                startTimer(remaining * 60 * 1000L);
            })
            .setNegativeButton("Restart", (dialog, which) -> {
                startNewTimer();
            })
            .setCancelable(false)
            .show();
    }
    
    /**
     * V1 - Start countdown timer
     */
    private void startTimer(long milliseconds) {
        millisRemaining = milliseconds;
        
        countDownTimer = new CountDownTimer(milliseconds, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                millisRemaining = millisUntilFinished;
                updateTimerDisplay(millisUntilFinished);
                
                // Update elapsed time in state
                long totalMillis = totalMinutes * 60 * 1000L;
                int elapsedMinutes = (int) ((totalMillis - millisUntilFinished) / 60000);
                timerState.setElapsedMinutes(elapsedMinutes);
            }
            
            @Override
            public void onFinish() {
                tvTimerDisplay.setText("00:00");
                onTimerComplete();
            }
        }.start();
        
        btnPause.setVisibility(View.VISIBLE);
        btnResume.setVisibility(View.GONE);
        btnStop.setVisibility(View.VISIBLE);
        isPaused = false;
    }
    
    /**
     * V1 - Update timer display TextView
     */
    private void updateTimerDisplay(long millisUntilFinished) {
        int minutes = (int) (millisUntilFinished / 1000) / 60;
        int seconds = (int) (millisUntilFinished / 1000) % 60;
        
        String timeString = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
        tvTimerDisplay.setText(timeString);
    }
    
    /**
     * V1 - Pause button handler
     */
    private void onPauseClicked() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        
        isPaused = true;
        btnPause.setVisibility(View.GONE);
        btnResume.setVisibility(View.VISIBLE);
        
        // Save partial progress
        savePartialProgress();
        
        Toast.makeText(this, "Timer paused", Toast.LENGTH_SHORT).show();
    }
    
    /**
     * V1 - Resume button handler
     */
    private void onResumeClicked() {
        startTimer(millisRemaining);
        Toast.makeText(this, "Timer resumed", Toast.LENGTH_SHORT).show();
    }
    
    /**
     * V1 - Stop button handler (manual completion)
     */
    private void onStopClicked() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        
        // Ask for confirmation
        new AlertDialog.Builder(this)
            .setTitle("Mark as Complete?")
            .setMessage("Are you sure you want to mark this activity as complete?")
            .setPositiveButton("Yes", (dialog, which) -> {
                markTaskComplete();
            })
            .setNegativeButton("Cancel", (dialog, which) -> {
                // Resume if they cancel
                if (isPaused) {
                    // Stay paused
                } else {
                    startTimer(millisRemaining);
                }
            })
            .show();
    }
    
    /**
     * V1 - Timer completed naturally (countdown reached 0:00)
     */
    private void onTimerComplete() {
        markTaskComplete();
    }
    
    /**
     * V1 - Mark task as FINISHED in database
     */
    private void markTaskComplete() {
        AppDatabase.getDatabaseExecutor().execute(() -> {
            timerState.setCompleted(true);
            
            DailyLog log = new DailyLog(
                taskId,
                DateUtils.getToday(),
                TaskStatus.FINISHED,
                new Date(),
                "Completed via timer: " + timerState.getElapsedMinutes() + " of " + totalMinutes + " minutes"
            );
            
            // Check if log already exists (from partial progress saves)
            DailyLog existingLog = db.dailyLogDao().getLogByTaskAndDate(taskId, DateUtils.getToday());
            
            if (existingLog != null) {
                existingLog.setStatus(TaskStatus.FINISHED);
                existingLog.setCompletedAt(new Date());
                existingLog.setNotes("Completed via timer");
                db.dailyLogDao().update(existingLog);
            } else {
                db.dailyLogDao().insert(log);
            }
            
            runOnUiThread(() -> {
                Toast.makeText(this, taskName + " completed! Great work!", Toast.LENGTH_LONG).show();
                finish(); // Return to TasksActivity
            });
        });
    }
    
    /**
     * V1 - Save partial progress to database
     * Stores TimerState as JSON in DailyLog.notes
     */
    private void savePartialProgress() {
        AppDatabase.getDatabaseExecutor().execute(() -> {
            timerState.setPausedAtTimestamp(System.currentTimeMillis());
            
            // Check if log already exists
            DailyLog existingLog = db.dailyLogDao().getLogByTaskAndDate(taskId, DateUtils.getToday());
            
            if (existingLog != null) {
                // Update existing log
                existingLog.setNotes(timerState.toJson());
                db.dailyLogDao().update(existingLog);
            } else {
                // Create new log with PENDING status
                DailyLog log = new DailyLog(
                    taskId,
                    DateUtils.getToday(),
                    TaskStatus.PENDING,
                    null,
                    timerState.toJson()
                );
                db.dailyLogDao().insert(log);
            }
        });
    }
    
    /**
     * V1 - Clean up timer on activity destroy
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
    
    /**
     * V1 - Save progress if activity pauses (app goes to background)
     */
    @Override
    protected void onPause() {
        super.onPause();
        if (countDownTimer != null && !timerState.isCompleted()) {
            countDownTimer.cancel();
            savePartialProgress();
        }
    }
}
