package com.inttra.mercury.booking.dynamodb;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

public class OffsetDateTimeTypeConverter implements DynamoDBTypeConverter<String, OffsetDateTime> {

    @Override
    public String convert(OffsetDateTime odt) {
        return odt != null ? odt.format(DateTimeFormatter.ISO_DATE_TIME) : null;
    }

    @Override
    public OffsetDateTime unconvert(String s) {
        try {
            return s != null ? OffsetDateTime.parse(s, DateTimeFormatter.ISO_OFFSET_DATE_TIME) : null;
        } catch (Exception e) {
            //For backward compatibility with existing test data.
            return OffsetDateTime.of(LocalDate.parse(s, DateTimeFormatter.ISO_DATE).atTime(0, 0), ZoneOffset.UTC);
        }
    }


}
