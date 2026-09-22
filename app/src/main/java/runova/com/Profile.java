package runova.com;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import runova.com.data.database.AppDatabase;
import runova.com.data.entity.DailyLog;
import runova.com.data.entity.User;
import runova.com.data.model.TaskStatus;
import runova.com.data.model.TaskType;
import runova.com.data.model.TaskWithLog;
import runova.com.data.util.DateUtils;
import runova.com.util.TodayBoardResolver_v1;

/**
 * V2 - Profile screen.
 *
 * Shows the stored user's details plus derived activity figures: completed
 * training sessions this week and the current day streak.
 *
 * @version 2.0
 */
public class Profile extends AppCompatActivity {

    private static final int STREAK_LOOKBACK_DAYS = 60;

    private AppDatabase db;

    private TextView tvName;
    private TextView tvLevel;
    private TextView tvHeight;
    private TextView tvWeight;
    private TextView tvSessions;
    private TextView tvStreak;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main5), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = AppDatabase.getInstance(this);

        setupViews();

        CardView cardHistory = findViewById(R.id.cardHistory);
        cardHistory.setOnClickListener(v ->
            startActivity(new Intent(Profile.this, HistoryActivity.class)));

        loadProfile();

        NavigationBar.setup(this);
    }

    private void setupViews() {
        tvName = findViewById(R.id.tvProfileName);
        tvLevel = findViewById(R.id.tvProfileLevel);
        tvHeight = findViewById(R.id.tvProfileHeight);
        tvWeight = findViewById(R.id.tvProfileWeight);
        tvSessions = findViewById(R.id.tvProfileSessions);
        tvStreak = findViewById(R.id.tvProfileStreak);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProfile();
    }

    /** V2 - Load the stored profile and the derived activity figures */
    private void loadProfile() {
        AppDatabase.getDatabaseExecutor().execute(() -> {
            try {
                User user = db.userDao().getUser();
                int sessions = completedTrainingSessionsThisWeek();
                int streak = currentDayStreak();

                runOnUiThread(() -> {
                    if (user != null) {
                        String first = user.getFirstName() != null ? user.getFirstName() : "";
                        String last = user.getLastName() != null ? user.getLastName() : "";
                        String full = (first + " " + last).trim();
                        tvName.setText(full.isEmpty() ? "Runner" : full);
                        tvLevel.setText(TodayBoardResolver_v1.levelLabel(user.getLevel()));
                        tvHeight.setText(String.valueOf(user.getHeightCm()));
                        tvWeight.setText(String.valueOf(user.getWeightKg()));
                    } else {
                        tvName.setText("Runner");
                        tvLevel.setText("Not set");
                        tvHeight.setText("0");
                        tvWeight.setText("0");
                    }
                    tvSessions.setText(String.valueOf(sessions));
                    tvStreak.setText(String.valueOf(streak));
                });

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    /** Completed running or strength sessions since the start of this week */
    private int completedTrainingSessionsThisWeek() {
        List<TaskWithLog> tasks = db.dailyLogDao()
            .getHistoryTasksWithLog(DateUtils.getWeekStart(), DateUtils.getWeekEnd());
        if (tasks == null) {
            return 0;
        }
        int count = 0;
        for (TaskWithLog task : tasks) {
            boolean isTraining = task.type == TaskType.EXERCISE
                || task.type == TaskType.STRENGTH
                || task.type == TaskType.WORKOUT;
            if (isTraining && task.status == TaskStatus.FINISHED) {
                count++;
            }
        }
        return count;
    }

    /** Consecutive days ending today or yesterday with at least one completed task */
    private int currentDayStreak() {
        Calendar start = Calendar.getInstance();
        start.add(Calendar.DAY_OF_YEAR, -(STREAK_LOOKBACK_DAYS - 1));
        Date from = DateUtils.normalizeToMidnight(start.getTime());
        Date to = DateUtils.getToday();

        List<DailyLog> logs = db.dailyLogDao().getLogsByDateRange(from, to);
        if (logs == null || logs.isEmpty()) {
            return 0;
        }

        Set<Long> completedDays = new HashSet<>();
        for (DailyLog log : logs) {
            if (log.getStatus() == TaskStatus.FINISHED) {
                completedDays.add(DateUtils.normalizeToMidnight(log.getDate()).getTime());
            }
        }

        long cursor = DateUtils.getToday().getTime();
        long oneDay = 24L * 60L * 60L * 1000L;
        int streak = 0;

        // Allow the streak to start from yesterday when today has no completion yet
        if (!completedDays.contains(cursor)) {
            cursor -= oneDay;
        }
        while (completedDays.contains(cursor)) {
            streak++;
            cursor -= oneDay;
        }
        return streak;
    }
}