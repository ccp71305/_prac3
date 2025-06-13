package com.inttra.mercury.webbl.exceptions;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BLNumberNotFoundTest {

    @Test
    void testDefaultConstructor() {
        BLNumberNotFound exception = new BLNumberNotFound();
        assertEquals("Could not extract the Bill of Lading number from PDF file name", exception.getMessage());
    }

    @Test
    void testCustomMessageConstructor() {
        String customMessage = "Custom error message";
        BLNumberNotFound exception = new BLNumberNotFound(customMessage);
        assertEquals(customMessage, exception.getMessage());
    }
}