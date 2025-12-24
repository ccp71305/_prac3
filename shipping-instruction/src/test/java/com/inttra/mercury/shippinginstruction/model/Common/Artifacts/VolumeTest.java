package com.inttra.mercury.shippinginstruction.model.Common.Artifacts;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link Volume} class.
 * Covers constructor, builder, validation, and isInvalidVolume logic.
 */
class VolumeTest {

    @Test
    @DisplayName("AllArgsConstructor and field assignment")
    void testAllArgsConstructor() {
        Volume v = new Volume(VolumeType.FTQ, "123.4567");
        assertEquals(VolumeType.FTQ, v.getVolumeType());
        assertEquals("123.4567", v.getVolumeValue());
    }

    @Test
    @DisplayName("NoArgsConstructor and setters")
    void testNoArgsConstructorAndSetters() {
        Volume v = new Volume();
        v.setVolumeType(VolumeType.MTQ);
        v.setVolumeValue("789.1234");
        assertEquals(VolumeType.MTQ, v.getVolumeType());
        assertEquals("789.1234", v.getVolumeValue());
    }

    @Test
    @DisplayName("Builder pattern creates correct object")
    void testBuilderPattern() {
        Volume v = Volume.builder()
                .volumeType(VolumeType.FTQ)
                .volumeValue("456.7890")
                .build();
        assertEquals(VolumeType.FTQ, v.getVolumeType());
        assertEquals("456.7890", v.getVolumeValue());
    }

    @ParameterizedTest
    @CsvSource({
            "123.4567,false",
            "123.45678,true",
            "123.45,false",
            "123,false",
            "123.4,false",
            "123.456789,true",
            "0.1234,false",
            "0.12345,true",
            ".1234,false",
            "1.2,false",
            "1.23,false",
            "1.234,false",
            "1.2345,false",
            "1.23456,true"
    })
    @DisplayName("isInvalidVolume logic for various inputs")
    void testIsInvalidVolume(String value, boolean expected) {
        assertEquals(expected, Volume.isInvalidVolume(value));
    }

    @Test
    @DisplayName("ERROR_999990 constant value")
    void testErrorConstant() {
        assertEquals("999990", Volume.ERROR_999990);
    }

    @Test
    @DisplayName("Equals, hashCode, toString contract")
    void testObjectMethods() {
        Volume v1 = Volume.builder().volumeType(VolumeType.FTQ).volumeValue("1.234").build();
        Volume v2 = Volume.builder().volumeType(VolumeType.FTQ).volumeValue("1.234").build();
        assertEquals(v1, v2);
        assertEquals(v1.hashCode(), v2.hashCode());
        assertTrue(v1.toString().contains("FTQ"));
        assertTrue(v1.toString().contains("1.234"));
    }
}
