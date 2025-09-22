package unit;

import model.DateOption;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

public class DateOptionTest {

    @Test
    public void ctor_withDateOnly_initializesDateOption() {
        LocalDate date = LocalDate.of(2025, 6, 11);
        DateOption option = new DateOption(date);

        assertAll(
                () -> assertTrue(option.isDateOnly()),
                () -> assertEquals(date, option.getStartDate()),
                () -> assertNull(option.getStartTime()),
                () -> assertNull(option.getEndDate()),
                () -> assertNull(option.getEndTime()),
                () -> assertEquals(date.atStartOfDay(), option.getStartDateTime()),
                () -> assertNull(option.getEndDateTime())
        );
    }

    @Test
    public void ctor_withStartAndEndTime_initializesFieldsCorrectly() {
        LocalDate date = LocalDate.of(2025, 6, 11);
        LocalTime start = LocalTime.of(10, 0);
        LocalTime end = LocalTime.of(12, 0);
        DateOption option = new DateOption(date, start, end);

        assertAll(
                () -> assertFalse(option.isDateOnly()),
                () -> assertEquals(date, option.getStartDate()),
                () -> assertEquals(start, option.getStartTime()),
                () -> assertEquals(end, option.getEndTime()),
                () -> assertEquals(date, option.getEndDate()),
                () -> assertEquals(date.atTime(start), option.getStartDateTime()),
                () -> assertEquals(date.atTime(end), option.getEndDateTime())
        );
    }

    @Test
    public void ctor_withStartDateAndTime_initializesWithoutEnd() {
        LocalDate date = LocalDate.of(2025, 6, 11);
        LocalTime time = LocalTime.of(10, 0);
        DateOption option = new DateOption(date, time);

        assertAll(
                () -> assertFalse(option.isDateOnly()),
                () -> assertEquals(date, option.getStartDate()),
                () -> assertEquals(time, option.getStartTime()),
                () -> assertNull(option.getEndDate()),
                () -> assertNull(option.getEndTime()),
                () -> assertEquals(date.atTime(time), option.getStartDateTime()),
                () -> assertNull(option.getEndDateTime())
        );
    }

    @Test
    public void ctor_withFullDifferentEndDate_setsAllFieldsCorrectly() {
        LocalDate start = LocalDate.of(2025, 6, 11);
        LocalDate end = LocalDate.of(2025, 6, 12);
        LocalTime startTime = LocalTime.of(9, 30);
        LocalTime endTime = LocalTime.of(15, 0);
        DateOption option = new DateOption(start, startTime, end, endTime);

        assertAll(
                () -> assertEquals(start, option.getStartDate()),
                () -> assertEquals(end, option.getEndDate()),
                () -> assertEquals(startTime, option.getStartTime()),
                () -> assertEquals(endTime, option.getEndTime()),
                () -> assertEquals(start.atTime(startTime), option.getStartDateTime()),
                () -> assertEquals(end.atTime(endTime), option.getEndDateTime())
        );
    }

    @Test
    public void toString_withDateOnly_returnsFormattedDate() {
        DateOption option = new DateOption(LocalDate.of(2025, 6, 11));
        assertEquals("11.06.2025", option.toString());
    }

    @Test
    public void toString_withStartAndEndTime_containsDateAndTimes() {
        DateOption option = new DateOption(
                LocalDate.of(2025, 6, 11),
                LocalTime.of(9, 0),
                LocalTime.of(10, 30));
        String str = option.toString();

        assertAll(
                () -> assertTrue(str.contains("11.06.2025")),
                () -> assertTrue(str.contains("09:00")),
                () -> assertTrue(str.contains("10:30"))
        );
    }

    @Test
    public void toString_sameStartAndEndDate_onlyTimeShownOnce() {
        DateOption option = new DateOption(
                LocalDate.of(2025, 6, 11),
                LocalTime.of(10, 0),
                LocalTime.of(12, 0));
        String result = option.toString();

        assertAll(
                () -> assertTrue(result.contains("11.06.2025")),
                () -> assertTrue(result.contains("10:00")),
                () -> assertTrue(result.contains("12:00")),
                () -> assertFalse(result.contains(" - 11.06.2025"))
        );
    }

    @Test
    public void getEndDateTime_withoutEndTime_returnsMidnight() {
        LocalDate start = LocalDate.of(2025, 6, 10);
        LocalDate end = LocalDate.of(2025, 6, 11);
        LocalTime startTime = LocalTime.of(9, 0);
        DateOption option = new DateOption(start, startTime, end, null);

        assertEquals(end.atTime(0, 0), option.getEndDateTime());
    }

    @Test
    public void toString_withStartOnlyTimeAndNoEnd_returnsCorrectFormat() {
        DateOption option = new DateOption(LocalDate.of(2025, 6, 11), LocalTime.of(9, 0));
        String result = option.toString();

        assertAll(
                () -> assertTrue(result.contains("11.06.2025")),
                () -> assertTrue(result.contains("09:00")),
                () -> assertFalse(result.contains(" - "))
        );
    }

    @Test
    public void toString_withEndTimeButNoEndDate_displaysEndTime() {
        DateOption option = new DateOption(
                LocalDate.of(2025, 6, 11),
                LocalTime.of(9, 0),
                null,
                LocalTime.of(10, 0));
        String result = option.toString();

        assertAll(
                () -> assertTrue(result.contains(" - ")),
                () -> assertTrue(result.contains("10:00"))
        );
    }

    @Test
    public void toString_withSameStartAndEndDateAndTimes_displaysSingleDate() {
        LocalDate date = LocalDate.of(2025, 6, 11);
        DateOption option = new DateOption(date, LocalTime.of(9, 0), date, LocalTime.of(10, 30));
        String result = option.toString();

        assertAll(
                () -> assertTrue(result.contains(" - ")),
                () -> assertFalse(result.contains(" - 11.06.2025"))
        );
    }

    @Test
    public void toString_withDifferentEndDateAndTime_returnsFullRange() {
        DateOption option = new DateOption(
                LocalDate.of(2025, 6, 11),
                LocalTime.of(9, 0),
                LocalDate.of(2025, 6, 12),
                LocalTime.of(10, 0));
        String result = option.toString();

        assertAll(
                () -> assertTrue(result.contains("11.06.2025")),
                () -> assertTrue(result.contains("12.06.2025")),
                () -> assertTrue(result.contains(" - "))
        );
    }
}