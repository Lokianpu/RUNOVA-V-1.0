package runova.com.data.util;

import java.util.Calendar;
import java.util.Date;

/**
 * V1 - Date utility class for common date operations
 * Provides helper methods for date normalization and range calculations
 * 
 * Expandable: Add timezone handling, locale formatting, business days later
 * @version 1.0
 */
public class DateUtils {
    
    /**
     * V1 - Normalize date to midnight (00:00:00)
     * Critical for daily log queries to work correctly
     * 
     * @param date Input date
     * @return Date normalized to midnight of the same day
     */
    public static Date normalizeToMidnight(Date date) {
        if (date == null) {
            return null;
        }
        
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        
        return calendar.getTime();
    }
    
    /**
     * V1 - Get start of current week (Monday at midnight)
     * 
     * @return Date representing Monday 00:00:00 of current week
     */
    public static Date getWeekStart() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        
        return calendar.getTime();
    }
    
    /**
     * V1 - Get end of current week (Sunday at 23:59:59)
     * 
     * @return Date representing Sunday 23:59:59 of current week
     */
    public static Date getWeekEnd() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY);
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        
        return calendar.getTime();
    }
    
    /**
     * V1 - Get start of current month (1st day at midnight)
     * 
     * @return Date representing 1st day of current month at 00:00:00
     */
    public static Date getMonthStart() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        
        return calendar.getTime();
    }
    
    /**
     * V1 - Get end of current month (last day at 23:59:59)
     * 
     * @return Date representing last day of current month at 23:59:59
     */
    public static Date getMonthEnd() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH));
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        
        return calendar.getTime();
    }
    
    /**
     * V1 - Add days to a date
     * 
     * @param date Base date
     * @param days Number of days to add (can be negative)
     * @return New date with days added
     */
    public static Date addDays(Date date, int days) {
        if (date == null) {
            return null;
        }
        
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.DAY_OF_MONTH, days);
        
        return calendar.getTime();
    }
    
    /**
     * V1 - Get day of week (1=Monday, 7=Sunday)
     * Matches Task.dayOfWeek convention
     * 
     * @param date Input date
     * @return Day of week number (1-7)
     */
    public static int getDayOfWeek(Date date) {
        if (date == null) {
            return 0;
        }
        
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        
        int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);
        
        // Convert Calendar.DAY_OF_WEEK (Sunday=1) to our convention (Monday=1)
        if (dayOfWeek == Calendar.SUNDAY) {
            return 7;
        } else {
            return dayOfWeek - 1;
        }
    }
    
    /**
     * V1 - Check if two dates are on the same day
     * 
     * @param date1 First date
     * @param date2 Second date
     * @return true if dates are on the same day
     */
    public static boolean isSameDay(Date date1, Date date2) {
        if (date1 == null || date2 == null) {
            return false;
        }
        
        Calendar cal1 = Calendar.getInstance();
        cal1.setTime(date1);
        
        Calendar cal2 = Calendar.getInstance();
        cal2.setTime(date2);
        
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
               cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
    }
    
    /**
     * V1 - Get today's date normalized to midnight
     * 
     * @return Today's date at 00:00:00
     */
    public static Date getToday() {
        return normalizeToMidnight(new Date());
    }
}
