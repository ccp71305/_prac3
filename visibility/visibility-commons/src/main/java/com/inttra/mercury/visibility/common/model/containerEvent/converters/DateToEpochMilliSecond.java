package com.inttra.mercury.visibility.common.model.containerEvent.converters;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;

import java.util.Date;

public class DateToEpochMilliSecond implements DynamoDBTypeConverter<Long, Date> {
    @Override
    public Long convert(final Date date) {
        return date.getTime() ;
    }

    @Override
    public Date unconvert(final Long epochSeconds) {
        return new Date(epochSeconds);
    }
}
