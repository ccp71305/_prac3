package com.inttra.mercury.shippinginstruction.model.Common.Types;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test class for TemperatureType enum.
 * Covers all enum values and description.
 */
class TemperatureTypeTest {

    @ParameterizedTest
    @EnumSource(TemperatureType.class)
    @DisplayName("Test getDescription returns expected value for all enums")
    void testGetDescription(TemperatureType type) {
        assertNotNull(type.getDescription());
        assertFalse(type.getDescription().isEmpty());
    }

    @Test
    @DisplayName("Test all enum values are unique")
    void testEnumValuesUnique() {
        java.util.Set<String> descriptions = new java.util.HashSet<>();
        for (TemperatureType type : TemperatureType.values()) {
            assertTrue(descriptions.add(type.getDescription()), "Duplicate description: " + type.getDescription());
        }
    }

    @Test
    @DisplayName("Test toString returns enum name")
    void testToString() {
        for (TemperatureType type : TemperatureType.values()) {
            assertTrue(type.toString().contains(type.name()));
        }
    }
}
