package com.inttra.mercury.booking.dynamodb;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverter;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import lombok.NoArgsConstructor;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

public class OffsetDateTimeTypeConverter extends StdDeserializer<OffsetDateTime> implements DynamoDBTypeConverter<String, OffsetDateTime> {

    public OffsetDateTimeTypeConverter() {
        this(OffsetDateTime.class);
    }

    protected OffsetDateTimeTypeConverter(Class<OffsetDateTime> clazz) {
        super(clazz);
    }

    @Override
    public String convert(OffsetDateTime offsetDateTime) {
        return offsetDateTime != null ? offsetDateTime.format(DateTimeFormatter.ISO_DATE_TIME) : null;
    }

    @Override
    public OffsetDateTime unconvert(String date) {
        try {
            return date != null ? OffsetDateTime.parse(date, DateTimeFormatter.ISO_OFFSET_DATE_TIME) : null;
        } catch (Exception e) {
            //For backward compatibility with existing test data.
            return OffsetDateTime.of(LocalDate.parse(date, DateTimeFormatter.ISO_DATE), LocalTime.MIDNIGHT, ZoneOffset.UTC);
        }
    }


    @Override
    public OffsetDateTime deserialize(JsonParser parser, DeserializationContext context) throws IOException, JsonProcessingException {
        return (parser != null) ? unconvert(parser.getText()) : null;
    }
}
