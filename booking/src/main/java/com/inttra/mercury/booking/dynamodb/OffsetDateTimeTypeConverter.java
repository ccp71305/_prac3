package com.inttra.mercury.booking.dynamodb;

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

public class OffsetDateTimeTypeConverter extends StdDeserializer<OffsetDateTime> {

    public OffsetDateTimeTypeConverter() {
        this(OffsetDateTime.class);
    }

    protected OffsetDateTimeTypeConverter(Class<OffsetDateTime> clazz) {
        super(clazz);
    }

    public String convert(OffsetDateTime offsetDateTime) {
        return offsetDateTime != null ? offsetDateTime.format(DateTimeFormatter.ISO_DATE_TIME) : null;
    }

    public OffsetDateTime unconvert(String date) {
        if (date == null) return null;
        try {
            return OffsetDateTime.parse(date, DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        } catch (Exception e) {
            try {
                // Handle +0000 (without colon) by normalizing to +00:00
                String normalized = date.replaceAll("([+-])(\\d{2})(\\d{2})$", "$1$2:$3");
                if (!normalized.equals(date)) {
                    return OffsetDateTime.parse(normalized, DateTimeFormatter.ISO_OFFSET_DATE_TIME);
                }
            } catch (Exception ignored) {
                // fall through
            }
            //For backward compatibility with existing test data.
            try {
                return OffsetDateTime.of(LocalDate.parse(date, DateTimeFormatter.ISO_DATE), LocalTime.MIDNIGHT, ZoneOffset.UTC);
            } catch (Exception e2) {
                throw new IllegalArgumentException("Cannot parse OffsetDateTime from: " + date, e);
            }
        }
    }


    @Override
    public OffsetDateTime deserialize(JsonParser parser, DeserializationContext context) throws IOException, JsonProcessingException {
        return (parser != null) ? unconvert(parser.getText()) : null;
    }
}
