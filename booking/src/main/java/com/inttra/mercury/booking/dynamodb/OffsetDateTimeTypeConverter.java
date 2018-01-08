package com.inttra.mercury.booking.dynamodb;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

public class OffsetDateTimeTypeConverter implements DynamoDBTypeConverter<String, OffsetDateTime> {

    @Override
    public String convert(OffsetDateTime odt) {
        return odt != null ? odt.format(DateTimeFormatter.ISO_DATE_TIME) : null;
    }

    @Override
    public OffsetDateTime unconvert(String s) {
        return s != null ? OffsetDateTime.parse(s, DateTimeFormatter.ISO_DATE_TIME) : null;
    }


}
