package com.inttra.mercury.booking.cargoscreen.processor;

import com.inttra.mercury.booking.cargoscreen.processor.exception.ProcessingException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ProcessingExceptionTest {

    @Test
    void testConstructorWithMessage() {
        String message = "Test message";
        ProcessingException exception = new ProcessingException(message);

        assertEquals(message, exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    void testConstructorWithCause() {
        Throwable cause = new RuntimeException("Cause");
        ProcessingException exception = new ProcessingException(cause);

        assertEquals(cause, exception.getCause());
        assertEquals("java.lang.RuntimeException: Cause", exception.getMessage());
    }
}