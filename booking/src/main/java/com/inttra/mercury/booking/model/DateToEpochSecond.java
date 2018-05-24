package com.inttra.mercury.booking.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;

import java.util.Date;

public class DateToEpochSecond implements DynamoDBTypeConverter<String, Date> {
    @Override
    public String convert(final Date date) {
        return String.valueOf(date.getTime()/1000);
    }

    @Override
    public Date unconvert(final String epochSeconds) {
        return new Date(Long.valueOf(epochSeconds) * 1000);
    }
}
