package com.inttra.mercury.oceanschedules.process.inbound.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PortPairPredicatePropertiesTest {

    @Test
    void testDateUpperLimit() {
        assertEquals("90", PortPairPredicateProperties.DATE_UPPER_LIMIT.getAttribute());
    }

    @Test
    void testHourLowerLimit() {
        assertEquals("6", PortPairPredicateProperties.HOUR_LOWER_LIMIT.getAttribute());
    }

    @Test
    void testValueOf() {
        assertEquals(PortPairPredicateProperties.DATE_UPPER_LIMIT, 
                     PortPairPredicateProperties.valueOf("DATE_UPPER_LIMIT"));
        assertEquals(PortPairPredicateProperties.HOUR_LOWER_LIMIT, 
                     PortPairPredicateProperties.valueOf("HOUR_LOWER_LIMIT"));
    }

    @Test
    void testValues() {
        PortPairPredicateProperties[] values = PortPairPredicateProperties.values();
        assertEquals(2, values.length);
        assertTrue(containsValue(values, PortPairPredicateProperties.DATE_UPPER_LIMIT));
        assertTrue(containsValue(values, PortPairPredicateProperties.HOUR_LOWER_LIMIT));
    }

    @Test
    void testEnumName() {
        assertEquals("DATE_UPPER_LIMIT", PortPairPredicateProperties.DATE_UPPER_LIMIT.name());
        assertEquals("HOUR_LOWER_LIMIT", PortPairPredicateProperties.HOUR_LOWER_LIMIT.name());
    }

    @Test
    void testDateUpperLimitAsInteger() {
        // Verify the attribute can be parsed as integer
        int upperLimit = Integer.parseInt(PortPairPredicateProperties.DATE_UPPER_LIMIT.getAttribute());
        assertEquals(90, upperLimit);
    }

    @Test
    void testHourLowerLimitAsInteger() {
        // Verify the attribute can be parsed as integer
        int lowerLimit = Integer.parseInt(PortPairPredicateProperties.HOUR_LOWER_LIMIT.getAttribute());
        assertEquals(6, lowerLimit);
    }

    private boolean containsValue(PortPairPredicateProperties[] values, PortPairPredicateProperties value) {
        for (PortPairPredicateProperties v : values) {
            if (v == value) {
                return true;
            }
        }
        return false;
    }
}
