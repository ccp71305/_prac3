package com.inttra.mercury.oceanschedules.process.inbound.util.edifact;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EdifactDateTypeTest {

    @Test
    void testEstimatedArrivalDateGetAttribute() {
        assertEquals("132", EdifactDateType.ESTIMATED_ARRIVAL_DATE.getAttribute());
    }

    @Test
    void testActualArrivalDateGetAttribute() {
        assertEquals("178", EdifactDateType.ACTUAL_ARRIVAL_DATE.getAttribute());
    }

    @Test
    void testEstimatedDepartureDateGetAttribute() {
        assertEquals("133", EdifactDateType.ESTIMATED_DEPARTURE_DATE.getAttribute());
    }

    @Test
    void testActualDepartureDateGetAttribute() {
        assertEquals("186", EdifactDateType.ACTUAL_DEPARTURE_DATE.getAttribute());
    }

    @Test
    void testValueOf() {
        assertEquals(EdifactDateType.ESTIMATED_ARRIVAL_DATE, EdifactDateType.valueOf("ESTIMATED_ARRIVAL_DATE"));
        assertEquals(EdifactDateType.ACTUAL_ARRIVAL_DATE, EdifactDateType.valueOf("ACTUAL_ARRIVAL_DATE"));
        assertEquals(EdifactDateType.ESTIMATED_DEPARTURE_DATE, EdifactDateType.valueOf("ESTIMATED_DEPARTURE_DATE"));
        assertEquals(EdifactDateType.ACTUAL_DEPARTURE_DATE, EdifactDateType.valueOf("ACTUAL_DEPARTURE_DATE"));
    }

    @Test
    void testValues() {
        EdifactDateType[] values = EdifactDateType.values();
        assertEquals(4, values.length);
        assertTrue(containsValue(values, EdifactDateType.ESTIMATED_ARRIVAL_DATE));
        assertTrue(containsValue(values, EdifactDateType.ACTUAL_ARRIVAL_DATE));
        assertTrue(containsValue(values, EdifactDateType.ESTIMATED_DEPARTURE_DATE));
        assertTrue(containsValue(values, EdifactDateType.ACTUAL_DEPARTURE_DATE));
    }

    @Test
    void testName() {
        assertEquals("ESTIMATED_ARRIVAL_DATE", EdifactDateType.ESTIMATED_ARRIVAL_DATE.name());
        assertEquals("ACTUAL_ARRIVAL_DATE", EdifactDateType.ACTUAL_ARRIVAL_DATE.name());
        assertEquals("ESTIMATED_DEPARTURE_DATE", EdifactDateType.ESTIMATED_DEPARTURE_DATE.name());
        assertEquals("ACTUAL_DEPARTURE_DATE", EdifactDateType.ACTUAL_DEPARTURE_DATE.name());
    }

    private boolean containsValue(EdifactDateType[] values, EdifactDateType value) {
        for (EdifactDateType v : values) {
            if (v == value) {
                return true;
            }
        }
        return false;
    }
}
