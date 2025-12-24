package com.inttra.mercury.oceanschedules.process.inbound.util.edifact;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EdifactVoyageTypeTest {

    @Test
    void testVoyageNumberTypeGetAttribute() {
        assertEquals("VON", EdifactVoyageType.VOYAGE_NUMBER_TYPE.getAttribute());
    }

    @Test
    void testAlternateVoyageNumberTypeGetAttribute() {
        assertEquals("ZZZ", EdifactVoyageType.ALTERNATE_VOYAGE_NUMBER_TYPE.getAttribute());
    }

    @Test
    void testValueOf() {
        assertEquals(EdifactVoyageType.VOYAGE_NUMBER_TYPE, EdifactVoyageType.valueOf("VOYAGE_NUMBER_TYPE"));
        assertEquals(EdifactVoyageType.ALTERNATE_VOYAGE_NUMBER_TYPE, EdifactVoyageType.valueOf("ALTERNATE_VOYAGE_NUMBER_TYPE"));
    }

    @Test
    void testValues() {
        EdifactVoyageType[] values = EdifactVoyageType.values();
        assertEquals(2, values.length);
        assertTrue(containsValue(values, EdifactVoyageType.VOYAGE_NUMBER_TYPE));
        assertTrue(containsValue(values, EdifactVoyageType.ALTERNATE_VOYAGE_NUMBER_TYPE));
    }

    @Test
    void testName() {
        assertEquals("VOYAGE_NUMBER_TYPE", EdifactVoyageType.VOYAGE_NUMBER_TYPE.name());
        assertEquals("ALTERNATE_VOYAGE_NUMBER_TYPE", EdifactVoyageType.ALTERNATE_VOYAGE_NUMBER_TYPE.name());
    }

    private boolean containsValue(EdifactVoyageType[] values, EdifactVoyageType value) {
        for (EdifactVoyageType v : values) {
            if (v == value) {
                return true;
            }
        }
        return false;
    }
}
