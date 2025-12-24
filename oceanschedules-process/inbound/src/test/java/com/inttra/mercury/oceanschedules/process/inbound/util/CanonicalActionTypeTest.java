package com.inttra.mercury.oceanschedules.process.inbound.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CanonicalActionTypeTest {

    @Test
    void testCancellationActionType() {
        assertEquals("Cancellation", CanonicalActionType.CANCELLATION.getAttribute());
    }

    @Test
    void testReplaceActionType() {
        assertEquals("Replace", CanonicalActionType.REPLACE.getAttribute());
    }

    @Test
    void testOriginalActionType() {
        assertEquals("Original", CanonicalActionType.ORIGINAL.getAttribute());
    }

    @Test
    void testReissueActionType() {
        assertEquals("Reissue", CanonicalActionType.REISSUE.getAttribute());
    }

    @Test
    void testValueOf() {
        assertEquals(CanonicalActionType.CANCELLATION, CanonicalActionType.valueOf("CANCELLATION"));
        assertEquals(CanonicalActionType.REPLACE, CanonicalActionType.valueOf("REPLACE"));
        assertEquals(CanonicalActionType.ORIGINAL, CanonicalActionType.valueOf("ORIGINAL"));
        assertEquals(CanonicalActionType.REISSUE, CanonicalActionType.valueOf("REISSUE"));
    }

    @Test
    void testValues() {
        CanonicalActionType[] values = CanonicalActionType.values();
        assertEquals(4, values.length);
        assertTrue(containsValue(values, CanonicalActionType.CANCELLATION));
        assertTrue(containsValue(values, CanonicalActionType.REPLACE));
        assertTrue(containsValue(values, CanonicalActionType.ORIGINAL));
        assertTrue(containsValue(values, CanonicalActionType.REISSUE));
    }

    @Test
    void testEnumName() {
        assertEquals("CANCELLATION", CanonicalActionType.CANCELLATION.name());
        assertEquals("REPLACE", CanonicalActionType.REPLACE.name());
        assertEquals("ORIGINAL", CanonicalActionType.ORIGINAL.name());
        assertEquals("REISSUE", CanonicalActionType.REISSUE.name());
    }

    private boolean containsValue(CanonicalActionType[] values, CanonicalActionType value) {
        for (CanonicalActionType v : values) {
            if (v == value) {
                return true;
            }
        }
        return false;
    }
}
