package com.inttra.mercury.booking.common.event;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RandomGeneratorTest {

    private final RandomGenerator generator = new RandomGenerator();

    @Test
    void testRandomUUID() {
        String uuid1 = generator.randomUUID();
        String uuid2 = generator.randomUUID();
        assertNotNull(uuid1);
        assertNotNull(uuid2);
        assertNotEquals(uuid1, uuid2);
        assertEquals(36, uuid1.length());
    }

    @Test
    void testRandomEventId() {
        String id1 = generator.randomEventId();
        String id2 = generator.randomEventId();
        assertNotNull(id1);
        assertNotNull(id2);
        assertNotEquals(id1, id2);
        assertEquals(36, id1.length());
    }

    @Test
    void testRandomNumericWithLength() {
        String num = generator.randomNumericWithLength(10);
        assertNotNull(num);
        assertEquals(10, num.length());
        assertTrue(num.matches("\\d{10}"));
    }

    @Test
    void testRandomNumericWithZeroLength() {
        String num = generator.randomNumericWithLength(0);
        assertNotNull(num);
        assertEquals(0, num.length());
    }

    @Test
    void testRandomNumericWithNegativeLength() {
        assertThrows(IllegalArgumentException.class, () -> generator.randomNumericWithLength(-1));
    }
}