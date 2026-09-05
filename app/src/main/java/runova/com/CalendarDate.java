package runova.com;

/**
 * Simple data model for calendar date cells.
 * Represents a single date in the 2-week calendar grid.
 */
public class CalendarDate {
    public int day;
    public boolean isToday;
    
    public CalendarDate(int day, boolean isToday) {
        this.day = day;
        this.isToday = isToday;
    }
}
