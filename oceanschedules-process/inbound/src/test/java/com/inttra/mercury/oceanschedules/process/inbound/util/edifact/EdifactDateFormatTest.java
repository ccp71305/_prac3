package com.inttra.mercury.oceanschedules.process.inbound.util.edifact;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EdifactDateFormatTest {

    @Test
    void testCCYYMMDDGetAttribute() {
        assertEquals("102", EdifactDateFormat.CCYYMMDD.getAttribute());
    }

    @Test
    void testCCYYMMDDGetFormat() {
        assertEquals("CCYYMMDD", EdifactDateFormat.CCYYMMDD.getFormat());
    }

    @Test
    void testCCYYMMDDHHMMGetAttribute() {
        assertEquals("203", EdifactDateFormat.CCYYMMDDHHMM.getAttribute());
    }

    @Test
    void testCCYYMMDDHHMMGetFormat() {
        assertEquals("CCYYMMDDHHMM", EdifactDateFormat.CCYYMMDDHHMM.getFormat());
    }

    @Test
    void testValueOf() {
        assertEquals(EdifactDateFormat.CCYYMMDD, EdifactDateFormat.valueOf("CCYYMMDD"));
        assertEquals(EdifactDateFormat.CCYYMMDDHHMM, EdifactDateFormat.valueOf("CCYYMMDDHHMM"));
    }

    @Test
    void testValues() {
        EdifactDateFormat[] values = EdifactDateFormat.values();
        assertEquals(2, values.length);
        assertTrue(containsValue(values, EdifactDateFormat.CCYYMMDD));
        assertTrue(containsValue(values, EdifactDateFormat.CCYYMMDDHHMM));
    }

    @Test
    void testName() {
        assertEquals("CCYYMMDD", EdifactDateFormat.CCYYMMDD.name());
        assertEquals("CCYYMMDDHHMM", EdifactDateFormat.CCYYMMDDHHMM.name());
    }

    private boolean containsValue(EdifactDateFormat[] values, EdifactDateFormat value) {
        for (EdifactDateFormat v : values) {
            if (v == value) {
                return true;
            }
        }
        return false;
    }
}
