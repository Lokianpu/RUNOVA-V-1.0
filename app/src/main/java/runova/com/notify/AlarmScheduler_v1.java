package runova.com.notify;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import java.util.Calendar;

import runova.com.data.prefs.SettingsStore_v1;

/**
 * V1 - Daily reminder scheduling through AlarmManager.
 *
 * Each reminder is a repeating daily alarm: the receiver re-arms the next
 * occurrence after firing, which keeps the schedule alive across reboots and
 * app restarts without a background service.
 *
 * @version 1.0
 */
public class AlarmScheduler_v1 {

    public static final int REQUEST_MEAL = 1001;
    public static final int REQUEST_WATER = 1002;
    public static final int REQUEST_WORKOUT = 1003;
    public static final int REQUEST_SLEEP = 1004;

    public static final int NOTIFICATION_MEAL = 2001;
    public static final int NOTIFICATION_WATER = 2002;
    public static final int NOTIFICATION_WORKOUT = 2003;
    public static final int NOTIFICATION_SLEEP = 2004;

    public static final String EXTRA_CHANNEL = "extra_channel";
    public static final String EXTRA_TITLE = "extra_title";
    public static final String EXTRA_TEXT = "extra_text";
    public static final String EXTRA_REQUEST_CODE = "extra_request_code";
    public static final String EXTRA_NOTIFICATION_ID = "extra_notification_id";
    public static final String EXTRA_HOUR = "extra_hour";
    public static final String EXTRA_MINUTE = "extra_minute";

    public static final int MEAL_HOUR = 7;
    public static final int MEAL_MINUTE = 30;
    public static final int WATER_HOUR = 10;
    public static final int WATER_MINUTE = 0;
    public static final int WORKOUT_HOUR = 18;
    public static final int WORKOUT_MINUTE = 0;
    public static final int SLEEP_HOUR = 22;
    public static final int SLEEP_MINUTE = 0;

    private AlarmScheduler_v1() {
    }

    /**
     * Schedule a daily reminder at the given time.
     * Uses an exact alarm when the app holds the grant, otherwise an inexact
     * alarm the system may delay slightly.
     */
    public static void scheduleDaily(Context context, int requestCode, int notificationId,
                                     String channelId, int hour, int minute,
                                     String title, String text) {
        AlarmManager manager =
            (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (manager == null) {
            return;
        }

        PendingIntent pending = buildPendingIntent(context, requestCode, notificationId,
            channelId, hour, minute, title, text);

        long triggerAt = nextTrigger(hour, minute);

        if (canScheduleExact(context)) {
            manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending);
        } else {
            manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending);
        }
    }

    /** Cancel a scheduled reminder. */
    public static void cancel(Context context, int requestCode) {
        AlarmManager manager =
            (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (manager == null) {
            return;
        }
        PendingIntent pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            new Intent(context, AlarmReceiver_v1.class),
            PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE
        );
        if (pending != null) {
            manager.cancel(pending);
            pending.cancel();
        }
    }

    /** True when the app may schedule exact alarms. */
    public static boolean canScheduleExact(Context context) {
        AlarmManager manager =
            (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        return manager != null && manager.canScheduleExactAlarms();
    }

    /**
     * Apply the stored switches: enabled reminders are scheduled, disabled ones cancelled.
     */
    public static void applySettings(Context context) {
        SettingsStore_v1 store = new SettingsStore_v1(context);

        apply(context, store.isEnabled(SettingsStore_v1.KEY_MEAL_REMINDER, true),
            REQUEST_MEAL, NOTIFICATION_MEAL, NotificationHelper_v1.CHANNEL_MEALS,
            MEAL_HOUR, MEAL_MINUTE, "Meal reminder", "Time to eat. Keep your routine on track.");

        apply(context, store.isEnabled(SettingsStore_v1.KEY_WATER_REMINDER, true),
            REQUEST_WATER, NOTIFICATION_WATER, NotificationHelper_v1.CHANNEL_WATER,
            WATER_HOUR, WATER_MINUTE, "Hydration check", "Drink some water to stay hydrated.");

        apply(context, store.isEnabled(SettingsStore_v1.KEY_WORKOUT_REMINDER, true),
            REQUEST_WORKOUT, NOTIFICATION_WORKOUT, NotificationHelper_v1.CHANNEL_WORKOUT,
            WORKOUT_HOUR, WORKOUT_MINUTE, "Workout reminder", "Your workout is scheduled soon.");

        apply(context, store.isEnabled(SettingsStore_v1.KEY_SLEEP_ALARM, false),
            REQUEST_SLEEP, NOTIFICATION_SLEEP, NotificationHelper_v1.CHANNEL_SLEEP,
            SLEEP_HOUR, SLEEP_MINUTE, "Sleep alarm", "Wind down. Time to rest for tomorrow.");
    }

    /** Re-arm every enabled reminder after a device restart. */
    public static void rescheduleAll(Context context) {
        NotificationHelper_v1.ensureChannels(context);
        applySettings(context);
    }

    private static void apply(Context context, boolean enabled, int requestCode,
                              int notificationId, String channelId, int hour, int minute,
                              String title, String text) {
        if (enabled) {
            scheduleDaily(context, requestCode, notificationId, channelId,
                hour, minute, title, text);
        } else {
            cancel(context, requestCode);
        }
    }

    private static PendingIntent buildPendingIntent(Context context, int requestCode,
                                                    int notificationId, String channelId,
                                                    int hour, int minute,
                                                    String title, String text) {
        Intent intent = new Intent(context, AlarmReceiver_v1.class);
        intent.putExtra(EXTRA_REQUEST_CODE, requestCode);
        intent.putExtra(EXTRA_NOTIFICATION_ID, notificationId);
        intent.putExtra(EXTRA_CHANNEL, channelId);
        intent.putExtra(EXTRA_HOUR, hour);
        intent.putExtra(EXTRA_MINUTE, minute);
        intent.putExtra(EXTRA_TITLE, title);
        intent.putExtra(EXTRA_TEXT, text);

        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
    }

    private static long nextTrigger(int hour, int minute) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_MONTH, 1);
        }
        return calendar.getTimeInMillis();
    }
}