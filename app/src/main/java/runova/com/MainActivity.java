package runova.com;

import android.content.Intent;
import android.os.Bundle;

import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.mikephil.charting.charts.BarChart;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import runova.com.data.database.AppDatabase;
import runova.com.data.entity.User;

public class MainActivity extends AppCompatActivity {

    private BarChart barChart;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE , d MMMM yyyy", Locale.ENGLISH);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        
        // V2 - Check if user exists, redirect to onboarding if not
        checkUserAndRedirectIfNeeded();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize BarChart
        setupBarChart();
        
        // Initialize Calendar
        setupCalendar();
        
        // V1 - Wire "view all" button to TasksActivity_v1
        setupViewAllButton();

        NavigationBar.setup(this);
    }
    
    /**
     * V1 - Setup "view all" button to navigate to TasksActivity_v1
     */
    private void setupViewAllButton() {
        android.widget.Button viewAllBtn = findViewById(R.id.button);
        if (viewAllBtn != null) {
            viewAllBtn.setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(MainActivity.this, TasksActivity_v1.class);
                startActivity(intent);
            });
        }
    }

    private void setupBarChart() {
        barChart = findViewById(R.id.barcharts);
        
        // Basic chart configuration
        barChart.getDescription().setEnabled(false);
        barChart.setDrawGridBackground(false);
        barChart.setDrawBarShadow(false);
        barChart.setHighlightFullBarEnabled(false);
        barChart.setPinchZoom(false);
        barChart.setDrawValueAboveBar(true);
        
        // Remove legend
        barChart.getLegend().setEnabled(false);
        
        // Set axis properties
        barChart.getXAxis().setEnabled(true);
        barChart.getAxisLeft().setEnabled(true);
        barChart.getAxisRight().setEnabled(false);
        
        // Set initial empty state
        barChart.setNoDataText("No data available");
        barChart.invalidate();
    }
    
    private void setupCalendar() {
        Calendar calendar = Calendar.getInstance();
        
        // 1. Set date header - "Friday , 5 September 2026"
        TextView tvSelectedDate = findViewById(R.id.tvSelectedDate);
        tvSelectedDate.setText(dateFormat.format(calendar.getTime()));
        
        // 2. Set day headers (S M T W T F S)
        LinearLayout headerRow = findViewById(R.id.headerRow);
        headerRow.removeAllViews(); // Clear existing views on refresh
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
        
        // 3. Generate 14 dates (current week + next week)
        List<CalendarDate> dates = new ArrayList<>();
        int todayDay = calendar.get(Calendar.DAY_OF_MONTH);
        int todayMonth = calendar.get(Calendar.MONTH);
        int todayYear = calendar.get(Calendar.YEAR);
        
        // Move to Sunday of current week
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY);
        
        // Add 14 dates (2 weeks)
        for (int i = 0; i < 14; i++) {
            int day = calendar.get(Calendar.DAY_OF_MONTH);
            int month = calendar.get(Calendar.MONTH);
            int year = calendar.get(Calendar.YEAR);
            
            // Check if this date is today
            boolean isToday = (day == todayDay && month == todayMonth && year == todayYear);
            dates.add(new CalendarDate(day, isToday));
            calendar.add(Calendar.DAY_OF_MONTH, 1);
        }
        
        // 4. Setup RecyclerView
        RecyclerView rvDates = findViewById(R.id.rvDates);
        rvDates.setLayoutManager(new GridLayoutManager(this, 7));
        rvDates.setAdapter(new CalendarAdapter(dates));
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Refresh calendar when app comes to foreground
        // This ensures date updates when user reopens app next day
        setupCalendar();
    }
    
    /**
     * V2 - Check if user exists in database
     * Redirect to SignInActivity_v1 if no user found (first launch)
     */
    private void checkUserAndRedirectIfNeeded() {
        AppDatabase db = AppDatabase.getInstance(this);
        AppDatabase.getDatabaseExecutor().execute(() -> {
            User user = db.userDao().getUser();
            
            if (user == null) {
                // No user exists, redirect to onboarding flow
                runOnUiThread(() -> {
                    Intent intent = new Intent(MainActivity.this, SignInActivity_v1.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                });
            }
            // If user exists, continue normally (already on MainActivity)
        });
    }
}