package runova.com;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.switchmaterial.SwitchMaterial;

import runova.com.data.prefs.SettingsStore_v1;
import runova.com.notify.AlarmScheduler_v1;
import runova.com.notify.NotificationHelper_v1;

/**
 * V2 - Settings screen.
 *
 * Wires the reminder switches and the sleep alarm toggle to real alarms.
 *
 * @version 2.0
 */
public class Settings extends AppCompatActivity {

    private static final int REQUEST_NOTIFICATIONS = 9101;

    private SettingsStore_v1 store;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_settings);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main6), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        store = new SettingsStore_v1(this);
        NotificationHelper_v1.ensureChannels(this);

        setupSwitch(R.id.mealSwitch, SettingsStore_v1.KEY_MEAL_REMINDER, true);
        setupSwitch(R.id.waterSwitch, SettingsStore_v1.KEY_WATER_REMINDER, true);
        setupSwitch(R.id.workoutSwitch, SettingsStore_v1.KEY_WORKOUT_REMINDER, true);
        setupSleepAlarm();
        setupDarkMode();

        NavigationBar.setup(this);
    }

    /** V2 - Bind a reminder switch to the stored preference and the alarm schedule */
    private void setupSwitch(int viewId, String key, boolean defaultValue) {
        SwitchMaterial toggle = findViewById(viewId);
        if (toggle == null) {
            return;
        }
        toggle.setChecked(store.isEnabled(key, defaultValue));
        toggle.setOnCheckedChangeListener((buttonView, isChecked) -> {
            store.setEnabled(key, isChecked);
            if (isChecked) {
                requestNotificationPermissionIfNeeded();
            }
            AlarmScheduler_v1.applySettings(this);
            Toast.makeText(this,
                (isChecked ? "Enabled: " : "Disabled: ") + buttonView.getText(),
                Toast.LENGTH_SHORT).show();
        });
    }

    /** V2 - Sleep alarm toggle, reusing the reminder switch pattern */
    private void setupSleepAlarm() {
        SwitchMaterial toggle = findViewById(R.id.sleepSwitch);
        if (toggle == null) {
            return;
        }
        toggle.setChecked(store.isEnabled(SettingsStore_v1.KEY_SLEEP_ALARM, false));
        toggle.setOnCheckedChangeListener((buttonView, isChecked) -> {
            store.setEnabled(SettingsStore_v1.KEY_SLEEP_ALARM, isChecked);
            if (isChecked) {
                requestNotificationPermissionIfNeeded();
                if (!AlarmScheduler_v1.canScheduleExact(this)) {
                    Toast.makeText(this,
                        "Exact alarms are not permitted. Reminders will arrive slightly late.",
                        Toast.LENGTH_LONG).show();
                }
            }
            AlarmScheduler_v1.applySettings(this);
            Toast.makeText(this,
                isChecked ? "Sleep alarm scheduled for 10:00 PM" : "Sleep alarm cancelled",
                Toast.LENGTH_SHORT).show();
        });
    }

    /** V2 - Appearance switch, stored for later use */
    private void setupDarkMode() {
        SwitchMaterial toggle = findViewById(R.id.darkModeSwitch);
        if (toggle == null) {
            return;
        }
        toggle.setChecked(store.isEnabled(SettingsStore_v1.KEY_DARK_MODE, false));
        toggle.setOnCheckedChangeListener((buttonView, isChecked) -> {
            store.setEnabled(SettingsStore_v1.KEY_DARK_MODE, isChecked);
            Toast.makeText(this,
                "Runova always uses the night palette. Preference saved.",
                Toast.LENGTH_SHORT).show();
        });
    }

    /** V3 - Request notification permission before the first reminder is scheduled */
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
}
