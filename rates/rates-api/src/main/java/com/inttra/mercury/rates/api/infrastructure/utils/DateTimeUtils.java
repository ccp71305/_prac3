package com.inttra.mercury.rates.api.infrastructure.utils;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import static java.lang.Math.toIntExact;

public class DateTimeUtils {
    public static Integer amountOfWeeksBetween(LocalDate from, LocalDate to) {
        return toIntExact(ChronoUnit.WEEKS.between(from, to));
    }
}
