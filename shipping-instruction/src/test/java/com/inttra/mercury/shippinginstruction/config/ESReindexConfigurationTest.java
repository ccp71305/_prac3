package com.inttra.mercury.shippinginstruction.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link ESReindexConfiguration} simple POJO behavior.
 */
class ESReindexConfigurationTest {

    @Test
    @DisplayName("Default state should have all null fields")
    void testDefaultState() {
        ESReindexConfiguration cfg = new ESReindexConfiguration();
        assertNull(cfg.getSourceIndex());
        assertNull(cfg.getTargetIndex());
        assertNull(cfg.getAlias());
    }

    @Test
    @DisplayName("Setters should store provided values")
    void testSetters() {
        ESReindexConfiguration cfg = new ESReindexConfiguration();
        cfg.setSourceIndex("si_source");
        cfg.setTargetIndex("si_target");
        cfg.setAlias("si_alias");
        assertEquals("si_source", cfg.getSourceIndex());
        assertEquals("si_target", cfg.getTargetIndex());
        assertEquals("si_alias", cfg.getAlias());
    }

    @Test
    @DisplayName("Equals/hashCode for identical objects")
    void testEqualsHashCode() {
        ESReindexConfiguration a = new ESReindexConfiguration();
        ESReindexConfiguration b = new ESReindexConfiguration();
        a.setSourceIndex("A");
        a.setTargetIndex("B");
        a.setAlias("C");
        b.setSourceIndex("A");
        b.setTargetIndex("B");
        b.setAlias("C");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertTrue(a.toString().contains("A"));
    }
}
