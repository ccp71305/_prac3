package com.inttra.mercury.shippinginstruction.model.Common.Artifacts;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link Weight} class.
 * Covers constructor, builder, validation, and isInvalidWeight logic.
 */
class WeightTest {

    @Test
    @DisplayName("AllArgsConstructor and field assignment")
    void testAllArgsConstructor() {
        Weight w = new Weight(WeightType.KGM, "123.456");
        assertEquals(WeightType.KGM, w.getWeightType());
        assertEquals("123.456", w.getWeightValue());
    }

    @Test
    @DisplayName("NoArgsConstructor and setters")
    void testNoArgsConstructorAndSetters() {
        Weight w = new Weight();
        w.setWeightType(WeightType.LBR);
        w.setWeightValue("789.123");
        assertEquals(WeightType.LBR, w.getWeightType());
        assertEquals("789.123", w.getWeightValue());
    }

    @Test
    @DisplayName("Builder pattern creates correct object")
    void testBuilderPattern() {
        Weight w = Weight.builder()
                .weightType(WeightType.KGM)
                .weightValue("456.789")
                .build();
        assertEquals(WeightType.KGM, w.getWeightType());
        assertEquals("456.789", w.getWeightValue());
    }

    @ParameterizedTest
        @CsvSource({
            "123.456,false",
            "123.4567,true",
            "123.45,false",
            "123,false",
            "123.4,false",
            "123.45678,true",
            "0.123,false",
            "0.1234,true",
            ".123,false",
            "1.2,false",
            "1.23,false",
            "1.234,false",
            "1.2345,true"
        })
    @DisplayName("isInvalidWeight logic for various inputs")
    void testIsInvalidWeight(String value, boolean expected) {
        assertEquals(expected, Weight.isInvalidWeight(value));
    }

    @Test
    @DisplayName("ERROR_999990 constant value")
    void testErrorConstant() {
        assertEquals("999990", Weight.ERROR_999990);
    }

    @Test
    @DisplayName("Equals, hashCode, toString contract")
    void testObjectMethods() {
        Weight w1 = Weight.builder().weightType(WeightType.KGM).weightValue("1.23").build();
        Weight w2 = Weight.builder().weightType(WeightType.KGM).weightValue("1.23").build();
        assertEquals(w1, w2);
        assertEquals(w1.hashCode(), w2.hashCode());
        assertTrue(w1.toString().contains("KGM"));
        assertTrue(w1.toString().contains("1.23"));
    }
}
