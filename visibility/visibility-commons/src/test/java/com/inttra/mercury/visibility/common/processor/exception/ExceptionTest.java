package com.inttra.mercury.visibility.common.processor.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExceptionTest {

    @Test
    public void testConstructor() {
        ProcessingException exception = new ProcessingException("exception");
        assertEquals("exception", exception.getMessage());
        exception = new ProcessingException("NPE", new NullPointerException());
        assertEquals("NPE", exception.getMessage());
        exception = new ProcessingException("Illegal Argument", new IllegalArgumentException());
        assertEquals("Illegal Argument", exception.getMessage());

        RecoverableException exception2 = new RecoverableException("RecoverableException");
        assertEquals("RecoverableException", exception2.getMessage());
        exception2 = new RecoverableException("NPE", new NullPointerException());
        assertEquals("NPE", exception2.getMessage());
        exception2 = new RecoverableException("Illegal Argument", new IllegalArgumentException());
        assertEquals("Illegal Argument", exception2.getMessage());
    }
}