package com.inttra.mercury.common.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ESchemaValidationExceptionTest {

    @Test
    void testDefaultConstructor() {
        ESchemaValidationException exception = new ESchemaValidationException();
        assertEquals("The message is invalid or message generation failed", exception.getMessage());
    }

    @Test
    void testConstructorWithMessage() {
        ESchemaValidationException exception = new ESchemaValidationException("Custom error message");
        assertEquals("Custom error message", exception.getMessage());
    }

    @Test
    void testSetMessage() {
        ESchemaValidationException exception = new ESchemaValidationException();
        exception.setMessage("Updated message");
        assertEquals("Updated message", exception.getMessage());
    }
}