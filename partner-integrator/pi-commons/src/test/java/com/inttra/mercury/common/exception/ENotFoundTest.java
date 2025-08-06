package com.inttra.mercury.common.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ENotFoundTest {

    @Test
    void testDefaultConstructor() {
        ENotFound exception = new ENotFound();
        assertEquals("Can't find what you looking for...", exception.getMessage());
    }

    @Test
    void testConstructorWithMessage() {
        ENotFound exception = new ENotFound("Custom error message");
        assertEquals("Custom error message", exception.getMessage());
    }
}