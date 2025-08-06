package com.inttra.mercury.common.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EExceptionTest {

    @Test
    void testDefaultConstructor() {
        EException exception = new EException();
        assertEquals("Unexpected exception.", exception.getMessage());
    }

    @Test
    void testConstructorWithMessage() {
        EException exception = new EException("Custom error message");
        assertEquals("Custom error message", exception.getMessage());
    }

    @Test
    void testConstructorWithMessageAndCause() {
        Throwable cause = new RuntimeException("Cause of the error");
        EException exception = new EException("Custom error message", cause);
        assertEquals("Custom error message", exception.getMessage());
        assertEquals(cause, exception.getCause());
    }

    @Test
    void testConstructorWithCause() {
        Throwable cause = new RuntimeException("Cause of the error");
        EException exception = new EException(cause);
        assertEquals(cause, exception.getCause());
    }
}