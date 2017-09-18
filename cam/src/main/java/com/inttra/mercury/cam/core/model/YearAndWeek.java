package com.inttra.mercury.cam.core.model;

import lombok.Getter;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.Year;
import java.time.temporal.WeekFields;
import java.util.regex.Pattern;

/**
 * Utility class to represent pair week and year in format `201700`, `201752`
 */
@Getter
public final class YearAndWeek {
    public static final String REGEXP = "^[0-9]{6}$";
    public static final Pattern PATTERN = Pattern.compile(REGEXP);
    private static final int BASE = 100;
    public static final int SIX_DIGITS_SIZE = 6;

    private final int week;
    private final int year;

    public YearAndWeek(int year, int week) {
        checkValidValue(week, year);
        this.week = week;
        this.year = year;
    }

    public static YearAndWeek of(String yearAndWeekStr) {
        if (!PATTERN.matcher(yearAndWeekStr).matches()) {
            throw new InvalidWeekAndYearException();
        }

        final int yearAndWeek = Integer.parseInt(yearAndWeekStr);
        final int week = yearAndWeek % BASE;
        final int year = yearAndWeek / BASE;
        checkValidValue(week, year);
        return new YearAndWeek(year, week);
    }

    /**
     * creating new instance of date will check if count of weeks in the year is correct.
     * Throws DateTimeException when week is out of range for the given year
     */
    private static void checkValidValue(int week, int year) {
        LocalDate.now()
                .with(WeekFields.ISO.weekOfYear(), week)
                .with(Year.of(year));
    }

    @Override
    public String toString() {
        return year + String.format("%02d", week);
    }

    public int toInt() {
        return year * BASE + week;
    }

    public static boolean isValid(int yearAndWeek) {
        if (Integer.toString(yearAndWeek).length() != SIX_DIGITS_SIZE) {
            return false;
        }
        try {
            final int week = yearAndWeek % BASE;
            final int year = yearAndWeek / BASE;
            checkValidValue(week, year);
        } catch (DateTimeException e) {
            return false;
        }
        return true;
    }

    public static class InvalidWeekAndYearException extends RuntimeException {
    }
}
