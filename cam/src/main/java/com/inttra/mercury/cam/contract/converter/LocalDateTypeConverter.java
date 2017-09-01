package com.inttra.mercury.cam.contract.converter;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class LocalDateTypeConverter implements DynamoDBTypeConverter<String, LocalDate> {

    @Override
    public String convert(LocalDate localDate) {
        return (localDate != null)?localDate.toString():null;
    }

    @Override
    public LocalDate unconvert(String date) {
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ISO_DATE;

        return (date != null)?LocalDate.parse(date, dateTimeFormatter):null;
    }
}

