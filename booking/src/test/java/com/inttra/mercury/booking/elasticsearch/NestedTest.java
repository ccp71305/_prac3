package com.inttra.mercury.booking.elasticsearch;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class NestedTest {

    @Test
    void testDefaultConstructor() {
        Nested nested = new Nested();
        assertNull(nested.getPath());
        assertNull(nested.getScore_mode());
        assertNull(nested.getQuery());
    }

    @Test
    void testConstructorWithAllArgs() {
        CompositeQuery query = new CompositeQuery();
        Nested nested = new Nested("myPath", "score", query);
        assertEquals("myPath", nested.getPath());
        assertEquals("score", nested.getScore_mode());
        assertEquals(query, nested.getQuery());
    }

    @Test
    void testConstructorWithPathAndQuery() {
        CompositeQuery query = new CompositeQuery();
        Nested nested = new Nested("myPath", query);
        assertEquals("myPath", nested.getPath());
        assertNull(nested.getScore_mode());
        assertEquals(query, nested.getQuery());
    }

    @Test
    void testSettersAndGetters() {
        Nested nested = new Nested();
        CompositeQuery query = new CompositeQuery();

        nested.setPath("testPath");
        nested.setScore_mode("avg");
        nested.setQuery(query);

        assertEquals("testPath", nested.getPath());
        assertEquals("avg", nested.getScore_mode());
        assertEquals(query, nested.getQuery());
    }
}