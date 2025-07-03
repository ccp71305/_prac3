package com.inttra.mercury.common.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EInvalidMessageExceptionTest {

    @Test
    void testDefaultConstructor() {
        EInvalidMessageException exception = new EInvalidMessageException();
        assertEquals("The message is invalid or message generation failed", exception.getMessage());
    }

    @Test
    void testConstructorWithMessage() {
        EInvalidMessageException exception = new EInvalidMessageException("Custom error message");
        assertEquals("Custom error message", exception.getMessage());
    }

    @Test
    void testSetMessage() {
        EInvalidMessageException exception = new EInvalidMessageException();
        exception.setMessage("Updated message");
        assertEquals("Updated message", exception.getMessage());
    }
}