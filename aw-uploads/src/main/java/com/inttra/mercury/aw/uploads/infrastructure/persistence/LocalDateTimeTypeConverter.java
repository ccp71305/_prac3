package com.inttra.mercury.aw.uploads.infrastructure.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LocalDateTimeTypeConverter implements DynamoDBTypeConverter<String, LocalDateTime> {

    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ISO_DATE_TIME;

    @Override
    public String convert(LocalDateTime localDateTime) {
        return (localDateTime != null) ? dateTimeFormatter.format(localDateTime) : null;
    }

    @Override
    public LocalDateTime unconvert(String date) {
        return (date != null) ? LocalDateTime.parse(date, dateTimeFormatter) : null;
    }
}


