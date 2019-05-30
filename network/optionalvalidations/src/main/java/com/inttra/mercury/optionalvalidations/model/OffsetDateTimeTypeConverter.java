package com.inttra.mercury.optionalvalidations.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

public class OffsetDateTimeTypeConverter extends JsonSerializer<OffsetDateTime> implements DynamoDBTypeConverter<String, OffsetDateTime> {

    @Override
    public String convert(OffsetDateTime offsetDateTime) {
        return offsetDateTime != null ? offsetDateTime.format(DateTimeFormatter.ISO_DATE_TIME) : null;
    }

    @Override
    public OffsetDateTime unconvert(String date) {
        try {
            return date != null ? OffsetDateTime.parse(date, DateTimeFormatter.ISO_DATE_TIME) : null;
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public void serialize(OffsetDateTime offsetDateTime, JsonGenerator jsonGenerator, SerializerProvider serializerProvider)
        throws IOException, JsonProcessingException {
        jsonGenerator.writeString(convert(offsetDateTime));
    }
}
