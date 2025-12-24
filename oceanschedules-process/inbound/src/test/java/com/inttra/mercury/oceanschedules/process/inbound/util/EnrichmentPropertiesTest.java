package com.inttra.mercury.oceanschedules.process.inbound.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EnrichmentPropertiesTest {

    @Test
    void testDefaultLloydsNumber() {
        assertEquals("9999999", EnrichmentProperties.DEFAULT_LLOYDS_NUMBER.getAttribute());
    }

    @Test
    void testDefaultVesselName() {
        assertEquals("TO BE DECIDED", EnrichmentProperties.DEFAULT_VESSEL_NAME.getAttribute());
    }

    @Test
    void testServiceNameLength() {
        assertEquals("60", EnrichmentProperties.SERVICE_NAME_LENGTH.getAttribute());
    }

    @Test
    void testValueOf() {
        assertEquals(EnrichmentProperties.DEFAULT_LLOYDS_NUMBER, 
                     EnrichmentProperties.valueOf("DEFAULT_LLOYDS_NUMBER"));
        assertEquals(EnrichmentProperties.DEFAULT_VESSEL_NAME, 
                     EnrichmentProperties.valueOf("DEFAULT_VESSEL_NAME"));
        assertEquals(EnrichmentProperties.SERVICE_NAME_LENGTH, 
                     EnrichmentProperties.valueOf("SERVICE_NAME_LENGTH"));
    }

    @Test
    void testValues() {
        EnrichmentProperties[] values = EnrichmentProperties.values();
        assertEquals(3, values.length);
        assertTrue(containsValue(values, EnrichmentProperties.DEFAULT_LLOYDS_NUMBER));
        assertTrue(containsValue(values, EnrichmentProperties.DEFAULT_VESSEL_NAME));
        assertTrue(containsValue(values, EnrichmentProperties.SERVICE_NAME_LENGTH));
    }

    @Test
    void testEnumName() {
        assertEquals("DEFAULT_LLOYDS_NUMBER", EnrichmentProperties.DEFAULT_LLOYDS_NUMBER.name());
        assertEquals("DEFAULT_VESSEL_NAME", EnrichmentProperties.DEFAULT_VESSEL_NAME.name());
        assertEquals("SERVICE_NAME_LENGTH", EnrichmentProperties.SERVICE_NAME_LENGTH.name());
    }

    @Test
    void testServiceNameLengthAsInteger() {
        // Verify the attribute can be parsed as integer
        int length = Integer.parseInt(EnrichmentProperties.SERVICE_NAME_LENGTH.getAttribute());
        assertEquals(60, length);
    }

    @Test
    void testDefaultLloydsNumberAsInteger() {
        // Verify the attribute can be parsed as integer
        int lloydsNumber = Integer.parseInt(EnrichmentProperties.DEFAULT_LLOYDS_NUMBER.getAttribute());
        assertEquals(9999999, lloydsNumber);
    }

    private boolean containsValue(EnrichmentProperties[] values, EnrichmentProperties value) {
        for (EnrichmentProperties v : values) {
            if (v == value) {
                return true;
            }
        }
        return false;
    }
}
