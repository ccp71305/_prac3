package com.inttra.mercury.shippinginstruction.model.Common.Types;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test class for ShipmentFlashPointType enum.
 * Covers all enum values, fromValue, value(), and error cases.
 */
class ShipmentFlashPointTypeTest {

    @ParameterizedTest
    @EnumSource(ShipmentFlashPointType.class)
    @DisplayName("Test value() returns correct string for all enum values")
    void testValueMethod(ShipmentFlashPointType type) {
        assertNotNull(type.value());
        assertFalse(type.value().isEmpty());
        assertEquals(type, ShipmentFlashPointType.fromValue(type.value()));
    }

    @ParameterizedTest
    @EnumSource(ShipmentFlashPointType.class)
    @DisplayName("Test fromValue returns correct enum for all valid strings")
    void testFromValueValid(ShipmentFlashPointType type) {
        ShipmentFlashPointType result = ShipmentFlashPointType.fromValue(type.value());
        assertEquals(type, result);
    }

    @Test
    @DisplayName("Test fromValue throws IllegalArgumentException for invalid string")
    void testFromValueInvalid() {
        assertThrows(IllegalArgumentException.class, () -> ShipmentFlashPointType.fromValue("INVALID"));
        assertThrows(IllegalArgumentException.class, () -> ShipmentFlashPointType.fromValue(""));
        assertThrows(IllegalArgumentException.class, () -> ShipmentFlashPointType.fromValue(null));
    }

    @Test
    @DisplayName("Test all enum values are unique")
    void testEnumValuesUnique() {
        java.util.Set<String> values = new java.util.HashSet<>();
        for (ShipmentFlashPointType type : ShipmentFlashPointType.values()) {
            assertTrue(values.add(type.value()), "Duplicate value: " + type.value());
        }
    }

    @Test
    @DisplayName("Test toString returns enum name")
    void testToString() {
        for (ShipmentFlashPointType type : ShipmentFlashPointType.values()) {
            assertTrue(type.toString().contains(type.name()));
        }
    }
}
