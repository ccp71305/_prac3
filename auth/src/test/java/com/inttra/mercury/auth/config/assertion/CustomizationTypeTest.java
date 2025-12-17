package com.inttra.mercury.auth.config.assertion;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive tests for CustomizationType enum.
 */
class CustomizationTypeTest {

    @Test
    @DisplayName("Test all enum values are present and correct")
    void testEnumValues() {
        CustomizationType[] values = CustomizationType.values();
        assertEquals(3, values.length);
        assertArrayEquals(
                new CustomizationType[]{
                        CustomizationType.AppendIDPNameAsSuffix,
                        CustomizationType.ExtendedAttributes,
                        CustomizationType.NameID
                },
                values
        );
    }

    @ParameterizedTest
    @EnumSource(CustomizationType.class)
    @DisplayName("Test valueOf returns correct enum for each name")
    void testValueOf(CustomizationType type) {
        assertEquals(type, CustomizationType.valueOf(type.name()));
    }

    @Test
    @DisplayName("Test toString returns enum name")
    void testToString() {
        for (CustomizationType type : CustomizationType.values()) {
            assertEquals(type.name(), type.toString());
        }
    }

    @Test
    @DisplayName("Test valueOf throws IllegalArgumentException for invalid name")
    void testValueOfInvalid() {
        assertThrows(IllegalArgumentException.class, () -> CustomizationType.valueOf("INVALID"));
        assertThrows(IllegalArgumentException.class, () -> CustomizationType.valueOf(""));
    }

    @Test
    @DisplayName("Test enum is immutable and unique")
    void testEnumImmutabilityAndUniqueness() {
        CustomizationType a = CustomizationType.AppendIDPNameAsSuffix;
        CustomizationType b = CustomizationType.valueOf("AppendIDPNameAsSuffix");
        assertSame(a, b);
    }
}
