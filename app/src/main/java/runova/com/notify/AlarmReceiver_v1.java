package runova.com.notify;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * V1 - Receives a scheduled reminder, posts the notification and re-arms tomorrow.
 *
 * Re-arming inside the receiver keeps the daily schedule running without a
 * background service or a boot-time dependency.
 *
 * @version 1.0
 */
public class AlarmReceiver_v1 extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null) {
            return;
        }

        String channelId = intent.getStringExtra(AlarmScheduler_v1.EXTRA_CHANNEL);
        String title = intent.getStringExtra(AlarmScheduler_v1.EXTRA_TITLE);
        String text = intent.getStringExtra(AlarmScheduler_v1.EXTRA_TEXT);
        int notificationId = intent.getIntExtra(AlarmScheduler_v1.EXTRA_NOTIFICATION_ID, 0);
        int requestCode = intent.getIntExtra(AlarmScheduler_v1.EXTRA_REQUEST_CODE, -1);
        int hour = intent.getIntExtra(AlarmScheduler_v1.EXTRA_HOUR, 0);
        int minute = intent.getIntExtra(AlarmScheduler_v1.EXTRA_MINUTE, 0);

        if (channelId == null) {
            return;
        }

        NotificationHelper_v1.showReminder(context, channelId, notificationId,
            title != null ? title : "Runova reminder",
            text != null ? text : "Time to check your routine.");

        // Re-arm the next occurrence for tomorrow
        if (requestCode != -1) {
            AlarmScheduler_v1.scheduleDaily(context, requestCode, notificationId,
                channelId, hour, minute, title, text);
        }
    }
}