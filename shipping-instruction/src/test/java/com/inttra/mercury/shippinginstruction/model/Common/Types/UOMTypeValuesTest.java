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
 * Test class for UOMTypeValues enum.
 * Covers all enum values, fromValue, value(), and error cases.
 */
class UOMTypeValuesTest {

    @ParameterizedTest
    @EnumSource(UOMTypeValues.class)
    @DisplayName("Test value() returns correct string for all enum values")
    void testValueMethod(UOMTypeValues uom) {
        assertNotNull(uom.value());
        assertFalse(uom.value().isEmpty());
        assertEquals(uom, UOMTypeValues.fromValue(uom.value()));
    }

    @ParameterizedTest
    @EnumSource(UOMTypeValues.class)
    @DisplayName("Test fromValue returns correct enum for all valid strings")
    void testFromValueValid(UOMTypeValues uom) {
        UOMTypeValues result = UOMTypeValues.fromValue(uom.value());
        assertEquals(uom, result);
    }

    @Test
    @DisplayName("Test fromValue throws IllegalArgumentException for invalid string")
    void testFromValueInvalid() {
        assertThrows(IllegalArgumentException.class, () -> UOMTypeValues.fromValue("INVALID"));
        assertThrows(IllegalArgumentException.class, () -> UOMTypeValues.fromValue(""));
        assertThrows(IllegalArgumentException.class, () -> UOMTypeValues.fromValue(null));
    }

    @Test
    @DisplayName("Test all enum values are unique")
    void testEnumValuesUnique() {
        java.util.Set<String> values = new java.util.HashSet<>();
        for (UOMTypeValues uom : UOMTypeValues.values()) {
            assertTrue(values.add(uom.value()), "Duplicate value: " + uom.value());
        }
    }

    @Test
    @DisplayName("Test toString returns enum name")
    void testToString() {
        for (UOMTypeValues uom : UOMTypeValues.values()) {
            assertTrue(uom.toString().contains(uom.name()));
        }
    }
}
