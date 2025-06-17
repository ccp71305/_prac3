package com.inttra.mercury.webbl.exceptions;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CarrierNotFoundTest {

    @Test
    void testDefaultConstructor() {
        CarrierNotFound exception = new CarrierNotFound();
        assertEquals("Could not extract the Carrier Details from PDF file name", exception.getMessage());
    }

    @Test
    void testCustomMessageConstructor() {
        String customMessage = "Custom error message";
        CarrierNotFound exception = new CarrierNotFound(customMessage);
        assertEquals(customMessage, exception.getMessage());
    }
}