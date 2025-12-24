package com.inttra.mercury.oceanschedules.process.inbound.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DateResolverTest {

    @Test
    void testDateLengthUpperLimit() {
        assertEquals("12", DateResolver.DATE_LENGTH_UPPER_LIMIT.getAttribute());
    }

    @Test
    void testDateLengthLowerLimit() {
        assertEquals("8", DateResolver.DATE_LENGTH_LOWER_LIMIT.getAttribute());
    }

    @Test
    void testDateTimePattern() {
        assertEquals("yyyyMMddHHmm", DateResolver.DATE_TIME_PATTERN.getAttribute());
    }

    @Test
    void testInterchangeDateTimePattern() {
        assertEquals("yyMMddHHmm", DateResolver.INTERCHANGE_DATE_TIME_PATTERN.getAttribute());
    }

    @Test
    void testAppendTime() {
        assertEquals("0000", DateResolver.APPEND_TIME.getAttribute());
    }

    @Test
    void testValueOf() {
        assertEquals(DateResolver.DATE_LENGTH_UPPER_LIMIT, DateResolver.valueOf("DATE_LENGTH_UPPER_LIMIT"));
        assertEquals(DateResolver.DATE_LENGTH_LOWER_LIMIT, DateResolver.valueOf("DATE_LENGTH_LOWER_LIMIT"));
        assertEquals(DateResolver.DATE_TIME_PATTERN, DateResolver.valueOf("DATE_TIME_PATTERN"));
        assertEquals(DateResolver.INTERCHANGE_DATE_TIME_PATTERN, DateResolver.valueOf("INTERCHANGE_DATE_TIME_PATTERN"));
        assertEquals(DateResolver.APPEND_TIME, DateResolver.valueOf("APPEND_TIME"));
    }

    @Test
    void testValues() {
        DateResolver[] values = DateResolver.values();
        assertEquals(5, values.length);
        assertTrue(containsValue(values, DateResolver.DATE_LENGTH_UPPER_LIMIT));
        assertTrue(containsValue(values, DateResolver.DATE_LENGTH_LOWER_LIMIT));
        assertTrue(containsValue(values, DateResolver.DATE_TIME_PATTERN));
        assertTrue(containsValue(values, DateResolver.INTERCHANGE_DATE_TIME_PATTERN));
        assertTrue(containsValue(values, DateResolver.APPEND_TIME));
    }

    @Test
    void testEnumName() {
        assertEquals("DATE_LENGTH_UPPER_LIMIT", DateResolver.DATE_LENGTH_UPPER_LIMIT.name());
        assertEquals("DATE_LENGTH_LOWER_LIMIT", DateResolver.DATE_LENGTH_LOWER_LIMIT.name());
        assertEquals("DATE_TIME_PATTERN", DateResolver.DATE_TIME_PATTERN.name());
        assertEquals("INTERCHANGE_DATE_TIME_PATTERN", DateResolver.INTERCHANGE_DATE_TIME_PATTERN.name());
        assertEquals("APPEND_TIME", DateResolver.APPEND_TIME.name());
    }

    private boolean containsValue(DateResolver[] values, DateResolver value) {
        for (DateResolver v : values) {
            if (v == value) {
                return true;
            }
        }
        return false;
    }
}
