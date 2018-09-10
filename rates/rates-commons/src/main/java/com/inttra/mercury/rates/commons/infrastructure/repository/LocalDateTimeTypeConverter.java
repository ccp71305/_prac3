package com.inttra.mercury.rates.commons.infrastructure.repository;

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
    public LocalDateTime unconvert(String dateTime) {
        return (dateTime != null) ? LocalDateTime.parse(dateTime, dateTimeFormatter) : null;
    }
}


