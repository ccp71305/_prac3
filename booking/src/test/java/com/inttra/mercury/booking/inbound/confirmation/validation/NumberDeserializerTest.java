package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class NumberDeserializerTest {

    private List<ValidationError> errors;
    private NumberDeserializer deserializer;

    @BeforeEach
    void setUp() {
        errors = new ArrayList<>();
        deserializer = new NumberDeserializer(Integer.class, errors);
    }

    @Test
    void deserialize_validInteger_returnsParsedValue() throws IOException {
        JsonParser mockParser = mock(JsonParser.class);
        DeserializationContext mockContext = mock(DeserializationContext.class);

        when(mockParser.getValueAsString()).thenReturn("123");

        Object result = deserializer.deserialize(mockParser, mockContext);

        assertNotNull(result);
        assertEquals(123, result);
        assertTrue(errors.isEmpty());
    }

    @Test
    void deserialize_invalidInteger_addsValidationError() throws IOException {
        JsonParser mockParser = mock(JsonParser.class);
        DeserializationContext mockContext = mock(DeserializationContext.class);

        when(mockParser.getValueAsString()).thenReturn("abc");

        Object result = deserializer.deserialize(mockParser, mockContext);

        assertNull(result);
        assertEquals(1, errors.size());
        ValidationError error = errors.get(0);
        assertEquals("Integer", error.getInvalidFieldName());
    }

    @Test
    void deserialize_validDouble_returnsParsedValue() throws IOException {
        deserializer = new NumberDeserializer(Double.class, errors);
        JsonParser mockParser = mock(JsonParser.class);
        DeserializationContext mockContext = mock(DeserializationContext.class);

        when(mockParser.getValueAsString()).thenReturn("123.45");

        Object result = deserializer.deserialize(mockParser, mockContext);

        assertNotNull(result);
        assertEquals(123.45, result);
        assertTrue(errors.isEmpty());
    }

    @Test
    void deserialize_invalidDouble_addsValidationError() throws IOException {
        deserializer = new NumberDeserializer(Double.class, errors);
        JsonParser mockParser = mock(JsonParser.class);
        DeserializationContext mockContext = mock(DeserializationContext.class);

        when(mockParser.getValueAsString()).thenReturn("abc");

        Object result = deserializer.deserialize(mockParser, mockContext);

        assertNull(result);
        assertEquals(1, errors.size());
        ValidationError error = errors.get(0);
        assertEquals("Double", error.getInvalidFieldName());
    }

    @Test
    void deserialize_validLong_returnsParsedValue() throws IOException {
        deserializer = new NumberDeserializer(Long.class, errors);
        JsonParser mockParser = mock(JsonParser.class);
        DeserializationContext mockContext = mock(DeserializationContext.class);

        when(mockParser.getValueAsString()).thenReturn("123456789");

        Object result = deserializer.deserialize(mockParser, mockContext);

        assertNotNull(result);
        assertEquals(123456789L, result);
        assertTrue(errors.isEmpty());
    }

    @Test
    void deserialize_invalidLong_addsValidationError() throws IOException {
        deserializer = new NumberDeserializer(Long.class, errors);
        JsonParser mockParser = mock(JsonParser.class);
        DeserializationContext mockContext = mock(DeserializationContext.class);

        when(mockParser.getValueAsString()).thenReturn("abc");

        Object result = deserializer.deserialize(mockParser, mockContext);

        assertNull(result);
        assertEquals(1, errors.size());
        ValidationError error = errors.get(0);
        assertEquals("Long", error.getInvalidFieldName());
    }

    @Test
    void deserialize_unsupportedType_callsDeserializeRecursively() throws IOException {
        deserializer = new NumberDeserializer(Object.class, errors);
        JsonParser mockParser = mock(JsonParser.class);
        DeserializationContext mockContext = mock(DeserializationContext.class);

        assertThrows(StackOverflowError.class, () -> deserializer.deserialize(mockParser, mockContext));
    }
}