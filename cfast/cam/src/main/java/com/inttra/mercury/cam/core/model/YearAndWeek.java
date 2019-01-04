package com.inttra.mercury.cam.core.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.time.temporal.IsoFields;
import java.time.temporal.WeekFields;
import java.util.regex.Pattern;

import static com.fasterxml.jackson.annotation.JsonCreator.Mode.PROPERTIES;

/**
 * Utility class to represent pair week and year in format `201700`, `201752`
 */
@Getter
@EqualsAndHashCode
@JsonSerialize
public final class YearAndWeek {
    public static final String REGEXP = "^[0-9]{6}$";
    public static final Pattern PATTERN = Pattern.compile(REGEXP);
    private static final int BASE = 100;
    public static final int SIX_DIGITS_SIZE = 6;
    public static final YearAndWeek MAX = YearAndWeek.valueOf(999952);
    public static final YearAndWeek MIN = YearAndWeek.valueOf(100001);

    private final int year;
    private final int week;

    @JsonCreator(mode = PROPERTIES)
    public YearAndWeek(@JsonProperty("year") int year, @JsonProperty("week") int week) {
        checkValidValue(week, year);
        this.week = week;
        this.year = year;
    }

    public YearAndWeek(LocalDateTime localDateTime) {
        this.week = localDateTime.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR);
        this.year = localDateTime.get(IsoFields.WEEK_BASED_YEAR);
    }

    public YearAndWeek(LocalDate localDate) {
        this.week = localDate.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR);
        this.year = localDate.get(IsoFields.WEEK_BASED_YEAR);
    }

    public static YearAndWeek valueOf(Integer yearAndWeek) {
        if (yearAndWeek == null || !PATTERN.matcher(String.valueOf(yearAndWeek)).matches()) {
            throw new InvalidWeekAndYearException();
        }

        final int week = yearAndWeek % BASE;
        final int year = yearAndWeek / BASE;

        try {
            checkValidValue(week, year);
        } catch (DateTimeException e) {
            throw new InvalidWeekAndYearException();
        }

        return new YearAndWeek(year, week);
    }

    /**
     * creating new instance of date will check if count of weeks in the year is correct.
     * Throws DateTimeException when week is out of range for the given year
     */
    private static void checkValidValue(int week, int year) {
        LocalDate.now()
                .with(WeekFields.ISO.weekOfWeekBasedYear(), week)
                .with(Year.of(year));
    }

    @Override
    public String toString() {
        return year + String.format("%02d", week);
    }

    public int toInt() {
        return year * BASE + week;
    }

    public static boolean isValid(Integer yearAndWeek) {
        try {
            valueOf(yearAndWeek);
        } catch (DateTimeException | InvalidWeekAndYearException e) {
            return false;
        }
        return true;
    }

    public static class InvalidWeekAndYearException extends RuntimeException {
    }
}
