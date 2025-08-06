package com.inttra.mercury.booking.elasticsearch;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class PrefixTest {
    @Test
    public void prefixConstructorInitializesFieldsCorrectly() {
        Prefix prefix = new Prefix("testName", "testValue");
        assertEquals(prefix.getName(), "testName");
        assertEquals(prefix.getValue(), "testValue");
    }

    @Test
    public void getNameReturnsCorrectValue() {
        Prefix prefix = new Prefix("testName", "testValue");
        assertEquals(prefix.getName(), "testName");
    }

    @Test
    public void setNameUpdatesNameField() {
        Prefix prefix = new Prefix("testName", "testValue");
        prefix.setName("newName");
        assertEquals(prefix.getName(), "newName");
    }

    @Test
    public void getValueReturnsCorrectValue() {
        Prefix prefix = new Prefix("testName", "testValue");
        assertEquals(prefix.getValue(), "testValue");
    }

    @Test
    public void setValueUpdatesValueField() {
        Prefix prefix = new Prefix("testName", "testValue");
        prefix.setValue("newValue");
        assertEquals(prefix.getValue(), "newValue");
    }

    @Test
    public void prefixHandlesNullName() {
        Prefix prefix = new Prefix(null, "testValue");
        assertNull(prefix.getName());
        assertEquals(prefix.getValue(), "testValue");
    }

    @Test
    public void prefixHandlesNullValue() {
        Prefix prefix = new Prefix("testName", null);
        assertEquals(prefix.getName(), "testName");
        assertNull(prefix.getValue());
    }
}
