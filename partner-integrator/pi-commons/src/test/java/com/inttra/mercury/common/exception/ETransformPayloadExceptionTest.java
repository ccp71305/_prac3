package com.inttra.mercury.common.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ETransformPayloadExceptionTest {

    @Test
    void testDefaultConstructor() {
        ETransformPayloadException exception = new ETransformPayloadException();
        assertEquals("The message is invalid or message generation failed", exception.getMessage());
    }

    @Test
    void testConstructorWithMessage() {
        ETransformPayloadException exception = new ETransformPayloadException("Custom error message");
        assertEquals("Custom error message", exception.getMessage());
    }

    @Test
    void testSetMessage() {
        ETransformPayloadException exception = new ETransformPayloadException();
        exception.setMessage("Updated message");
        assertEquals("Updated message", exception.getMessage());
    }
}