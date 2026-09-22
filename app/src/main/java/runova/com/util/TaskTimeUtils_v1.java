package runova.com.util;

import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * V1 - Single owner of task time parsing and formatting.
 *
 * Storage format: "HH:mm" 24-hour (matches Task.scheduledTime).
 * Display format: "hh:mm a" 12-hour (matches item_task_card_* placeholders).
 *
 * Miss policy: STRICT - a task becomes MISSED the moment its scheduled time passes.
 *
 * @version 1.0
 */
public class TaskTimeUtils_v1 {

    /** Minutes after the scheduled time before a pending task counts as MISSED. Strict = 0. */
    public static final int MISSED_THRESHOLD_MINUTES = 0;

    private static final String STORAGE_PATTERN = "HH:mm";
    private static final String DISPLAY_PATTERN = "hh:mm a";

    private TaskTimeUtils_v1() {
    }

    /**
     * Parse a "HH:mm" storage string into a time-only Date.
     *
     * The whole value must be consumed, so a 12-hour value such as "07:00 AM"
     * or any trailing text is rejected rather than silently accepted.
     *
     * @param hhmm 24-hour storage value, for example "07:00" or "19:30"
     * @return parsed time, or null when the value is null, empty or malformed
     */
    public static Date parseStorageTime(String hhmm) {
        if (hhmm == null || hhmm.trim().isEmpty()) {
            return null;
        }

        String value = hhmm.trim();
        SimpleDateFormat format = new SimpleDateFormat(STORAGE_PATTERN, Locale.US);
        format.setLenient(false);

        ParsePosition position = new ParsePosition(0);
        Date parsed = format.parse(value, position);

        if (parsed == null || position.getIndex() != value.length()) {
            return null;
        }
        return parsed;
    }

    /**
     * Format a "HH:mm" storage string for display, for example "07:00" becomes "07:00 AM".
     * Unparseable values are returned unchanged so no card renders blank.
     *
     * @param hhmm 24-hour storage value
     * @return display string
     */
    public static String formatForDisplay(String hhmm) {
        Date time = parseStorageTime(hhmm);
        if (time == null) {
            return hhmm == null ? "" : hhmm;
        }
        SimpleDateFormat format = new SimpleDateFormat(DISPLAY_PATTERN, Locale.getDefault());
        return format.format(time);
    }

    /**
     * Combine a calendar day with a "HH:mm" storage string into a full timestamp.
     * Falls back to the start of the day when the time cannot be parsed.
     *
     * @param day  day to combine, normally normalized to midnight
     * @param hhmm 24-hour storage value
     * @return full timestamp on that day
     */
    public static Date combineDateAndTime(Date day, String hhmm) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(day);

        Date time = parseStorageTime(hhmm);
        if (time != null) {
            Calendar timeCalendar = Calendar.getInstance();
            timeCalendar.setTime(time);
            calendar.set(Calendar.HOUR_OF_DAY, timeCalendar.get(Calendar.HOUR_OF_DAY));
            calendar.set(Calendar.MINUTE, timeCalendar.get(Calendar.MINUTE));
        } else {
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
        }

        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

    /**
     * True when the scheduled instant plus the miss threshold has already passed.
     *
     * @param scheduledDateTime task instant on the current day
     * @param now               current instant
     * @return true when the task is past due
     */
    public static boolean hasPassed(Date scheduledDateTime, Date now) {
        if (scheduledDateTime == null || now == null) {
            return false;
        }
        Calendar limit = Calendar.getInstance();
        limit.setTime(scheduledDateTime);
        limit.add(Calendar.MINUTE, MISSED_THRESHOLD_MINUTES);
        return now.after(limit.getTime());
    }
}
