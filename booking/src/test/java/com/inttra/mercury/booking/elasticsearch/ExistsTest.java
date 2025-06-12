package com.inttra.mercury.booking.elasticsearch;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ExistsTest {

    @Test
    void defaultConstructor_initializesFieldToNull() {
        Exists exists = new Exists();
        assertNull(exists.getField());
    }

    @Test
    void parameterizedConstructor_initializesFieldCorrectly() {
        String field = "testField";
        Exists exists = new Exists(field);
        assertEquals(field, exists.getField());
    }

    @Test
    void setField_updatesFieldCorrectly() {
        Exists exists = new Exists();
        String field = "updatedField";
        exists.setField(field);
        assertEquals(field, exists.getField());
    }

    @Test
    void getField_returnsCorrectFieldValue() {
        String field = "testField";
        Exists exists = new Exists(field);
        assertEquals(field, exists.getField());
    }
}