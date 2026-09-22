package runova.com.notify;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * V1 - Restores reminder alarms after a device restart.
 *
 * Android clears all alarms on reboot, so every enabled reminder is re-armed here
 * using the values stored in SettingsStore_v1.
 *
 * @version 1.0
 */
public class BootReceiver_v1 extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || intent.getAction() == null) {
            return;
        }
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            AlarmScheduler_v1.rescheduleAll(context);
        }
    }
}