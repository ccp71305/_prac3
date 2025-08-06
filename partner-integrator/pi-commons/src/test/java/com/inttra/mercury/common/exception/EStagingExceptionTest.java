package com.inttra.mercury.common.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EStagingExceptionTest {

    @Test
    void testDefaultConstructor() {
        EStagingException exception = new EStagingException();
        assertEquals("The message is invalid or message generation failed", exception.getMessage());
    }

    @Test
    void testConstructorWithMessage() {
        EStagingException exception = new EStagingException("Custom error message");
        assertEquals("Custom error message", exception.getMessage());
    }

    @Test
    void testSetMessage() {
        EStagingException exception = new EStagingException();
        exception.setMessage("Updated message");
        assertEquals("Updated message", exception.getMessage());
    }
}