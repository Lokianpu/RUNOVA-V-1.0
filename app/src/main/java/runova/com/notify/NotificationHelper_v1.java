package runova.com.notify;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import runova.com.MainActivity;
import runova.com.R;

/**
 * V1 - Notification channels and reminder notifications.
 *
 * One channel per reminder family so Settings switches map to real behaviour.
 * Channels are created on demand and are safe to call repeatedly.
 *
 * @version 1.0
 */
public class NotificationHelper_v1 {

    public static final String CHANNEL_MEALS = "channel_meals";
    public static final String CHANNEL_WATER = "channel_water";
    public static final String CHANNEL_WORKOUT = "channel_workout";
    public static final String CHANNEL_MEDITATION = "channel_meditation";
    public static final String CHANNEL_SLEEP = "channel_sleep";

    private NotificationHelper_v1() {
    }

    /** Create every reminder channel. Safe to call on each app start. */
    public static void ensureChannels(Context context) {
        NotificationManager manager =
            (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) {
            return;
        }

        manager.createNotificationChannel(build(CHANNEL_MEALS, "Meal reminders",
            NotificationManager.IMPORTANCE_DEFAULT));
        manager.createNotificationChannel(build(CHANNEL_WATER, "Water reminders",
            NotificationManager.IMPORTANCE_DEFAULT));
        manager.createNotificationChannel(build(CHANNEL_WORKOUT, "Workout reminders",
            NotificationManager.IMPORTANCE_HIGH));
        manager.createNotificationChannel(build(CHANNEL_MEDITATION, "Meditation reminders",
            NotificationManager.IMPORTANCE_DEFAULT));
        manager.createNotificationChannel(build(CHANNEL_SLEEP, "Sleep alarm",
            NotificationManager.IMPORTANCE_HIGH));
    }

    /**
     * Post a reminder notification.
     *
     * @param context        caller context
     * @param channelId      one of the CHANNEL_ constants
     * @param notificationId stable id so repeated reminders replace each other
     * @param title          notification title
     * @param text           notification body
     */
    public static void showReminder(Context context, String channelId, int notificationId,
                                    String title, String text) {
        ensureChannels(context);

        if (ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        Intent open = new Intent(context, MainActivity.class);
        open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent contentIntent = PendingIntent.getActivity(
            context,
            notificationId,
            open,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification_alarm)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(new NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentIntent);

        NotificationManagerCompat.from(context).notify(notificationId, builder.build());
    }

    private static NotificationChannel build(String id, String name, int importance) {
        NotificationChannel channel = new NotificationChannel(id, name, importance);
        channel.setDescription("Runova " + name.toLowerCase(java.util.Locale.US));
        return channel;
    }
}
