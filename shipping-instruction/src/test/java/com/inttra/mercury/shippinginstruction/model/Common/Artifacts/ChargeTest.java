package com.inttra.mercury.shippinginstruction.model.Common.Artifacts;

import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.ChargeType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.PaymentTermType;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Comprehensive tests for {@link Charge}.
 */
class ChargeTest {
    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    private Location minimalLocation() {
        // Minimal valid Location, adjust fields as needed for your Location class
        return Location.builder().build();
    }

    @Test
    @DisplayName("Test valid Charge has no violations")
    void testValidCharge() {
        Charge charge = Charge.builder()
            .chargeType(ChargeType.OceanFreight)
            .paymentTerm(PaymentTermType.Prepaid)
            .chargeLocation(minimalLocation())
            .build();
        Set<ConstraintViolation<Charge>> violations = validator.validate(charge);
        assertTrue(violations.isEmpty());
    }

    @ParameterizedTest
    @EnumSource(ChargeType.class)
    @DisplayName("Test all ChargeType enum values")
    void testAllChargeTypeEnumValues(ChargeType type) {
        Charge charge = Charge.builder()
            .chargeType(type)
            .paymentTerm(PaymentTermType.Prepaid)
            .chargeLocation(minimalLocation())
            .build();
        Set<ConstraintViolation<Charge>> violations = validator.validate(charge);
        assertTrue(violations.isEmpty());
    }

    @ParameterizedTest
    @EnumSource(PaymentTermType.class)
    @DisplayName("Test all PaymentTermType enum values")
    void testAllPaymentTermTypeEnumValues(PaymentTermType term) {
        Charge charge = Charge.builder()
            .chargeType(ChargeType.OceanFreight)
            .paymentTerm(term)
            .chargeLocation(minimalLocation())
            .build();
        Set<ConstraintViolation<Charge>> violations = validator.validate(charge);
        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("Test null chargeLocation is allowed")
    void testNullChargeLocationAllowed() {
        Charge charge = Charge.builder()
            .chargeType(ChargeType.OceanFreight)
            .paymentTerm(PaymentTermType.Prepaid)
                .chargeLocation(null)
                .build();
        Set<ConstraintViolation<Charge>> violations = validator.validate(charge);
        assertTrue(violations.isEmpty());
    }

    @Test
        @DisplayName("Test builder and object methods")
        void testBuilderAndObjectMethods() {
        Charge c1 = Charge.builder()
            .chargeType(ChargeType.OceanFreight)
            .paymentTerm(PaymentTermType.Prepaid)
            .chargeLocation(minimalLocation())
            .build();
        Charge c2 = Charge.builder()
            .chargeType(ChargeType.OceanFreight)
            .paymentTerm(PaymentTermType.Prepaid)
            .chargeLocation(minimalLocation())
            .build();
        assertEquals(c1, c2);
        assertEquals(c1.hashCode(), c2.hashCode());
        assertTrue(c1.toString().contains("chargeType"));
        }
}
