package com.inttra.mercury.booking;


import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OffSetDateTimeDeserializerTest {

    private final ObjectMapper mapper;

    public OffSetDateTimeDeserializerTest() {
        mapper = new ObjectMapper();
        SimpleModule module = new SimpleModule();
        module.addDeserializer(OffsetDateTime.class, new OffSetDateTimeDeserializer());
        mapper.registerModule(module);
    }

    @Test
    void testValidOffsetDateTime() throws IOException {
        String json = "\"2024-06-01T12:34:56.000+0000\"";
        OffsetDateTime result = mapper.readValue(json, OffsetDateTime.class);
        assertEquals(2024, result.getYear());
        assertEquals(6, result.getMonthValue());
        assertEquals(1, result.getDayOfMonth());
        assertEquals(12, result.getHour());
        assertEquals(34, result.getMinute());
        assertEquals(56, result.getSecond());
        assertEquals(0, result.getOffset().getTotalSeconds() / 60);
    }

    @Test
    void testNullValue() throws IOException {
        String json = "null";
        OffsetDateTime result = mapper.readValue(json, OffsetDateTime.class);
        assertNull(result);
    }

    @Test
    void testInvalidFormatThrowsException() {
        String json = "\"not-a-date\"";
        assertThrows(DateTimeParseException.class, () -> mapper.readValue(json, OffsetDateTime.class));
    }
}