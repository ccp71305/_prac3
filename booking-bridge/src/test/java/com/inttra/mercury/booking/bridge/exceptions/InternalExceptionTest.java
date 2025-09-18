package com.inttra.mercury.booking.bridge.exceptions;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class InternalExceptionTest {

    @Test
    void testConstructorWithMessage() {
        InternalException exception = new InternalException("Test message");
        assertEquals("Test message", exception.getMessage());
        assertNull(exception.getException());
    }

    @Test
    void testConstructorWithMessageAndThrowable() {
        Throwable cause = new RuntimeException("Cause message");
        InternalException exception = new InternalException("Test message", cause);
        assertEquals("Test message", exception.getMessage());
        assertEquals(cause, exception.getException());
    }

    @Test
    void testConstructorWithMessageThrowableAndContract() {
        Throwable cause = new RuntimeException("Cause message");
        InternalException exception = new InternalException("Test message", cause);
        assertEquals("Test message", exception.getMessage());
        assertEquals(cause, exception.getException());
    }


}