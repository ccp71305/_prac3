package com.inttra.mercury.shippinginstruction.model.Common.Artifacts;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Tests for {@link WeightType} enum.
 * Covers all enum values, description mapping, and object methods.
 */
class WeightTypeTest {

    @ParameterizedTest
    @EnumSource(WeightType.class)
    @DisplayName("Enum value description is correct")
    void testEnumValueDescription(WeightType type) {
        switch (type) {
            case KGM -> assertEquals("Kilograms", type.getDescription());
            case LBR -> assertEquals("Pounds", type.getDescription());
            default -> fail("Unknown WeightType value: " + type);
        }
    }

    @Test
    @DisplayName("Enum values are not null and unique")
    void testEnumValuesNotNullAndUnique() {
        assertNotNull(WeightType.KGM);
        assertNotNull(WeightType.LBR);
        assertNotEquals(WeightType.KGM, WeightType.LBR);
    }

    @Test
    @DisplayName("toString returns enum name")
    void testToStringReturnsName() {
        assertEquals("KGM", WeightType.KGM.toString());
        assertEquals("LBR", WeightType.LBR.toString());
    }

    @Test
    @DisplayName("equals and hashCode contract")
    void testEqualsAndHashCode() {
        assertEquals(WeightType.KGM, WeightType.valueOf("KGM"));
        assertEquals(WeightType.LBR, WeightType.valueOf("LBR"));
        assertEquals(WeightType.KGM.hashCode(), WeightType.valueOf("KGM").hashCode());
    }
}
