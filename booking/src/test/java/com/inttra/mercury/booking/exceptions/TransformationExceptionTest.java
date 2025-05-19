package com.inttra.mercury.booking.exceptions;

import com.inttra.mercury.booking.outbound.model.ValidationMessage;
import jakarta.ws.rs.core.MultivaluedHashMap;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;

public class TransformationExceptionTest {

    @Test
    public void constructorInitializesFieldsCorrectly() {
        String message = "Test message";
        String annotations = "{\"Annotations\": []}";

        TransformationException exception = new TransformationException(message, annotations);

        Assertions.assertEquals(message, exception.getMessage());
        Assertions.assertEquals(annotations, exception.getAnnotations());
        Assertions.assertNotNull(exception.getMapper());
    }

    @Test
    public void parseErrorsReturnsEmptyWhenAnnotationsIsBlank() {
        TransformationException exception = new TransformationException("Test message", "   ");

        MultivaluedHashMap<String, ValidationMessage> result = exception.parseErrors();

        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    public void parseErrorsReturnsEmptyWhenAnnotationsIsNull() {
        TransformationException exception = new TransformationException("Test message", null);

        MultivaluedHashMap<String, ValidationMessage> result = exception.parseErrors();

        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    public void parseErrorsHandlesValidAnnotations() throws IOException {
        String annotations = "{\"Annotations\": [{\"value\": \"Error message\"}]}";
        TransformationException exception = new TransformationException("Test message", annotations);

        MultivaluedHashMap<String, ValidationMessage> result = exception.parseErrors();

        Assertions.assertFalse(result.isEmpty());
        Assertions.assertEquals(1, result.size());
        Assertions.assertEquals("Error message", result.get(TransformationException.STRUCT_ERROR_MESSAGE).get(0).getMessage());
    }

    @Test
    public void parseErrorsHandlesInvalidJson() {
        String invalidAnnotations = "Invalid JSON";
        TransformationException exception = new TransformationException("Test message", invalidAnnotations);

        Assertions.assertThrows(UncheckedIOException.class, exception::parseErrors);
    }

    @Test
    public void parseErrorsHandlesMissingAnnotationsKey() throws IOException {
        String annotations = "{\"OtherKey\": []}";
        TransformationException exception = new TransformationException("Test message", annotations);

        MultivaluedHashMap<String, ValidationMessage> result = exception.parseErrors();

        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    public void parseErrorsHandlesEmptyAnnotationsArray() throws IOException {
        String annotations = "{\"Annotations\": []}";
        TransformationException exception = new TransformationException("Test message", annotations);

        MultivaluedHashMap<String, ValidationMessage> result = exception.parseErrors();

        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    public void parseErrorsHandlesAnnotationsWithoutValueKey() throws IOException {
        String annotations = "{\"Annotations\": [{}]}";
        TransformationException exception = new TransformationException("Test message", annotations);

        Assertions.assertThrows(NullPointerException.class, () -> {
            MultivaluedHashMap<String, ValidationMessage> result = exception.parseErrors();
        });
    }
}