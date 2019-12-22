package com.inttra.mercury.shippinginstruction.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;

import java.util.Date;

public class DateToEpochSecond implements DynamoDBTypeConverter<Long, Date> {
    @Override
    public Long convert(final Date date) {
        return date.getTime() / 1000;
    }

    @Override
    public Date unconvert(final Long epochSeconds) {
        return new Date(epochSeconds * 1000);
    }
}
