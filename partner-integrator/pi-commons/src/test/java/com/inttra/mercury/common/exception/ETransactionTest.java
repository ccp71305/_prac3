package com.inttra.mercury.common.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ETransactionTest {

    @Test
    void testConstructorWithMessage() {
        ETransaction exception = new ETransaction("Custom error message");
        assertEquals("Custom error message", exception.getMessage());
    }

    @Test
    void testConstructorWithMessageAndThrowable() {
        Throwable cause = new RuntimeException("Cause of the error");
        ETransaction exception = new ETransaction("Custom error message", cause);
        assertEquals("Custom error message", exception.getMessage());
        assertEquals(cause, exception.getCause());
    }
}