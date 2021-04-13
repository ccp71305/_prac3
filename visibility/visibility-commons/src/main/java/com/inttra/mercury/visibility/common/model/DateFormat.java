package com.inttra.mercury.visibility.common.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.function.BiFunction;

public enum DateFormat {

    CCYYMMDDHHMMSS(DateTimeFormatter.ofPattern("uuuuMMddHHmmss"), (formatter, dateValue) -> LocalDateTime.parse(dateValue, formatter), true),
    CCYYMMDDHHMM(DateTimeFormatter.ofPattern("uuuuMMddHHmm"), (formatter, dateValue) -> LocalDateTime.parse(dateValue, formatter), true),
    YYMMDDHHMM(DateTimeFormatter.ofPattern("uuMMddHHmm"), (formatter, dateValue) -> LocalDateTime.parse(dateValue, formatter), true),
    CCYYMMDD(DateTimeFormatter.ofPattern("uuuuMMdd"), (formatter, dateValue) -> LocalDate.parse(dateValue, formatter).atTime(0, 0), false);

    private DateTimeFormatter formatter;
    private DateTimeFormatter validator;

    private BiFunction<DateTimeFormatter, String, LocalDateTime> parser;

    private boolean hasTimeComponent;

    private DateFormat(DateTimeFormatter formatter, BiFunction<DateTimeFormatter, String, LocalDateTime> parser, boolean hasTimeComponent) {
        this.formatter = formatter;
        this.validator = formatter.withResolverStyle(ResolverStyle.STRICT);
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

    public LocalDateTime validateLocalDateTime(String dateValue) {
        return parser.apply(validator, dateValue);
    }

}
