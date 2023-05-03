package com.inttra.mercury.bl.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;

import java.io.IOException;
import java.time.OffsetDateTime;

import static com.inttra.mercury.bl.model.EblDocument.ACTION_DATE_TIME_FORMATTER;

public class OffsetDateTimeTypeConverter extends StdDeserializer<OffsetDateTime> implements DynamoDBTypeConverter<String, OffsetDateTime> {

    public OffsetDateTimeTypeConverter() {
        this(OffsetDateTime.class);
    }

    protected OffsetDateTimeTypeConverter(Class<OffsetDateTime> clazz) {
        super(clazz);
    }

    @Override
    public String convert(OffsetDateTime offsetDateTime) {
        return offsetDateTime.format(ACTION_DATE_TIME_FORMATTER);
    }

    @Override
    public OffsetDateTime unconvert(String dateString) {
        return OffsetDateTime.parse(dateString, ACTION_DATE_TIME_FORMATTER);
    }


    @Override
    public OffsetDateTime deserialize(JsonParser parser, DeserializationContext context) throws IOException, JsonProcessingException {
        return OffsetDateTime.parse(parser.getText(), ACTION_DATE_TIME_FORMATTER);
    }
}
