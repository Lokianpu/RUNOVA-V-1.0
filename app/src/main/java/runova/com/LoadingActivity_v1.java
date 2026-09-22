package runova.com;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

import runova.com.data.database.AppDatabase;
import runova.com.data.entity.Routine;
import runova.com.data.entity.User;
import runova.com.notify.AlarmScheduler_v1;
import runova.com.notify.NotificationHelper_v1;
import runova.com.util.RoutineGenerator_v1;
import runova.com.util.TodayBoardResolver_v1;

/**
 * V1 - Loading Activity for onboarding flow
 * Performs database operations in background:
 * - Insert user
 * - Generate default routines if needed
 * - Wait minimum 2 seconds
 * - Navigate to MainActivity
 * 
 * @version 1.0
 */
public class LoadingActivity_v1 extends AppCompatActivity {
    
    private static final String TAG = "LoadingActivity_v1";
    private static final long MIN_LOADING_TIME_MS = 2000; // 2 seconds minimum
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loading_v1);
        
        // Get User object from Intent
        User user = (User) getIntent().getSerializableExtra("user");
        
        if (user == null) {
            // Error handling: no user data
            Log.e(TAG, "Error: User data missing from Intent");
            Toast.makeText(this, "Error: User data missing", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        // Start background processing
        TextView tvLoadingMessage = findViewById(R.id.tvLoadingMessage);
        if (tvLoadingMessage != null) {
            tvLoadingMessage.setText("Preparing your "
                + TodayBoardResolver_v1.levelLabel(user.getLevel()) + " routine");
        }

        performSetup(user);
    }
    
    /**
     * Perform database setup and routine generation in background
     * Uses ExecutorService for off-main-thread operations
     * 
     * @param user User object to insert
     */
    private void performSetup(User user) {
        long startTime = System.currentTimeMillis();

        AppDatabase db = AppDatabase.getInstance(this);

        AppDatabase.getDatabaseExecutor().execute(() -> {
            try {
                // 1. Keep a single user row: re-onboarding replaces the previous profile
                //    so the routine always matches the level the user just picked.
                db.userDao().deleteAll();

                Log.d(TAG, "Inserting user into database...");
                long userId = db.userDao().insert(user);
                user.setId(userId);
                Log.d(TAG, "User inserted with ID: " + userId);

                // 2. Self-heal the routine for this level
                Log.d(TAG, "Ensuring routine exists for level " + user.getLevel());
                RoutineGenerator_v1.ensureRoutineForLevel(db, user.getLevel());
                Log.d(TAG, "Routine ready for level " + user.getLevel());

                // 3. Prepare reminder channels and alarms for the new user
                NotificationHelper_v1.ensureChannels(this);
                AlarmScheduler_v1.applySettings(this);

                // 4. Ensure minimum loading time of 2 seconds
                long elapsed = System.currentTimeMillis() - startTime;
                if (elapsed < MIN_LOADING_TIME_MS) {
                    long remainingTime = MIN_LOADING_TIME_MS - elapsed;
                    Log.d(TAG, "Waiting additional " + remainingTime + "ms to meet minimum loading time");
                    Thread.sleep(remainingTime);
                }

                // 5. Navigate to MainActivity on UI thread
                runOnUiThread(() -> {
                    Log.d(TAG, "Setup complete. Navigating to MainActivity");
                    Intent intent = new Intent(LoadingActivity_v1.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                });

            } catch (InterruptedException e) {
                Log.e(TAG, "Thread interrupted during setup", e);
                runOnUiThread(() -> {
                    Toast.makeText(LoadingActivity_v1.this,
                        "Setup interrupted. Please try again.", Toast.LENGTH_LONG).show();
                    finish();
                });

            } catch (Exception e) {
                Log.e(TAG, "Error during setup", e);
                runOnUiThread(() -> {
                    Toast.makeText(LoadingActivity_v1.this,
                        "Setup failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    finish();
                });
            }
        });
    }
    
    @Override
    public void onBackPressed() {
        // Disable back button during loading to prevent interruption
        // User must wait for setup to complete
    }
}
