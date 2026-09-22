package runova.com.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Calendar;
import java.util.Date;

/**
 * V1 - Unit tests for the task time contract and the strict miss policy.
 *
 * These run on the JVM, so they guard the parse bug that previously marked every
 * task as missed: a 24-hour "HH:mm" value must parse, and must never be fed to a
 * 12-hour formatter.
 *
 * @version 1.0
 */
public class TaskTimeUtils_v1Test {

    @Test
    public void test_ParsesAllRoutineTimesAsTwentyFourHour() {
        String[] routineTimes = {
            "06:00", "06:30", "07:00", "07:15", "07:30",
            "08:00", "10:00", "12:00", "12:30", "15:00",
            "16:00", "18:00", "19:00", "20:30", "21:30", "22:00"
        };
        for (String time : routineTimes) {
            assertNotNull("Should parse 24-hour value: " + time,
                TaskTimeUtils_v1.parseStorageTime(time));
        }
    }

    @Test
    public void test_ParsedHourMatchesInput() {
        Date parsed = TaskTimeUtils_v1.parseStorageTime("19:30");
        assertNotNull(parsed);

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(parsed);
        assertEquals(19, calendar.get(Calendar.HOUR_OF_DAY));
        assertEquals(30, calendar.get(Calendar.MINUTE));
    }

    @Test
    public void test_RejectsMalformedValues() {
        assertNull(TaskTimeUtils_v1.parseStorageTime(null));
        assertNull(TaskTimeUtils_v1.parseStorageTime(""));
        assertNull(TaskTimeUtils_v1.parseStorageTime("07:00 AM"));
        assertNull(TaskTimeUtils_v1.parseStorageTime("25:00"));
        assertNull(TaskTimeUtils_v1.parseStorageTime("night"));
    }

    @Test
    public void test_SingleDigitHourAccepted() {
        // "HH" accepts one or two digits, so a stored "7:00" still resolves
        Date parsed = TaskTimeUtils_v1.parseStorageTime("7:00");
        assertNotNull(parsed);

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(parsed);
        assertEquals(7, calendar.get(Calendar.HOUR_OF_DAY));
    }

    @Test
    public void test_FormatsForDisplayAsTwelveHour() {
        // "hh" is zero padded, which matches the layout placeholder strings
        assertEquals("07:00 AM", TaskTimeUtils_v1.formatForDisplay("07:00"));
        assertEquals("06:30 PM", TaskTimeUtils_v1.formatForDisplay("18:30"));
        assertEquals("10:00 PM", TaskTimeUtils_v1.formatForDisplay("22:00"));
        assertEquals("12:00 PM", TaskTimeUtils_v1.formatForDisplay("12:00"));
        assertEquals("12:30 AM", TaskTimeUtils_v1.formatForDisplay("00:30"));
    }

    @Test
    public void test_UnparseableValueReturnedUnchanged() {
        assertEquals("not a time", TaskTimeUtils_v1.formatForDisplay("not a time"));
        assertEquals("", TaskTimeUtils_v1.formatForDisplay(null));
    }

    @Test
    public void test_CombineDateAndTimeUsesGivenDay() {
        Calendar day = Calendar.getInstance();
        day.set(2026, Calendar.SEPTEMBER, 18, 0, 0, 0);
        day.set(Calendar.MILLISECOND, 0);

        Date combined = TaskTimeUtils_v1.combineDateAndTime(day.getTime(), "07:00");
        assertNotNull(combined);

        Calendar result = Calendar.getInstance();
        result.setTime(combined);
        assertEquals(2026, result.get(Calendar.YEAR));
        assertEquals(Calendar.SEPTEMBER, result.get(Calendar.MONTH));
        assertEquals(18, result.get(Calendar.DAY_OF_MONTH));
        assertEquals(7, result.get(Calendar.HOUR_OF_DAY));
        assertEquals(0, result.get(Calendar.MINUTE));
        assertEquals(0, result.get(Calendar.SECOND));
    }

    @Test
    public void test_CombineFallsBackToStartOfDayWhenUnparseable() {
        Calendar day = Calendar.getInstance();
        day.set(2026, Calendar.SEPTEMBER, 18, 0, 0, 0);
        day.set(Calendar.MILLISECOND, 0);

        Calendar result = Calendar.getInstance();
        result.setTime(TaskTimeUtils_v1.combineDateAndTime(day.getTime(), "garbage"));
        assertEquals(0, result.get(Calendar.HOUR_OF_DAY));
        assertEquals(0, result.get(Calendar.MINUTE));
    }

    @Test
    public void test_StrictMissPolicyIsZeroMinutes() {
        assertEquals(0, TaskTimeUtils_v1.MISSED_THRESHOLD_MINUTES);
    }

    @Test
    public void test_HasPassedTrueAfterScheduledTime() {
        Calendar scheduled = Calendar.getInstance();
        scheduled.add(Calendar.MINUTE, -1);
        assertTrue(TaskTimeUtils_v1.hasPassed(scheduled.getTime(), new Date()));
    }

    @Test
    public void test_HasPassedFalseBeforeScheduledTime() {
        Calendar scheduled = Calendar.getInstance();
        scheduled.add(Calendar.MINUTE, 5);
        assertFalse(TaskTimeUtils_v1.hasPassed(scheduled.getTime(), new Date()));
    }

    @Test
    public void test_HasPassedHandlesNulls() {
        assertFalse(TaskTimeUtils_v1.hasPassed(null, new Date()));
        assertFalse(TaskTimeUtils_v1.hasPassed(new Date(), null));
    }
}