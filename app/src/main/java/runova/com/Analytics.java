package runova.com;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.github.mikephil.charting.charts.BarChart;

public class Analytics extends AppCompatActivity {

    private BarChart weeklyChart;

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

        setupWeeklyChart();
        NavigationBar.setup(this);
    }

    private void setupWeeklyChart() {
        weeklyChart = findViewById(R.id.weeklyChart);
        
        // Basic chart configuration (matching MainActivity pattern)
        weeklyChart.getDescription().setEnabled(false);
        weeklyChart.setDrawGridBackground(false);
        weeklyChart.setDrawBarShadow(false);
        weeklyChart.setHighlightFullBarEnabled(false);
        weeklyChart.setPinchZoom(false);
        weeklyChart.setDrawValueAboveBar(true);
        
        // Remove legend
        weeklyChart.getLegend().setEnabled(false);
        
        // Set axis properties
        weeklyChart.getXAxis().setEnabled(true);
        weeklyChart.getAxisLeft().setEnabled(true);
        weeklyChart.getAxisRight().setEnabled(false);
        
        // Set initial empty state
        weeklyChart.setNoDataText("No data available");
        weeklyChart.invalidate();
    }
}