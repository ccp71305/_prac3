package com.inttra.mercury.common.exception;


import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EDataSupplementationExceptionTest {

    @Test
    void testDefaultConstructor() {
        EDataSupplementationException exception = new EDataSupplementationException();
        assertEquals("The message is invalid or message generation failed", exception.getMessage());
    }

    @Test
    void testConstructorWithMessage() {
        EDataSupplementationException exception = new EDataSupplementationException("Custom message");
        assertEquals("Custom message", exception.getMessage());
    }

    @Test
    void testSetMessage() {
        EDataSupplementationException exception = new EDataSupplementationException();
        exception.setMessage("Updated message");
        assertEquals("Updated message", exception.getMessage());
    }
}