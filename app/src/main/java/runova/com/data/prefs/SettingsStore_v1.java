package runova.com.data.prefs;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * V1 - Persisted user preferences behind the Settings screen.
 *
 * Backs the reminder switches and the sleep alarm toggle so they survive app restarts.
 *
 * @version 1.0
 */
public class SettingsStore_v1 {

    private static final String PREFS_NAME = "runova_settings";

    public static final String KEY_MEAL_REMINDER = "reminder_meal";
    public static final String KEY_WATER_REMINDER = "reminder_water";
    public static final String KEY_WORKOUT_REMINDER = "reminder_workout";
    public static final String KEY_SLEEP_ALARM = "alarm_sleep";
    public static final String KEY_DARK_MODE = "appearance_dark";

    private final SharedPreferences prefs;

    public SettingsStore_v1(Context context) {
        this.prefs = context.getApplicationContext()
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    /** Read a switch state, falling back to the supplied default. */
    public boolean isEnabled(String key, boolean defaultValue) {
        return prefs.getBoolean(key, defaultValue);
    }

    /** Persist a switch state. */
    public void setEnabled(String key, boolean value) {
        prefs.edit().putBoolean(key, value).apply();
    }
}
