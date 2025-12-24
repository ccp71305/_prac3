package com.inttra.mercury.shippinginstruction.model.Common.Artifacts;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link VolumeType} enum.
 * Covers enum values, description, and object methods.
 */
class VolumeTypeTest {

    @ParameterizedTest
    @EnumSource(VolumeType.class)
    @DisplayName("Enum values and description are correct")
    void testEnumValuesAndDescription(VolumeType type) {
        assertNotNull(type.name());
        assertNotNull(type.getDescription());
        switch (type) {
            case FTQ -> assertEquals("Cubic Feet", type.getDescription());
            case MTQ -> assertEquals("Cubic Meters", type.getDescription());
        }
    }

    @Test
    @DisplayName("Enum toString, equals, and hashCode contract")
    void testObjectMethods() {
        VolumeType ftq1 = VolumeType.FTQ;
        VolumeType ftq2 = VolumeType.valueOf("FTQ");
        assertEquals(ftq1, ftq2);
        assertEquals(ftq1.hashCode(), ftq2.hashCode());
        assertTrue(ftq1.toString().contains("FTQ"));
    }
}
