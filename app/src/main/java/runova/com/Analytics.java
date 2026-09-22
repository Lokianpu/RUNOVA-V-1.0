package runova.com;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import runova.com.data.database.AppDatabase;
import runova.com.data.util.DateUtils;
import runova.com.util.DailyStats_v1;
import runova.com.util.DateLabels_v1;

/**
 * V2 - Analytics screen.
 *
 * Renders the last seven days of completed tasks as a bar chart and reports the
 * weekly completion rate.
 *
 * @version 2.0
 */
public class Analytics extends AppCompatActivity {

    private static final int CHART_DAYS = 7;

    private BarChart weeklyChart;
    private TextView tvGreeting;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_analytics);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main2), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvGreeting = findViewById(R.id.greeting);
        tvGreeting.setText("Analytics");

        setupWeeklyChart();
        loadChart();

        NavigationBar.setup(this);
    }

    private void setupWeeklyChart() {
        weeklyChart = findViewById(R.id.weeklyChart);

        weeklyChart.getDescription().setEnabled(false);
        weeklyChart.setDrawGridBackground(false);
        weeklyChart.setDrawBarShadow(false);
        weeklyChart.setHighlightFullBarEnabled(false);
        weeklyChart.setPinchZoom(false);
        weeklyChart.setDrawValueAboveBar(true);
        weeklyChart.getLegend().setEnabled(false);

        XAxis xAxis = weeklyChart.getXAxis();
        xAxis.setEnabled(true);
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setTextColor(Color.WHITE);

        weeklyChart.getAxisLeft().setEnabled(true);
        weeklyChart.getAxisLeft().setTextColor(Color.WHITE);
        weeklyChart.getAxisRight().setEnabled(false);

        weeklyChart.setNoDataText("No data yet");
        weeklyChart.setNoDataTextColor(Color.WHITE);
        weeklyChart.invalidate();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadChart();
    }

    /** V2 - Load the last seven days and render them */
    private void loadChart() {
        AppDatabase db = AppDatabase.getInstance(this);
        AppDatabase.getDatabaseExecutor().execute(() -> {
            try {
                Map<Long, Integer> counts = DailyStats_v1.completedCountsByDay(db, CHART_DAYS);
                List<Long> keys = DailyStats_v1.dayKeys(CHART_DAYS);

                List<BarEntry> entries = new ArrayList<>();
                List<String> labels = new ArrayList<>();
                int total = 0;

                for (int i = 0; i < keys.size(); i++) {
                    Integer value = counts.get(keys.get(i));
                    int completed = value == null ? 0 : value;
                    total += completed;
                    entries.add(new BarEntry(i, completed));
                    labels.add(DateLabels_v1.weekdayShort(new Date(keys.get(i))));
                }

                final int weekTotal = total;
                runOnUiThread(() -> {
                    tvGreeting.setText("Analytics \u00b7 " + weekTotal + " completed this week");
                    renderChart(entries, labels);
                });

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private void renderChart(List<BarEntry> entries, List<String> labels) {
        BarDataSet dataSet = new BarDataSet(entries, "Completed");
        dataSet.setColor(ContextCompat.getColor(this, R.color.status_success));
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTextSize(10f);

        BarData data = new BarData(dataSet);
        data.setBarWidth(0.6f);

        weeklyChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        weeklyChart.setData(data);
        weeklyChart.invalidate();
    }
}