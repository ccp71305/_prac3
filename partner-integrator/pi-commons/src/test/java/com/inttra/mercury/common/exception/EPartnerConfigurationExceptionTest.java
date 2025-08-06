package com.inttra.mercury.common.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EPartnerConfigurationExceptionTest {

    @Test
    void testDefaultConstructor() {
        EPartnerConfigurationException exception = new EPartnerConfigurationException();
        assertEquals("Parnter configuration loading failed", exception.getMessage());
    }

    @Test
    void testConstructorWithMessage() {
        EPartnerConfigurationException exception = new EPartnerConfigurationException("Custom error message");
        assertEquals("Custom error message", exception.getMessage());
    }

    @Test
    void testSetMessage() {
        EPartnerConfigurationException exception = new EPartnerConfigurationException();
        exception.setMessage("Updated message");
        assertEquals("Updated message", exception.getMessage());
    }
}