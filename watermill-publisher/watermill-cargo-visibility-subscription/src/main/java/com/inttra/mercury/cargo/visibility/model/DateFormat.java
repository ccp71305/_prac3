package com.inttra.mercury.cargo.visibility.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.function.BiFunction;

@JsonIgnoreProperties(ignoreUnknown = true)
public enum DateFormat {
    CCYYMMDDHHMMSS(DateTimeFormatter.ofPattern("uuuuMMddHHmmss"), (formatter, dateValue) -> LocalDateTime.parse(dateValue, formatter), true),
    CCYYMMDDHHMM(DateTimeFormatter.ofPattern("uuuuMMddHHmm"), (formatter, dateValue) -> LocalDateTime.parse(dateValue, formatter), true),
    YYMMDDHHMM(DateTimeFormatter.ofPattern("uuMMddHHmm"), (formatter, dateValue) -> LocalDateTime.parse(dateValue, formatter), true),
    CCYYMMDD(DateTimeFormatter.ofPattern("uuuuMMdd"), (formatter, dateValue) -> LocalDate.parse(dateValue, formatter).atTime(0, 0), false);

    private final DateTimeFormatter formatter;

    private final BiFunction<DateTimeFormatter, String, LocalDateTime> parser;

    private final boolean hasTimeComponent;

    DateFormat(DateTimeFormatter formatter, BiFunction<DateTimeFormatter, String, LocalDateTime> parser, boolean hasTimeComponent) {
        this.formatter = formatter;
        this.parser = parser;
        this.hasTimeComponent = hasTimeComponent;
    }

    public LocalDateTime toLocalDateTime(String dateValue) {
        return parser.apply(formatter, dateValue);
    }

    public String toString(LocalDateTime localDateTime) {
        return localDateTime.format(formatter);
    }

    public boolean hasTimeComponent() {
        return hasTimeComponent;
    }
}
