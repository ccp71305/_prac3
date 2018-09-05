package com.inttra.mercury.cam.excel;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Calendar;
import java.util.TimeZone;

/**
 * Taken from the Apache POI library for converting excel dates to Java LocalDate.
 */
public class ExcelDateConverter {
    private static final int SECONDS_PER_MINUTE = 60;
    private static final int MINUTES_PER_HOUR = 60;
    private static final int HOURS_PER_DAY = 24;
    private static final int SECONDS_PER_DAY = (HOURS_PER_DAY * MINUTES_PER_HOUR * SECONDS_PER_MINUTE);
    private static final long DAY_MILLISECONDS = SECONDS_PER_DAY * 1000L;
    private static final TimeZone UTC_TIME_ZONE = TimeZone.getTimeZone("UTC");

    public static LocalDate getLocalDate(double excelDate) {
        int wholeDays = (int) Math.floor(excelDate);
        int millisecondsInDay = (int) ((excelDate - wholeDays) * DAY_MILLISECONDS + 0.5);
        Calendar calendar = Calendar.getInstance(UTC_TIME_ZONE);

        int startYear = 1900;
        int dayAdjust = -1; // Excel thinks 2/29/1900 is a valid date, which it isn't

        if (wholeDays < 61) {
            // Date is prior to 3/1/1900, so adjust because Excel thinks 2/29/1900 exists
            // If Excel date == 2/29/1900, will become 3/1/1900 in Java representation
            dayAdjust = 0;
        }
        calendar.set(startYear, 0, wholeDays + dayAdjust, 0, 0, 0);
        calendar.set(Calendar.MILLISECOND, millisecondsInDay);
        if (calendar.get(Calendar.MILLISECOND) == 0) {
            calendar.clear(Calendar.MILLISECOND);
        }
        return Instant.ofEpochMilli(calendar.getTimeInMillis())
                .atZone(UTC_TIME_ZONE.toZoneId())
                .toLocalDate();
    }
}
