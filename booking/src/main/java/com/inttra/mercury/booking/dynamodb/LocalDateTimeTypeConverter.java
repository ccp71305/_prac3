package com.inttra.mercury.booking.dynamodb;


import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LocalDateTimeTypeConverter {

    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ISO_DATE_TIME;

    public String convert(LocalDateTime localDateTime) {
        return (localDateTime != null) ? dateTimeFormatter.format(localDateTime) : null;
    }

    public LocalDateTime unconvert(String date) {
        return (date != null) ? LocalDateTime.parse(date, dateTimeFormatter) : null;
    }
}


