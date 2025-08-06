package com.inttra.mercury.common.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NonRecoverableExceptionTest {

    @Test
    void testConstructorWithMessageAndThrowable() {
        Throwable cause = new RuntimeException("Cause of the error");
        NonRecoverableException exception = new NonRecoverableException("Custom error message", cause);
        assertEquals("Custom error message", exception.getMessage());
        assertEquals(cause, exception.getCause());
    }

    @Test
    void testConstructorWithThrowable() {
        Throwable cause = new RuntimeException("Cause of the error");
        NonRecoverableException exception = new NonRecoverableException(cause);
        assertEquals(cause, exception.getCause());
    }
}