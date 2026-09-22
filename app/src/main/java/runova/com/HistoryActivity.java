package runova.com;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

import runova.com.data.database.AppDatabase;
import runova.com.data.model.HistorySummary;
import runova.com.data.model.TaskWithLog;

/**
 * V2 - History screen showing past 3 weeks task performance
 * Displays summary stats and detailed task list with auto-cleanup
 * 
 * @version 2.0
 */
public class HistoryActivity extends AppCompatActivity {
    
    private AppDatabase db;
    
    // Summary views
    private TextView tvPerformance;
    private TextView tvCompletedCount;
    private TextView tvPendingCount;
    private TextView tvMissedCount;
    
    // History list
    private RecyclerView rvHistory;
    private TextView tvHistoryEmpty;
    private HistoryAdapter historyAdapter;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        
        db = AppDatabase.getInstance(this);
        
        setupViews();
        loadHistoryData();
        cleanupOldData();
    }
    
    private void setupViews() {
        // Back button
        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());
        
        // Summary views
        tvPerformance = findViewById(R.id.tvPerformance);
        tvCompletedCount = findViewById(R.id.tvCompletedCount);
        tvPendingCount = findViewById(R.id.tvPendingCount);
        tvMissedCount = findViewById(R.id.tvMissedCount);
        
        // History list
        rvHistory = findViewById(R.id.rvHistory);
        tvHistoryEmpty = findViewById(R.id.tvHistoryEmpty);
        
        historyAdapter = new HistoryAdapter(this);
        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        rvHistory.setAdapter(historyAdapter);
    }
    
    private void loadHistoryData() {
        // Calculate date range (last 3 weeks = 21 days)
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date today = cal.getTime();
        
        cal.add(Calendar.DAY_OF_YEAR, -21);
        Date threeWeeksAgo = cal.getTime();
        
        AppDatabase.getDatabaseExecutor().execute(() -> {
            // Get summary
            HistorySummary summary = db.dailyLogDao().getHistorySummary(threeWeeksAgo, today);
            
            // Get all history tasks
            List<TaskWithLog> historyTasks = db.dailyLogDao()
                .getHistoryTasksWithLog(threeWeeksAgo, today);
            
            runOnUiThread(() -> {
                // Update summary
                if (summary != null) {
                    tvPerformance.setText(summary.getPerformancePercent() + "%");
                    tvCompletedCount.setText(String.valueOf(summary.completed));
                    tvPendingCount.setText(String.valueOf(summary.pending));
                    tvMissedCount.setText(String.valueOf(summary.missed));
                } else {
                    tvPerformance.setText("0%");
                    tvCompletedCount.setText("0");
                    tvPendingCount.setText("0");
                    tvMissedCount.setText("0");
                }
                
                // Update history list
                if (historyTasks == null || historyTasks.isEmpty()) {
                    rvHistory.setVisibility(View.GONE);
                    tvHistoryEmpty.setVisibility(View.VISIBLE);
                } else {
                    rvHistory.setVisibility(View.VISIBLE);
                    tvHistoryEmpty.setVisibility(View.GONE);
                    historyAdapter.setTasks(historyTasks);
                }
            });
        });
    }
    
    private void cleanupOldData() {
        // Delete logs older than 3 weeks
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -21);
        Date cutoffDate = cal.getTime();
        
        AppDatabase.getDatabaseExecutor().execute(() -> {
            int deletedCount = db.dailyLogDao().deleteOldLogs(cutoffDate);
            if (deletedCount > 0) {
                android.util.Log.d("HistoryActivity", 
                    "Cleaned up " + deletedCount + " old log entries");
            }
        });
    }
}
