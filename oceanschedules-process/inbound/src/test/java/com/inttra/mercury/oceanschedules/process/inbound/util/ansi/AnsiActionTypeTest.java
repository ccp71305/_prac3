package com.inttra.mercury.oceanschedules.process.inbound.util.ansi;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AnsiActionTypeTest {

    @Test
    void testCancellationActionType() {
        assertEquals("1", AnsiActionType.CANCELLATION.getAttribute());
    }

    @Test
    void testReplaceActionType() {
        assertEquals("5", AnsiActionType.REPLACE.getAttribute());
    }

    @Test
    void testOriginalActionType() {
        assertEquals("9", AnsiActionType.ORIGINAL.getAttribute());
    }

    @Test
    void testReissueActionType() {
        assertEquals("18", AnsiActionType.REISSUE.getAttribute());
    }

    @Test
    void testValueOf() {
        assertEquals(AnsiActionType.CANCELLATION, AnsiActionType.valueOf("CANCELLATION"));
        assertEquals(AnsiActionType.REPLACE, AnsiActionType.valueOf("REPLACE"));
        assertEquals(AnsiActionType.ORIGINAL, AnsiActionType.valueOf("ORIGINAL"));
        assertEquals(AnsiActionType.REISSUE, AnsiActionType.valueOf("REISSUE"));
    }

    @Test
    void testValues() {
        AnsiActionType[] values = AnsiActionType.values();
        assertEquals(4, values.length);
        assertTrue(containsValue(values, AnsiActionType.CANCELLATION));
        assertTrue(containsValue(values, AnsiActionType.REPLACE));
        assertTrue(containsValue(values, AnsiActionType.ORIGINAL));
        assertTrue(containsValue(values, AnsiActionType.REISSUE));
    }

    @Test
    void testEnumName() {
        assertEquals("CANCELLATION", AnsiActionType.CANCELLATION.name());
        assertEquals("REPLACE", AnsiActionType.REPLACE.name());
        assertEquals("ORIGINAL", AnsiActionType.ORIGINAL.name());
        assertEquals("REISSUE", AnsiActionType.REISSUE.name());
    }

    private boolean containsValue(AnsiActionType[] values, AnsiActionType value) {
        for (AnsiActionType v : values) {
            if (v == value) {
                return true;
            }
        }
        return false;
    }
}
