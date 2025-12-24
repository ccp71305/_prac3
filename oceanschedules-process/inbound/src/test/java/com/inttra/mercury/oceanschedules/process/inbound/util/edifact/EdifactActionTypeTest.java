package com.inttra.mercury.oceanschedules.process.inbound.util.edifact;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EdifactActionTypeTest {

    @Test
    void testCancellationActionType() {
        assertEquals("1", EdifactActionType.CANCELLATION.getAttribute());
    }

    @Test
    void testReplaceActionType() {
        assertEquals("5", EdifactActionType.REPLACE.getAttribute());
    }

    @Test
    void testOriginalActionType() {
        assertEquals("9", EdifactActionType.ORIGINAL.getAttribute());
    }

    @Test
    void testReissueActionType() {
        assertEquals("18", EdifactActionType.REISSUE.getAttribute());
    }

    @Test
    void testValueOf() {
        assertEquals(EdifactActionType.CANCELLATION, EdifactActionType.valueOf("CANCELLATION"));
        assertEquals(EdifactActionType.REPLACE, EdifactActionType.valueOf("REPLACE"));
        assertEquals(EdifactActionType.ORIGINAL, EdifactActionType.valueOf("ORIGINAL"));
        assertEquals(EdifactActionType.REISSUE, EdifactActionType.valueOf("REISSUE"));
    }

    @Test
    void testValues() {
        EdifactActionType[] values = EdifactActionType.values();
        assertEquals(4, values.length);
        assertTrue(containsValue(values, EdifactActionType.CANCELLATION));
        assertTrue(containsValue(values, EdifactActionType.REPLACE));
        assertTrue(containsValue(values, EdifactActionType.ORIGINAL));
        assertTrue(containsValue(values, EdifactActionType.REISSUE));
    }

    @Test
    void testEnumName() {
        assertEquals("CANCELLATION", EdifactActionType.CANCELLATION.name());
        assertEquals("REPLACE", EdifactActionType.REPLACE.name());
        assertEquals("ORIGINAL", EdifactActionType.ORIGINAL.name());
        assertEquals("REISSUE", EdifactActionType.REISSUE.name());
    }

    private boolean containsValue(EdifactActionType[] values, EdifactActionType value) {
        for (EdifactActionType v : values) {
            if (v == value) {
                return true;
            }
        }
        return false;
    }
}
