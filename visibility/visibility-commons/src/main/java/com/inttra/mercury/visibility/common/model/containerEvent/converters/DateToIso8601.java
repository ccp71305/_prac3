package com.inttra.mercury.visibility.common.model.containerEvent.converters;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;

import java.time.LocalDate;

public class DateToIso8601 implements DynamoDBTypeConverter<String, LocalDate> {
    @Override
    public String convert(final LocalDate date) {
        return date.toString();
    }

    @Override
    public LocalDate unconvert(final String date) {
        return LocalDate.parse(date);
    }
}
