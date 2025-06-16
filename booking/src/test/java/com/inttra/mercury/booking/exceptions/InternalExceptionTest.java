package com.inttra.mercury.booking.exceptions;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.inttra.mercury.booking.carrierrule.model.ValidationType;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.outbound.model.ValidationMessage;
import jakarta.ws.rs.core.MultivaluedHashMap;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class InternalExceptionTest {

    @Test
    void testConstructorWithMessage() {
        InternalException exception = new InternalException("Test message");
        assertEquals("Test message", exception.getMessage());
        assertNull(exception.getException());
        assertNull(exception.getContract());
    }

    @Test
    void testConstructorWithMessageAndThrowable() {
        Throwable cause = new RuntimeException("Cause message");
        InternalException exception = new InternalException("Test message", cause);
        assertEquals("Test message", exception.getMessage());
        assertEquals(cause, exception.getException());
        assertNull(exception.getContract());
    }

    @Test
    void testConstructorWithMessageThrowableAndContract() {
        Throwable cause = new RuntimeException("Cause message");
        Contract contract = new BookingRequestContract();
        InternalException exception = new InternalException("Test message", cause, contract);
        assertEquals("Test message", exception.getMessage());
        assertEquals(cause, exception.getException());
        assertEquals(contract, exception.getContract());
    }

    @Test
    void testParseErrors() {
        InternalException exception = new InternalException("Test error message");
        MultivaluedHashMap<String, ValidationMessage> errors = exception.parseErrors();

        assertNotNull(errors);
        assertTrue(errors.containsKey(InternalException.EXCEPTION));
        assertEquals(1, errors.get(InternalException.EXCEPTION).size());
        ValidationMessage validationMessage = errors.get(InternalException.EXCEPTION).get(0);
        assertEquals("Test error message", validationMessage.getMessage());
        assertEquals(ValidationType.ERROR.getValidationType(), validationMessage.getMessageType());
        assertEquals(InternalException.EXCEPTION, validationMessage.getMessageCode());
    }

    @Test
    void testSerializerWithNoException() throws IOException {
        InternalException exception = new InternalException("Test message");
        JsonGenerator jsonGenerator = mock(JsonGenerator.class);
        SerializerProvider serializerProvider = mock(SerializerProvider.class);

        InternalException.InternalExceptionSerializer serializer = new InternalException.InternalExceptionSerializer();
        serializer.serialize(exception, jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeStartObject();
        verify(jsonGenerator).writeStringField("message", "Test message");
        verify(jsonGenerator).writeEndObject();
    }

    @Test
    void testSerializerWithException() throws IOException {
        Throwable cause = new RuntimeException("Cause message");
        InternalException exception = new InternalException("Test message", cause);
        JsonGenerator jsonGenerator = mock(JsonGenerator.class);
        SerializerProvider serializerProvider = mock(SerializerProvider.class);

        InternalException.InternalExceptionSerializer serializer = new InternalException.InternalExceptionSerializer();
        serializer.serialize(exception, jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeStartObject();
        verify(jsonGenerator).writeStringField("message", "Test message");
        verify(jsonGenerator).writeStringField("exception-message", "Cause message");
        verify(jsonGenerator).writeStringField("exception", ExceptionUtils.getStackTrace(cause));
        verify(jsonGenerator).writeEndObject();
    }

    @Test
    void testSerializerWithStructuralValidationException() throws IOException {
        StructuralValidationException structuralException = mock(StructuralValidationException.class);
        MultivaluedHashMap<String, ValidationMessage> errors = new MultivaluedHashMap<>();
        errors.add("key1", ValidationMessage.builder().message("Error 1").build());
        when(structuralException.parseErrors()).thenReturn(errors);

        InternalException exception = new InternalException("Test message", structuralException);
        JsonGenerator jsonGenerator = mock(JsonGenerator.class);
        SerializerProvider serializerProvider = mock(SerializerProvider.class);

        InternalException.InternalExceptionSerializer serializer = new InternalException.InternalExceptionSerializer();
        serializer.serialize(exception, jsonGenerator, serializerProvider);

        verify(jsonGenerator).writeStartObject();
        verify(jsonGenerator).writeStringField("message", "Test message");
        verify(jsonGenerator).writeObjectFieldStart("structural-errors");
        verify(jsonGenerator).writeArrayFieldStart("key1");
        verify(jsonGenerator).writeString("Error 1");
        verify(jsonGenerator).writeEndArray();
        verify(jsonGenerator, Mockito.times(2)). writeEndObject();
       
    }
}