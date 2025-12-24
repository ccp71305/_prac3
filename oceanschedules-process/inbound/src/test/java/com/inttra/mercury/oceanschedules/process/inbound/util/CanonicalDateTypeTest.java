package com.inttra.mercury.oceanschedules.process.inbound.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CanonicalDateTypeTest {

    @Test
    void testEstimatedArrivalDate() {
        CanonicalDateType dateType = CanonicalDateType.ESTIMATED_ARRIVAL_DATE;
        assertNotNull(dateType);
        assertEquals("ESTIMATED_ARRIVAL_DATE", dateType.name());
    }

    @Test
    void testActualArrivalDate() {
        CanonicalDateType dateType = CanonicalDateType.ACTUAL_ARRIVAL_DATE;
        assertNotNull(dateType);
        assertEquals("ACTUAL_ARRIVAL_DATE", dateType.name());
    }

    @Test
    void testEstimatedDepartureDate() {
        CanonicalDateType dateType = CanonicalDateType.ESTIMATED_DEPARTURE_DATE;
        assertNotNull(dateType);
        assertEquals("ESTIMATED_DEPARTURE_DATE", dateType.name());
    }

    @Test
    void testActualDepartureDate() {
        CanonicalDateType dateType = CanonicalDateType.ACTUAL_DEPARTURE_DATE;
        assertNotNull(dateType);
        assertEquals("ACTUAL_DEPARTURE_DATE", dateType.name());
    }

    @Test
    void testValueOf() {
        assertEquals(CanonicalDateType.ESTIMATED_ARRIVAL_DATE, 
                     CanonicalDateType.valueOf("ESTIMATED_ARRIVAL_DATE"));
        assertEquals(CanonicalDateType.ACTUAL_ARRIVAL_DATE, 
                     CanonicalDateType.valueOf("ACTUAL_ARRIVAL_DATE"));
        assertEquals(CanonicalDateType.ESTIMATED_DEPARTURE_DATE, 
                     CanonicalDateType.valueOf("ESTIMATED_DEPARTURE_DATE"));
        assertEquals(CanonicalDateType.ACTUAL_DEPARTURE_DATE, 
                     CanonicalDateType.valueOf("ACTUAL_DEPARTURE_DATE"));
    }

    @Test
    void testValues() {
        CanonicalDateType[] values = CanonicalDateType.values();
        assertEquals(4, values.length);
        assertTrue(containsValue(values, CanonicalDateType.ESTIMATED_ARRIVAL_DATE));
        assertTrue(containsValue(values, CanonicalDateType.ACTUAL_ARRIVAL_DATE));
        assertTrue(containsValue(values, CanonicalDateType.ESTIMATED_DEPARTURE_DATE));
        assertTrue(containsValue(values, CanonicalDateType.ACTUAL_DEPARTURE_DATE));
    }

    @Test
    void testEnumOrdinal() {
        // Verify the ordinal values (order in enum)
        assertEquals(0, CanonicalDateType.ESTIMATED_ARRIVAL_DATE.ordinal());
        assertEquals(1, CanonicalDateType.ACTUAL_ARRIVAL_DATE.ordinal());
        assertEquals(2, CanonicalDateType.ESTIMATED_DEPARTURE_DATE.ordinal());
        assertEquals(3, CanonicalDateType.ACTUAL_DEPARTURE_DATE.ordinal());
    }

    private boolean containsValue(CanonicalDateType[] values, CanonicalDateType value) {
        for (CanonicalDateType v : values) {
            if (v == value) {
                return true;
            }
        }
        return false;
    }
}
