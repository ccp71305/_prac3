package com.inttra.mercury.booking.elasticsearch;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MatchAllTest {

    @Test
    void testDefaultConstructorAndBoost() {
        MatchAll<Object> matchAll = new MatchAll<>();
        assertNull(matchAll.getBoost());

        matchAll.setBoost(2.5);
        assertEquals(2.5, matchAll.getBoost());
    }

    @Test
    void testSetBoostNull() {
        MatchAll<Object> matchAll = new MatchAll<>();
        matchAll.setBoost(null);
        assertNull(matchAll.getBoost());
    }

    @Test
    void testSizeAlwaysZero() {
        MatchAll<Object> matchAll = new MatchAll<>();
        assertEquals(0, matchAll.size());
    }

    @Test
    void testGetThrowsIndexOutOfBounds() {
        MatchAll<Object> matchAll = new MatchAll<>();
        assertThrows(IndexOutOfBoundsException.class, () -> matchAll.get(0));
        assertThrows(IndexOutOfBoundsException.class, () -> matchAll.get(-1));
    }
}