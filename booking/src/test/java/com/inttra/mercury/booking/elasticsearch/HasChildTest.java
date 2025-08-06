package com.inttra.mercury.booking.elasticsearch;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class HasChildTest {

    @Test
    void testNoArgsConstructor() {
        HasChild hasChild = new HasChild();
        assertNull(hasChild.getType());
        assertNull(hasChild.getBool());
    }

    @Test
    void testAllArgsConstructor() {
        Bool boolObj = new Bool();
        HasChild hasChild = new HasChild("childType", boolObj);
        assertEquals("childType", hasChild.getType());
        assertEquals(boolObj, hasChild.getBool());
    }

    @Test
    void testSettersAndGetters() {
        HasChild hasChild = new HasChild();
        Bool boolObj = new Bool();
        hasChild.setType("type1");
        hasChild.setBool(boolObj);

        assertEquals("type1", hasChild.getType());
        assertEquals(boolObj, hasChild.getBool());
    }

    @Test
    void testSetNullValues() {
        HasChild hasChild = new HasChild();
        hasChild.setType(null);
        hasChild.setBool(null);

        assertNull(hasChild.getType());
        assertNull(hasChild.getBool());
    }
}