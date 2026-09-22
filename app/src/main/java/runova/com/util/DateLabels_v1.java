package runova.com.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * V1 - Single owner of date and time display strings.
 * Keeps date formatting out of activities and adapters so every screen reads the same.
 *
 * @version 1.0
 */
public class DateLabels_v1 {

    private DateLabels_v1() {
    }

    /** Full day label, for example "Thursday, 18 September 2026". */
    public static String dayAndDate(Date date) {
        return format(date, "EEEE, d MMMM yyyy");
    }

    /** Short day label used for week sections, for example "Friday, 19 Sep". */
    public static String dayShort(Date date) {
        return format(date, "EEEE, d MMM");
    }

    /** Time of day, for example "07:45 AM". */
    public static String timeOfDay(Date date) {
        return format(date, "hh:mm a");
    }

    /** Compact date, for example "18 Sep". */
    public static String dateShort(Date date) {
        return format(date, "d MMM");
    }

    /** Weekday short label used by chart axes, for example "Mon". */
    public static String weekdayShort(Date date) {
        return format(date, "EEE");
    }

    private static String format(Date date, String pattern) {
        if (date == null) {
            return "";
        }
        return new SimpleDateFormat(pattern, Locale.getDefault()).format(date);
    }
}
