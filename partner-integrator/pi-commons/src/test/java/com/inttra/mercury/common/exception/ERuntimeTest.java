package com.inttra.mercury.common.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ERuntimeTest {

    @Test
    void testConstructorWithMessage() {
        ERuntime exception = new ERuntime("Custom error message");
        assertEquals("Custom error message", exception.getMessage());
    }

    @Test
    void testConstructorWithMessageAndThrowable() {
        Throwable cause = new RuntimeException("Cause of the error");
        ERuntime exception = new ERuntime("Custom error message", cause);
        assertEquals("Custom error message", exception.getMessage());
        assertEquals(cause, exception.getCause());
    }

    @Test
    void testEInvalidMessageExceptionDefaultConstructor() {
        ERuntime.EInvalidMessageException exception = new ERuntime.EInvalidMessageException();
        assertEquals("The message is invalid or message generation failed", exception.getMessage());
    }

    @Test
    void testEInvalidMessageExceptionConstructorWithMessage() {
        ERuntime.EInvalidMessageException exception = new ERuntime.EInvalidMessageException("Custom error message");
        assertEquals("Custom error message", exception.getMessage());
    }

    @Test
    void testEInvalidMessageExceptionConstructorWithMessageAndThrowable() {
        Throwable cause = new RuntimeException("Cause of the error");
        ERuntime.EInvalidMessageException exception = new ERuntime.EInvalidMessageException("Custom error message", cause);
        assertEquals("Custom error message", exception.getMessage());
        assertEquals(cause, exception.getCause());
    }

    @Test
    void testEInvalidMessageExceptionSetMessage() {
        ERuntime.EInvalidMessageException exception = new ERuntime.EInvalidMessageException();
        exception.setMessage("Updated message");
        assertEquals("Updated message", exception.getMessage());
    }

    @Test
    void testToString(){
        EPersistence ePersistence = new EPersistence("Custom error message", 17006);
    }
}