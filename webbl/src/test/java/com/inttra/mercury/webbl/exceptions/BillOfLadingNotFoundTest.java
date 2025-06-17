package com.inttra.mercury.webbl.exceptions;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BillOfLadingNotFoundTest {

    @Test
    void testDefaultConstructor() {
        BillOfLadingNotFound exception = new BillOfLadingNotFound();
        assertEquals("Bill of Lading could not found from the system for the provide Bill of Lading number", exception.getMessage());
    }

    @Test
    void testCustomMessageConstructor() {
        String customMessage = "Custom error message";
        BillOfLadingNotFound exception = new BillOfLadingNotFound(customMessage);
        assertEquals(customMessage, exception.getMessage());
    }
}