package runova.com;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.splashscreen.SplashScreen;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import runova.com.data.database.AppDatabase;
import runova.com.data.entity.User;
import runova.com.data.model.TaskStatus;
import runova.com.data.util.DateUtils;
import runova.com.notify.AlarmScheduler_v1;
import runova.com.notify.NotificationHelper_v1;
import runova.com.util.CategoryProgress_v1;
import runova.com.util.DateLabels_v1;
import runova.com.util.TaskIcon_v1;
import runova.com.util.TodayBoardResolver_v1;

/**
 * V2 - Home dashboard.
 *
 * Reads the resolved daily board and fills the greeting, the calendar, the
 * three-bar category progress chart, the status counters and the next-task card.
 * The "view all" button opens the weekly plan.
 *
 * @version 2.1
 */
public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_NOTIFICATIONS = 9001;

    private BarChart barChart;
    private AppDatabase db;

    private TextView tvGreeting;
    private TextView tvSelectedDate;
    private TextView tvMissed;
    private TextView tvPending;
    private TextView tvCompleted;
    private TextView tvNextTaskName;
    private TextView tvNextDuration;
    private TextView tvNextLevel;
    private ImageView ivNextTaskIcon;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SplashScreen.installSplashScreen(this);
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        db = AppDatabase.getInstance(this);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setupViews();
        setupBarChart();
        setupCalendar();
        setupViewAllButton();

        checkUserAndRedirectIfNeeded();
        loadBoard();

        NotificationHelper_v1.ensureChannels(this);
        AlarmScheduler_v1.applySettings(this);
        requestNotificationPermissionIfNeeded();

        NavigationBar.setup(this);
    }

    /** V2 - Bind dashboard views */
    private void setupViews() {
        tvGreeting = findViewById(R.id.greetings);
        tvSelectedDate = findViewById(R.id.tvSelectedDate);
        tvMissed = findViewById(R.id.missed);
        tvPending = findViewById(R.id.pending);
        tvCompleted = findViewById(R.id.completed);
        tvNextTaskName = findViewById(R.id.tvNextTaskName);
        tvNextDuration = findViewById(R.id.duration);
        tvNextLevel = findViewById(R.id.level);
        ivNextTaskIcon = findViewById(R.id.imageView);
    }

    /** V2 - Setup the "view all" button to open the Targets board */
    private void setupViewAllButton() {
        android.widget.Button viewAllBtn = findViewById(R.id.button);
        if (viewAllBtn != null) {
            viewAllBtn.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, Targets.class);
                startActivity(intent);
            });
        }
    }

    private void setupBarChart() {
        barChart = findViewById(R.id.barcharts);

        barChart.getDescription().setEnabled(false);
        barChart.setDrawGridBackground(false);
        barChart.setDrawBarShadow(false);
        barChart.setHighlightFullBarEnabled(false);
        barChart.setPinchZoom(false);
        barChart.setDoubleTapToZoomEnabled(false);
        barChart.setDrawValueAboveBar(true);
        barChart.getLegend().setEnabled(false);

        // V3 - Three category bars for today: Activity, Food & Water, Sleep.
        // Left axis is disabled so the narrow card keeps its full width for the
        // bars; completion percentages are printed above each bar instead.
        barChart.getAxisLeft().setEnabled(false);
        barChart.getAxisRight().setEnabled(false);

        XAxis xAxis = barChart.getXAxis();
        xAxis.setEnabled(true);
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setTextColor(Color.WHITE);
        xAxis.setTextSize(9f);
        xAxis.setDrawAxisLine(false);
        xAxis.setDrawGridLines(false);
        xAxis.setCenterAxisLabels(true);
        xAxis.setAxisMinimum(-0.5f);
        xAxis.setAxisMaximum(2.5f);

        barChart.setNoDataText("No data yet");
        barChart.setNoDataTextColor(Color.WHITE);
        barChart.invalidate();
    }

    /** V2 - Build the two week calendar grid */
    private void setupCalendar() {
        Calendar calendar = Calendar.getInstance();

        tvSelectedDate.setText(DateLabels_v1.dayAndDate(calendar.getTime()));

        LinearLayout headerRow = findViewById(R.id.headerRow);
        headerRow.removeAllViews();
        String[] dayNames = {"S", "M", "T", "W", "T", "F", "S"};
        for (String day : dayNames) {
            TextView tv = new TextView(this);
            tv.setText(day);
            tv.setTextColor(0xFFFFFFFF);
            tv.setTextSize(14);
            tv.setGravity(Gravity.CENTER);
            tv.setTypeface(null, android.graphics.Typeface.BOLD);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            headerRow.addView(tv, params);
        }

        List<CalendarDate> dates = new ArrayList<>();
        int todayDay = calendar.get(Calendar.DAY_OF_MONTH);
        int todayMonth = calendar.get(Calendar.MONTH);
        int todayYear = calendar.get(Calendar.YEAR);

        calendar.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY);

        for (int i = 0; i < 14; i++) {
            int day = calendar.get(Calendar.DAY_OF_MONTH);
            int month = calendar.get(Calendar.MONTH);
            int year = calendar.get(Calendar.YEAR);
            boolean isToday = (day == todayDay && month == todayMonth && year == todayYear);
            dates.add(new CalendarDate(day, isToday));
            calendar.add(Calendar.DAY_OF_MONTH, 1);
        }

        RecyclerView rvDates = findViewById(R.id.rvDates);
        rvDates.setLayoutManager(new GridLayoutManager(this, 7));
        rvDates.setAdapter(new CalendarAdapter(dates));
    }

    @Override
    protected void onResume() {
        super.onResume();
        setupCalendar();
        loadBoard();
    }

    /** V2 - Load today's board, the status counters and the category chart data */
    private void loadBoard() {
        AppDatabase.getDatabaseExecutor().execute(() -> {
            try {
                User user = db.userDao().getUser();
                TodayBoard_v1 board = TodayBoardResolver_v1.resolveToday(db, new Date());
                List<Integer> categoryProgress = CategoryProgress_v1.todayPercentages(board);

                runOnUiThread(() -> {
                    String name = user != null && user.getFirstName() != null
                        && !user.getFirstName().isEmpty() ? user.getFirstName() : "there";
                    tvGreeting.setText("Hello " + name + "!");

                    if (board == null) {
                        tvMissed.setText("0");
                        tvPending.setText("0");
                        tvCompleted.setText("0");
                        tvNextTaskName.setText("No routine yet");
                        tvNextDuration.setText("Complete the questionnaire");
                        tvNextLevel.setText("Level: not set");
                        renderCategoryChart(categoryProgress);
                        return;
                    }

                    tvMissed.setText(String.valueOf(board.getMissedCount()));
                    tvPending.setText(String.valueOf(board.getPendingCount()));
                    tvCompleted.setText(String.valueOf(board.getCompletedCount()));
                    tvNextLevel.setText("Level: " + board.getLevelLabel());
                    tvSelectedDate.setText(board.getDateLabel());

                    TaskCardItem_v1 next = firstPending(board);
                    if (next != null) {
                        tvNextTaskName.setText(next.getTaskName());
                        ivNextTaskIcon.setImageResource(TaskIcon_v1.forType(next.getTaskType()));
                        tvNextDuration.setText(next.getDurationMinutes() > 0
                            ? "Duration: " + next.getDurationMinutes() + " min"
                            : "No duration");
                    } else {
                        tvNextTaskName.setText("All done for today");
                        ivNextTaskIcon.setImageResource(R.drawable.ic_check_circle);
                        tvNextDuration.setText(board.getSummaryLine());
                    }

                    renderCategoryChart(categoryProgress);
                });

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    /** First task still pending today, or null when the day is finished. */
    private TaskCardItem_v1 firstPending(TodayBoard_v1 board) {
        if (board == null) {
            return null;
        }
        for (TaskSection_v1 section : board.getSections()) {
            for (TaskCardItem_v1 card : section.getTasks()) {
                if (card.getStatus() == TaskStatus.PENDING) {
                    return card;
                }
            }
        }
        return null;
    }

    /** V3 - Render today's three category bars: Activity, Food & Water, Sleep */
    private void renderCategoryChart(List<Integer> percentages) {
        List<BarEntry> entries = new ArrayList<>();
        for (int i = 0; i < CategoryProgress_v1.BUCKET_COUNT; i++) {
            int value = percentages != null && i < percentages.size()
                ? percentages.get(i) : 0;
            entries.add(new BarEntry(i, value));
        }

        BarDataSet dataSet = new BarDataSet(entries, "Today");
        dataSet.setColor(ContextCompat.getColor(this, R.color.status_success));
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTextSize(9f);
        dataSet.setFormLineWidth(0f);

        BarData data = new BarData(dataSet);
        data.setBarWidth(0.55f);
        data.setValueFormatter(new PercentValueFormatter());

        barChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(
            new String[]{"Activity", "Food & Water", "Sleep"}));
        barChart.setData(data);
        barChart.invalidate();
    }

    /** V3 - Prints bar values with a percent suffix. */
    private static class PercentValueFormatter extends ValueFormatter {
        @Override
        public String getBarLabel(BarEntry barEntry) {
            return Math.round(barEntry.getY()) + "%";
        }
    }

    /** V3 - Ask for notification permission so reminders and the sleep alarm can post */
    private void requestNotificationPermissionIfNeeded() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                this,
                new String[]{Manifest.permission.POST_NOTIFICATIONS},
                REQUEST_NOTIFICATIONS
            );
        }
    }

    /** V2 - Redirect to onboarding when no user profile exists yet */
    private void checkUserAndRedirectIfNeeded() {
        AppDatabase.getDatabaseExecutor().execute(() -> {
            User user = db.userDao().getUser();
            if (user == null) {
                runOnUiThread(() -> {
                    Intent intent = new Intent(MainActivity.this, SignInActivity_v1.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                });
            }
        });
    }
}