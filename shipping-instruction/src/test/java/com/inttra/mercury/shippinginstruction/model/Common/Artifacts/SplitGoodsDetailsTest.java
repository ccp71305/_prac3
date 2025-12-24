package com.inttra.mercury.shippinginstruction.model.Common.Artifacts;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SplitGoodsDetailsTest {
    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    private SplitGoodsDetails createValid() {
        SplitGoodsDetails details = new SplitGoodsDetails();
        details.setEquipmentReference("CONT1234567");
        details.setPackageCount(100);
        details.setGrossWeight("1000.0");
        details.setGrossWeightUOM(WeightType.KGM);
        details.setGrossVolume("10.5");
        details.setGrossVolumeUOM(VolumeType.MTQ);
        return details;
    }

    @Test
    @DisplayName("Valid SplitGoodsDetails has no violations")
    void testValidSplitGoodsDetails() {
        SplitGoodsDetails details = createValid();
        Set<ConstraintViolation<SplitGoodsDetails>> violations = validator.validate(details);
        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("EquipmentReference exceeding max length triggers violation")
    void testEquipmentReferenceMaxLength() {
        SplitGoodsDetails details = createValid();
        details.setEquipmentReference("123456789012345678"); // 18 chars
        Set<ConstraintViolation<SplitGoodsDetails>> violations = validator.validate(details);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("equipmentReference")));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 99999999})
    @DisplayName("Valid packageCount boundary values")
    void testPackageCountBoundaries(int value) {
        SplitGoodsDetails details = createValid();
        details.setPackageCount(value);
        Set<ConstraintViolation<SplitGoodsDetails>> violations = validator.validate(details);
        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("packageCount above max triggers violation")
    void testPackageCountAboveMax() {
        SplitGoodsDetails details = createValid();
        details.setPackageCount(100_000_000); // above max
        Set<ConstraintViolation<SplitGoodsDetails>> violations = validator.validate(details);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("packageCount")));
    }

    @Test
    @DisplayName("Null fields are allowed for all fields")
    void testNullFields() {
        SplitGoodsDetails details = new SplitGoodsDetails();
        Set<ConstraintViolation<SplitGoodsDetails>> violations = validator.validate(details);
        // All fields are nullable, @Size(max) does not require non-null
        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("Test WeightType and VolumeType enums")
    void testEnums() {
        SplitGoodsDetails details = createValid();
        for (WeightType wt : WeightType.values()) {
            details.setGrossWeightUOM(wt);
            assertTrue(validator.validate(details).isEmpty());
        }
        for (VolumeType vt : VolumeType.values()) {
            details.setGrossVolumeUOM(vt);
            assertTrue(validator.validate(details).isEmpty());
        }
    }

    @Test
    @DisplayName("Test toString, equals, hashCode")
    void testObjectMethods() {
        SplitGoodsDetails d1 = createValid();
        SplitGoodsDetails d2 = createValid();
        assertEquals(d1, d2);
        assertEquals(d1.hashCode(), d2.hashCode());
        assertTrue(d1.toString().contains("equipmentReference"));
    }
}
