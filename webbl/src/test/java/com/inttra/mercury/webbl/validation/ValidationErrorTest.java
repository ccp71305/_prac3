package com.inttra.mercury.webbl.validation;

import com.inttra.mercury.webbl.util.MessageSupport;
import jakarta.ws.rs.core.MultivaluedHashMap;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ValidationErrorTest {

    @Test
    void testBuilderWithCode() {
        MessageSupport messages = mock(MessageSupport.class);

        ValidationError error = ValidationError.builder(messages, "TEST_CODE").build();

        assertNotNull(error);
        assertEquals("TEST_CODE", error.getKey());
        assertEquals("TEST_CODE", error.getCode());
    }

    @Test
    void testValidationErrorsToResponse() {
        MessageSupport messages = mock(MessageSupport.class);
        ValidationError error = ValidationError.builder()
                .code("TEST_CODE")
                .message("Test message")
                .messages(messages)
                .key("TEST_KEY")
                .validationType(ValidationType.ERROR.getValidationType())
                .build();

        MultivaluedHashMap<String, ValidationMessage> response = ValidationError.validationErrorsToResponse(List.of(error));

        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals("Test message", response.get("TEST_CODE").get(0).getMessage());
    }

    @Test
    void testExtractErrorsOrWarnings() {
        ValidationMessage message = ValidationMessage.builder()
                .message("Test message")
                .messageType(ValidationType.ERROR.getValidationType())
                .messageCode("TEST_CODE")
                .build();

        MultivaluedHashMap<String, ValidationMessage> errorsAndWarnings = new MultivaluedHashMap<>();
        errorsAndWarnings.add("TEST_CODE", message);

        MultivaluedHashMap<String, String> result = ValidationError.extractErrorsOrWarnings(errorsAndWarnings, ValidationType.ERROR);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Test message", result.get("TEST_CODE").get(0));
    }

    @Test
    void testCalcDefaultMessage() {
        MessageSupport messages = mock(MessageSupport.class);
        when(messages.resolveMessage(anyString(), any())).thenReturn("Resolved message");

        ValidationError error = ValidationError.builder(messages, "TEST_CODE").build();

        String defaultMessage = error.calcDefaultMessage();

        assertEquals("Resolved message", defaultMessage);
    }

    @Test
    void testSetAndGetMessage() {
        MessageSupport messages = mock(MessageSupport.class);
        ValidationError error = ValidationError.builder()
                .code("TEST_CODE")
                .message("Test message")
                .messages(messages)
                .key("TEST_KEY")
                .validationType(ValidationType.ERROR.getValidationType())
                .build();
        error.setMessage("Test message");

        assertEquals("Test message", error.getMessage());
    }
}