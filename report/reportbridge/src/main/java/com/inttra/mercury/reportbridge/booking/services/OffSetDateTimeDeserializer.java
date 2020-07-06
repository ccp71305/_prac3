package com.inttra.mercury.reportbridge.booking.services;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

public class OffSetDateTimeDeserializer extends StdDeserializer<OffsetDateTime> {

    private static final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSZ");

    public OffSetDateTimeDeserializer() {
        this(OffsetDateTime.class);
    }

    protected OffSetDateTimeDeserializer(Class<?> vc) {
        super(vc);
    }

    @Override
    public OffsetDateTime deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException, JsonProcessingException {
        return jsonParser != null ? this.unconvert(jsonParser.getText()) : null;
    }

    public OffsetDateTime unconvert(String date) {
        try {
            return date != null ? OffsetDateTime.parse(date, dateTimeFormatter) : null;
        } catch (Exception var3) {
            return OffsetDateTime.of(LocalDate.parse(date, DateTimeFormatter.ISO_DATE), LocalTime.MIDNIGHT, ZoneOffset.UTC);
        }
    }
}
